package com.smartcampus.dorm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 宿舍卫生检查DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "宿舍卫生检查DTO")
public class HygieneInspectionDTO {

    @Schema(description = "房间ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long roomId;

    @Schema(description = "检查日期", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate inspectionDate;

    @Schema(description = "检查分数（0-100）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer score;

    @Schema(description = "检查员ID")
    private Long inspectorId;

    @Schema(description = "检查员姓名")
    private String inspectorName;

    @Schema(description = "照片URL（多个用逗号分隔）")
    private String photoUrls;

    @Schema(description = "问题描述")
    private String issueDescription;

    @Schema(description = "是否需要整改")
    private Boolean rectificationRequired;

    @Schema(description = "整改期限")
    private LocalDate rectificationDeadline;

    @Schema(description = "备注")
    private String remark;
}
