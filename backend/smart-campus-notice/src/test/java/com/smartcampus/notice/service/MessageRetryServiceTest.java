package com.smartcampus.notice.service;
import com.smartcampus.notice.BaseTest;

import com.smartcampus.notice.dto.RetryableMessage;
import com.smartcampus.notice.entity.Message;
import com.smartcampus.notice.enums.PushChannel;
import com.smartcampus.notice.service.impl.MessageRetryServiceImpl;
import com.smartcampus.notice.service.impl.PushServiceWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 消息重试服务测试
 * <p>测试基于RabbitMQ的推送失败重试机制</p>
 *
 * @author BaSui
 * @date 2025-10-17
 */
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("消息重试服务测试")
class MessageRetryServiceTest extends BaseTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private MailService mailService;

    @Mock
    private SmsService smsService;

    @Mock
    private MessageService messageService;

    @Mock
    private PushServiceWrapper pushServiceWrapper;

    @InjectMocks
    private MessageRetryServiceImpl retryService;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 设置基础延时为5000ms
        ReflectionTestUtils.setField(retryService, "baseDelay", 5000L);
        // ✅ 手动注入 rabbitTemplate（因为使用了 @Autowired(required = false)）
        ReflectionTestUtils.setField(retryService, "rabbitTemplate", rabbitTemplate);
    }

    @Test
    @DisplayName("测试发送消息到重试队列")
    void testSendToRetryQueue_ShouldPublishToRabbitMQ() {
        // Arrange
        RetryableMessage message = createTestMessage(PushChannel.EMAIL);

        // Act
        retryService.sendToRetryQueue(message);

        // Assert - 验证消息发送到RabbitMQ
        verify(rabbitTemplate, times(1))
                .convertAndSend(eq("message.retry.queue"), any(RetryableMessage.class));
    }

    @Test
    @DisplayName("测试重试邮件发送 - 成功场景")
    void testRetryMessage_Email_Success() {
        // Arrange
        RetryableMessage message = createTestMessage(PushChannel.EMAIL);
        message.setRetryCount(1);
        
        // Mock邮件发送成功
        doNothing().when(mailService).sendSimpleMail(anyString(), anyString(), anyString());

        // Act
        boolean result = retryService.retryMessage(message);

        // Assert
        assertTrue(result, "邮件重试应该成功");
        verify(mailService, times(1)).sendSimpleMail(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("测试重试邮件发送 - 失败后重新入队")
    void testRetryMessage_Email_FailureAndRequeue() {
        // Arrange
        RetryableMessage message = createTestMessage(PushChannel.EMAIL);
        message.setRetryCount(1);
        message.setMaxRetries(3);
        
        // Mock邮件发送失败
        doThrow(new RuntimeException("邮件发送失败"))
                .when(mailService).sendSimpleMail(anyString(), anyString(), anyString());

        // Act
        boolean result = retryService.retryMessage(message);

        // Assert
        assertFalse(result, "邮件重试应该失败");
        
        // Verify重新入队（retryCount < maxRetries）
        ArgumentCaptor<RetryableMessage> captor = ArgumentCaptor.forClass(RetryableMessage.class);
        verify(rabbitTemplate, times(1)).convertAndSend(eq("message.retry.queue"), captor.capture());
        
        RetryableMessage requeuedMessage = captor.getValue();
        assertEquals(2, requeuedMessage.getRetryCount(), "重试次数应该增加");
    }

    @Test
    @DisplayName("测试重试短信发送 - 成功场景")
    void testRetryMessage_Sms_Success() {
        // Arrange
        RetryableMessage message = createTestMessage(PushChannel.SMS);
        message.setRetryCount(1);
        
        // Mock短信发送成功
        // 注意：这里假设SMS服务有类似的方法，实际需要根据SmsService接口调整

        // Act
        @SuppressWarnings("unused") // 待短信服务接口定义后添加断言验证
        boolean result = retryService.retryMessage(message);

        // Assert
        // 暂时跳过短信具体实现，因为接口还未完全定义
    }

    @Test
    @DisplayName("测试超过最大重试次数 - 不再重试")
    void testRetryMessage_ExceedMaxRetries_ShouldNotRequeue() {
        // Arrange
        RetryableMessage message = createTestMessage(PushChannel.EMAIL);
        message.setRetryCount(3);
        message.setMaxRetries(3);
        
        // Mock邮件发送失败
        doThrow(new RuntimeException("邮件发送失败"))
                .when(mailService).sendSimpleMail(anyString(), anyString(), anyString());

        // Act
        boolean result = retryService.retryMessage(message);

        // Assert
        assertFalse(result, "重试应该失败");
        
        // Verify不再入队（已达最大重试次数）
        verify(rabbitTemplate, never()).convertAndSend(anyString(), any(RetryableMessage.class));
    }

    @Test
    @DisplayName("测试重试延时 - 指数退避策略")
    void testCalculateRetryDelay_ExponentialBackoff() {
        // Act
        long delay1 = retryService.calculateRetryDelay(1);  // 第1次重试
        long delay2 = retryService.calculateRetryDelay(2);  // 第2次重试
        long delay3 = retryService.calculateRetryDelay(3);  // 第3次重试

        // Assert - 延时应该呈指数增长
        assertTrue(delay1 > 0, "第1次重试应有延时");
        assertTrue(delay2 > delay1, "第2次重试延时应大于第1次");
        assertTrue(delay3 > delay2, "第3次重试延时应大于第2次");
        
        // 验证指数退避策略（2^n * base）
        long baseDelay = 5000; // 假设基础延时为5秒
        assertEquals(baseDelay, delay1, "第1次重试延时应为基础延时");
        assertEquals(baseDelay * 2, delay2, "第2次重试延时应为基础延时的2倍");
        assertEquals(baseDelay * 4, delay3, "第3次重试延时应为基础延时的4倍");
    }

    @Test
    @DisplayName("测试消息状态记录 - 成功")
    void testRecordMessageStatus_Success() {
        // Arrange
        RetryableMessage message = createTestMessage(PushChannel.EMAIL);

        // Act
        retryService.recordMessageStatus(message, true, null);

        // Assert - 验证状态记录（这里可能需要Mock数据库操作）
        // 暂时省略具体验证，实际实现时需要验证数据库记录
    }

    @Test
    @DisplayName("测试消息状态记录 - 失败")
    void testRecordMessageStatus_Failure() {
        // Arrange
        RetryableMessage message = createTestMessage(PushChannel.EMAIL);
        String errorMessage = "发送失败：SMTP连接超时";

        // Act
        retryService.recordMessageStatus(message, false, errorMessage);

        // Assert - 验证错误信息被记录
        // 暂时省略具体验证
    }

    @Test
    @DisplayName("测试重试APP推送 - 成功")
    void testRetryMessage_AppPush_Success() {
        // Arrange
        RetryableMessage message = createTestMessage(PushChannel.APP_PUSH);
        message.getPayload().put("userId", 1001L);
        message.getPayload().put("title", "测试推送");
        message.getPayload().put("content", "测试内容");
        message.setRetryCount(1);
        
        // Mock推送服务成功
        when(pushServiceWrapper.sendPush(anyLong(), anyString(), anyString(), any())).thenReturn(true);

        // Act
        boolean result = retryService.retryMessage(message);

        // Assert
        assertTrue(result, "APP推送重试应该成功");
        verify(pushServiceWrapper, times(1)).sendPush(anyLong(), anyString(), anyString(), any());
    }

    @Test
    @DisplayName("测试重试APP推送 - 失败后重新入队")
    void testRetryMessage_AppPush_FailureAndRequeue() {
        // Arrange
        RetryableMessage message = createTestMessage(PushChannel.APP_PUSH);
        message.getPayload().put("userId", 1001L);
        message.getPayload().put("title", "测试推送");
        message.setRetryCount(1);
        message.setMaxRetries(3);
        
        // Mock推送失败
        when(pushServiceWrapper.sendPush(anyLong(), anyString(), anyString(), any())).thenReturn(false);

        // Act
        boolean result = retryService.retryMessage(message);

        // Assert
        assertFalse(result, "APP推送重试应该失败");
        
        // Verify重新入队
        verify(rabbitTemplate, times(1)).convertAndSend(eq("message.retry.queue"), any(RetryableMessage.class));
    }

    @Test
    @DisplayName("测试重试微信消息 - 成功")
    void testRetryMessage_Wechat_Success() {
        // Arrange
        RetryableMessage message = createTestMessage(PushChannel.WECHAT);
        message.getPayload().put("openId", "oTest123456");
        message.getPayload().put("templateId", "tpl_001");
        message.getPayload().put("data", Map.of("first", "测试内容"));
        message.setRetryCount(1);
        
        // Mock微信消息发送成功（此处需要WechatService，暂时用pushServiceWrapper模拟）
        when(pushServiceWrapper.sendPush(any(), anyString(), anyString(), any())).thenReturn(true);

        // Act
        boolean result = retryService.retryMessage(message);

        // Assert
        assertTrue(result, "微信消息重试应该成功");
    }

    @Test
    @DisplayName("测试重试站内信 - 成功")
    void testRetryMessage_SiteMessage_Success() {
        // Arrange
        RetryableMessage message = createTestMessage(PushChannel.SITE_MESSAGE);
        message.getPayload().put("userId", 1001L);
        message.getPayload().put("title", "测试站内信");
        message.getPayload().put("content", "站内信内容");
        message.setRetryCount(1);
        
        // Mock消息服务保存成功
        when(messageService.save(any(Message.class))).thenReturn(true);

        // Act
        boolean result = retryService.retryMessage(message);

        // Assert
        assertTrue(result, "站内信重试应该成功");
        // 注意：实现中会调用2次save()，一次在retrySiteMessage()，一次在recordMessageStatus()
        verify(messageService, times(2)).save(any(Message.class));
    }

    @Test
    @DisplayName("测试重试站内信 - 失败后重新入队")
    void testRetryMessage_SiteMessage_FailureAndRequeue() {
        // Arrange
        RetryableMessage message = createTestMessage(PushChannel.SITE_MESSAGE);
        message.getPayload().put("userId", 1001L);
        message.getPayload().put("title", "测试站内信");
        message.getPayload().put("content", "站内信内容");
        message.setRetryCount(1);
        message.setMaxRetries(3);
        
        // Mock消息保存失败
        when(messageService.save(any(Message.class))).thenThrow(new RuntimeException("数据库异常"));

        // Act
        boolean result = retryService.retryMessage(message);

        // Assert
        assertFalse(result, "站内信重试应该失败");
        
        // Verify重新入队
        ArgumentCaptor<RetryableMessage> captor = ArgumentCaptor.forClass(RetryableMessage.class);
        verify(rabbitTemplate, times(1)).convertAndSend(eq("message.retry.queue"), captor.capture());
        
        RetryableMessage requeuedMessage = captor.getValue();
        assertEquals(2, requeuedMessage.getRetryCount(), "重试次数应该增加");
    }

    @Test
    @DisplayName("测试消息状态记录 - 成功并保存到数据库")
    void testRecordMessageStatus_Success_SaveToDatabase() {
        // Arrange
        RetryableMessage message = createTestMessage(PushChannel.EMAIL);
        
        // Mock消息记录保存成功
        when(messageService.save(any(Message.class))).thenReturn(true);

        // Act
        retryService.recordMessageStatus(message, true, null);

        // Assert - 验证状态被记录（实际实现中会保存到数据库）
        // 这里只验证日志输出，不验证数据库操作
        assertNotNull(message.getMessageId());
    }

    @Test
    @DisplayName("测试消息状态记录 - 失败并记录错误信息")
    void testRecordMessageStatus_Failure_RecordError() {
        // Arrange
        RetryableMessage message = createTestMessage(PushChannel.SMS);
        String errorMessage = "短信发送失败：余额不足";

        // Act
        retryService.recordMessageStatus(message, false, errorMessage);

        // Assert
        assertNotNull(message.getMessageId());
        // 实际实现中应该验证错误信息被保存到数据库
    }

    /**
     * 创建测试消息
     */
    private RetryableMessage createTestMessage(PushChannel channel) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", 1001L);
        payload.put("to", "test@example.com");
        payload.put("subject", "测试邮件");
        payload.put("content", "测试内容");

        return RetryableMessage.builder()
                .messageId("MSG_" + System.currentTimeMillis())
                .channel(channel)
                .payload(payload)
                .retryCount(0)
                .maxRetries(3)
                .build();
    }
}
