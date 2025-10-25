package com.smartcampus.notice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 查询通知请求DTO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
@Schema(description = "查询通知请求对象")
public class NoticeQueryDTO {

    @Schema(description = "页码", example = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页大小", example = "10")
    private Integer pageSize = 10;

    @Schema(description = "通知标题（模糊查询）", example = "选课")
    private String title;

    @Schema(description = "通知类型", example = "EDUCATION")
    private String noticeType;

    @Schema(description = "发布状态", example = "PUBLISHED")
    private String publishStatus;

    @Schema(description = "发布部门", example = "教务处")
    private String publishDept;

    @Schema(description = "状态", example = "ACTIVE")
    private String status;
}
