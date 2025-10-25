package com.smartcampus.card.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 交易记录VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class TransactionVO implements Serializable {

    /**
     * ID
     */
    private Long id;

    /**
     * 交易单号
     */
    private String transactionNo;

    /**
     * 卡片ID
     */
    private Long cardId;

    /**
     * 卡号
     */
    private String cardNumber;

    /**
     * 持卡人姓名
     */
    private String holderName;

    /**
     * 交易类型
     */
    private String transactionType;

    /**
     * 交易类型名称
     */
    private String transactionTypeName;

    /**
     * 交易金额
     */
    private BigDecimal amount;

    /**
     * 交易前余额
     */
    private BigDecimal balanceBefore;

    /**
     * 交易后余额
     */
    private BigDecimal balanceAfter;

    /**
     * 状态
     */
    private String status;

    /**
     * 状态名称
     */
    private String statusName;

    /**
     * 交易渠道
     */
    private String channel;

    /**
     * 商户ID
     */
    private Long merchantId;

    /**
     * 商户名称
     */
    private String merchantName;

    /**
     * 终端ID
     */
    private String terminalId;

    /**
     * 终端位置
     */
    private String terminalLocation;

    /**
     * 操作员ID
     */
    private Long operatorId;

    /**
     * 操作员姓名
     */
    private String operatorName;

    /**
     * 原交易单号（退款用）
     */
    private String originalTransactionNo;

    /**
     * 交易时间
     */
    private LocalDateTime transactionTime;

    /**
     * 对账状态（0-未对账，1-已对账，2-对账异常）
     */
    private Integer reconciliationStatus;

    /**
     * 对账时间
     */
    private LocalDateTime reconciliationTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 异常类型（用于异常检测）
     */
    private String anomalyType;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}