package com.smartcampus.integration.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 退款响应
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Builder
public class RefundResponse {
    /**
     * 退款单号
     */
    private String refundNo;

    /**
     * 第三方退款单号
     */
    private String refundId;

    /**
     * 退款金额（元）
     */
    private BigDecimal refundAmount;

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * 错误信息
     */
    private String errorMessage;
}
