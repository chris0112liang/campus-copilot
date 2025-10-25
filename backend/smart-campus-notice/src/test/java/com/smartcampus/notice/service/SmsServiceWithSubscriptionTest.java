package com.smartcampus.notice.service;
import com.smartcampus.notice.BaseTest;

import com.smartcampus.notice.dto.SmsRequest;
import com.smartcampus.notice.dto.SmsResponse;
import com.smartcampus.notice.enums.NoticeType;
import com.smartcampus.notice.service.impl.SmsServiceWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 短信服务订阅过滤测试类（TDD）
 *
 * @author BaSui
 * @date 2025-10-16
 */
public class SmsServiceWithSubscriptionTest extends BaseTest {
    
    @Mock
    private SmsService smsService; // 实际短信服务
    
    @Mock
    private MessageSubscriptionService subscriptionService;
    
    @InjectMocks
    private SmsServiceWrapper smsServiceWrapper; // 包装器（将实现）
    
    private static final String TEST_PHONE = "13800138000";
    @SuppressWarnings("unused") // 预留常量，后续短信内容模板测试会使用
    private static final String TEST_CONTENT = "测试短信";
    private static final Long TEST_USER_ID = 1001L;
    private static final NoticeType TEST_NOTICE_TYPE = NoticeType.EXAM;
    
    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 准备测试数据
    }
    
    // ==================== Red Phase: 编写失败的测试 ====================
    
    @Test
    public void testSendSms_WithSubscriptionEnabled_ShouldSend() {
        // Given: 用户允许接收短信通知
        when(subscriptionService.isAllowedToSend(TEST_USER_ID, TEST_NOTICE_TYPE, "sms"))
                .thenReturn(true);
        when(smsService.sendSms(any(SmsRequest.class)))
                .thenReturn(SmsResponse.success("MSG123", "test"));
        
        // When: 发送短信
        SmsRequest request = new SmsRequest();
        request.setPhoneNumber(TEST_PHONE);
        request.setTemplateCode("SMS_TEST");
        
        SmsResponse response = smsServiceWrapper.sendSms(TEST_USER_ID, request, TEST_NOTICE_TYPE);
        
        // Then: 应该调用实际的短信服务
        verify(smsService, times(1)).sendSms(any(SmsRequest.class));
        assertTrue(response.isSuccess());
    }
    
    @Test
    public void testSendSms_WithSubscriptionDisabled_ShouldNotSend() {
        // Given: 用户关闭了短信通知
        when(subscriptionService.isAllowedToSend(TEST_USER_ID, TEST_NOTICE_TYPE, "sms"))
                .thenReturn(false);
        
        // When: 尝试发送短信
        SmsRequest request = new SmsRequest();
        request.setPhoneNumber(TEST_PHONE);
        request.setTemplateCode("SMS_TEST");
        
        SmsResponse response = smsServiceWrapper.sendSms(TEST_USER_ID, request, TEST_NOTICE_TYPE);
        
        // Then: 不应该调用实际的短信服务
        verify(smsService, never()).sendSms(any(SmsRequest.class));
        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertTrue(response.getErrorMessage().contains("订阅"));
    }
    
    @Test
    public void testSendSms_WithGlobalDoNotDisturb_ShouldNotSend() {
        // Given: 用户开启了全局免打扰
        when(subscriptionService.isAllowedToSend(TEST_USER_ID, TEST_NOTICE_TYPE, "sms"))
                .thenReturn(false);
        
        // When: 尝试发送短信
        SmsRequest request = new SmsRequest();
        request.setPhoneNumber(TEST_PHONE);
        request.setTemplateCode("SMS_TEST");
        
        SmsResponse response = smsServiceWrapper.sendSms(TEST_USER_ID, request, TEST_NOTICE_TYPE);
        
        // Then: 不应该发送
        verify(smsService, never()).sendSms(any(SmsRequest.class));
        assertFalse(response.isSuccess());
    }
    
    @Test
    public void testSendVerificationCode_WithSubscriptionEnabled_ShouldSend() {
        // Given: 用户允许接收短信
        when(subscriptionService.isAllowedToSend(TEST_USER_ID, NoticeType.SYSTEM, "sms"))
                .thenReturn(true);
        when(smsService.sendVerificationCode(anyString(), anyString()))
                .thenReturn(SmsResponse.success("MSG123", "test"));
        
        // When: 发送验证码
        SmsResponse response = smsServiceWrapper.sendVerificationCode(
                TEST_USER_ID, TEST_PHONE, "123456", NoticeType.SYSTEM);
        
        // Then: 应该发送
        verify(smsService, times(1)).sendVerificationCode(anyString(), anyString());
        assertTrue(response.isSuccess());
    }
    
    @Test
    public void testSendSms_WithNullUserId_ShouldSendWithoutCheck() {
        // Given: userId为null（系统级短信）
        when(smsService.sendSms(any(SmsRequest.class)))
                .thenReturn(SmsResponse.success("MSG123", "test"));
        
        // When: 发送短信
        SmsRequest request = new SmsRequest();
        request.setPhoneNumber(TEST_PHONE);
        request.setTemplateCode("SMS_TEST");
        
        SmsResponse response = smsServiceWrapper.sendSms(null, request, TEST_NOTICE_TYPE);
        
        // Then: 应该直接发送，不检查订阅
        verify(subscriptionService, never()).isAllowedToSend(any(), any(), any());
        verify(smsService, times(1)).sendSms(any(SmsRequest.class));
        assertTrue(response.isSuccess());
    }
    
    @Test
    public void testBatchSendSms_WithMixedSubscriptions_ShouldFilterCorrectly() {
        // Given: 多个用户，部分允许接收，部分不允许
        Long user1 = 1001L;
        Long user2 = 1002L;
        Long user3 = 1003L;
        
        when(subscriptionService.isAllowedToSend(user1, TEST_NOTICE_TYPE, "sms")).thenReturn(true);
        when(subscriptionService.isAllowedToSend(user2, TEST_NOTICE_TYPE, "sms")).thenReturn(false);
        when(subscriptionService.isAllowedToSend(user3, TEST_NOTICE_TYPE, "sms")).thenReturn(true);
        
        when(smsService.sendSms(any(SmsRequest.class)))
                .thenReturn(SmsResponse.success("MSG123", "test"));
        
        // When: 批量发送短信
        int sentCount = smsServiceWrapper.sendBatchSms(
                new Long[]{user1, user2, user3},
                new String[]{"1380013800", "13800138001", "13800138002"},
                "SMS_TEST",
                TEST_NOTICE_TYPE
        );
        
        // Then: 只发送给user1和user3（2条）
        verify(smsService, times(2)).sendSms(any(SmsRequest.class));
        assertEquals(2, sentCount);
    }
}
