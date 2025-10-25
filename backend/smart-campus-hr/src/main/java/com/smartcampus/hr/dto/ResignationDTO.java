package com.smartcampus.hr.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * 离职申请DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "离职申请DTO")
public class ResignationDTO {

    @NotNull(message = "员工ID不能为空")
    @Schema(description = "员工ID")
    private Long employeeId;

    @NotNull(message = "离职类型不能为空")
    @Schema(description = "离职类型（0-主动离职，1-劝退，2-开除）")
    private Integer resignationType;

    @NotNull(message = "离职日期不能为空")
    @Schema(description = "离职日期")
    private LocalDate resignationDate;

    @NotNull(message = "申请日期不能为空")
    @Schema(description = "申请日期")
    private LocalDate applyDate;

    @Schema(description = "离职原因")
    private String reason;
}
