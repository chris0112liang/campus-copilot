package com.smartcampus.card.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 一卡通交易记录实体类
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 记录所有一卡通交易信息，包括充值、消费、转账等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("card_transaction")

public class CardTransaction extends BaseEntity {

    /**
     * 交易单号（唯一）
     */
    @TableField("transaction_no")
    private String transactionNo;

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
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 交易类型（RECHARGE-充值，CONSUME-消费，REFUND-退款，TRANSFER-转账）
     */
    @TableField("transaction_type")
    private String transactionType;

    /**
     * 交易金额（精确到分）
     */
    @TableField("amount")
    private BigDecimal amount;

    /**
     * 交易前余额
     */
    @TableField("balance_before")
    private BigDecimal balanceBefore;

    /**
     * 交易后余额
     */
    @TableField("balance_after")
    private BigDecimal balanceAfter;

    /**
     * 交易状态（SUCCESS-成功，FAILED-失败，PENDING-处理中，REVERSED-已撤销）
     */
    @TableField("status")
    private String status;

    /**
     * 交易状态（兼容字段）
     */
    @TableField("transaction_status")
    private String transactionStatus;

    /**
     * 业务类型
     */
    @TableField("business_type")
    private String businessType;

    /**
     * 终端号
     */
    @TableField("terminal_no")
    private String terminalNo;

    /**
     * POS机编号
     */
    @TableField("pos_no")
    private String posNo;

    /**
     * 交易渠道（POS-POS机，ONLINE-在线，APP-手机APP，WECHAT-微信，ALIPAY-支付宝）
     */
    @TableField("channel")
    private String channel;

    /**
     * 商户ID（消费时记录）
     */
    @TableField("merchant_id")
    private Long merchantId;

    /**
     * 商户名称
     */
    @TableField("merchant_name")
    private String merchantName;

    /**
     * 终端设备ID
     */
    @TableField("terminal_id")
    private String terminalId;

    /**
     * 终端位置（食堂、超市、图书馆等）
     */
    @TableField("terminal_location")
    private String terminalLocation;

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
     * 支付方式（CARD-刷卡，CASH-现金，WECHAT-微信，ALIPAY-支付宝，BANK-银行卡）
     */
    @TableField("payment_method")
    private String paymentMethod;

    /**
     * 第三方交易单号（微信/支付宝订单号）
     */
    @TableField("third_party_no")
    private String thirdPartyNo;

    /**
     * 交易时间
     */
    @TableField("transaction_time")
    private LocalDateTime transactionTime;

    /**
     * 对账状态（0-未对账，1-已对账，2-对账异常）
     */
    @TableField("reconciliation_status")
    private Integer reconciliationStatus;

    /**
     * 对账时间
     */
    @TableField("reconciliation_time")
    private LocalDateTime reconciliationTime;

    /**
     * 备注信息
     */
    @TableField("remark")
    private String remark;

    /**
     * 扩展信息（JSON格式）
     */
    @TableField("extra_info")
    private String extraInfo;
}