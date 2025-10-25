package com.smartcampus.integration.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 统一下单响应
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Builder
public class UnifiedOrderResponse {
    /**
     * 商户订单号
     */
    private String outTradeNo;

    /**
     * 第三方交易流水号
     */
    private String transactionId;

    /**
     * 预支付交易会话标识（微信JSAPI）
     */
    private String prepayId;

    /**
     * 支付二维码URL（扫码支付）
     */
    private String qrCodeUrl;

    /**
     * H5支付跳转URL
     */
    private String h5Url;

    /**
     * 调起支付的参数（JSON格式，前端使用）
     */
    private String payParams;

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * 错误信息
     */
    private String errorMessage;
}
