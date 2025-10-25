package com.smartcampus.notice.service;

import java.io.File;
import java.util.List;

/**
 * 邮件发送服务接口
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 提供简单邮件、HTML邮件、带附件邮件等发送功能
 */
public interface MailService {

    /**
     * 发送简单文本邮件
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容（纯文本）
     */
    void sendSimpleMail(String to, String subject, String content);

    /**
     * 发送简单文本邮件（多个收件人）
     *
     * @param toList 收件人列表
     * @param subject 邮件主题
     * @param content 邮件内容（纯文本）
     */
    void sendSimpleMail(List<String> toList, String subject, String content);

    /**
     * 发送HTML邮件
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param htmlContent 邮件内容（HTML格式）
     */
    void sendHtmlMail(String to, String subject, String htmlContent);

    /**
     * 发送HTML邮件（多个收件人）
     *
     * @param toList 收件人列表
     * @param subject 邮件主题
     * @param htmlContent 邮件内容（HTML格式）
     */
    void sendHtmlMail(List<String> toList, String subject, String htmlContent);

    /**
     * 发送带附件的邮件
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容（纯文本）
     * @param attachments 附件列表
     */
    void sendMailWithAttachments(String to, String subject, String content, List<File> attachments);

    /**
     * 发送带附件的HTML邮件
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param htmlContent 邮件内容（HTML格式）
     * @param attachments 附件列表
     */
    void sendHtmlMailWithAttachments(String to, String subject, String htmlContent, List<File> attachments);

    /**
     * 异步发送简单邮件（不阻塞主线程）
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容
     */
    void sendSimpleMailAsync(String to, String subject, String content);

    /**
     * 异步发送HTML邮件（不阻塞主线程）
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param htmlContent 邮件内容（HTML格式）
     */
    void sendHtmlMailAsync(String to, String subject, String htmlContent);

    /**
     * 测试邮件配置是否正确
     *
     * @param testEmail 测试邮箱地址
     * @return 测试结果消息
     */
    String testMailConfig(String testEmail);

    /**
     * 发送简单文本邮件（支持抄送和密送）
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容（纯文本）
     * @param cc 抄送人邮箱（可选，多个邮箱用逗号分隔）
     * @param bcc 密送人邮箱（可选，多个邮箱用逗号分隔）
     */
    void sendSimpleMail(String to, String subject, String content, String cc, String bcc);

    /**
     * 发送HTML邮件（支持抄送和密送）
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param htmlContent 邮件内容（HTML格式）
     * @param cc 抄送人邮箱（可选，多个邮箱用逗号分隔）
     * @param bcc 密送人邮箱（可选，多个邮箱用逗号分隔）
     */
    void sendHtmlMail(String to, String subject, String htmlContent, String cc, String bcc);

    /**
     * 异步发送简单邮件（支持抄送和密送，不阻塞主线程）
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容
     * @param cc 抄送人邮箱（可选，多个邮箱用逗号分隔）
     * @param bcc 密送人邮箱（可选，多个邮箱用逗号分隔）
     */
    void sendSimpleMailAsync(String to, String subject, String content, String cc, String bcc);

    /**
     * 异步发送HTML邮件（支持抄送和密送，不阻塞主线程）
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param htmlContent 邮件内容（HTML格式）
     * @param cc 抄送人邮箱（可选，多个邮箱用逗号分隔）
     * @param bcc 密送人邮箱（可选，多个邮箱用逗号分隔）
     */
    void sendHtmlMailAsync(String to, String subject, String htmlContent, String cc, String bcc);

    // ==================== 多邮箱场景支持 ====================

    /**
     * 根据场景发送简单邮件
     *
     * @param scenario 场景标识（如：notice、finance、system）
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容
     */
    void sendMailByScenario(String scenario, String to, String subject, String content);

    /**
     * 根据场景发送HTML邮件
     *
     * @param scenario 场景标识（如：notice、finance、system）
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param htmlContent HTML邮件内容
     */
    void sendHtmlMailByScenario(String scenario, String to, String subject, String htmlContent);

    /**
     * 根据配置ID发送简单邮件
     *
     * @param configId 邮箱配置ID
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容
     */
    void sendMailByConfigId(Long configId, String to, String subject, String content);
}
