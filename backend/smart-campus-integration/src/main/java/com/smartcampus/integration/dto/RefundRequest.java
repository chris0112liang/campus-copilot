package com.smartcampus.integration.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 退款请求
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Builder
public class RefundRequest {
    /**
     * 商户订单号
     */
    private String outTradeNo;

    /**
     * 第三方交易流水号
     */
    private String transactionId;

    /**
     * 退款单号（业务系统生成）
     */
    private String refundNo;

    /**
     * 原订单金额（元）
     */
    private BigDecimal totalAmount;

    /**
     * 退款金额（元）
     */
    private BigDecimal refundAmount;

    /**
     * 退款原因
     */
    private String reason;

    /**
     * 退款通知URL
     */
    private String notifyUrl;
}
