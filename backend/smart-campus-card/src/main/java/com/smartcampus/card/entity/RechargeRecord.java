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
 * @description 记录所有一卡通充值信息，包括在线充值、现金充值、批量充值等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("recharge_record")

public class RechargeRecord extends BaseEntity {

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
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 充值类型（ONLINE-在线充值，CASH-现金充值，BATCH-批量充值，TRANSFER-转账充值）
     */
    @TableField("recharge_type")
    private String rechargeType;

    /**
     * 支付方式（ALIPAY-支付宝，WECHAT-微信，CASH-现金，BANK-银行卡）
     */
    @TableField("payment_method")
    private String paymentMethod;

    /**
     * 充值金额
     */
    @TableField("recharge_amount")
    private BigDecimal rechargeAmount;

    /**
     * 实际到账金额
     */
    @TableField("actual_amount")
    private BigDecimal actualAmount;

    /**
     * 赠送金额
     */
    @TableField("bonus_amount")
    private BigDecimal bonusAmount;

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
     * 第三方支付单号
     */
    @TableField("payment_no")
    private String paymentNo;

    /**
     * 充值状态（PENDING-待处理，SUCCESS-成功，FAILED-失败，REVERSED-已撤销）
     */
    @TableField("status")
    private String status;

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
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 扩展信息（JSON格式）
     */
    @TableField("extra_info")
    private String extraInfo;
}