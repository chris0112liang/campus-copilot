package com.smartcampus.integration.payment.wechat;

import lombok.Builder;
import lombok.Data;

/**
 * 微信支付配置
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Builder
public class WechatPayConfig {
    /**
     * 应用ID
     */
    private String appId;

    /**
     * 商户号
     */
    private String mchId;

    /**
     * API v3密钥
     */
    private String apiV3Key;

    /**
     * 商户私钥路径
     */
    private String privateKeyPath;

    /**
     * 商户证书序列号
     */
    private String serialNo;

    /**
     * 异步通知URL
     */
    private String notifyUrl;

    /**
     * API域名
     */
    @Builder.Default
    private String apiUrl = "https://api.mch.weixin.qq.com";
}
