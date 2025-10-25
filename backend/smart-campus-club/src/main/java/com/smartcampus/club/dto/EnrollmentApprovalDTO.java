package com.smartcampus.club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 报名审核DTO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 报名审核时的数据传输对象
 */
@Data
@Schema(description = "报名审核DTO")
public class EnrollmentApprovalDTO {

    @NotNull(message = "审核结果不能为空")
    @Schema(description = "是否通过（true-通过，false-不通过）", example = "true")
    private Boolean approved;

    @Schema(description = "拒绝原因（审核不通过时必填）", example = "名额已满")
    private String rejectReason;
}
