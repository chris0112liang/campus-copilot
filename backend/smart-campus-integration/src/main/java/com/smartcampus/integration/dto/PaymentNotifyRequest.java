package com.smartcampus.integration.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付回调请求（统一格式）
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Builder
public class PaymentNotifyRequest {
    /**
     * 商户订单号
     */
    private String outTradeNo;

    /**
     * 第三方交易流水号
     */
    private String transactionId;

    /**
     * 支付金额（元）
     */
    private BigDecimal amount;

    /**
     * 支付状态（0-待支付 1-支付中 2-支付成功 3-支付失败）
     */
    private Integer paymentStatus;

    /**
     * 支付完成时间
     */
    private LocalDateTime paymentTime;

    /**
     * 附加数据
     */
    private String attach;

    /**
     * 原始回调数据（用于验签）
     */
    private String rawData;
}
