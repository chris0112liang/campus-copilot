package com.smartcampus.integration.service;

import com.smartcampus.integration.dto.PaymentNotifyRequest;
import com.smartcampus.integration.dto.RefundRequest;
import com.smartcampus.integration.dto.RefundResponse;
import com.smartcampus.integration.dto.UnifiedOrderRequest;
import com.smartcampus.integration.dto.UnifiedOrderResponse;
import com.smartcampus.integration.enums.PaymentChannel;

/**
 * 支付服务接口（统一支付抽象）
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface PaymentService {
    /**
     * 统一下单
     *
     * @param request 下单请求
     * @return 下单响应
     */
    UnifiedOrderResponse createOrder(UnifiedOrderRequest request);

    /**
     * 查询订单状态
     *
     * @param outTradeNo 商户订单号
     * @return 支付通知请求（包含订单信息）
     */
    PaymentNotifyRequest queryOrder(String outTradeNo);

    /**
     * 验证支付回调签名
     *
     * @param rawData 原始回调数据
     * @return 是否验证通过
     */
    boolean verifyNotifySignature(String rawData);

    /**
     * 解析支付回调
     *
     * @param rawData 原始回调数据
     * @return 支付通知请求
     */
    PaymentNotifyRequest parseNotify(String rawData);

    /**
     * 退款
     *
     * @param request 退款请求
     * @return 退款响应
     */
    RefundResponse refund(RefundRequest request);

    /**
     * 查询退款状态
     *
     * @param refundNo 退款单号
     * @return 退款响应
     */
    RefundResponse queryRefund(String refundNo);

    /**
     * 获取支持的支付渠道
     *
     * @return 支付渠道
     */
    PaymentChannel[] getSupportedChannels();
}
