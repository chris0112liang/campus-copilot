package com.smartcampus.edu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 选课审核数据传输对象
 *
 * @author BaSui
 * @date 2025-10-08
 */
@Data
@Schema(description = "选课审核请求")
public class ApproveDTO {
    @NotNull(message = "选课记录ID不能为空")
    @Schema(description = "要审核的选课记录ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long enrollmentId;

    @NotNull(message = "审核状态不能为空")
    @Schema(description = "审核状态（1-通过，3-不通过）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer status;

    @Schema(description = "审核备注")
    private String remark;
}