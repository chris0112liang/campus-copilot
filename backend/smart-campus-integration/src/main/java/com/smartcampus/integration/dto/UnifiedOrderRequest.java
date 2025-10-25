package com.smartcampus.integration.dto;

import com.smartcampus.integration.enums.PaymentChannel;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 统一下单请求
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Builder
public class UnifiedOrderRequest {
    /**
     * 商户订单号（业务系统生成）
     */
    private String outTradeNo;

    /**
     * 订单标题
     */
    private String subject;

    /**
     * 订单描述
     */
    private String body;

    /**
     * 支付金额（元）
     */
    private BigDecimal amount;

    /**
     * 支付渠道
     */
    private PaymentChannel channel;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户OpenID（微信支付JSAPI必填）
     */
    private String openId;

    /**
     * 用户IP地址
     */
    private String clientIp;

    /**
     * 异步通知URL
     */
    private String notifyUrl;

    /**
     * 订单过期时间
     */
    private LocalDateTime expireTime;

    /**
     * 附加数据（原样返回）
     */
    private String attach;
}
