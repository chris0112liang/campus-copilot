package com.smartcampus.card.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/**
 * 日报表VO
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 一卡通日报表视图对象
 */
@Data
@Schema(description = "日报表视图对象")

public class DailyReportVO {

    @Schema(description = "报表日期")
    private LocalDate reportDate;

    @Schema(description = "活跃卡片数")
    private Integer activeCards;

    @Schema(description = "新发卡数")
    private Integer newCards;

    @Schema(description = "挂失卡数")
    private Integer lostCards;

    @Schema(description = "补卡数")
    private Integer replacedCards;

    @Schema(description = "注销卡数")
    private Integer cancelledCards;

    @Schema(description = "充值总笔数")
    private Integer rechargeCount;

    @Schema(description = "充值总金额")
    private BigDecimal rechargeAmount;

    @Schema(description = "在线充值金额")
    private BigDecimal onlineRechargeAmount;

    @Schema(description = "现金充值金额")
    private BigDecimal cashRechargeAmount;

    @Schema(description = "消费总笔数")
    private Integer consumeCount;

    @Schema(description = "消费总金额")
    private BigDecimal consumeAmount;

    @Schema(description = "食堂消费金额")
    private BigDecimal canteenAmount;

    @Schema(description = "超市消费金额")
    private BigDecimal storeAmount;

    @Schema(description = "打印消费金额")
    private BigDecimal printAmount;

    @Schema(description = "其他消费金额")
    private BigDecimal otherAmount;

    @Schema(description = "退款笔数")
    private Integer refundCount;

    @Schema(description = "退款金额")
    private BigDecimal refundAmount;

    @Schema(description = "卡片余额总计")
    private BigDecimal totalBalance;

    @Schema(description = "平均单笔充值金额")
    private BigDecimal avgRechargeAmount;

    @Schema(description = "平均单笔消费金额")
    private BigDecimal avgConsumeAmount;

    @Schema(description = "最高单笔充值金额")
    private BigDecimal maxRechargeAmount;

    @Schema(description = "最高单笔消费金额")
    private BigDecimal maxConsumeAmount;

    @Schema(description = "各时段消费分布")
    private Map<String, BigDecimal> hourlyConsume;

    @Schema(description = "各商户消费排行")
    private Map<String, BigDecimal> merchantRanking;

    @Schema(description = "异常交易数")
    private Integer anomalyCount;

    @Schema(description = "门禁通行次数")
    private Integer accessCount;

    @Schema(description = "生成时间")
    private LocalDate generateTime;
}