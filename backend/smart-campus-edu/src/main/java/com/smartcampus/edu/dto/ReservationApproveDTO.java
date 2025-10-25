package com.smartcampus.edu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 预约审批DTO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 教室预约审批数据传输对象
 */
@Data
@Schema(description = "预约审批信息")
public class ReservationApproveDTO {

    @Schema(description = "预约ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "预约ID不能为空")
    private Long reservationId;

    @Schema(description = "是否通过（true-通过，false-拒绝）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "审批结果不能为空")
    private Boolean approved;

    @Schema(description = "审批意见")
    @Size(max = 500, message = "审批意见长度不能超过500字符")
    private String approveRemark;
}
