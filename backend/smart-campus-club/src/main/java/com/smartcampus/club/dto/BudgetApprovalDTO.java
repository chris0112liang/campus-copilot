package com.smartcampus.club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 预算审批DTO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 预算审批时的数据传输对象
 */
@Data
@Schema(description = "预算审批DTO")
public class BudgetApprovalDTO {

    @NotNull(message = "审批结果不能为空")
    @Schema(description = "是否通过（true-通过，false-不通过）", example = "true")
    private Boolean approved;

    @Schema(description = "拒绝原因（审批不通过时必填）", example = "预算金额过高")
    private String rejectReason;
}
