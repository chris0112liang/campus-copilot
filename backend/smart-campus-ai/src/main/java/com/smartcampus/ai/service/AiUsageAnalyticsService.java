package com.smartcampus.ai.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import lombok.Data;

/**
 * AI使用统计分析服务接口
 *
 * @author BaSui 
 * @date 2025-10-10
 */
public interface AiUsageAnalyticsService {

    /**
     * 记录AI使用日志
     * @param usageLog 使用日志
     */
    void recordUsage(AiUsageLog usageLog);

    /**
     * 获取用户使用统计
     * @param userId 用户ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 使用统计
     */
    UserUsageStats getUserUsageStats(Long userId, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 获取模型使用统计
     * @param modelId 模型ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 使用统计
     */
    ModelUsageStats getModelUsageStats(String modelId, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 获取服务商使用统计
     * @param providerId 服务商ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 使用统计
     */
    ProviderUsageStats getProviderUsageStats(Long providerId, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 获取全局使用统计
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 全局统计
     */
    GlobalUsageStats getGlobalUsageStats(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 获取使用趋势数据
     * @param dimension 维度：hour/day/week/month
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 趋势数据
     */
    List<UsageTrendData> getUsageTrend(String dimension, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 获取用户使用排名
     * @param metric 排名指标：requests/tokens/cost
     * @param limit 限制数量
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 排名数据
     */
    List<UserRankingData> getUserRanking(String metric, Integer limit, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 获取模型性能排名
     * @param limit 限制数量
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 性能排名
     */
    List<ModelPerformanceRanking> getModelPerformanceRanking(Integer limit, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 计算成本分析
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 成本分析
     */
    CostAnalysis getCostAnalysis(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 获取用户行为分析
     * @param userId 用户ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 行为分析
     */
    UserBehaviorAnalysis getUserBehaviorAnalysis(Long userId, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 获取异常使用模式
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 异常模式
     */
    List<AnomalyPattern> detectAnomalyPatterns(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 生成使用报告
     * @param reportType 报告类型：daily/weekly/monthly
     * @param date 报告日期
     * @return 使用报告
     */
    UsageReport generateUsageReport(String reportType, LocalDateTime date);

    /**
     * 获取实时使用统计
     * @return 实时统计
     */
    RealTimeUsageStats getRealTimeUsageStats();

    /**
     * 获取预测数据
     * @param metric 预测指标：usage/cost
     * @param period 预测周期：week/month
     * @return 预测数据
     */
    PredictionData getPredictionData(String metric, String period);

    /**
     * AI使用日志
     */
    @Data
    class AiUsageLog {
        private Long id;
        private Long userId;
        private String username;
        private Long providerId;
        private String providerCode;
        private String modelId;
        private String requestType; // CHAT/HOMEWORK/ANALYSIS
        private Integer inputTokens;
        private Integer outputTokens;
        private Integer totalTokens;
        private Long responseTime; // 毫秒
        private String status; // SUCCESS/FAILED/TIMEOUT
        private String errorMessage;
        private BigDecimal costAmount;
        private String ipAddress;
        private String userAgent;
        private LocalDateTime createdTime;
    }

    /**
     * 用户使用统计
     */
    @Data
    class UserUsageStats {
        private Long userId;
        private String username;
        private Long totalRequests;
        private Long successfulRequests;
        private Long failedRequests;
        private Double successRate;
        private Long totalTokens;
        private BigDecimal totalCost;
        private Double avgResponseTime;
        private Map<String, Long> modelUsageCount;
        private Map<String, Long> requestTypeCount;
        private LocalDateTime lastActiveTime;
    }

    /**
     * 模型使用统计
     */
    @Data
    class ModelUsageStats {
        private String modelId;
        private String modelName;
        private Long totalRequests;
        private Long successfulRequests;
        private Long failedRequests;
        private Double successRate;
        private Long totalTokens;
        private BigDecimal totalCost;
        private Double avgResponseTime;
        private Integer uniqueUsers;
        private Map<String, Long> userUsageCount;
        private Map<String, Long> dailyUsageCount;
    }

    /**
     * 服务商使用统计
     */
    @Data
    class ProviderUsageStats {
        private Long providerId;
        private String providerCode;
        private String providerName;
        private Long totalRequests;
        private Long successfulRequests;
        private Long failedRequests;
        private Double successRate;
        private Long totalTokens;
        private BigDecimal totalCost;
        private Double avgResponseTime;
        private Integer uniqueUsers;
        private Integer activeModels;
        private Map<String, ModelUsageStats> modelStats;
    }

    /**
     * 全局使用统计
     */
    @Data
    class GlobalUsageStats {
        private Long totalRequests;
        private Long successfulRequests;
        private Long failedRequests;
        private Double successRate;
        private Long totalTokens;
        private BigDecimal totalCost;
        private Double avgResponseTime;
        private Integer totalUsers;
        private Integer activeProviders;
        private Integer activeModels;
        private Map<String, ProviderUsageStats> providerStats;
        private Map<String, Long> requestTypeStats;
    }

    /**
     * 使用趋势数据
     */
    @Data
    class UsageTrendData {
        private String timeLabel; // 时间标签
        private LocalDateTime timestamp;
        private Long totalRequests;
        private Long successfulRequests;
        private Long failedRequests;
        private Double successRate;
        private Long totalTokens;
        private BigDecimal totalCost;
        private Double avgResponseTime;
        private Integer uniqueUsers;
    }

    /**
     * 用户排名数据
     */
    @Data
    class UserRankingData {
        private Long userId;
        private String username;
        private Long rank;
        private Long value; // 排名值（请求数、token数或成本）
        private String metric;
        private Double percentage; // 占比
        private Map<String, Object> details;
    }

    /**
     * 模型性能排名
     */
    @Data
    class ModelPerformanceRanking {
        private String modelId;
        private String modelName;
        private Integer rank;
        private Double score; // 综合评分
        private Double successRate;
        private Double avgResponseTime;
        private Long totalRequests;
        private BigDecimal costPerToken;
        private Integer uniqueUsers;
        private String providerCode;
    }

    /**
     * 成本分析
     */
    @Data
    class CostAnalysis {
        private BigDecimal totalCost;
        private BigDecimal avgCostPerRequest;
        private BigDecimal avgCostPerToken;
        private Map<String, BigDecimal> providerCosts;
        private Map<String, BigDecimal> modelCosts;
        private Map<String, BigDecimal> userCosts;
        private Map<String, BigDecimal> monthlyCosts;
        private CostTrend costTrend;
        private List<CostOptimization> optimizations;
    }

    /**
     * 成本趋势
     */
    @Data
    class CostTrend {
        private BigDecimal currentMonthCost;
        private BigDecimal previousMonthCost;
        private BigDecimal changePercentage;
        private String trend; // INCREASE/DECREASE/STABLE
        private List<BigDecimal> last12Months;
    }

    /**
     * 成本优化建议
     */
    @Data
    class CostOptimization {
        private String type; // MODEL_SWITCH/USAGE_PATTERN/QUOTA_ADJUSTMENT
        private String description;
        private BigDecimal potentialSavings;
        private String recommendation;
        private Integer priority; // 1-5
    }

    /**
     * 用户行为分析
     */
    @Data
    class UserBehaviorAnalysis {
        private Long userId;
        private String username;
        private Long totalRequests;
        private String mostUsedModel;
        private String mostUsedRequestType;
        private LocalDateTime lastActiveTime;
        private Map<String, Long> requestTimeDistribution; // 按小时分布
        private Map<String, Long> modelPreferences;
        private Map<String, Double> featureUsage;
        private List<String> frequentlyUsedModels;
        private List<String> peakHours;
        private Double avgTokensPerRequest;
        private String usagePattern; // REGULAR/SPORADIC/HEAVY/LIGHT
        private List<BehaviorInsight> insights;
    }

    /**
     * 行为洞察
     */
    @Data
    class BehaviorInsight {
        private String type; // PATTERN/PREFERENCE/OPTIMIZATION
        private String description;
        private String recommendation;
        private Double impactScore;
    }

    /**
     * 异常模式
     */
    @Data
    class AnomalyPattern {
        private String id;
        private String patternType;
        private String type; // HIGH_USAGE/FAILURE_SPIKE/UNUSUAL_PATTERN
        private String description;
        private LocalDateTime detectedTime;
        private Double severity; // 0.0-1.0
        private Map<String, Object> details;
        private String recommendedAction;
    }

    /**
     * 使用报告
     */
    @Data
    class UsageReport {
        private String reportId;
        private String reportType;
        private LocalDateTime reportDate;
        private LocalDateTime generatedTime;
        private LocalDateTime startDate;
        private LocalDateTime endDate;
        private GlobalUsageStats globalStats;
        private GlobalUsageStats summary;
        private List<UsageTrendData> trends;
        private CostAnalysis costAnalysis;
        private List<UserRankingData> topUsers;
        private List<ModelPerformanceRanking> topModels;
        private List<AnomalyPattern> anomalies;
        private List<String> recommendations;
    }

    /**
     * 实时使用统计
     */
    @Data
    class RealTimeUsageStats {
        private Long currentActiveUsers;
        private Long requestsInLastMinute;
        private Long requestsInLastHour;
        private Double avgResponseTime;
        private Double currentSuccessRate;
        private Map<String, Integer> activeModels;
        private Map<String, Integer> activeProviders;
        private LocalDateTime lastUpdated;
    }

    /**
     * 预测数据
     */
    @Data
    class PredictionData {
        private String metric;
        private String period;
        private List<Double> predictedValues;
        private List<PredictionPoint> predictions;
        private Double confidenceLevel;
        private LocalDateTime generatedAt;
    }

    /**
     * 预测点
     */
    @Data
    class PredictionPoint {
        private LocalDateTime timestamp;
        private Double predictedValue;
        private Double confidenceInterval;
        private String unit;
    }
}