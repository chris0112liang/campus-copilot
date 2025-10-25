package com.smartcampus.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 人脸识别配置
 * 
 * @author BaSui
 * @date 2025-10-20
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "auth.face")
public class FaceRecognitionConfig {

    /**
     * 是否启用人脸识别功能
     */
    private boolean enabled = true;

    /**
     * 服务提供商: aliyun / tencent / baidu / mock
     */
    private String provider = "mock";

    /**
     * Mock模式（开发/测试环境使用）
     */
    private boolean mockMode = true;

    /**
     * 阿里云AccessKey ID
     */
    private String accessKeyId;

    /**
     * 阿里云AccessKey Secret
     */
    private String accessKeySecret;

    /**
     * 阿里云Endpoint（默认：facebody.cn-shanghai.aliyuncs.com）
     */
    private String endpoint = "facebody.cn-shanghai.aliyuncs.com";

    /**
     * 腾讯云SecretId
     */
    private String secretId;

    /**
     * 腾讯云SecretKey
     */
    private String secretKey;

    /**
     * 腾讯云Region（默认：ap-guangzhou）
     */
    private String region = "ap-guangzhou";

    /**
     * 百度AI AppId
     */
    private String appId;

    /**
     * 百度AI API Key
     */
    private String apiKey;

    /**
     * 百度AI Secret Key
     */
    private String apiSecretKey;

    /**
     * 人脸检测置信度阈值（0.0-1.0）
     */
    private double detectionThreshold = 0.8;

    /**
     * 人脸比对相似度阈值（0.0-1.0）
     */
    private double comparisonThreshold = 0.8;

    /**
     * 活体检测置信度阈值（0.0-1.0）
     */
    private double livenessThreshold = 0.95;
}
