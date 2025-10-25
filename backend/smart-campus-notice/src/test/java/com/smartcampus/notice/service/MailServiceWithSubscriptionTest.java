package com.smartcampus.notice.service;
import com.smartcampus.notice.BaseTest;

import com.smartcampus.notice.entity.MessageSubscription;
import com.smartcampus.notice.enums.NoticeType;
import com.smartcampus.notice.service.impl.MailServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 邮件服务订阅过滤测试类（TDD）
 *
 * @author BaSui
 * @date 2025-10-16
 */
public class MailServiceWithSubscriptionTest extends BaseTest {
    
    @Mock
    private JavaMailSender mailSender;
    
    @Mock
    private MessageSubscriptionService subscriptionService;
    
    @InjectMocks
    private MailServiceImpl mailService;
    
    private static final String TEST_EMAIL = "test@example.com";
    private static final String TEST_SUBJECT = "测试邮件";
    private static final String TEST_CONTENT = "测试内容";
    private static final Long TEST_USER_ID = 1001L;
    private static final NoticeType TEST_NOTICE_TYPE = NoticeType.SYSTEM;
    
    private MessageSubscription testSubscription;
    
    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        testSubscription = new MessageSubscription();
        testSubscription.setId(1L);
        testSubscription.setUserId(TEST_USER_ID);
        testSubscription.setNoticeType(TEST_NOTICE_TYPE);
        testSubscription.setEmailEnabled(true);
        testSubscription.setSmsEnabled(false);
        testSubscription.setPushEnabled(true);
        testSubscription.setSiteMessageEnabled(true);
        testSubscription.setDoNotDisturb(false);
        
