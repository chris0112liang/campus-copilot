package com.smartcampus.notice.service.impl;
import com.smartcampus.notice.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.File;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * MailServiceImpl 单元测试
 * <p>艹，邮件服务的测试BaSui我写得很细，包括简单邮件、HTML邮件、附件邮件、异步发送！</p>
 *
 * @author BaSui
 * @date 2025-10-10
 */
class MailServiceImplTest extends BaseTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private MailServiceImpl mailService;

    private String testFrom = "test@example.com";
    private String testTo = "recipient@example.com";
    private String testSubject = "测试邮件";
    private String testContent = "这是测试内容";
    private String testHtmlContent = "<h1>这是HTML测试内容</h1>";

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 使用反射设置from字段（模拟@Value注入）
        ReflectionTestUtils.setField(mailService, "from", testFrom);
    }

    /**
     * 测试发送简单文本邮件成功
     */
    @Test
    void testSendSimpleMail_success() {
        // given
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        // when
        assertDoesNotThrow(() -> mailService.sendSimpleMail(testTo, testSubject, testContent),
                "发送简单邮件时不应该抛出异常！");

        // then
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    /**
     * 测试发送简单文本邮件失败
     */
    @Test
    void testSendSimpleMail_failure() {
        // given
        doThrow(new RuntimeException("艹，邮件服务器连接失败！"))
                .when(mailSender).send(any(SimpleMailMessage.class));

        // when & then
        BusinessException exception = assertThrows(BusinessException.class,
                () -> mailService.sendSimpleMail(testTo, testSubject, testContent),
                "艹，发送邮件失败应该抛出BusinessException！");

        assertTrue(exception.getMessage().contains("邮件发送失败"), "异常消息不正确！");
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    /**
     * 测试批量发送简单文本邮件成功
     */
    @Test
    void testSendSimpleMail_batchSuccess() {
        // given
        List<String> recipients = Arrays.asList("user1@example.com", "user2@example.com", "user3@example.com");
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        // when
        assertDoesNotThrow(() -> mailService.sendSimpleMail(recipients, testSubject, testContent),
                "批量发送简单邮件时不应该抛出异常！");

        // then
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    /**
     * 测试发送HTML邮件成功
     */
    @Test
    void testSendHtmlMail_success() throws MessagingException {
        // given
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        doNothing().when(mailSender).send(any(MimeMessage.class));

        // when
        assertDoesNotThrow(() -> mailService.sendHtmlMail(testTo, testSubject, testHtmlContent),
                "发送HTML邮件时不应该抛出异常！");

        // then
        verify(mailSender, times(1)).createMimeMessage();
        verify(mailSender, times(1)).send(any(MimeMessage.class));
    }

    /**
     * 测试发送HTML邮件失败
     */
    @Test
    void testSendHtmlMail_failure() {
        // given
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        // 艹！抛RuntimeException，MailServiceImpl的catch (Exception e)会捕获它！
        doThrow(new RuntimeException("艹，HTML邮件发送失败！"))
                .when(mailSender).send(any(MimeMessage.class));

        // when & then
        BusinessException exception = assertThrows(BusinessException.class,
                () -> mailService.sendHtmlMail(testTo, testSubject, testHtmlContent),
                "艹，发送HTML邮件失败应该抛出异常！");

        assertTrue(exception.getMessage().contains("邮件发送失败"), "异常消息不正确！");
        verify(mailSender, times(1)).createMimeMessage();
        verify(mailSender, times(1)).send(any(MimeMessage.class));
    }

    /**
     * 测试批量发送HTML邮件成功
     */
    @Test
    void testSendHtmlMail_batchSuccess() throws MessagingException {
        // given
        List<String> recipients = Arrays.asList("user1@example.com", "user2@example.com");
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        doNothing().when(mailSender).send(any(MimeMessage.class));

        // when
        assertDoesNotThrow(() -> mailService.sendHtmlMail(recipients, testSubject, testHtmlContent),
                "批量发送HTML邮件时不应该抛出异常！");

        // then
        verify(mailSender, times(1)).createMimeMessage();
        verify(mailSender, times(1)).send(any(MimeMessage.class));
    }

    /**
     * 测试发送带附件的邮件成功
     */
    @Test
    void testSendMailWithAttachments_success() throws MessagingException {
        // given
        File mockFile = mock(File.class);
        when(mockFile.exists()).thenReturn(true);
        when(mockFile.isFile()).thenReturn(true);
        when(mockFile.getName()).thenReturn("test.txt");

        List<File> attachments = Arrays.asList(mockFile);

        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        doNothing().when(mailSender).send(any(MimeMessage.class));

        // when
        assertDoesNotThrow(() -> mailService.sendMailWithAttachments(testTo, testSubject, testContent, attachments),
                "发送带附件邮件时不应该抛出异常！");

        // then
        verify(mailSender, times(1)).createMimeMessage();
        verify(mailSender, times(1)).send(any(MimeMessage.class));
        verify(mockFile, times(1)).exists();
        verify(mockFile, times(1)).isFile();
    }

    /**
     * 测试发送带附件的HTML邮件成功
     */
    @Test
    void testSendHtmlMailWithAttachments_success() throws MessagingException {
        // given
        File mockFile = mock(File.class);
        when(mockFile.exists()).thenReturn(true);
        when(mockFile.isFile()).thenReturn(true);
        when(mockFile.getName()).thenReturn("report.pdf");

        List<File> attachments = Arrays.asList(mockFile);

        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        doNothing().when(mailSender).send(any(MimeMessage.class));

        // when
        assertDoesNotThrow(() -> mailService.sendHtmlMailWithAttachments(testTo, testSubject, testHtmlContent, attachments),
                "发送带附件HTML邮件时不应该抛出异常！");

        // then
        verify(mailSender, times(1)).createMimeMessage();
        verify(mailSender, times(1)).send(any(MimeMessage.class));
        verify(mockFile, times(1)).exists();
        verify(mockFile, times(1)).isFile();
    }

    /**
     * 测试发送带附件的邮件（附件不存在）
     */
    @Test
    void testSendMailWithAttachments_fileNotExists() throws MessagingException {
        // given
        File mockFile = mock(File.class);
        when(mockFile.exists()).thenReturn(false);
        when(mockFile.getAbsolutePath()).thenReturn("/path/to/nonexistent.txt");

        List<File> attachments = Arrays.asList(mockFile);

        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        doNothing().when(mailSender).send(any(MimeMessage.class));

        // when
        assertDoesNotThrow(() -> mailService.sendMailWithAttachments(testTo, testSubject, testContent, attachments),
                "附件不存在时应该忽略并继续发送邮件！");

        // then
        verify(mailSender, times(1)).createMimeMessage();
        verify(mailSender, times(1)).send(any(MimeMessage.class));
        verify(mockFile, times(1)).exists();
        verify(mockFile, never()).isFile(); // 不存在的文件不会检查isFile
    }

    /**
     * 测试异步发送简单邮件
     */
    @Test
    void testSendSimpleMailAsync_success() {
        // given
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        // when
        assertDoesNotThrow(() -> mailService.sendSimpleMailAsync(testTo, testSubject, testContent),
                "异步发送简单邮件时不应该抛出异常！");

        // then
        // 注意：异步方法的验证需要等待一段时间，这里简化处理
        verify(mailSender, timeout(1000).times(1)).send(any(SimpleMailMessage.class));
    }

    /**
     * 测试异步发送HTML邮件
     */
    @Test
    void testSendHtmlMailAsync_success() throws MessagingException {
        // given
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        doNothing().when(mailSender).send(any(MimeMessage.class));

        // when
        assertDoesNotThrow(() -> mailService.sendHtmlMailAsync(testTo, testSubject, testHtmlContent),
                "异步发送HTML邮件时不应该抛出异常！");

        // then
        // 注意：异步方法的验证需要等待一段时间
        verify(mailSender, timeout(1000).times(1)).createMimeMessage();
        verify(mailSender, timeout(1000).times(1)).send(any(MimeMessage.class));
    }

    /**
     * 测试邮件配置测试功能
     */
    @Test
    void testTestMailConfig_success() {
        // given
        String testEmail = "test@example.com";
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        // when
        String result = mailService.testMailConfig(testEmail);

        // then
        assertNotNull(result, "艹，测试邮件配置返回结果为空！");
        assertTrue(result.contains("邮件配置测试成功"), "测试结果消息不正确！");
        assertTrue(result.contains(testEmail), "测试结果应该包含测试邮箱地址！");
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    /**
     * 测试邮件配置测试功能失败
     */
    @Test
    void testTestMailConfig_failure() {
        // given
        String testEmail = "test@example.com";
        doThrow(new RuntimeException("艹，邮件服务器配置错误！"))
                .when(mailSender).send(any(SimpleMailMessage.class));

        // when
        String result = mailService.testMailConfig(testEmail);

        // then
        assertNotNull(result, "测试失败时也应该返回结果！");
        assertTrue(result.contains("邮件配置测试失败"), "测试失败结果消息不正确！");
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }
}
