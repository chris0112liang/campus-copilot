package com.smartcampus.sfa.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 审核DTO（初审/复审通用）
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "审核DTO")
public class ReviewDTO {

    @NotNull(message = "申请ID不能为空")
    @Schema(description = "申请ID")
    private Long applicationId;

    @NotNull(message = "审核结果不能为空")
    @Schema(description = "审核结果（true-通过，false-驳回）")
    private Boolean approved;

    @NotNull(message = "审核人ID不能为空")
    @Schema(description = "审核人ID")
    private Long reviewerId;

    @NotBlank(message = "审核人姓名不能为空")
    @Schema(description = "审核人姓名")
    private String reviewerName;

    @NotBlank(message = "审核意见不能为空")
    @Schema(description = "审核意见")
    private String comment;
}
