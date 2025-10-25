package com.smartcampus.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 现金流报表DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "现金流报表DTO")
public class CashFlowReportDTO {

    @Schema(description = "开始日期")
    private LocalDate startDate;

    @Schema(description = "结束日期")
    private LocalDate endDate;

    @Schema(description = "期初余额（元）")
    private BigDecimal openingBalance;

    @Schema(description = "总流入（元）")
    private BigDecimal totalInflow;

    @Schema(description = "总流出（元）")
    private BigDecimal totalOutflow;

    @Schema(description = "净流入（元）")
    private BigDecimal netCashFlow;

    @Schema(description = "期末余额（元）")
    private BigDecimal closingBalance;

    @Schema(description = "月度现金流数据")
    private List<MonthlyCashFlowDTO> monthlyData;

    /**
     * 月度现金流DTO
     */
    @Data
    @Schema(description = "月度现金流DTO")
    public static class MonthlyCashFlowDTO {
        @Schema(description = "月份")
        private String month;

        @Schema(description = "流入（元）")
        private BigDecimal inflow;

        @Schema(description = "流出（元）")
        private BigDecimal outflow;

        @Schema(description = "净流入（元）")
        private BigDecimal netFlow;

        @Schema(description = "期末余额（元）")
        private BigDecimal balance;
    }
}
