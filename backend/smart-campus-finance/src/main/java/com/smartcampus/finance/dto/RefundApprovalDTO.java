package com.smartcampus.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 退费审批DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "退费审批DTO")
public class RefundApprovalDTO {

    @NotNull(message = "退费单ID不能为空")
    @Schema(description = "退费单ID")
    private Long refundId;

    @NotNull(message = "审批状态不能为空")
    @Schema(description = "审批状态: 1-通过, 2-拒绝")
    private Integer approvalStatus;

    @NotNull(message = "审批人ID不能为空")
    @Schema(description = "审批人ID")
    private Long approverId;

    @Schema(description = "审批人姓名")
    private String approverName;

    @Schema(description = "审批意见")
    private String approvalRemark;
}
