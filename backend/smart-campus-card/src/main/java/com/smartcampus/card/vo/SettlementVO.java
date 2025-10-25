package com.smartcampus.card.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 结算VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class SettlementVO implements Serializable {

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
     * 结算日期
     */
    private LocalDate settlementDate;

    /**
     * 交易笔数
     */
    private Integer totalCount;

    /**
     * 交易总额
     */
    private BigDecimal totalAmount;

    /**
     * 手续费率
     */
    private BigDecimal commissionRate;

    /**
     * 手续费金额
     */
    private BigDecimal commissionAmount;

    /**
     * 结算金额
     */
    private BigDecimal settlementAmount;

    /**
     * 结算状态
     */
    private String status;

    /**
     * 结算时间
     */
    private LocalDateTime settlementTime;

    /**
     * 操作员
     */
    private String operatorName;

    /**
     * 备注
     */
    private String remark;
}