package com.smartcampus.card.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商户统计VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class MerchantStatisticsVO implements Serializable {

    /**
     * 商户ID
     */
    private Long merchantId;

    /**
     * 商户编号
     */
    private String merchantCode;

    /**
     * 商户名称
     */
    private String merchantName;

    /**
     * 商户类型
     */
    private String merchantType;

    /**
     * 总商户数
     */
    private Integer totalCount;

    /**
     * 活跃商户数
     */
    private Integer activeCount;

    /**
     * 食堂数量
     */
    private Integer canteenCount;

    /**
     * 超市数量
     */
    private Integer supermarketCount;

    /**
     * 交易总笔数
     */
    private Integer transactionCount;

    /**
     * 交易总金额
     */
    private BigDecimal totalAmount;

    /**
     * 结算总金额
     */
    private BigDecimal settlementAmount;

    /**
     * 手续费总额
     */
    private BigDecimal commissionAmount;

    /**
     * 平均交易金额
     */
    private BigDecimal avgAmount;

    /**
     * 最高交易金额
     */
    private BigDecimal maxAmount;

    /**
     * 排名
     */
    private Integer ranking;
}