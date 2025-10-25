package com.smartcampus.notice.service;
import com.smartcampus.notice.BaseTest;

import com.smartcampus.notice.enums.MessagePriority;
import com.smartcampus.notice.service.impl.MessageSendStrategyServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 消息发送策略服务测试
 * <p>测试去重、限流、优先级队列功能</p>
 *
 * @author BaSui
 * @date 2025-10-17
 */
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("消息发送策略服务测试")
class MessageSendStrategyServiceTest extends BaseTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @InjectMocks
    private MessageSendStrategyServiceImpl strategyService;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // Mock RedisTemplate operations
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(redisTemplate.hasKey(anyString())).thenReturn(false);
        
        // 清空队列
        strategyService.clearQueue();
    }

    @Test
    @DisplayName("测试消息去重 - 短时间内重复消息应被拦截")
    void testMessageDeduplication_ShouldBlockDuplicateMessage() {
        // Arrange
        Long userId = 1001L;
        String messageContent = "您有一条新的课程通知";
        String messageType = "COURSE";

        // Mock: 第一次检查时key不存在，第二次检查时key存在
        when(redisTemplate.hasKey(anyString()))
                .thenReturn(false)  // 第一次检查
                .thenReturn(true);  // 第二次检查

        // Act - 第一次发送应该成功
        boolean firstSend = strategyService.checkDuplication(userId, messageContent, messageType);
        
        // 第二次发送相同消息应该被拦截
        boolean secondSend = strategyService.checkDuplication(userId, messageContent, messageType);

        // Assert
        assertTrue(firstSend, "首次发送应该通过去重检查");
        assertFalse(secondSend, "重复消息应该被拦截");
        
        // Verify: 第一次应该设置Redis key
        verify(valueOperations, times(1)).set(anyString(), eq("1"), eq(300L), eq(TimeUnit.SECONDS));
    }

    @Test
    @DisplayName("测试消息去重 - 不同用户可以收到相同消息")
    void testMessageDeduplication_DifferentUsersShouldReceiveSameMessage() {
        // Arrange
        Long user1 = 1001L;
        Long user2 = 1002L;
        String messageContent = "系统维护通知";
        String messageType = "SYSTEM";

        // Act
        boolean user1Send = strategyService.checkDuplication(user1, messageContent, messageType);
        boolean user2Send = strategyService.checkDuplication(user2, messageContent, messageType);

        // Assert
        assertTrue(user1Send, "用户1应该能收到消息");
        assertTrue(user2Send, "用户2应该能收到相同消息");
    }

    @Test
    @DisplayName("测试消息去重 - 超过时间窗口后可以重新发送")
    void testMessageDeduplication_ShouldAllowAfterTimeWindow() {
        // Arrange
        Long userId = 1001L;
        String messageContent = "测试消息";
        String messageType = "TEST";

        // Mock: 模拟时间窗口过期，key不存在
        when(redisTemplate.hasKey(anyString())).thenReturn(false);

        // Act - 第一次发送
        boolean firstSend = strategyService.checkDuplication(userId, messageContent, messageType);
        
        // 时间窗口过期后再次发送（mock中key已过期）
        boolean secondSend = strategyService.checkDuplication(userId, messageContent, messageType);

        // Assert
        assertTrue(firstSend, "首次发送应该成功");
        assertTrue(secondSend, "时间窗口过期后应该允许重新发送");
    }

    @Test
    @DisplayName("测试限流 - 超过限流阈值应被拦截")
    void testRateLimit_ShouldBlockWhenExceedingLimit() {
        // Arrange
        Long userId = 1001L;
        @SuppressWarnings("unused") // 文档说明变量，限流阈值在mock中硬编码
        int rateLimit = 5; // 限流阈值：5条/分钟

        // Mock: 模拟计数器递增
        when(valueOperations.get(anyString()))
                .thenReturn(null)   // 第1次：无计数
                .thenReturn(1)      // 第2次：计数=1
                .thenReturn(2)      // 第3次：计数=2
                .thenReturn(3)      // 第4次：计数=3
                .thenReturn(4)      // 第5次：计数=4
                .thenReturn(5)      // 第6次：计数=5（达到阈值）
                .thenReturn(5);     // 第7次：计数=5（超过阈值）

        // Act - 连续发送多条消息
        boolean[] results = new boolean[7];
        for (int i = 0; i < 7; i++) {
            results[i] = strategyService.checkRateLimit(userId);
        }

        // Assert - 前5条应该通过，后2条应该被拦截
        for (int i = 0; i < 5; i++) {
            assertTrue(results[i], "前5条消息应该通过限流检查");
        }
        assertFalse(results[5], "第6条消息应该被限流");
        assertFalse(results[6], "第7条消息应该被限流");
    }

    @Test
    @DisplayName("测试限流 - 不同用户独立限流")
    void testRateLimit_IndependentLimitPerUser() {
        // Arrange
        Long user1 = 1001L;
        Long user2 = 1002L;

        // Act - 两个用户各发送3条消息
        boolean user1Result1 = strategyService.checkRateLimit(user1);
        boolean user1Result2 = strategyService.checkRateLimit(user1);
        boolean user1Result3 = strategyService.checkRateLimit(user1);

        boolean user2Result1 = strategyService.checkRateLimit(user2);
        boolean user2Result2 = strategyService.checkRateLimit(user2);
        boolean user2Result3 = strategyService.checkRateLimit(user2);

        // Assert - 两个用户的限流应该互不影响
        assertTrue(user1Result1 && user1Result2 && user1Result3, "用户1前3条消息应该通过");
        assertTrue(user2Result1 && user2Result2 && user2Result3, "用户2前3条消息应该通过");
    }

    @Test
    @DisplayName("测试优先级队列 - 高优先级消息应优先发送")
    void testPriorityQueue_HighPriorityShouldBeProcessedFirst() {
        // Arrange
        Long userId = 1001L;
        
        // 添加不同优先级的消息到队列
        strategyService.addToQueue(userId, "低优先级消息", MessagePriority.LOW);
        strategyService.addToQueue(userId, "中优先级消息", MessagePriority.MEDIUM);
        strategyService.addToQueue(userId, "高优先级消息", MessagePriority.HIGH);
        strategyService.addToQueue(userId, "紧急消息", MessagePriority.URGENT);

        // Act - 从队列中取出消息
        String firstMessage = strategyService.pollFromQueue();
        String secondMessage = strategyService.pollFromQueue();
        String thirdMessage = strategyService.pollFromQueue();
        String fourthMessage = strategyService.pollFromQueue();

        // Assert - 应该按优先级顺序取出
        assertEquals("紧急消息", firstMessage, "第一条应该是紧急消息");
        assertEquals("高优先级消息", secondMessage, "第二条应该是高优先级消息");
        assertEquals("中优先级消息", thirdMessage, "第三条应该是中优先级消息");
        assertEquals("低优先级消息", fourthMessage, "第四条应该是低优先级消息");
    }

    @Test
    @DisplayName("测试优先级队列 - 相同优先级按FIFO顺序")
    void testPriorityQueue_SamePriorityShouldBeFIFO() throws InterruptedException {
        // Arrange - 添加延时确保时间戳不同
        strategyService.addToQueue(1001L, "消息1", MessagePriority.MEDIUM);
        Thread.sleep(1); // 确保时间戳递增
        strategyService.addToQueue(1002L, "消息2", MessagePriority.MEDIUM);
        Thread.sleep(1);
        strategyService.addToQueue(1003L, "消息3", MessagePriority.MEDIUM);

        // Act
        String first = strategyService.pollFromQueue();
        String second = strategyService.pollFromQueue();
        String third = strategyService.pollFromQueue();

        // Assert
        assertEquals("消息1", first);
        assertEquals("消息2", second);
        assertEquals("消息3", third);
    }

    @Test
    @DisplayName("测试队列为空时返回null")
    void testPriorityQueue_ShouldReturnNullWhenEmpty() {
        // Act
        String message = strategyService.pollFromQueue();

        // Assert
        assertNull(message, "空队列应该返回null");
    }

    @Test
    @DisplayName("测试综合策略 - 去重+限流+优先级")
    void testCombinedStrategy_DeduplicationAndRateLimitAndPriority() {
        // Arrange
        Long userId = 1001L;
        String content = "综合测试消息";
        String type = "SYSTEM";

        // Mock: 第一次去重检查通过，第二次被拦截
        when(redisTemplate.hasKey(anyString()))
                .thenReturn(false)  // 第一次检查
                .thenReturn(true);  // 第二次检查
        
        // Mock: 限流检查通过
        when(valueOperations.get(anyString())).thenReturn(null);

        // Act & Assert
        // 1. 首次发送应该成功（去重通过）
        assertTrue(strategyService.checkDuplication(userId, content, type));
        
        // 2. 限流应该允许（未超过阈值）
        assertTrue(strategyService.checkRateLimit(userId));
        
        // 3. 添加到优先级队列
        strategyService.addToQueue(userId, content, MessagePriority.HIGH);
        
        // 4. 从队列取出消息
        String message = strategyService.pollFromQueue();
        assertEquals(content, message);
        
        // 5. 重复发送应该被拦截（去重）
        assertFalse(strategyService.checkDuplication(userId, content, type));
    }
}
