package com.smartcampus.card.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值记录实体类
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 记录一卡通充值详细信息，包括充值方式、金额、赠送等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("card_recharge")

public class CardRecharge extends BaseEntity {

    /**
     * 充值单号（唯一）
     */
    @TableField("recharge_no")
    private String rechargeNo;

    /**
     * 卡片ID
     */
    @TableField("card_id")
    private Long cardId;

    /**
     * 卡号
     */
    @TableField("card_number")
    private String cardNumber;

    /**
     * 充值金额
     */
    @TableField("amount")
    private BigDecimal amount;

    /**
     * 赠送金额
     */
    @TableField("bonus_amount")
    private BigDecimal bonusAmount;

    /**
     * 实际到账金额（充值金额+赠送金额）
     */
    @TableField("actual_amount")
    private BigDecimal actualAmount;

    /**
     * 充值方式（CASH-现金，WECHAT-微信，ALIPAY-支付宝，BANK-银行卡，TRANSFER-转账）
     */
    @TableField("recharge_method")
    private String rechargeMethod;

    /**
     * 充值状态（SUCCESS-成功，FAILED-失败，PENDING-处理中，REFUNDED-已退款）
     */
    @TableField("status")
    private String status;

    /**
     * 充值渠道（COUNTER-柜台，ONLINE-在线，APP-手机APP，MACHINE-自助机）
     */
    @TableField("channel")
    private String channel;

    /**
     * 第三方交易单号（微信/支付宝订单号）
     */
    @TableField("third_party_no")
    private String thirdPartyNo;

    /**
     * 第三方支付状态
     */
    @TableField("third_party_status")
    private String thirdPartyStatus;

    /**
     * 操作员ID
     */
    @TableField("operator_id")
    private Long operatorId;

    /**
     * 操作员姓名
     */
    @TableField("operator_name")
    private String operatorName;

    /**
     * 充值时间
     */
    @TableField("recharge_time")
    private LocalDateTime rechargeTime;

    /**
     * 支付时间（第三方支付完成时间）
     */
    @TableField("payment_time")
    private LocalDateTime paymentTime;

    /**
     * 到账时间
     */
    @TableField("arrival_time")
    private LocalDateTime arrivalTime;

    /**
     * 充值前余额
     */
    @TableField("balance_before")
    private BigDecimal balanceBefore;

    /**
     * 充值后余额
     */
    @TableField("balance_after")
    private BigDecimal balanceAfter;

    /**
     * 充值终端ID
     */
    @TableField("terminal_id")
    private String terminalId;

    /**
     * 充值终端位置
     */
    @TableField("terminal_location")
    private String terminalLocation;

    /**
     * 退款金额（如有退款）
     */
    @TableField("refund_amount")
    private BigDecimal refundAmount;

    /**
     * 退款时间
     */
    @TableField("refund_time")
    private LocalDateTime refundTime;

    /**
     * 退款原因
     */
    @TableField("refund_reason")
    private String refundReason;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}