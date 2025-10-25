package com.smartcampus.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/**
 * 支出报表DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "支出报表DTO")
public class ExpenseReportDTO {

    @Schema(description = "学年")
    private String academicYear;

    @Schema(description = "学期")
    private Integer semester;

    @Schema(description = "开始日期")
    private LocalDate startDate;

    @Schema(description = "结束日期")
    private LocalDate endDate;

    @Schema(description = "退费支出（元）")
    private BigDecimal refundExpense;

    @Schema(description = "退费学生数")
    private Integer refundStudentCount;

    @Schema(description = "退费笔数")
    private Integer refundCount;

    @Schema(description = "平均退费金额（元）")
    private BigDecimal averageRefund;

    @Schema(description = "按退费原因分类统计")
    private Map<String, BigDecimal> refundByReason;

    @Schema(description = "总支出（元）")
    private BigDecimal totalExpense;
}
