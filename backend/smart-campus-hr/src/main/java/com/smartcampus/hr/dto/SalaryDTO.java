package com.smartcampus.hr.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 薪资DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "薪资DTO")
public class SalaryDTO {

    @Schema(description = "薪资ID")
    private Long id;

    @NotNull(message = "员工ID不能为空")
    @Schema(description = "员工ID")
    private Long employeeId;

    @NotNull(message = "年份不能为空")
    @Schema(description = "年份")
    private Integer salaryYear;

    @NotNull(message = "月份不能为空")
    @Schema(description = "月份")
    private Integer salaryMonth;

    @NotNull(message = "基本工资不能为空")
    @Schema(description = "基本工资")
    private BigDecimal basicSalary;

    @Schema(description = "绩效奖金")
    private BigDecimal performanceBonus = BigDecimal.ZERO;

    @Schema(description = "补贴")
    private BigDecimal allowance = BigDecimal.ZERO;

    @Schema(description = "加班费")
    private BigDecimal overtimePay = BigDecimal.ZERO;

    @Schema(description = "社保")
    private BigDecimal socialInsurance = BigDecimal.ZERO;

    @Schema(description = "公积金")
    private BigDecimal housingFund = BigDecimal.ZERO;

    @Schema(description = "个税")
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @Schema(description = "备注")
    private String remark;
}
