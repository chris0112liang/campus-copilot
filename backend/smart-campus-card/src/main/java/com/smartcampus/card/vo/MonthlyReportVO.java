package com.smartcampus.card.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 月报表VO
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 一卡通月报表视图对象
 */
@Data
@Schema(description = "月报表视图对象")

public class MonthlyReportVO {

    @Schema(description = "报表年月")
    private String reportMonth;

    @Schema(description = "统计开始日期")
    private LocalDate startDate;

    @Schema(description = "统计结束日期")
    private LocalDate endDate;

    @Schema(description = "月初卡片总数")
    private Integer beginCards;

    @Schema(description = "月末卡片总数")
    private Integer endCards;

    @Schema(description = "新增卡片数")
    private Integer newCards;

    @Schema(description = "注销卡片数")
    private Integer cancelledCards;

    @Schema(description = "月活跃卡片数")
    private Integer monthlyActiveCards;

    @Schema(description = "充值总笔数")
    private Integer totalRechargeCount;

    @Schema(description = "充值总金额")
    private BigDecimal totalRechargeAmount;

    @Schema(description = "消费总笔数")
    private Integer totalConsumeCount;

    @Schema(description = "消费总金额")
    private BigDecimal totalConsumeAmount;

    @Schema(description = "退款总笔数")
    private Integer totalRefundCount;

    @Schema(description = "退款总金额")
    private BigDecimal totalRefundAmount;

    @Schema(description = "月末余额总计")
    private BigDecimal totalBalance;

    @Schema(description = "平均每卡充值金额")
    private BigDecimal avgRechargePerCard;

    @Schema(description = "平均每卡消费金额")
    private BigDecimal avgConsumePerCard;

    @Schema(description = "充值用户数")
    private Integer rechargeUserCount;

    @Schema(description = "消费用户数")
    private Integer consumeUserCount;

    @Schema(description = "各类商户消费统计")
    private Map<String, BigDecimal> merchantTypeStatistics;

    @Schema(description = "各支付方式充值统计")
    private Map<String, BigDecimal> paymentMethodStatistics;

    @Schema(description = "每日充值趋势")
    private List<DailyTrend> rechargeTrend;

    @Schema(description = "每日消费趋势")
    private List<DailyTrend> consumeTrend;

    @Schema(description = "充值排行榜TOP10")
    private List<UserRanking> rechargeTop10;

    @Schema(description = "消费排行榜TOP10")
    private List<UserRanking> consumeTop10;

    @Schema(description = "异常统计")
    private AnomalyStatistics anomalyStatistics;

    @Schema(description = "生成时间")
    private LocalDate generateTime;

    /**
     * 每日趋势内部类
     */
    @Data
    public static class DailyTrend {
        @Schema(description = "日期")
        private LocalDate date;

        @Schema(description = "金额")
        private BigDecimal amount;

        @Schema(description = "笔数")
        private Integer count;
    }

    /**
     * 用户排行内部类
     */
    @Data
    public static class UserRanking {
        @Schema(description = "排名")
        private Integer rank;

        @Schema(description = "卡号")
        private String cardNumber;

        @Schema(description = "用户姓名")
        private String userName;

        @Schema(description = "金额")
        private BigDecimal amount;

        @Schema(description = "次数")
        private Integer count;
    }

    /**
     * 异常统计内部类
     */
    @Data
    public static class AnomalyStatistics {
        @Schema(description = "异常总数")
        private Integer totalCount;

        @Schema(description = "已处理数")
        private Integer resolvedCount;

        @Schema(description = "高风险卡片数")
        private Integer riskCardCount;
    }
}