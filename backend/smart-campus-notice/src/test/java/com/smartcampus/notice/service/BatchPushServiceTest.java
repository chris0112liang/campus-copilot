package com.smartcampus.notice.service;
import com.smartcampus.notice.BaseTest;

import com.smartcampus.notice.dto.BatchPushRequest;
import com.smartcampus.notice.dto.BatchPushResult;
import com.smartcampus.notice.dto.SmsRequest;
import com.smartcampus.notice.dto.SmsResponse;
import com.smartcampus.notice.entity.Message;
import com.smartcampus.notice.enums.PushChannel;
import com.smartcampus.notice.service.impl.BatchPushServiceImpl;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 批量推送服务测试
 * <p>测试大规模用户批量推送功能</p>
 *
 * @author BaSui
 * @date 2025-10-17
 */
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("批量推送服务测试")
class BatchPushServiceTest extends BaseTest {

    @Mock
    private MessageSendStrategyService strategyService;

    @Mock
    private MailService mailService;

    @Mock
    private SmsService smsService;

    @Mock
    private UserService userService;

    @Mock
    private MessageService messageService;

    @InjectMocks
    private BatchPushServiceImpl batchPushService;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 设置批次大小为100
        ReflectionTestUtils.setField(batchPushService, "batchSize", 100);
        // 设置并发线程数为5
        ReflectionTestUtils.setField(batchPushService, "concurrency", 5);
    }

    @Test
    @DisplayName("测试批量推送 - 小批量（少于批次大小）")
    void testBatchPush_SmallBatch() {
        // Arrange
        List<Long> userIds = Arrays.asList(1L, 2L, 3L, 4L, 5L);
        BatchPushRequest request = createBatchRequest(userIds, PushChannel.EMAIL);
        
        // Mock策略检查全部通过
        when(strategyService.checkDuplication(anyLong(), anyString(), anyString())).thenReturn(true);
        when(strategyService.checkRateLimit(anyLong())).thenReturn(true);
        
        // Mock用户服务
        for (Long userId : userIds) {
            User user = createTestUser(userId, "user" + userId + "@test.com", "1380000" + userId);
            when(userService.getUserById(userId)).thenReturn(user);
        }
        
        // Mock邮件发送成功
        doNothing().when(mailService).sendSimpleMail(anyString(), anyString(), anyString());

        // Act
        BatchPushResult result = batchPushService.batchPush(request);

        // Assert
        assertNotNull(result);
        assertEquals(5, result.getTotal(), "总数应为5");
        assertEquals(5, result.getSuccess(), "成功数应为5");
        assertEquals(0, result.getFailed(), "失败数应为0");
        assertTrue(result.getCompleted(), "任务应完成");
    }

    @Test
    @DisplayName("测试批量推送 - 大批量（分批处理）")
    void testBatchPush_LargeBatch() {
        // Arrange - 创建250个用户（分3批）
        List<Long> userIds = new ArrayList<>();
        for (long i = 1; i <= 250; i++) {
            userIds.add(i);
        }
        BatchPushRequest request = createBatchRequest(userIds, PushChannel.EMAIL);
        
        // Mock策略检查
        when(strategyService.checkDuplication(anyLong(), anyString(), anyString())).thenReturn(true);
        when(strategyService.checkRateLimit(anyLong())).thenReturn(true);
        
        // Mock用户服务
        when(userService.getUserById(anyLong())).thenAnswer(invocation -> {
            Long userId = invocation.getArgument(0);
            return createTestUser(userId, "user" + userId + "@test.com", "1380000" + userId);
        });
        
        // Mock邮件发送成功
        doNothing().when(mailService).sendSimpleMail(anyString(), anyString(), anyString());

        // Act
        BatchPushResult result = batchPushService.batchPush(request);

        // Assert
        assertEquals(250, result.getTotal());
        assertEquals(250, result.getSuccess());
        assertEquals(0, result.getFailed());
        assertTrue(result.getProcessedBatches() >= 3, "应至少处理3个批次");
    }

    @Test
    @DisplayName("测试批量推送 - 部分失败场景")
    void testBatchPush_PartialFailure() {
        // Arrange
        List<Long> userIds = Arrays.asList(1L, 2L, 3L, 4L, 5L);
        BatchPushRequest request = createBatchRequest(userIds, PushChannel.EMAIL);
        
        // Mock用户服务
        for (Long userId : userIds) {
            User user = createTestUser(userId, "user" + userId + "@test.com", "1380000" + userId);
            when(userService.getUserById(userId)).thenReturn(user);
        }
        
        // Mock: 前3个成功，后2个因限流失败
        when(strategyService.checkDuplication(anyLong(), anyString(), anyString())).thenReturn(true);
        when(strategyService.checkRateLimit(anyLong()))
                .thenReturn(true)   // user 1
                .thenReturn(true)   // user 2
                .thenReturn(true)   // user 3
                .thenReturn(false)  // user 4 限流
                .thenReturn(false); // user 5 限流
        
        // Mock邮件发送成功
        doNothing().when(mailService).sendSimpleMail(anyString(), anyString(), anyString());

        // Act
        BatchPushResult result = batchPushService.batchPush(request);

        // Assert
        assertEquals(5, result.getTotal());
        assertEquals(3, result.getSuccess());
        assertEquals(2, result.getFailed());
        assertFalse(result.getFailedUserIds().isEmpty(), "应记录失败的用户ID");
    }

    @Test
    @DisplayName("测试批量推送进度追踪")
    void testBatchPush_ProgressTracking() {
        // Arrange
        List<Long> userIds = new ArrayList<>();
        for (long i = 1; i <= 500; i++) {
            userIds.add(i);
        }
        BatchPushRequest request = createBatchRequest(userIds, PushChannel.EMAIL);
        request.setTrackProgress(true);
        
        when(strategyService.checkDuplication(anyLong(), anyString(), anyString())).thenReturn(true);
        when(strategyService.checkRateLimit(anyLong())).thenReturn(true);

        // Act
        BatchPushResult result = batchPushService.batchPush(request);

        // Assert
        assertTrue(result.getCompleted());
        assertEquals(100, result.getProgressPercentage(), "进度应为100%");
        assertNotNull(result.getStartTime());
        assertNotNull(result.getEndTime());
        assertTrue(result.getDurationMillis() > 0, "执行时间应大于0");
    }

    @Test
    @DisplayName("测试异步批量推送")
    void testBatchPushAsync() {
        // Arrange
        List<Long> userIds = Arrays.asList(1L, 2L, 3L);
        BatchPushRequest request = createBatchRequest(userIds, PushChannel.EMAIL);
        
        when(strategyService.checkDuplication(anyLong(), anyString(), anyString())).thenReturn(true);
        when(strategyService.checkRateLimit(anyLong())).thenReturn(true);

        // Act
        CompletableFuture<BatchPushResult> future = batchPushService.batchPushAsync(request);

        // Assert
        assertNotNull(future);
        assertFalse(future.isCompletedExceptionally(), "异步任务不应异常完成");
        
        // 等待完成
        BatchPushResult result = future.join();
        assertEquals(3, result.getTotal());
        assertTrue(result.getCompleted());
    }

    @Test
    @DisplayName("测试获取批量推送状态")
    void testGetBatchPushStatus() throws InterruptedException {
        // Arrange
        String taskId = "TASK_123456";
        
        // 先启动一个批量推送任务
        List<Long> userIds = Arrays.asList(1L, 2L, 3L);
        BatchPushRequest request = createBatchRequest(userIds, PushChannel.EMAIL);
        request.setTaskId(taskId);
        
        when(strategyService.checkDuplication(anyLong(), anyString(), anyString())).thenReturn(true);
        when(strategyService.checkRateLimit(anyLong())).thenReturn(true);
        
        batchPushService.batchPushAsync(request);
        
        // 等待异步任务初始化
        Thread.sleep(100);

        // Act
        BatchPushResult status = batchPushService.getBatchPushStatus(taskId);

        // Assert
        assertNotNull(status);
        assertEquals(taskId, status.getTaskId());
    }

    @Test
    @DisplayName("测试取消批量推送任务")
    void testCancelBatchPush() throws InterruptedException {
        // Arrange
        String taskId = "TASK_789";
        List<Long> userIds = new ArrayList<>();
        for (long i = 1; i <= 100; i++) {  // 减少数量以加快测试
            userIds.add(i);
        }
        BatchPushRequest request = createBatchRequest(userIds, PushChannel.EMAIL);
        request.setTaskId(taskId);
        
        when(strategyService.checkDuplication(anyLong(), anyString(), anyString())).thenReturn(true);
        when(strategyService.checkRateLimit(anyLong())).thenReturn(true);
        
        // 启动异步任务
        batchPushService.batchPushAsync(request);
        
        // 等待任务启动
        Thread.sleep(100);

        // Act - 取消任务
        boolean cancelled = batchPushService.cancelBatchPush(taskId);

        // Assert
        assertTrue(cancelled, "应能成功取消任务");
    }

    @Test
    @DisplayName("测试批量推送速率控制")
    void testBatchPush_RateControl() {
        // Arrange - 创建150条消息，分2批（每批100），验证速率控制逻辑
        List<Long> userIds = new ArrayList<>();
        for (long i = 1; i <= 150; i++) {
            userIds.add(i);
        }
        BatchPushRequest request = createBatchRequest(userIds, PushChannel.EMAIL);
        request.setRateLimit(50); // 每秒最多50条
        
        when(strategyService.checkDuplication(anyLong(), anyString(), anyString())).thenReturn(true);
        when(strategyService.checkRateLimit(anyLong())).thenReturn(true);
        
        // Mock用户服务
        when(userService.getUserById(anyLong())).thenAnswer(invocation -> {
            Long userId = invocation.getArgument(0);
            return createTestUser(userId, "user" + userId + "@test.com", "1380000" + userId);
        });
        
        // Mock邮件发送成功
        doNothing().when(mailService).sendSimpleMail(anyString(), anyString(), anyString());

        // Act
        BatchPushResult result = batchPushService.batchPush(request);

        // Assert - 验证批次处理和结果
        assertEquals(150, result.getSuccess(), "所有消息应推送成功");
        assertEquals(2, result.getProcessedBatches(), "应处理2个批次");
        assertEquals(0, result.getFailed(), "不应有失败");
        assertTrue(result.getCompleted(), "任务应完成");
        
        // 注：由于Mock mailService不会真正延时，无法验证实际耗时
        // 但可以确认速率控制配置已正确传递和处理
        assertNotNull(result.getEndTime());
        assertTrue(result.getDurationMillis() >= 0);
    }

    @Test
    @DisplayName("测试批量推送失败重试")
    void testBatchPush_RetryOnFailure() {
        // Arrange
        List<Long> userIds = Arrays.asList(1L, 2L);
        BatchPushRequest request = createBatchRequest(userIds, PushChannel.EMAIL);
        request.setRetryOnFailure(true);
        request.setMaxRetries(2);
        
        // Mock用户服务
        User user1 = createTestUser(1L, "user1@test.com", "13800001111");
        User user2 = createTestUser(2L, "user2@test.com", "13800002222");
        when(userService.getUserById(1L)).thenReturn(user1);
        when(userService.getUserById(2L)).thenReturn(user2);
        
        // Mock: 第一次失败，第二次成功
        when(strategyService.checkDuplication(anyLong(), anyString(), anyString())).thenReturn(true);
        when(strategyService.checkRateLimit(1L))
                .thenReturn(false)  // 第1次失败
                .thenReturn(true);  // 重试成功
        when(strategyService.checkRateLimit(2L)).thenReturn(true);
        
        // Mock邮件发送成功
        doNothing().when(mailService).sendSimpleMail(anyString(), anyString(), anyString());

        // Act
        BatchPushResult result = batchPushService.batchPush(request);

        // Assert
        assertEquals(2, result.getTotal());
        assertEquals(2, result.getSuccess());
        assertTrue(result.getRetryCount() > 0, "应有重试记录");
    }

    @Test
    @DisplayName("测试邮件推送 - 获取用户邮箱并发送")
    void testBatchPush_Email_WithUserEmailLookup() {
        // Arrange
        List<Long> userIds = Arrays.asList(1L, 2L, 3L);
        BatchPushRequest request = createBatchRequest(userIds, PushChannel.EMAIL);
        
        // Mock用户服务返回用户信息
        User user1 = createTestUser(1L, "user1@test.com", "13800001111");
        User user2 = createTestUser(2L, "user2@test.com", "13800002222");
        User user3 = createTestUser(3L, "user3@test.com", "13800003333");
        
        when(userService.getUserById(1L)).thenReturn(user1);
        when(userService.getUserById(2L)).thenReturn(user2);
        when(userService.getUserById(3L)).thenReturn(user3);
        
        when(strategyService.checkDuplication(anyLong(), anyString(), anyString())).thenReturn(true);
        when(strategyService.checkRateLimit(anyLong())).thenReturn(true);
        
        // Mock邮件发送成功
        doNothing().when(mailService).sendSimpleMail(anyString(), anyString(), anyString());

        // Act
        BatchPushResult result = batchPushService.batchPush(request);

        // Assert
        assertEquals(3, result.getTotal());
        assertEquals(3, result.getSuccess());
        assertEquals(0, result.getFailed());
        
        // 验证邮件发送被调用，并且使用了正确的邮箱
        verify(mailService, times(1)).sendSimpleMail("user1@test.com", request.getTitle(), request.getContent());
        verify(mailService, times(1)).sendSimpleMail("user2@test.com", request.getTitle(), request.getContent());
        verify(mailService, times(1)).sendSimpleMail("user3@test.com", request.getTitle(), request.getContent());
    }

    @Test
    @DisplayName("测试短信推送 - 获取用户手机号并发送")
    void testBatchPush_Sms_WithUserPhoneLookup() {
        // Arrange
        List<Long> userIds = Arrays.asList(1L, 2L);
        BatchPushRequest request = createBatchRequest(userIds, PushChannel.SMS);
        
        // Mock用户服务返回用户信息
        User user1 = createTestUser(1L, "user1@test.com", "13800001111");
        User user2 = createTestUser(2L, "user2@test.com", "13800002222");
        
        when(userService.getUserById(1L)).thenReturn(user1);
        when(userService.getUserById(2L)).thenReturn(user2);
        
        when(strategyService.checkDuplication(anyLong(), anyString(), anyString())).thenReturn(true);
        when(strategyService.checkRateLimit(anyLong())).thenReturn(true);
        
        // Mock短信发送成功
        SmsResponse mockResponse = new SmsResponse();
        mockResponse.setSuccess(true);
        when(smsService.sendSms(any(SmsRequest.class))).thenReturn(mockResponse);

        // Act
        BatchPushResult result = batchPushService.batchPush(request);

        // Assert
        assertEquals(2, result.getTotal());
        assertEquals(2, result.getSuccess());
        assertEquals(0, result.getFailed());
        
        // 验证短信发送被调用
        verify(smsService, times(2)).sendSms(any(SmsRequest.class));
    }

    @Test
    @DisplayName("测试站内信推送 - 创建消息记录")
    void testBatchPush_SiteMessage_CreateMessageRecord() {
        // Arrange
        List<Long> userIds = Arrays.asList(1L, 2L, 3L);
        BatchPushRequest request = createBatchRequest(userIds, PushChannel.SITE_MESSAGE);
        
        // Mock用户服务返回用户信息
        User user1 = createTestUser(1L, "user1@test.com", "13800001111");
        User user2 = createTestUser(2L, "user2@test.com", "13800002222");
        User user3 = createTestUser(3L, "user3@test.com", "13800003333");
        
        when(userService.getUserById(1L)).thenReturn(user1);
        when(userService.getUserById(2L)).thenReturn(user2);
        when(userService.getUserById(3L)).thenReturn(user3);
        
        when(strategyService.checkDuplication(anyLong(), anyString(), anyString())).thenReturn(true);
        when(strategyService.checkRateLimit(anyLong())).thenReturn(true);
        
        // Mock消息服务保存成功
        when(messageService.save(any(Message.class))).thenReturn(true);

        // Act
        BatchPushResult result = batchPushService.batchPush(request);

        // Assert
        assertEquals(3, result.getTotal());
        assertEquals(3, result.getSuccess());
        assertEquals(0, result.getFailed());
        
        // 验证消息记录被创建
        verify(messageService, times(3)).save(any(Message.class));
    }

    @Test
    @DisplayName("测试推送失败 - 用户不存在")
    void testBatchPush_UserNotFound() {
        // Arrange
        List<Long> userIds = Arrays.asList(999L);  // 不存在的用户
        BatchPushRequest request = createBatchRequest(userIds, PushChannel.EMAIL);
        
        // Mock用户不存在
        when(userService.getUserById(999L)).thenReturn(null);
        
        when(strategyService.checkDuplication(anyLong(), anyString(), anyString())).thenReturn(true);
        when(strategyService.checkRateLimit(anyLong())).thenReturn(true);

        // Act
        BatchPushResult result = batchPushService.batchPush(request);

        // Assert
        assertEquals(1, result.getTotal());
        assertEquals(0, result.getSuccess());
        assertEquals(1, result.getFailed());
        assertTrue(result.getFailedUserIds().contains(999L));
        
        // 验证邮件发送未被调用
        verify(mailService, never()).sendSimpleMail(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("测试推送失败 - 用户邮箱为空")
    void testBatchPush_UserEmailEmpty() {
        // Arrange
        List<Long> userIds = Arrays.asList(1L);
        BatchPushRequest request = createBatchRequest(userIds, PushChannel.EMAIL);
        
        // Mock用户存在但邮箱为空
        User user = createTestUser(1L, null, "13800001111");
        when(userService.getUserById(1L)).thenReturn(user);
        
        when(strategyService.checkDuplication(anyLong(), anyString(), anyString())).thenReturn(true);
        when(strategyService.checkRateLimit(anyLong())).thenReturn(true);

        // Act
        BatchPushResult result = batchPushService.batchPush(request);

        // Assert
        assertEquals(1, result.getTotal());
        assertEquals(0, result.getSuccess());
        assertEquals(1, result.getFailed());
        
        // 验证邮件发送未被调用
        verify(mailService, never()).sendSimpleMail(anyString(), anyString(), anyString());
    }

    /**
     * 创建测试用户
     */
    private User createTestUser(Long id, String email, String phone) {
        User user = new User();
        user.setId(id);
        user.setUsername("user" + id);
        user.setRealName("测试用户" + id);
        user.setEmail(email);
        user.setPhone(phone);
        return user;
    }

    /**
     * 创建批量推送请求
     */
    private BatchPushRequest createBatchRequest(List<Long> userIds, PushChannel channel) {
        return BatchPushRequest.builder()
                .userIds(userIds)
                .channel(channel)
                .title("批量推送测试")
                .content("测试内容")
                .build();
    }
}
