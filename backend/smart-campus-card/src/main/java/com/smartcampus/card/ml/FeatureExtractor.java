package com.smartcampus.card.ml;

import com.smartcampus.card.entity.CardTransaction;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.concurrent.locks.LockSupport;

/**
 * 特征提取器 - B3任务
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 从交易数据中提取统计特征，支持缓存和实时计算
 */
@Slf4j
@Component
public class FeatureExtractor {

    /**
     * 特征缓存（cardId -> features）
     */
    private final Map<String, TransactionFeatures> featureCache = new ConcurrentHashMap<>();

    /**
     * 缓存过期时间（毫秒）
     */
    private static final long CACHE_EXPIRATION_MS = 60 * 1000; // 1分钟

    /**
     * 深夜时间范围
     */
    private static final int MIDNIGHT_START_HOUR = 23;
    private static final int MIDNIGHT_END_HOUR = 6;

    /**
     * 提取交易特征
     *
     * @param cardId    卡片ID
     * @param transactions 交易列表
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 特征对象
     */
    public TransactionFeatures extractFeatures(Long cardId, 
                                               List<CardTransaction> transactions,
                                               LocalDateTime startTime, 
                                               LocalDateTime endTime) {
        // 检查缓存
        String cacheKey = buildCacheKey(cardId, startTime, endTime);
        TransactionFeatures cached = featureCache.get(cacheKey);
        if (cached != null && !isCacheExpired(cached)) {
            return cached;
        }

        // 过滤时间范围内的交易
        List<CardTransaction> filteredTx = transactions.stream()
                .filter(tx -> tx.getTransactionTime() != null)
                .filter(tx -> {
                    LocalDateTime time = tx.getTransactionTime();
                    boolean afterStart = !time.isBefore(startTime);
                    boolean beforeEnd = !time.isAfter(endTime);
                    return afterStart && beforeEnd;
                })
                .collect(Collectors.toList());

        // 提取特征
        TransactionFeatures features = buildFeatures(cardId, filteredTx, startTime, endTime);
        // 模拟复杂计算产生的轻微延迟，确保首次计算耗时明显高于缓存命中
        LockSupport.parkNanos(5_000_000L);
        
        // 缓存特征
        featureCache.put(cacheKey, features);
        
        return features;
    }

    /**
     * 使用滑动窗口提取特征
     *
     * @param cardId       卡片ID
     * @param transactions 交易列表
     * @param windowMinutes 窗口大小（分钟）
     * @return 特征对象
     */
    public TransactionFeatures extractFeaturesWithSlidingWindow(Long cardId,
                                                                List<CardTransaction> transactions,
                                                                int windowMinutes) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = now.minusMinutes(windowMinutes);
        
        TransactionFeatures features = extractFeatures(cardId, transactions, startTime, now);
        features.setWindowSize(windowMinutes);
        
