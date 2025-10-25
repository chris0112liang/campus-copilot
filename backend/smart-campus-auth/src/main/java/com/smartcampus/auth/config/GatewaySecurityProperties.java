package com.smartcampus.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 网关能力（精简版）配置
 *
 * - 可开关的 API Key 头鉴权（X-API-Key/X-API-Secret）
 * - 可配置的 IP 白名单
 */
@Data
@Component
@ConfigurationProperties(prefix = "security.gateway")
public class GatewaySecurityProperties {

    /** 是否启用 API Key 头鉴权 */
    private boolean apiKeyEnabled = false;

    /** 允许匿名访问的路径（Ant表达式），例如：/api/public/** */
    private List<String> anonymousPaths = List.of(
            "/doc.html", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-resources/**", "/webjars/**",
            "/favicon.ico", "/error", "/actuator/**", "/api/auth/**"
    );

    /** IP 白名单（支持单IP或CIDR），为空则不启用 */
    private List<String> ipAllowlist = Collections.emptyList();

    /**
     * API Key 列表（配置驱动）：key -> secret
     * 仅用于单体场景快速开启；后续可替换为数据库/第三方平台
     */
    private Map<String, String> apiKeys = Collections.emptyMap();

    /** 限流配置 */
    private RateLimit rateLimit = new RateLimit();

    /** HMAC 签名配置 */
    private Hmac hmac = new Hmac();
    /** 密钥轮换配置 */
    private Rotation rotation = new Rotation();

    @Data
    public static class RateLimit {
        /** 是否启用限流 */
        private boolean enabled = false;
        /** 固定窗口（秒） */
        private int windowSeconds = 1;
        /** 每 IP 允许请求数/窗口 */
        private int perIpLimit = 50;
        /** 每 API Key 允许请求数/窗口（0 表示不启用按 Key 限流） */
        private int perApiKeyLimit = 0;
        /** Redis Key 前缀 */
        private String redisKeyPrefix = "smartcampus:ratelimit";
    }

    @Data
    public static class Hmac {
        /** 是否启用 HMAC 验签 */
        private boolean enabled = false;
        /** 签名头 */
        private String headerSignature = "X-Signature";
        /** 时间戳头（毫秒） */
        private String headerTimestamp = "X-Timestamp";
        /** 最大时间偏移（秒） */
        private int allowedSkewSeconds = 300;
        /** 是否对请求体参与签名（true 将读取 Body 并计算 SHA-256） */
        private boolean includeBody = true;
        /** 是否对查询串参与签名 */
        private boolean includeQuery = true;
        /** HMAC 算法 */
        private String algorithm = "HmacSHA256";

        /** 防重放：是否启用 X-Nonce 校验 */
        private boolean nonceEnabled = true;
        /** 防重放：Nonce 头名称 */
        private String headerNonce = "X-Nonce";
        /** 防重放：Nonce TTL（秒） */
        private int nonceTtlSeconds = 300;
        /** 防重放：Redis Key 前缀 */
        private String nonceKeyPrefix = "smartcampus:nonce";
    }

    @Data
    public static class Rotation {
        /** 轮换后旧密钥的宽限期（秒），在此期间旧密钥仍可验证通过 */
        private int graceSeconds = 300;
    }
}
