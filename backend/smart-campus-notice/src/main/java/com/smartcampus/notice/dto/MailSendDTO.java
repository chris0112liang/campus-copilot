package com.smartcampus.notice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 邮件发送请求DTO
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 封装邮件发送请求参数，支持简单邮件和HTML邮件
 */
@Data
@Schema(description = "邮件发送请求DTO")
public class MailSendDTO {

    /**
     * 收件人邮箱
     */
    @NotBlank(message = "收件人邮箱不能为空")
    @Email(message = "收件人邮箱格式不正确")
    @Schema(description = "收件人邮箱", example = "user@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String to;

    /**
     * 邮件主题
     */
    @NotBlank(message = "邮件主题不能为空")
    @Schema(description = "邮件主题", example = "重要通知", requiredMode = Schema.RequiredMode.REQUIRED)
    private String subject;

    /**
     * 邮件内容（纯文本或HTML）
     */
    @NotBlank(message = "邮件内容不能为空")
    @Schema(description = "邮件内容（纯文本或HTML）", example = "这是邮件内容", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;

    /**
     * 抄送人邮箱（可选，多个邮箱用逗号分隔）
     */
    @Schema(description = "抄送人邮箱（可选，多个邮箱用逗号分隔）", example = "cc1@example.com, cc2@example.com")
    private String cc;

    /**
     * 密送人邮箱（可选，多个邮箱用逗号分隔）
     */
    @Schema(description = "密送人邮箱（可选，多个邮箱用逗号分隔）", example = "bcc1@example.com, bcc2@example.com")
    private String bcc;
}