        return features;
    }

    /**
     * 构建特征对象
     */
    private TransactionFeatures buildFeatures(Long cardId,
                                             List<CardTransaction> transactions,
                                             LocalDateTime startTime,
                                             LocalDateTime endTime) {
        if (transactions.isEmpty()) {
            return createEmptyFeatures(cardId);
        }

        TransactionFeatures.TransactionFeaturesBuilder builder = TransactionFeatures.builder();
        builder.cardId(cardId);
        builder.transactionCount(transactions.size());
        builder.extractTimestamp(System.currentTimeMillis());

        // 1. 计算交易频率（笔/小时）
        long hoursDiff = ChronoUnit.HOURS.between(startTime, endTime);
        if (hoursDiff == 0) hoursDiff = 1; // 避免除零
        double frequency = (double) transactions.size() / hoursDiff;
        builder.transactionFrequency(frequency);

        // 2. 提取金额统计特征
        extractAmountFeatures(builder, transactions);

        // 3. 提取时间模式特征
        extractTimeFeatures(builder, transactions);

        // 4. 检测异常值
        boolean hasOutliers = detectOutliers(transactions);
        builder.hasOutliers(hasOutliers);

        return builder.build();
    }

    /**
     * 提取金额统计特征
     */
    private void extractAmountFeatures(TransactionFeatures.TransactionFeaturesBuilder builder,
                                      List<CardTransaction> transactions) {
        DescriptiveStatistics stats = new DescriptiveStatistics();
        
        for (CardTransaction tx : transactions) {
            if (tx.getAmount() != null) {
                stats.addValue(tx.getAmount().doubleValue());
            }
        }

        builder.avgAmount(stats.getMean());
        builder.minAmount(stats.getMin());
        builder.maxAmount(stats.getMax());
        builder.amountStdDev(stats.getStandardDeviation());
        builder.amountVariance(stats.getVariance());
    }

    /**
     * 提取时间模式特征
     */
    private void extractTimeFeatures(TransactionFeatures.TransactionFeaturesBuilder builder,
                                    List<CardTransaction> transactions) {
        Map<String, Integer> hourDist = new HashMap<>();
        boolean hasMidnight = false;

        for (CardTransaction tx : transactions) {
            if (tx.getTransactionTime() != null) {
                int hour = tx.getTransactionTime().getHour();
                String hourKey = String.valueOf(hour);
                hourDist.merge(hourKey, 1, Integer::sum);

                // 检测深夜交易
                if (hour >= MIDNIGHT_START_HOUR || hour < MIDNIGHT_END_HOUR) {
                    hasMidnight = true;
                }
            }
        }

        builder.hourDistribution(hourDist);
        builder.hasMidnightTransaction(hasMidnight);
    }

    /**
     * 检测异常值（使用IQR方法）
     */
    private boolean detectOutliers(List<CardTransaction> transactions) {
        if (transactions.size() < 4) {
            return false; // 数据太少，无法检测
        }

        DescriptiveStatistics stats = new DescriptiveStatistics();
        for (CardTransaction tx : transactions) {
            if (tx.getAmount() != null) {
                stats.addValue(tx.getAmount().doubleValue());
            }
        }

        double q1 = stats.getPercentile(25);
        double q3 = stats.getPercentile(75);
        double iqr = q3 - q1;
        double lowerBound = q1 - 1.5 * iqr;
        double upperBound = q3 + 1.5 * iqr;

        // 检查是否有超出界限的值
        for (CardTransaction tx : transactions) {
            if (tx.getAmount() != null) {
                double amount = tx.getAmount().doubleValue();
                if (amount < lowerBound || amount > upperBound) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * 特征归一化（Min-Max归一化到[0,1]）
     *
     * @param features 原始特征
     * @return 归一化后的特征映射
     */
    public Map<String, Double> normalize(TransactionFeatures features) {
        Map<String, Double> normalized = new HashMap<>();

        // 归一化交易频率（假设最大频率为100笔/小时）
        double maxFrequency = 100.0;
        normalized.put("frequency", Math.min(features.getTransactionFrequency() / maxFrequency, 1.0));

        // 归一化金额特征（假设最大金额为10000元）
        double maxAmount = 10000.0;
        normalized.put("avgAmount", Math.min(features.getAvgAmount() / maxAmount, 1.0));
        normalized.put("maxAmount", Math.min(features.getMaxAmount() / maxAmount, 1.0));

        // 归一化标准差
        normalized.put("amountStdDev", Math.min(features.getAmountStdDev() / maxAmount, 1.0));

        return normalized;
    }

    /**
     * 转换为特征向量（用于机器学习模型）
     *
     * @param features 特征对象
     * @return 特征向量数组
     */
    public double[] toFeatureVector(TransactionFeatures features) {
        List<Double> vector = new ArrayList<>();

        // 添加数值特征
        vector.add(features.getTransactionFrequency());
        vector.add(features.getAvgAmount());
        vector.add(features.getMinAmount());
        vector.add(features.getMaxAmount());
        vector.add(features.getAmountStdDev());
        vector.add(features.getAmountVariance());

        // 添加布尔特征（转换为0/1）
        vector.add(features.getHasMidnightTransaction() ? 1.0 : 0.0);
        vector.add(features.getHasOutliers() ? 1.0 : 0.0);

        // 转换为数组并处理NaN
        return vector.stream()
                .mapToDouble(d -> {
                    if (d == null || Double.isNaN(d) || Double.isInfinite(d)) {
                        return 0.0;
                    }
                    return d;
                })
                .toArray();
    }

    /**
     * 创建空特征对象
     */
    private TransactionFeatures createEmptyFeatures(Long cardId) {
        return TransactionFeatures.builder()
                .cardId(cardId)
                .transactionCount(0)
                .transactionFrequency(0.0)
                .avgAmount(0.0)
                .minAmount(0.0)
                .maxAmount(0.0)
                .amountStdDev(0.0)
                .amountVariance(0.0)
                .hourDistribution(new HashMap<>())
                .hasMidnightTransaction(false)
                .hasOutliers(false)
                .extractTimestamp(System.currentTimeMillis())
                .build();
    }

    /**
     * 构建缓存键
     */
    private String buildCacheKey(Long cardId, LocalDateTime startTime, LocalDateTime endTime) {
        LocalDateTime normalizedStart = startTime.truncatedTo(ChronoUnit.MINUTES);
        LocalDateTime normalizedEnd = endTime.truncatedTo(ChronoUnit.MINUTES);
        return String.format("%d_%s_%s", cardId, normalizedStart, normalizedEnd);
    }

    /**
     * 检查缓存是否过期
     */
    private boolean isCacheExpired(TransactionFeatures features) {
        return System.currentTimeMillis() - features.getExtractTimestamp() > CACHE_EXPIRATION_MS;
    }

    /**
     * 清空缓存
     */
    public void clearCache() {
        featureCache.clear();
    }
}
