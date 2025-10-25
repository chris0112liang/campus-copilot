package com.smartcampus.notice.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import com.smartcampus.notice.enums.MailStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 邮件发送历史记录实体
 *
 * @author BaSui
 * @date 2025-10-11
 * @description 存储邮件发送历史记录，包括发送状态、邮件内容、收件人信息等，用于审计和重发功能
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mail_history")
public class MailHistory extends BaseEntity {

    /**
     * 发件人邮箱
     */
    private String sender;

    /**
     * 收件人邮箱列表（逗号分隔）
     */
    private String recipients;

    /**
     * 抄送人邮箱列表（逗号分隔）
     */
    private String cc;

    /**
     * 密送人邮箱列表（逗号分隔）
     */
    private String bcc;

    /**
     * 邮件主题
     */
    private String subject;

    /**
     * 邮件内容（支持HTML）
     */
    private String content;

    /**
     * 发送状态
     * @see MailStatus
     */
    private String status;

    /**
     * 错误信息（发送失败时记录）
     */
    private String errorMessage;

    /**
     * 实际发送时间（成功时记录）
     */
    private LocalDateTime sentAt;
}
