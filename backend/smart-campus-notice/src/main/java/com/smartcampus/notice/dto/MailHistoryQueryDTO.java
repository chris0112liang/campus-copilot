package com.smartcampus.notice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 邮件发送历史查询DTO
 *
 * @author BaSui
 * @date 2025-10-11
 * @description 用于分页查询邮件发送历史记录，支持多条件筛选
 */
@Data
@Schema(description = "邮件发送历史查询请求对象")
public class MailHistoryQueryDTO {

    @Schema(description = "页码", example = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页大小", example = "10")
    private Integer pageSize = 10;

    @Schema(description = "发件人邮箱（模糊查询）", example = "test@example.com")
    private String sender;

    @Schema(description = "收件人邮箱（模糊查询）", example = "user@example.com")
    private String recipients;

    @Schema(description = "邮件主题（模糊查询）", example = "课程通知")
    private String subject;

    @Schema(description = "发送状态", example = "SENT", allowableValues = {"PENDING", "SENDING", "SENT", "FAILED"})
    private String status;

    @Schema(description = "开始日期", example = "2025-10-01")
    private String startDate;

    @Schema(description = "结束日期", example = "2025-10-11")
    private String endDate;
}
