package com.smartcampus.card.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 交易统计VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class TransactionStatisticsVO implements Serializable {

    /**
     * 总交易笔数
     */
    private Integer totalCount;

    /**
     * 总交易金额
     */
    private BigDecimal totalAmount;

    /**
     * 成功笔数
     */
    private Integer successCount;

    /**
     * 成功金额
     */
    private BigDecimal successAmount;

    /**
     * 失败笔数
     */
    private Integer failedCount;

    /**
     * 失败金额
     */
    private BigDecimal failedAmount;

    /**
     * 充值笔数
     */
    private Integer rechargeCount;

    /**
     * 充值金额
     */
    private BigDecimal rechargeAmount;

    /**
     * 消费笔数
     */
    private Integer consumeCount;

    /**
     * 消费金额
     */
    private BigDecimal consumeAmount;

    /**
     * 退款笔数
     */
    private Integer refundCount;

    /**
     * 退款金额
     */
    private BigDecimal refundAmount;

    /**
     * 涉及卡片数
     */
    private Integer cardCount;

    /**
     * 涉及商户数
     */
    private Integer merchantCount;

    /**
     * 平均交易金额
     */
    private BigDecimal avgAmount;

    /**
     * 最大交易金额
     */
    private BigDecimal maxAmount;

    /**
     * 最小交易金额
     */
    private BigDecimal minAmount;
}