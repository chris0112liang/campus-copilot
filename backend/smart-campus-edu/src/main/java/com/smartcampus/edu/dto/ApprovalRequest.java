package com.smartcampus.edu.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 审批请求DTO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 辅导员/管理员审批状态变更时使用
 */
@Data
public class ApprovalRequest {

    /**
     * 审批结果（1-通过/2-拒绝）
     */
    @NotNull(message = "审批结果不能为空")
    @Min(value = 1, message = "审批结果只能是1（通过）或2（拒绝）")
    @Max(value = 2, message = "审批结果只能是1（通过）或2（拒绝）")
    private Integer approvalStatus;

    /**
     * 审批意见（拒绝时必填）
     */
    @Size(max = 500, message = "审批意见不能超过500字")
    private String approvalComment;
}
