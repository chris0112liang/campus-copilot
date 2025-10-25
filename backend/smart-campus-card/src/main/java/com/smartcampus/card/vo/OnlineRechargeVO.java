package com.smartcampus.card.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 在线充值VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class OnlineRechargeVO implements Serializable {

    /**
     * 充值单号
     */
    private String rechargeNo;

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
     * 支付二维码（Base64编码）
     */
    private String qrCode;

    /**
     * 支付链接
     */
    private String payUrl;

    /**
     * 过期时间
     */
    private LocalDateTime expireTime;

    /**
     * 支付方式
     */
    private String paymentMethod;

    /**
     * 支付状态
     */
    private String status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}