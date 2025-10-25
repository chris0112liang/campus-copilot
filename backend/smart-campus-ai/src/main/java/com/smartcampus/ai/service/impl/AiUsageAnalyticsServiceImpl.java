package com.smartcampus.ai.service.impl;

import com.smartcampus.ai.entity.AiModelUsage;
import com.smartcampus.ai.mapper.AiModelUsageMapper;
import com.smartcampus.ai.service.AiUsageAnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * AI使用统计分析服务实现类
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AiUsageAnalyticsServiceImpl implements AiUsageAnalyticsService {

    private final AiModelUsageMapper usageLogMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_PREFIX = "ai:analytics:";
    private static final String REAL_TIME_KEY = "ai:analytics:realtime";

    @Override
    public void recordUsage(AiUsageLog usageLog) {
        try {
            // 记录到数据库
            // BaSui说：createTime/updateTime由MyBatis-Plus自动填充，不要手动设置！
            AiModelUsage usage = AiModelUsage.builder()
                    .userId(usageLog.getUserId())
                    .providerId(usageLog.getProviderId())
                    .providerCode(usageLog.getProviderCode())
                    .modelId(usageLog.getModelId())
                    .requestType(usageLog.getRequestType())
                    .inputTokens(usageLog.getInputTokens())
                    .outputTokens(usageLog.getOutputTokens())
                    .totalTokens(usageLog.getTotalTokens())
                    .responseTime(usageLog.getResponseTime())
                    .status(usageLog.getStatus())
                    .errorMessage(usageLog.getErrorMessage())
                    .costAmount(usageLog.getCostAmount())
                    .ipAddress(usageLog.getIpAddress())
                    .userAgent(usageLog.getUserAgent())
                    .build();
            usageLogMapper.insert(usage);

            // 更新实时统计缓存
            updateRealTimeStats(usageLog);

            log.debug("记录AI使用日志: userId={}, modelId={}, tokens={}, cost={}",
                    usageLog.getUserId(), usageLog.getModelId(),
                    usageLog.getTotalTokens(), usageLog.getCostAmount());

        } catch (Exception e) {
            log.error("记录AI使用日志失败", e);
        }
    }

    @Override
    public UserUsageStats getUserUsageStats(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        String cacheKey = CACHE_PREFIX + "user_stats:" + userId + ":" +
                startDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ":" +
                endDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        UserUsageStats cached = (UserUsageStats) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        UserUsageStats stats = new UserUsageStats();
        stats.setUserId(userId);

        try {
            // 查询用户使用记录
            Map<String, Object> userStats = usageLogMapper.getUserUsageStats(userId, startDate, endDate);
            if (userStats != null) {
                stats.setTotalRequests((Long) userStats.getOrDefault("total_requests", 0L));
                stats.setSuccessfulRequests((Long) userStats.getOrDefault("successful_requests", 0L));
                stats.setFailedRequests((Long) userStats.getOrDefault("failed_requests", 0L));
                stats.setTotalTokens((Long) userStats.getOrDefault("total_tokens", 0L));
                stats.setTotalCost((BigDecimal) userStats.getOrDefault("total_cost", BigDecimal.ZERO));
                stats.setAvgResponseTime((Double) userStats.getOrDefault("avg_response_time", 0.0));

                if (stats.getTotalRequests() > 0) {
                    stats.setSuccessRate((double) stats.getSuccessfulRequests() / stats.getTotalRequests());
                }
            }

            // 查询模型使用分布
            List<Map<String, Object>> modelUsage = usageLogMapper.getUserModelUsage(userId, startDate, endDate);
            Map<String, Long> modelUsageCount = modelUsage.stream()
                    .collect(Collectors.toMap(
                            row -> (String) row.get("model_id"),
                            row -> (Long) row.get("usage_count")
                    ));
            stats.setModelUsageCount(modelUsageCount);

            // 查询请求类型分布
            List<Map<String, Object>> requestTypeUsage = usageLogMapper.getUserRequestTypeUsage(userId, startDate, endDate);
            Map<String, Long> requestTypeCount = requestTypeUsage.stream()
                    .collect(Collectors.toMap(
                            row -> (String) row.get("request_type"),
                            row -> (Long) row.get("usage_count")
                    ));
            stats.setRequestTypeCount(requestTypeCount);

            // 获取最后活跃时间
            LocalDateTime lastActive = usageLogMapper.getUserLastActiveTime(userId);
            stats.setLastActiveTime(lastActive);

            // 缓存结果
            redisTemplate.opsForValue().set(cacheKey, stats, 5, TimeUnit.MINUTES);

        } catch (Exception e) {
            log.error("获取用户使用统计失败: userId={}", userId, e);
        }

        return stats;
    }

    @Override
    public ModelUsageStats getModelUsageStats(String modelId, LocalDateTime startDate, LocalDateTime endDate) {
        String cacheKey = CACHE_PREFIX + "model_stats:" + modelId + ":" +
                startDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ":" +
                endDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        ModelUsageStats cached = (ModelUsageStats) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        ModelUsageStats stats = new ModelUsageStats();
        stats.setModelId(modelId);

        try {
            // 查询模型使用记录
            Map<String, Object> modelStats = usageLogMapper.getModelUsageStats(modelId, startDate, endDate);
            if (modelStats != null) {
                stats.setTotalRequests((Long) modelStats.getOrDefault("total_requests", 0L));
                stats.setSuccessfulRequests((Long) modelStats.getOrDefault("successful_requests", 0L));
                stats.setFailedRequests((Long) modelStats.getOrDefault("failed_requests", 0L));
                stats.setTotalTokens((Long) modelStats.getOrDefault("total_tokens", 0L));
                stats.setTotalCost((BigDecimal) modelStats.getOrDefault("total_cost", BigDecimal.ZERO));
                stats.setAvgResponseTime((Double) modelStats.getOrDefault("avg_response_time", 0.0));
                stats.setUniqueUsers((Integer) modelStats.getOrDefault("unique_users", 0));

                if (stats.getTotalRequests() > 0) {
                    stats.setSuccessRate((double) stats.getSuccessfulRequests() / stats.getTotalRequests());
                }
            }

            // 查询用户使用分布
            List<Map<String, Object>> userUsage = usageLogMapper.getModelUserUsage(modelId, startDate, endDate);
            Map<String, Long> userUsageCount = userUsage.stream()
                    .collect(Collectors.toMap(
                            row -> String.valueOf(row.get("user_id")),
                            row -> (Long) row.get("usage_count")
                    ));
            stats.setUserUsageCount(userUsageCount);

            // 查询每日使用分布
            List<Map<String, Object>> dailyUsage = usageLogMapper.getModelDailyUsage(modelId, startDate, endDate);
            Map<String, Long> dailyUsageCount = dailyUsage.stream()
                    .collect(Collectors.toMap(
                            row -> String.valueOf(row.get("usage_date")),
                            row -> (Long) row.get("usage_count")
                    ));
            stats.setDailyUsageCount(dailyUsageCount);

            // 缓存结果
            redisTemplate.opsForValue().set(cacheKey, stats, 5, TimeUnit.MINUTES);

        } catch (Exception e) {
            log.error("获取模型使用统计失败: modelId={}", modelId, e);
        }

        return stats;
    }

    @Override
    public ProviderUsageStats getProviderUsageStats(Long providerId, LocalDateTime startDate, LocalDateTime endDate) {
        String cacheKey = CACHE_PREFIX + "provider_stats:" + providerId + ":" +
                startDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ":" +
                endDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        ProviderUsageStats cached = (ProviderUsageStats) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        ProviderUsageStats stats = new ProviderUsageStats();
        stats.setProviderId(providerId);

        try {
            // 查询服务商使用记录
            Map<String, Object> providerStats = usageLogMapper.getProviderUsageStats(providerId, startDate, endDate);
            if (providerStats != null) {
                stats.setTotalRequests((Long) providerStats.getOrDefault("total_requests", 0L));
                stats.setSuccessfulRequests((Long) providerStats.getOrDefault("successful_requests", 0L));
                stats.setFailedRequests((Long) providerStats.getOrDefault("failed_requests", 0L));
                stats.setTotalTokens((Long) providerStats.getOrDefault("total_tokens", 0L));
                stats.setTotalCost((BigDecimal) providerStats.getOrDefault("total_cost", BigDecimal.ZERO));
                stats.setAvgResponseTime((Double) providerStats.getOrDefault("avg_response_time", 0.0));
                stats.setUniqueUsers((Integer) providerStats.getOrDefault("unique_users", 0));
                stats.setActiveModels((Integer) providerStats.getOrDefault("active_models", 0));

                if (stats.getTotalRequests() > 0) {
                    stats.setSuccessRate((double) stats.getSuccessfulRequests() / stats.getTotalRequests());
                }
            }

            // 缓存结果
            redisTemplate.opsForValue().set(cacheKey, stats, 5, TimeUnit.MINUTES);

        } catch (Exception e) {
            log.error("获取服务商使用统计失败: providerId={}", providerId, e);
        }

        return stats;
    }

    @Override
    public GlobalUsageStats getGlobalUsageStats(LocalDateTime startDate, LocalDateTime endDate) {
        String cacheKey = CACHE_PREFIX + "global_stats:" +
                startDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ":" +
                endDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        GlobalUsageStats cached = (GlobalUsageStats) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        GlobalUsageStats stats = new GlobalUsageStats();

        try {
            // 查询全局使用记录
            Map<String, Object> globalStats = usageLogMapper.getGlobalUsageStats(startDate, endDate);
            if (globalStats != null) {
                stats.setTotalRequests((Long) globalStats.getOrDefault("total_requests", 0L));
                stats.setSuccessfulRequests((Long) globalStats.getOrDefault("successful_requests", 0L));
                stats.setFailedRequests((Long) globalStats.getOrDefault("failed_requests", 0L));
                stats.setTotalTokens((Long) globalStats.getOrDefault("total_tokens", 0L));
                stats.setTotalCost((BigDecimal) globalStats.getOrDefault("total_cost", BigDecimal.ZERO));
                stats.setAvgResponseTime((Double) globalStats.getOrDefault("avg_response_time", 0.0));
                stats.setTotalUsers((Integer) globalStats.getOrDefault("total_users", 0));
                stats.setActiveProviders((Integer) globalStats.getOrDefault("active_providers", 0));
                stats.setActiveModels((Integer) globalStats.getOrDefault("active_models", 0));

                if (stats.getTotalRequests() > 0) {
                    stats.setSuccessRate((double) stats.getSuccessfulRequests() / stats.getTotalRequests());
                }
            }

            // 缓存结果
            redisTemplate.opsForValue().set(cacheKey, stats, 5, TimeUnit.MINUTES);

        } catch (Exception e) {
            log.error("获取全局使用统计失败", e);
        }

        return stats;
    }

    @Override
    public List<UsageTrendData> getUsageTrend(String dimension, LocalDateTime startDate, LocalDateTime endDate) {
        String cacheKey = CACHE_PREFIX + "trend:" + dimension + ":" +
                startDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ":" +
                endDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"));

       @SuppressWarnings("unchecked")
        List<UsageTrendData> cached = (List<UsageTrendData>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        List<UsageTrendData> trends = new ArrayList<>();

        try {
            List<Map<String, Object>> trendData = switch (dimension.toLowerCase()) {
                case "hour" -> usageLogMapper.getHourlyUsageTrend(startDate, endDate);
                case "day" -> usageLogMapper.getDailyUsageTrend(startDate, endDate);
                case "week" -> usageLogMapper.getWeeklyUsageTrend(startDate, endDate);
                case "month" -> usageLogMapper.getMonthlyUsageTrend(startDate, endDate);
                default -> Collections.emptyList();
            };

            for (Map<String, Object> data : trendData) {
                UsageTrendData trend = new UsageTrendData();
                trend.setTimeLabel((String) data.get("time_label"));
                trend.setTimestamp((LocalDateTime) data.get("timestamp"));
                trend.setTotalRequests((Long) data.getOrDefault("total_requests", 0L));
                trend.setSuccessfulRequests((Long) data.getOrDefault("successful_requests", 0L));
                trend.setFailedRequests((Long) data.getOrDefault("failed_requests", 0L));
                trend.setTotalTokens((Long) data.getOrDefault("total_tokens", 0L));
                trend.setTotalCost((BigDecimal) data.getOrDefault("total_cost", BigDecimal.ZERO));
                trend.setAvgResponseTime((Double) data.getOrDefault("avg_response_time", 0.0));
                trend.setUniqueUsers((Integer) data.getOrDefault("unique_users", 0));

                Long total = trend.getTotalRequests();
                if (total > 0) {
                    trend.setSuccessRate((double) trend.getSuccessfulRequests() / total);
                }

                trends.add(trend);
            }

            // 缓存结果
            redisTemplate.opsForValue().set(cacheKey, trends, 10, TimeUnit.MINUTES);

        } catch (Exception e) {
            log.error("获取使用趋势失败: dimension={}", dimension, e);
        }

        return trends;
    }

    @Override
    public List<UserRankingData> getUserRanking(String metric, Integer limit, LocalDateTime startDate, LocalDateTime endDate) {
        String cacheKey = CACHE_PREFIX + "user_ranking:" + metric + ":" + limit + ":" +
                startDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ":" +
                endDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        @SuppressWarnings("unchecked")
        List<UserRankingData> cached = (List<UserRankingData>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        List<UserRankingData> rankings = new ArrayList<>();

        try {
            List<Map<String, Object>> rankingData = switch (metric.toLowerCase()) {
                case "requests" -> usageLogMapper.getUserRankingByRequests(limit, startDate, endDate);
                case "tokens" -> usageLogMapper.getUserRankingByTokens(limit, startDate, endDate);
                case "cost" -> usageLogMapper.getUserRankingByCost(limit, startDate, endDate);
                default -> Collections.emptyList();
            };

            Long totalValue = rankingData.stream()
                    .mapToLong(row -> (Long) row.get("value"))
                    .sum();

            for (int i = 0; i < rankingData.size(); i++) {
                Map<String, Object> data = rankingData.get(i);
                UserRankingData ranking = new UserRankingData();
                ranking.setUserId((Long) data.get("user_id"));
                ranking.setUsername((String) data.get("username"));
                ranking.setRank((long) (i + 1));
                ranking.setValue((Long) data.get("value"));
                ranking.setMetric(metric);

                if (totalValue > 0) {
                    ranking.setPercentage((double) ranking.getValue() / totalValue * 100);
                }

                rankings.add(ranking);
            }

            // 缓存结果
            redisTemplate.opsForValue().set(cacheKey, rankings, 15, TimeUnit.MINUTES);

        } catch (Exception e) {
            log.error("获取用户排名失败: metric={}, limit={}", metric, limit, e);
        }

        return rankings;
    }

    @Override
    public List<ModelPerformanceRanking> getModelPerformanceRanking(Integer limit, LocalDateTime startDate, LocalDateTime endDate) {
        String cacheKey = CACHE_PREFIX + "model_performance_ranking:" + limit + ":" +
                startDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ":" +
                endDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        @SuppressWarnings("unchecked")
        List<ModelPerformanceRanking> cached = (List<ModelPerformanceRanking>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        List<ModelPerformanceRanking> rankings = new ArrayList<>();

        try {
            List<Map<String, Object>> rankingData = usageLogMapper.getModelPerformanceRanking(limit, startDate, endDate);

            for (int i = 0; i < rankingData.size(); i++) {
                Map<String, Object> data = rankingData.get(i);
                ModelPerformanceRanking ranking = new ModelPerformanceRanking();
                ranking.setModelId((String) data.get("model_id"));
                ranking.setModelName((String) data.get("model_name"));
                ranking.setRank(i + 1);
                ranking.setScore((Double) data.getOrDefault("score", 0.0));
                ranking.setSuccessRate((Double) data.getOrDefault("success_rate", 0.0));
                ranking.setAvgResponseTime((Double) data.getOrDefault("avg_response_time", 0.0));
                ranking.setTotalRequests((Long) data.getOrDefault("total_requests", 0L));
                ranking.setCostPerToken((BigDecimal) data.getOrDefault("cost_per_token", BigDecimal.ZERO));
                ranking.setUniqueUsers((Integer) data.getOrDefault("unique_users", 0));
                ranking.setProviderCode((String) data.get("provider_code"));

                rankings.add(ranking);
            }

            // 缓存结果
            redisTemplate.opsForValue().set(cacheKey, rankings, 15, TimeUnit.MINUTES);

        } catch (Exception e) {
            log.error("获取模型性能排名失败: limit={}", limit, e);
        }

        return rankings;
    }

    @Override
    public CostAnalysis getCostAnalysis(LocalDateTime startDate, LocalDateTime endDate) {
        String cacheKey = CACHE_PREFIX + "cost_analysis:" +
                startDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ":" +
                endDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        CostAnalysis cached = (CostAnalysis) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        CostAnalysis analysis = new CostAnalysis();

        try {
            // 获取总成本和平均成本
            Map<String, Object> costStats = usageLogMapper.getCostAnalysis(startDate, endDate);
            if (costStats != null) {
                analysis.setTotalCost((BigDecimal) costStats.getOrDefault("total_cost", BigDecimal.ZERO));
                Long totalRequests = (Long) costStats.getOrDefault("total_requests", 0L);
                Long totalTokens = (Long) costStats.getOrDefault("total_tokens", 0L);

                if (totalRequests > 0) {
                    analysis.setAvgCostPerRequest(analysis.getTotalCost()
                            .divide(new BigDecimal(totalRequests), 4, RoundingMode.HALF_UP));
                }
                if (totalTokens > 0) {
                    analysis.setAvgCostPerToken(analysis.getTotalCost()
                            .divide(new BigDecimal(totalTokens), 6, RoundingMode.HALF_UP));
                }
            }

            // 获取服务商成本分布
            List<Map<String, Object>> providerCosts = usageLogMapper.getProviderCostAnalysis(startDate, endDate);
            Map<String, BigDecimal> providerCostMap = providerCosts.stream()
                    .collect(Collectors.toMap(
                            row -> (String) row.get("provider_code"),
                            row -> (BigDecimal) row.get("total_cost")
                    ));
            analysis.setProviderCosts(providerCostMap);

            // 获取模型成本分布
            List<Map<String, Object>> modelCosts = usageLogMapper.getModelCostAnalysis(startDate, endDate);
            Map<String, BigDecimal> modelCostMap = modelCosts.stream()
                    .collect(Collectors.toMap(
                            row -> (String) row.get("model_id"),
                            row -> (BigDecimal) row.get("total_cost")
                    ));
            analysis.setModelCosts(modelCostMap);

            // 获取用户成本分布
            List<Map<String, Object>> userCosts = usageLogMapper.getUserCostAnalysis(startDate, endDate);
            Map<String, BigDecimal> userCostMap = userCosts.stream()
                    .collect(Collectors.toMap(
                            row -> String.valueOf(row.get("user_id")),
                            row -> (BigDecimal) row.get("total_cost")
                    ));
            analysis.setUserCosts(userCostMap);

            // 获取月度成本趋势
            List<Map<String, Object>> monthlyCosts = usageLogMapper.getMonthlyCostAnalysis(startDate, endDate);
            Map<String, BigDecimal> monthlyCostMap = monthlyCosts.stream()
                    .collect(Collectors.toMap(
                            row -> (String) row.get("month"),
                            row -> (BigDecimal) row.get("total_cost")
                    ));
            analysis.setMonthlyCosts(monthlyCostMap);

            // 缓存结果
            redisTemplate.opsForValue().set(cacheKey, analysis, 10, TimeUnit.MINUTES);

        } catch (Exception e) {
            log.error("获取成本分析失败", e);
        }

        return analysis;
    }

    @Override
    public UserBehaviorAnalysis getUserBehaviorAnalysis(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        UserBehaviorAnalysis analysis = new UserBehaviorAnalysis();
        UserUsageStats userStats = getUserUsageStats(userId, startDate, endDate);
        analysis.setUserId(userId);
        analysis.setTotalRequests(userStats.getTotalRequests());
        analysis.setMostUsedModel(getMostUsed(userStats.getModelUsageCount()));
        analysis.setMostUsedRequestType(getMostUsed(userStats.getRequestTypeCount()));
        analysis.setLastActiveTime(userStats.getLastActiveTime());
        return analysis;
    }

    @Override
    public List<AnomalyPattern> detectAnomalyPatterns(LocalDateTime startDate, LocalDateTime endDate) {
        List<AnomalyPattern> anomalies = new ArrayList<>();
        // 检测失败率高的模型
        List<Map<String, Object>> highFailureRateModels = usageLogMapper.findModelsWithHighFailureRate(startDate, endDate, 0.5, 10);
        highFailureRateModels.forEach(row -> {
            AnomalyPattern pattern = new AnomalyPattern();
            pattern.setPatternType("High Failure Rate Model");
            pattern.setDescription("模型 " + row.get("model_id") + " 的失败率高达 " + row.get("failure_rate"));
            pattern.setDetails(row);
            anomalies.add(pattern);
        });
        return anomalies;
    }

    @Override
    public UsageReport generateUsageReport(String reportType, LocalDateTime date) {
        UsageReport report = new UsageReport();
        report.setReportType(reportType);
        report.setGeneratedTime(LocalDateTime.now());

        LocalDateTime startDate;
        switch (reportType.toLowerCase()) {
            case "daily":
                startDate = date.toLocalDate().atStartOfDay();
                break;
            case "weekly":
                startDate = date.toLocalDate().minusDays(date.getDayOfWeek().getValue() - 1).atStartOfDay();
                break;
            case "monthly":
                startDate = date.toLocalDate().withDayOfMonth(1).atStartOfDay();
                break;
            default:
                return null;
        }
        report.setStartDate(startDate);
        report.setEndDate(date);

        GlobalUsageStats stats = getGlobalUsageStats(startDate, date);
        report.setGlobalStats(stats);
        return report;
    }

    @Override
    public RealTimeUsageStats getRealTimeUsageStats() {
        RealTimeUsageStats stats = (RealTimeUsageStats) redisTemplate.opsForValue().get(REAL_TIME_KEY);
        if (stats == null) {
            stats = new RealTimeUsageStats();
            stats.setCurrentActiveUsers(0L);
            stats.setRequestsInLastMinute(0L);
            stats.setRequestsInLastHour(0L);
            stats.setAvgResponseTime(0.0);
            stats.setCurrentSuccessRate(0.0);
            stats.setActiveModels(new HashMap<>());
            stats.setActiveProviders(new HashMap<>());
            stats.setLastUpdated(LocalDateTime.now());
        }
        return stats;
    }

    @Override
    public PredictionData getPredictionData(String metric, String period) {
        PredictionData prediction = new PredictionData();
        prediction.setMetric(metric);
        prediction.setPeriod(period);

        // 简单的线性回归预测
        List<UsageTrendData> trendData = getUsageTrend("day", LocalDateTime.now().minusDays(7), LocalDateTime.now());
        if (trendData.size() < 2) {
            return prediction;
        }

        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        for (int i = 0; i < trendData.size(); i++) {
            double y = trendData.get(i).getTotalRequests();
            sumX += i;
            sumY += y;
            sumXY += i * y;
            sumX2 += i * i;
        }

        double slope = (trendData.size() * sumXY - sumX * sumY) / (trendData.size() * sumX2 - sumX * sumX);
        double intercept = (sumY - slope * sumX) / trendData.size();

        List<Double> predictedValues = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            predictedValues.add(slope * (trendData.size() + i) + intercept);
        }
        prediction.setPredictedValues(predictedValues);
        return prediction;
    }

    // ==================== 私有方法 ====================

    private String getMostUsed(Map<String, Long> map) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        return map.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    private void updateRealTimeStats(AiUsageLog usageLog) {
        try {
            RealTimeUsageStats stats = getRealTimeUsageStats();

            // 更新统计数据
            Long currentRequests = stats.getRequestsInLastMinute() + 1;
            stats.setRequestsInLastMinute(currentRequests);
            stats.setRequestsInLastHour(stats.getRequestsInLastHour() + 1);

            // 更新响应时间（简单的移动平均）
            long newResponseTime = usageLog.getResponseTime();
            Double currentAvg = stats.getAvgResponseTime();
            if (currentAvg == 0.0) {
                stats.setAvgResponseTime((double) newResponseTime);
            } else {
                stats.setAvgResponseTime((currentAvg * 0.9) + (newResponseTime * 0.1));
            }

            // 更新成功率
            if ("SUCCESS".equals(usageLog.getStatus())) {
                Double currentRate = stats.getCurrentSuccessRate();
                if (currentRate == 0.0) {
                    stats.setCurrentSuccessRate(1.0);
                } else {
                    stats.setCurrentSuccessRate((currentRate * 0.95) + 0.05);
                }
            } else {
                Double currentRate = stats.getCurrentSuccessRate();
                if (currentRate == 0.0) {
                    stats.setCurrentSuccessRate(0.0);
                } else {
                    stats.setCurrentSuccessRate(currentRate * 0.95);
                }
            }

            // 更新模型和提供商活跃度
            stats.getActiveModels().merge(usageLog.getModelId(), 1, Integer::sum);
            stats.getActiveProviders().merge(usageLog.getProviderCode(), 1, Integer::sum);

            stats.setLastUpdated(LocalDateTime.now());

            // 更新缓存
            redisTemplate.opsForValue().set(REAL_TIME_KEY, stats, 1, TimeUnit.MINUTES);

        } catch (Exception e) {
            log.error("更新实时统计失败", e);
        }
    }
}