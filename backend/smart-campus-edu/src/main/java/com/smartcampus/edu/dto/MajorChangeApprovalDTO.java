package com.smartcampus.edu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 转专业审批DTO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 转专业审批数据传输对象
 */
@Data
@Schema(description = "转专业审批DTO")
public class MajorChangeApprovalDTO {

    @Schema(description = "审批状态（1-通过/2-拒绝）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "审批状态不能为空")
    @Min(value = 1, message = "审批状态值非法")
    @Max(value = 2, message = "审批状态值非法")
    private Integer approvalStatus;

    @Schema(description = "审批意见")
    private String approvalComment;
}
