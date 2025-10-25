package com.smartcampus.auth.gateway.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("gateway_rate_limit_policy")
public class RateLimitPolicyEntity {
    @TableId
    private Long id;
    private String scope;             // GLOBAL/ROUTE/ROLE/TENANT/API_KEY
    private String scopeKey;          // 路由/角色/租户ID/apiKey
    private String algorithm;         // FIXED_WINDOW/TOKEN_BUCKET
    private Integer windowSeconds;
    private Integer limitPerWindow;
    private Integer bucketCapacity;
    private Integer bucketRefillTokens;
    private Integer bucketRefillSeconds;
    private Boolean enabled;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Short deleted;
}
