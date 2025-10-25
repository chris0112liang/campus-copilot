package com.smartcampus.hr.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 薪资调整DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "薪资调整DTO")
public class SalaryAdjustmentDTO {

    @Schema(description = "调整ID")
    private Long id;

    @NotNull(message = "员工ID不能为空")
    @Schema(description = "员工ID")
    private Long employeeId;

    @NotNull(message = "原工资不能为空")
    @Schema(description = "原工资")
    private BigDecimal oldSalary;

    @NotNull(message = "新工资不能为空")
    @Schema(description = "新工资")
    private BigDecimal newSalary;

    @Schema(description = "调整原因")
    private String adjustmentReason;

    @Schema(description = "生效日期")
    private String effectiveDate;
}
