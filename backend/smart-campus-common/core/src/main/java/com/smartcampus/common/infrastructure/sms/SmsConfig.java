package com.smartcampus.common.infrastructure.sms;

import lombok.Builder;
import lombok.Data;

/**
 * 短信配置
 *
 * @author BaSui
 * @date 2025-10-20
 */
@Data
@Builder
public class SmsConfig {
    /**
     * 短信服务提供商
     */
    private SmsProvider provider;

    /**
     * AccessKey ID（阿里云）/ SecretId（腾讯云）
     */
    private String accessKeyId;

    /**
     * AccessKey Secret（阿里云）/ SecretKey（腾讯云）
     */
    private String accessKeySecret;

    /**
     * 短信签名
     */
    private String signName;

    /**
     * 模板代码
     */
    private String templateCode;

    /**
     * 应用ID（腾讯云专用）
     */
    private String appId;

    /**
     * 是否Mock模式（测试用）
     */
    @Builder.Default
    private boolean mockMode = false;
}
