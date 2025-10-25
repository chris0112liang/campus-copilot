package com.smartcampus.card.vo;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值记录视图对象
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class RechargeRecordVO implements Serializable {

    /**
     * 充值记录ID
     */
    private Long id;

    /**
     * 充值单号
     */
    private String rechargeNo;

    /**
     * 卡号
     */
    private String cardNumber;

    /**
     * 持卡人姓名
     */
    private String holderName;

    /**
     * 充值类型
     */
    private String rechargeType;

    /**
     * 充值类型名称
     */
    private String rechargeTypeName;

    /**
     * 支付方式
     */
    private String paymentMethod;

    /**
     * 支付方式名称
     */
    private String paymentMethodName;

    /**
     * 充值金额
     */
    private BigDecimal rechargeAmount;

    /**
     * 实际到账金额
     */
    private BigDecimal actualAmount;

    /**
     * 赠送金额
     */
    private BigDecimal bonusAmount;

    /**
     * 充值前余额
     */
    private BigDecimal balanceBefore;

    /**
     * 充值后余额
     */
    private BigDecimal balanceAfter;

    /**
     * 第三方支付单号
     */
    private String paymentNo;

    /**
     * 充值状态
     */
    private String status;

    /**
     * 充值状态名称
     */
    private String statusName;

    /**
     * 操作员姓名
     */
    private String operatorName;

    /**
     * 充值时间
     */
    private LocalDateTime rechargeTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}