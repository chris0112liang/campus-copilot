package com.smartcampus.card.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 卡片统计VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class CardStatisticsVO implements Serializable {

    /**
     * 卡片总数
     */
    private Integer totalCards;

    /**
     * 正常卡片数
     */
    private Integer normalCards;

    /**
     * 挂失卡片数
     */
    private Integer lostCards;

    /**
     * 冻结卡片数
     */
    private Integer frozenCards;

    /**
     * 注销卡片数
     */
    private Integer cancelledCards;

    /**
     * 总余额
     */
    private BigDecimal totalBalance;

    /**
     * 平均余额
     */
    private BigDecimal avgBalance;

    /**
     * 今日发卡数
     */
    private Integer todayIssuedCards;

    /**
     * 本月发卡数
     */
    private Integer monthlyIssuedCards;

    /**
     * 活跃卡片数（30天内有使用）
     */
    private Integer activeCards;

    /**
     * 即将过期卡片数（30天内过期）
     */
    private Integer expiringCards;
}