package com.smartcampus.notice.service;

import com.smartcampus.notice.enums.NoticeType;

import java.io.File;
import java.util.List;

/**
 * 邮件发送服务接口（增强版 - 支持订阅过滤）
 *
 * @author BaSui
 * @date 2025-10-16
 */
public interface MailService_enhanced {

    // ==================== 新增：支持订阅过滤的方法 ====================
    
    /**
     * 发送简单文本邮件（支持订阅过滤）
     *
     * @param userId 用户ID（用于订阅检查，可为null表示系统邮件）
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容（纯文本）
     * @param noticeType 通知类型（用于订阅检查，可为null表示不检查）
     */
    void sendSimpleMail(Long userId, String to, String subject, String content, NoticeType noticeType);

    /**
     * 发送HTML邮件（支持订阅过滤）
     *
     * @param userId 用户ID
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param htmlContent 邮件内容（HTML格式）
     * @param noticeType 通知类型
     */
    void sendHtmlMail(Long userId, String to, String subject, String htmlContent, NoticeType noticeType);

    /**
     * 异步发送简单邮件（支持订阅过滤）
     *
     * @param userId 用户ID
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容
     * @param noticeType 通知类型
     */
    void sendSimpleMailAsync(Long userId, String to, String subject, String content, NoticeType noticeType);

    /**
     * 异步发送HTML邮件（支持订阅过滤）
     *
     * @param userId 用户ID
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param htmlContent HTML邮件内容
     * @param noticeType 通知类型
     */
    void sendHtmlMailAsync(Long userId, String to, String subject, String htmlContent, NoticeType noticeType);

    /**
     * 批量发送邮件（支持订阅过滤）
     *
     * @param userIds 用户ID数组
     * @param toEmails 收件人邮箱数组
     * @param subject 邮件主题
     * @param content 邮件内容
     * @param noticeType 通知类型
     * @return 实际发送的邮件数量
     */
    int sendBatchMail(Long[] userIds, String[] toEmails, String subject, String content, NoticeType noticeType);

    // ==================== 原有方法保持兼容 ====================
    
    void sendSimpleMail(String to, String subject, String content);
    void sendSimpleMail(List<String> toList, String subject, String content);
    void sendHtmlMail(String to, String subject, String htmlContent);
    void sendHtmlMail(List<String> toList, String subject, String htmlContent);
    void sendMailWithAttachments(String to, String subject, String content, List<File> attachments);
    void sendHtmlMailWithAttachments(String to, String subject, String htmlContent, List<File> attachments);
    void sendSimpleMailAsync(String to, String subject, String content);
    void sendHtmlMailAsync(String to, String subject, String htmlContent);
    String testMailConfig(String testEmail);
}
