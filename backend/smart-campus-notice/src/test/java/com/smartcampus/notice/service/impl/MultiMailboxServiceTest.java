package com.smartcampus.notice.service.impl;
import com.smartcampus.notice.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.notice.entity.MailConfig;
import com.smartcampus.notice.factory.MailSenderFactory;
import com.smartcampus.notice.mapper.MailHistoryMapper;
import com.smartcampus.notice.service.MailConfigService;
import com.smartcampus.notice.service.MailHistoryService;
import com.smartcampus.notice.service.MessageSubscriptionService;
import com.smartcampus.notice.vo.MailConfigVO;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 多邮箱场景测试 - TDD方式
 * <p>测试不同业务场景使用不同邮箱发送邮件</p>
 *
 * @author BaSui
 * @date 2025-10-16
 */
class MultiMailboxServiceTest extends BaseTest {

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private MailHistoryService mailHistoryService;

    @Mock
    private MailHistoryMapper mailHistoryMapper;

    @Mock
    private MailConfigService mailConfigService;

    @Mock
    private MailSenderFactory mailSenderFactory;

    @Mock
    private MessageSubscriptionService subscriptionService;

    @Mock
    private JavaMailSender qqMailSender;

    @Mock
    private JavaMailSender gmailSender;

    // 手动创建实例，避免Mockito自动注入冲突
    private MailServiceImpl mailService;

    private MailConfig qqConfig;
    private MailConfig gmailConfig;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化

        // 🔥 手动创建MailServiceImpl实例（构造器参数已改为5个）
        mailService = new MailServiceImpl(
            mailSender,
            mailHistoryMapper,
            mailConfigService,
            mailSenderFactory,
            subscriptionService
        );

        // 🔥 通过Setter注入MailHistoryService（打破循环依赖）
        mailService.setMailHistoryService(mailHistoryService);
        // QQ邮箱配置（用于通知场景）
        qqConfig = new MailConfig();
        qqConfig.setId(1L);
        qqConfig.setName("QQ邮箱");
        qqConfig.setHost("smtp.qq.com");
        qqConfig.setPort(587);
        qqConfig.setUsername("notice@qq.com");
        qqConfig.setPassword("password123");
        qqConfig.setScenario("notice");
        qqConfig.setEnabled(true);

