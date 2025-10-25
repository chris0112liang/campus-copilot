package com.smartcampus.library.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 罚款统计VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data
@Schema(description = "罚款统计信息")
public class FineStatisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "总罚款次数")
    private Integer totalFineCount;

    @Schema(description = "总罚款金额")
    private BigDecimal totalAmount;

    @Schema(description = "已缴金额")
    private BigDecimal paidAmount;

    @Schema(description = "未缴金额")
    private BigDecimal unpaidAmount;

    @Schema(description = "减免金额")
    private BigDecimal reducedAmount;

    @Schema(description = "今日罚款")
    private Integer todayFineCount;

    @Schema(description = "本月罚款")
    private Integer monthlyFineCount;

    @Schema(description = "逾期罚款数")
    private Integer overdueFineCount;

    @Schema(description = "损坏罚款数")
    private Integer damageFineCount;

    @Schema(description = "丢失罚款数")
    private Integer lostFineCount;

    @Schema(description = "缴纳率")
    private Double paymentRate;

    @Schema(description = "平均罚款金额")
    private BigDecimal averageAmount;

    @Schema(description = "总计数")
    private Integer totalCount;
}
