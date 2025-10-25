package com.smartcampus.card.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 对账统计VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class ReconciliationStatisticsVO implements Serializable {

    /**
     * 对账总数
     */
    private Integer totalCount;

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
     * 已对账数量
     */
    private Integer completedCount;

    /**
     * 待对账数量
     */
    private Integer pendingCount;

    /**
     * 异常对账数量
     */
    private Integer exceptionCount;

    /**
     * 商户数量
     */
    private Integer merchantCount;

    /**
     * 对账成功率
     */
    private BigDecimal successRate;
}