        // Gmail配置（用于财务场景）
        gmailConfig = new MailConfig();
        gmailConfig.setId(2L);
        gmailConfig.setName("Gmail");
        gmailConfig.setHost("smtp.gmail.com");
        gmailConfig.setPort(587);
        gmailConfig.setUsername("finance@gmail.com");
        gmailConfig.setPassword("password456");
        gmailConfig.setScenario("finance");
        gmailConfig.setEnabled(true);
    }

    /**
     * 测试：使用通知场景邮箱发送邮件
     */
    @Test
    void testSendMailByScenario_noticeScenario_shouldUseQQMailbox() {
        // given
        when(mailConfigService.getMailConfigByScenario("notice")).thenReturn(qqConfig);
        when(mailSenderFactory.getMailSender(qqConfig)).thenReturn(qqMailSender);
        doNothing().when(qqMailSender).send(any(SimpleMailMessage.class));

        // when
        mailService.sendMailByScenario("notice", "user@example.com", "通知标题", "通知内容");

        // then
        verify(mailConfigService, times(1)).getMailConfigByScenario("notice");
        verify(mailSenderFactory, times(1)).getMailSender(qqConfig);
        verify(qqMailSender, times(1)).send(any(SimpleMailMessage.class));
        verify(gmailSender, never()).send(any(SimpleMailMessage.class)); // Gmail不应该被调用
    }

    /**
     * 测试：使用财务场景邮箱发送邮件
     */
    @Test
    void testSendMailByScenario_financeScenario_shouldUseGmailMailbox() {
        // given
        when(mailConfigService.getMailConfigByScenario("finance")).thenReturn(gmailConfig);
        when(mailSenderFactory.getMailSender(gmailConfig)).thenReturn(gmailSender);
        doNothing().when(gmailSender).send(any(SimpleMailMessage.class));

        // when
        mailService.sendMailByScenario("finance", "user@example.com", "账单通知", "您的账单已生成");

        // then
        verify(mailConfigService, times(1)).getMailConfigByScenario("finance");
        verify(mailSenderFactory, times(1)).getMailSender(gmailConfig);
        verify(gmailSender, times(1)).send(any(SimpleMailMessage.class));
        verify(qqMailSender, never()).send(any(SimpleMailMessage.class)); // QQ邮箱不应该被调用
    }

    /**
     * 测试：场景不存在时应该抛出异常
     */
    @Test
    void testSendMailByScenario_scenarioNotFound_shouldThrowException() {
        // given
        when(mailConfigService.getMailConfigByScenario("nonexistent")).thenReturn(null);

        // when & then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> mailService.sendMailByScenario("nonexistent", "user@example.com", "测试", "测试内容"),
            "场景不存在应该抛出BusinessException"
        );

        assertTrue(exception.getMessage().contains("场景") || exception.getMessage().contains("配置"), 
            "异常消息应该提示场景未配置");
        verify(mailConfigService, times(1)).getMailConfigByScenario("nonexistent");
        verify(mailSenderFactory, never()).getMailSender(any(MailConfig.class));
    }

    /**
     * 测试：使用禁用的邮箱配置应该抛出异常
     */
    @Test
    void testSendMailByScenario_disabledConfig_shouldThrowException() {
        // given
        qqConfig.setEnabled(false); // 禁用配置
        when(mailConfigService.getMailConfigByScenario("notice")).thenReturn(qqConfig);

        // when & then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> mailService.sendMailByScenario("notice", "user@example.com", "测试", "测试内容"),
            "禁用的邮箱配置应该抛出BusinessException"
        );

        assertTrue(exception.getMessage().contains("禁用") || exception.getMessage().contains("未启用"), 
            "异常消息应该提示配置已禁用");
        verify(mailConfigService, times(1)).getMailConfigByScenario("notice");
        verify(mailSenderFactory, never()).getMailSender(any(MailConfig.class));
    }

    /**
     * 测试：使用场景邮箱发送HTML邮件
     */
    @Test
    void testSendHtmlMailByScenario_success() {
        // given
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailConfigService.getMailConfigByScenario("notice")).thenReturn(qqConfig);
        when(mailSenderFactory.getMailSender(qqConfig)).thenReturn(qqMailSender);
        when(qqMailSender.createMimeMessage()).thenReturn(mimeMessage);
        doNothing().when(qqMailSender).send(any(MimeMessage.class));

        // when
        mailService.sendHtmlMailByScenario("notice", "user@example.com", "HTML通知", "<h1>HTML内容</h1>");

        // then
        verify(mailConfigService, times(1)).getMailConfigByScenario("notice");
        verify(mailSenderFactory, times(1)).getMailSender(qqConfig);
        verify(qqMailSender, times(1)).createMimeMessage();
        verify(qqMailSender, times(1)).send(any(MimeMessage.class));
    }

    /**
     * 测试：同一场景多次发送应该复用缓存的MailSender
     */
    @Test
    void testSendMailByScenario_multipleTimes_shouldReuseCachedSender() {
        // given
        when(mailConfigService.getMailConfigByScenario("notice")).thenReturn(qqConfig);
        when(mailSenderFactory.getMailSender(qqConfig)).thenReturn(qqMailSender);
        doNothing().when(qqMailSender).send(any(SimpleMailMessage.class));

        // when - 发送3次邮件
        mailService.sendMailByScenario("notice", "user1@example.com", "通知1", "内容1");
        mailService.sendMailByScenario("notice", "user2@example.com", "通知2", "内容2");
        mailService.sendMailByScenario("notice", "user3@example.com", "通知3", "内容3");

        // then - getMailSender应该被调用3次，但返回的是缓存的实例
        verify(mailConfigService, times(3)).getMailConfigByScenario("notice");
        verify(mailSenderFactory, times(3)).getMailSender(qqConfig);
        verify(qqMailSender, times(3)).send(any(SimpleMailMessage.class));
    }

    /**
     * 测试：默认场景（无指定场景时使用默认配置）
     */
    @Test
    void testSendMailByScenario_defaultScenario() {
        // given - 配置默认场景
        MailConfig defaultConfig = new MailConfig();
        defaultConfig.setId(3L);
        defaultConfig.setName("默认邮箱");
        defaultConfig.setScenario("default");
        defaultConfig.setUsername("default@example.com");
        defaultConfig.setEnabled(true);

        when(mailConfigService.getMailConfigByScenario("default")).thenReturn(defaultConfig);
        when(mailSenderFactory.getMailSender(defaultConfig)).thenReturn(qqMailSender);
        doNothing().when(qqMailSender).send(any(SimpleMailMessage.class));

        // when - 使用默认场景发送
        mailService.sendMailByScenario("default", "user@example.com", "测试", "测试内容");

        // then
        verify(mailConfigService, times(1)).getMailConfigByScenario("default");
        verify(mailSenderFactory, times(1)).getMailSender(defaultConfig);
        verify(qqMailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    /**
     * 测试：根据配置ID直接发送邮件
     */
    @Test
    void testSendMailByConfigId_success() {
        // given
        MailConfigVO qqConfigVO = convertToVO(qqConfig);
        when(mailConfigService.getMailConfigById(1L)).thenReturn(qqConfigVO);
        when(mailSenderFactory.getMailSender(any(MailConfig.class))).thenReturn(qqMailSender);
        doNothing().when(qqMailSender).send(any(SimpleMailMessage.class));

        // when
        mailService.sendMailByConfigId(1L, "user@example.com", "测试", "测试内容");

        // then
        verify(mailConfigService, times(1)).getMailConfigById(1L);
        verify(mailSenderFactory, times(1)).getMailSender(any(MailConfig.class));
        verify(qqMailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    /**
     * 测试：配置ID不存在时应该抛出异常
     */
    @Test
    void testSendMailByConfigId_notFound_shouldThrowException() {
        // given
        when(mailConfigService.getMailConfigById(999L)).thenReturn(null);

        // when & then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> mailService.sendMailByConfigId(999L, "user@example.com", "测试", "测试内容"),
            "配置ID不存在应该抛出BusinessException"
        );

        assertTrue(exception.getMessage().contains("配置") || exception.getMessage().contains("不存在"), 
            "异常消息应该提示配置不存在");
        verify(mailConfigService, times(1)).getMailConfigById(999L);
    }

    // ========== 辅助方法 ==========

    /**
     * 将MailConfig转换为MailConfigVO
     */
    private MailConfigVO convertToVO(MailConfig config) {
        MailConfigVO vo = new MailConfigVO();
        vo.setId(config.getId());
        vo.setName(config.getName());
        vo.setHost(config.getHost());
        vo.setPort(config.getPort());
        vo.setUsername(config.getUsername());
        vo.setProtocol(config.getProtocol());
        vo.setEncoding(config.getEncoding());
        vo.setSslEnabled(config.getSslEnabled());
        vo.setAuthEnabled(config.getAuthEnabled());
        vo.setEnabled(config.getEnabled());
        return vo;
    }
}
