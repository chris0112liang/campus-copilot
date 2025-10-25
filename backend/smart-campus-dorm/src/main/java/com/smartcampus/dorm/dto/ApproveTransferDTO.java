package com.smartcampus.dorm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 审批宿舍调换DTO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于宿舍调换申请审批的数据传输对象
 */
@Data
@Schema(description = "审批宿舍调换DTO")
public class ApproveTransferDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "调换申请ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long requestId;

    @Schema(description = "审批结果（approve-通过，reject-拒绝）", requiredMode = Schema.RequiredMode.REQUIRED, example = "approve")
    private String action;

    @Schema(description = "审批人ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Long approverId;

    @Schema(description = "审批人姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "管理员")
    private String approverName;

    @Schema(description = "审批意见", example = "同意调换")
    private String approveComment;
}
