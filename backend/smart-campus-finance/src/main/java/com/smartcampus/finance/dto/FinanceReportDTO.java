package com.smartcampus.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 综合财务报表DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "综合财务报表DTO")
public class FinanceReportDTO {

    @Schema(description = "学年")
    private String academicYear;

    @Schema(description = "学期")
    private Integer semester;

    @Schema(description = "收入报表")
    private IncomeReportDTO incomeReport;

    @Schema(description = "支出报表")
    private ExpenseReportDTO expenseReport;

    @Schema(description = "现金流报表")
    private CashFlowReportDTO cashFlowReport;

    @Schema(description = "收支平衡（元）")
    private BigDecimal balance;

    @Schema(description = "总欠费金额（元）")
    private BigDecimal totalUnpaidAmount;

    @Schema(description = "欠费学生数")
    private Integer unpaidStudentCount;

    @Schema(description = "缴费率（%）")
    private BigDecimal paymentRate;
}
