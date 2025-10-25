package com.smartcampus.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 收入报表DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "收入报表DTO")
public class IncomeReportDTO {

    @Schema(description = "学年")
    private String academicYear;

    @Schema(description = "学期")
    private Integer semester;

    @Schema(description = "开始日期")
    private LocalDate startDate;

    @Schema(description = "结束日期")
    private LocalDate endDate;

    @Schema(description = "学费收入（元）")
    private BigDecimal tuitionIncome;

    @Schema(description = "住宿费收入（元）")
    private BigDecimal accommodationIncome;

    @Schema(description = "书本费收入（元）")
    private BigDecimal bookIncome;

    @Schema(description = "保险费收入（元）")
    private BigDecimal insuranceIncome;

    @Schema(description = "其他收入（元）")
    private BigDecimal otherIncome;

    @Schema(description = "总收入（元）")
    private BigDecimal totalIncome;

    @Schema(description = "缴费学生数")
    private Integer paidStudentCount;

    @Schema(description = "缴费笔数")
    private Integer paymentCount;

    @Schema(description = "平均缴费金额（元）")
    private BigDecimal averagePayment;
}
