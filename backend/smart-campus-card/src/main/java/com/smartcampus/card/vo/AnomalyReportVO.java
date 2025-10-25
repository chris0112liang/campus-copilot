package com.smartcampus.card.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 异常报告VO
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 一卡通异常分析报告视图对象
 */
@Data
@Schema(description = "异常报告视图对象")

public class AnomalyReportVO {

    @Schema(description = "报告ID")
    private Long id;

    @Schema(description = "报告编号")
    private String reportNo;

    @Schema(description = "报告类型：DAILY-日报，WEEKLY-周报，MONTHLY-月报，CUSTOM-自定义")
    private String reportType;

    @Schema(description = "统计开始日期")
    private LocalDate startDate;

    @Schema(description = "统计结束日期")
    private LocalDate endDate;

    @Schema(description = "异常总数")
    private Integer totalAnomalies;

    @Schema(description = "已处理数")
    private Integer resolvedCount;

    @Schema(description = "待处理数")
    private Integer pendingCount;

    @Schema(description = "忽略数")
    private Integer ignoredCount;

    @Schema(description = "严重级别异常数")
    private Integer criticalCount;

    @Schema(description = "高级别异常数")
    private Integer highCount;

    @Schema(description = "中级别异常数")
    private Integer mediumCount;

    @Schema(description = "低级别异常数")
    private Integer lowCount;

    @Schema(description = "涉及卡片数")
    private Integer affectedCards;

    @Schema(description = "涉及金额总计")
    private BigDecimal totalAmount;

    @Schema(description = "异常类型分布")
    private Map<String, Integer> typeDistribution;

    @Schema(description = "每日异常趋势")
    private Map<String, Integer> dailyTrend;

    @Schema(description = "高风险卡片列表")
    private List<RiskCard> riskCards;

    @Schema(description = "异常详情列表")
    private List<AnomalyAlertVO> anomalyDetails;

    @Schema(description = "生成时间")
    private LocalDate generateTime;

    @Schema(description = "生成人")
    private String generateUser;

    /**
     * 高风险卡片内部类
     */
    @Data
    public static class RiskCard {
        @Schema(description = "卡片ID")
        private Long cardId;

        @Schema(description = "卡号")
        private String cardNumber;

        @Schema(description = "用户姓名")
        private String userName;

        @Schema(description = "风险等级")
        private String riskLevel;

        @Schema(description = "异常次数")
        private Integer anomalyCount;

        @Schema(description = "涉及金额")
        private BigDecimal amount;

        @Schema(description = "最近异常时间")
        private LocalDate lastAnomalyTime;
    }
}