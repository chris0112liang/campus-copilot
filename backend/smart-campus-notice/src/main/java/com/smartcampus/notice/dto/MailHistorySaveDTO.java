package com.smartcampus.notice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 邮件发送历史保存DTO
 *
 * @author BaSui
 * @date 2025-10-11
 * @description 用于保存邮件发送历史记录，包含邮件基本信息和发送状态
 */
@Data
@Schema(description = "邮件发送历史保存请求对象")
public class MailHistorySaveDTO {

    @Schema(description = "发件人邮箱", example = "admin@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String sender;

    @Schema(description = "收件人邮箱列表", example = "[\"user1@example.com\", \"user2@example.com\"]", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> recipients;

    @Schema(description = "抄送人邮箱列表", example = "[\"cc@example.com\"]")
    private List<String> cc;

    @Schema(description = "密送人邮箱列表", example = "[\"bcc@example.com\"]")
    private List<String> bcc;

    @Schema(description = "邮件主题", example = "课程通知：本周五进行期中考试", requiredMode = Schema.RequiredMode.REQUIRED)
    private String subject;

    @Schema(description = "邮件内容（支持HTML）", example = "<p>各位同学：</p><p>本周五上午进行期中考试，请提前复习。</p>", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;

    @Schema(description = "发送状态", example = "PENDING", allowableValues = {"PENDING", "SENDING", "SENT", "FAILED"})
    private String status = "PENDING";

    @Schema(description = "错误信息（发送失败时填写）", example = "SMTP服务器连接超时")
    private String errorMessage;
}
