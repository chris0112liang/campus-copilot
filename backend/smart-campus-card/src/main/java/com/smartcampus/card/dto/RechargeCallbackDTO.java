package com.smartcampus.card.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值回调DTO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class RechargeCallbackDTO implements Serializable {

    /**
     * 充值单号
     */
    private String rechargeNo;

    /**
     * 第三方交易单号
     */
    private String thirdPartyNo;

    /**
     * 支付状态（SUCCESS/FAILED）
     */
    private String status;

    /**
     * 第三方支付状态
     */
    private String thirdPartyStatus;

    /**
     * 实际支付金额
     */
    private BigDecimal paidAmount;

    /**
     * 支付时间
     */
    private LocalDateTime paymentTime;

    /**
     * 支付方式
     */
    private String paymentMethod;

    /**
     * 回调签名
     */
    private String sign;

    /**
     * 附加信息
     */
    private String extraInfo;
}