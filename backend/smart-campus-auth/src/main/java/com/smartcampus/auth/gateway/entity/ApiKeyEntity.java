package com.smartcampus.auth.gateway.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("gateway_api_key")
public class ApiKeyEntity {
    @TableId
    private Long id;
    private String appId;
    private String apiKey;
    private String apiSecret;
    private String apiSecretRef; // 可选：外部密钥引用（Vault/KMS）
    private String previousApiSecret;
    private String previousApiSecretRef;
    private java.time.LocalDateTime prevSecretValidTo;
    private String appName;
    private String status;
    private String permissions; // JSON array string
    private Integer rateLimit;  // per-minute
    private java.time.LocalDateTime validFrom;
    private java.time.LocalDateTime validTo;
    private LocalDateTime expiredAt;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Short deleted;
}