        // 设置邮件发送者地址
        ReflectionTestUtils.setField(mailService, "from", "noreply@smartcampus.com");
    }
    
    // ==================== Red Phase: 编写失败的测试 ====================
    
    @Test
    public void testSendMail_WithSubscriptionEnabled_ShouldSend() {
        // Given: 用户允许接收邮件通知
        when(subscriptionService.isAllowedToSend(TEST_USER_ID, TEST_NOTICE_TYPE, "email"))
                .thenReturn(true);
        
        // When: 发送邮件
        mailService.sendSimpleMail(TEST_USER_ID, TEST_EMAIL, TEST_SUBJECT, TEST_CONTENT, TEST_NOTICE_TYPE);
        
        // Then: 应该调用mailSender发送邮件
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }
    
    @Test
    public void testSendMail_WithSubscriptionDisabled_ShouldNotSend() {
        // Given: 用户关闭了邮件通知
        when(subscriptionService.isAllowedToSend(TEST_USER_ID, TEST_NOTICE_TYPE, "email"))
                .thenReturn(false);
        
        // When: 尝试发送邮件
        mailService.sendSimpleMail(TEST_USER_ID, TEST_EMAIL, TEST_SUBJECT, TEST_CONTENT, TEST_NOTICE_TYPE);
        
        // Then: 不应该调用mailSender（跳过发送）
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }
    
    @Test
    public void testSendMail_WithGlobalDoNotDisturb_ShouldNotSend() {
        // Given: 用户开启了全局免打扰
        testSubscription.setEmailEnabled(true);
        testSubscription.setDoNotDisturb(true);
        
        when(subscriptionService.isAllowedToSend(TEST_USER_ID, TEST_NOTICE_TYPE, "email"))
                .thenReturn(false);
        
        // When: 尝试发送邮件
        mailService.sendSimpleMail(TEST_USER_ID, TEST_EMAIL, TEST_SUBJECT, TEST_CONTENT, TEST_NOTICE_TYPE);
        
        // Then: 不应该发送
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }
    
    @Test
    public void testSendMail_InDoNotDisturbTime_ShouldNotSend() {
        // Given: 当前时间在免打扰时段内（假设测试时间为23:00）
        testSubscription.setEmailEnabled(true);
        testSubscription.setDisturbStartTime(LocalTime.of(22, 0));
        testSubscription.setDisturbEndTime(LocalTime.of(8, 0));
        
        when(subscriptionService.isAllowedToSend(TEST_USER_ID, TEST_NOTICE_TYPE, "email"))
                .thenReturn(false);
        
        // When: 尝试发送邮件
        mailService.sendSimpleMail(TEST_USER_ID, TEST_EMAIL, TEST_SUBJECT, TEST_CONTENT, TEST_NOTICE_TYPE);
        
        // Then: 不应该发送
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }
    
    @Test
    public void testSendHtmlMail_WithSubscriptionEnabled_ShouldSend() {
        // Given: 用户允许接收邮件
        when(subscriptionService.isAllowedToSend(TEST_USER_ID, TEST_NOTICE_TYPE, "email"))
                .thenReturn(true);
        
        // Mock创建MimeMessage
        jakarta.mail.internet.MimeMessage mimeMessage = mock(jakarta.mail.internet.MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        
        String htmlContent = "<h1>测试HTML邮件</h1>";
        
        // When: 发送HTML邮件
        mailService.sendHtmlMail(TEST_USER_ID, TEST_EMAIL, TEST_SUBJECT, htmlContent, TEST_NOTICE_TYPE);
        
        // Then: 应该发送
        verify(mailSender, times(1)).send(any(jakarta.mail.internet.MimeMessage.class));
    }
    
    @Test
    public void testSendHtmlMail_WithSubscriptionDisabled_ShouldNotSend() {
        // Given: 用户关闭了邮件通知
        when(subscriptionService.isAllowedToSend(TEST_USER_ID, TEST_NOTICE_TYPE, "email"))
                .thenReturn(false);
        
        String htmlContent = "<h1>测试HTML邮件</h1>";
        
        // When: 尝试发送HTML邮件
        mailService.sendHtmlMail(TEST_USER_ID, TEST_EMAIL, TEST_SUBJECT, htmlContent, TEST_NOTICE_TYPE);
        
        // Then: 不应该发送
        verify(mailSender, never()).send(any(jakarta.mail.internet.MimeMessage.class));
    }
    
    @Test
    public void testSendMailAsync_WithSubscriptionEnabled_ShouldSend() {
        // Given: 用户允许接收邮件
        when(subscriptionService.isAllowedToSend(TEST_USER_ID, TEST_NOTICE_TYPE, "email"))
                .thenReturn(true);
        
        // When: 异步发送邮件
        mailService.sendSimpleMailAsync(TEST_USER_ID, TEST_EMAIL, TEST_SUBJECT, TEST_CONTENT, TEST_NOTICE_TYPE);
        
        // Then: 应该调用mailSender（异步执行）
        // 注意：异步方法可能需要等待或使用CountDownLatch
        verify(mailSender, timeout(1000).times(1)).send(any(SimpleMailMessage.class));
    }
    
    @Test
    public void testBatchSendMail_WithMixedSubscriptions_ShouldFilterCorrectly() {
        // Given: 多个用户，部分允许接收，部分不允许
        Long user1 = 1001L;
        Long user2 = 1002L;
        Long user3 = 1003L;
        
        when(subscriptionService.isAllowedToSend(user1, TEST_NOTICE_TYPE, "email")).thenReturn(true);
        when(subscriptionService.isAllowedToSend(user2, TEST_NOTICE_TYPE, "email")).thenReturn(false);
        when(subscriptionService.isAllowedToSend(user3, TEST_NOTICE_TYPE, "email")).thenReturn(true);
        
        // When: 批量发送邮件
        mailService.sendBatchMail(
                new Long[]{user1, user2, user3},
                new String[]{"user1@test.com", "user2@test.com", "user3@test.com"},
                TEST_SUBJECT,
                TEST_CONTENT,
                TEST_NOTICE_TYPE
        );
        
        // Then: 只发送给user1和user3（2封）
        verify(mailSender, times(2)).send(any(SimpleMailMessage.class));
    }
    
    @Test
    public void testSendMail_WithNullUserId_ShouldSendWithoutCheck() {
        // Given: userId为null（系统级邮件，不检查订阅）
        Long userId = null;
        
        // When: 发送邮件
        mailService.sendSimpleMail(userId, TEST_EMAIL, TEST_SUBJECT, TEST_CONTENT, TEST_NOTICE_TYPE);
        
        // Then: 应该直接发送，不检查订阅
        verify(subscriptionService, never()).isAllowedToSend(any(), any(), any());
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }
    
    @Test
    public void testSendMail_WithNullNoticeType_ShouldSendWithoutCheck() {
        // Given: noticeType为null（无法判断类型，直接发送）
        NoticeType noticeType = null;
        
        // When: 发送邮件
        mailService.sendSimpleMail(TEST_USER_ID, TEST_EMAIL, TEST_SUBJECT, TEST_CONTENT, noticeType);
        
        // Then: 应该直接发送，不检查订阅
        verify(subscriptionService, never()).isAllowedToSend(any(), any(), any());
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }
}
