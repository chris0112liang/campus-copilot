package com.smartcampus.card.ml;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 交易特征实体 - B3任务
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 封装从交易数据中提取的统计特征
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class TransactionFeatures {

    /**
     * 卡片ID
     */
    private Long cardId;

    /**
     * 交易数量
     */
    private Integer transactionCount;

    /**
     * 交易频率（笔/小时）
     */
    private Double transactionFrequency;

    /**
     * 平均交易金额
     */
    private Double avgAmount;

    /**
     * 最小交易金额
     */
    private Double minAmount;

    /**
     * 最大交易金额
     */
    private Double maxAmount;

    /**
     * 金额标准差
     */
    private Double amountStdDev;

    /**
     * 金额方差
     */
    private Double amountVariance;

    /**
     * 小时分布（hour -> count）
     */
    private Map<String, Integer> hourDistribution;

    /**
     * 是否有深夜交易
     */
    private Boolean hasMidnightTransaction;

    /**
     * 是否有异常值
     */
    private Boolean hasOutliers;

    /**
     * 滑动窗口大小（分钟）
     */
    private Integer windowSize;

    /**
     * 特征提取时间戳
     */
    private Long extractTimestamp;

    /**
     * 扩展特征（JSON格式）
     */
    private Map<String, Object> extraFeatures;
}
