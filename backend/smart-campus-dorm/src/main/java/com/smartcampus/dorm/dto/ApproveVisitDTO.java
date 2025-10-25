package com.smartcampus.dorm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 审批来访DTO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于来访审批的数据传输对象
 */
@Data
@Schema(description = "审批来访DTO")
public class ApproveVisitDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "来访记录ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long visitId;

    @Schema(description = "操作类型（approve-批准，reject-拒绝，end-结束访问）", requiredMode = Schema.RequiredMode.REQUIRED, example = "approve")
    private String action;

    @Schema(description = "审批人姓名", example = "管理员")
    private String approvedBy;

    @Schema(description = "备注")
    private String remark;
}
