package com.smartcampus.card.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值记录VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class RechargeVO implements Serializable {

    /**
     * ID
     */
    private Long id;

    /**
     * 充值单号
     */
    private String rechargeNo;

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
     * 充值金额
     */
    private BigDecimal amount;

    /**
     * 赠送金额
     */
    private BigDecimal bonusAmount;

    /**
     * 实际到账金额
     */
    private BigDecimal actualAmount;

    /**
     * 充值方式
     */
    private String rechargeMethod;

    /**
     * 充值方式名称
     */
    private String rechargeMethodName;

    /**
     * 状态
     */
    private String status;

    /**
     * 状态名称
     */
    private String statusName;

    /**
     * 充值渠道
     */
    private String channel;

    /**
     * 渠道名称
     */
    private String channelName;

    /**
     * 第三方交易单号
     */
    private String thirdPartyNo;

    /**
     * 第三方支付状态
     */
    private String thirdPartyStatus;

    /**
     * 操作员ID
     */
    private Long operatorId;

    /**
     * 操作员姓名
     */
    private String operatorName;

    /**
     * 充值时间
     */
    private LocalDateTime rechargeTime;

    /**
     * 支付时间
     */
    private LocalDateTime paymentTime;

    /**
     * 到账时间
     */
    private LocalDateTime arrivalTime;

    /**
     * 充值前余额
     */
    private BigDecimal balanceBefore;

    /**
     * 充值后余额
     */
    private BigDecimal balanceAfter;

    /**
     * 终端ID
     */
    private String terminalId;

    /**
     * 终端位置
     */
    private String terminalLocation;

    /**
     * 退款金额
     */
    private BigDecimal refundAmount;

    /**
     * 退款时间
     */
    private LocalDateTime refundTime;

    /**
     * 退款原因
     */
    private String refundReason;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}