package com.smartcampus.ai.entity;

import com.smartcampus.common.model.entity.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("ai_model_usage")
public class AiModelUsage extends BaseEntity {

    private static final long serialVersionUID = 1L;
    private Long userId;
    private Long providerId;
    private String providerCode;
    private String modelId;
    private String requestType;
    private Integer inputTokens;
    private Integer outputTokens;
    @TableField("total_tokens")
    private Integer totalTokens;
    private Long responseTime;
    private String status;
    private String errorMessage;
    @TableField("total_cost")
    private BigDecimal costAmount;
    private String ipAddress;
    private String userAgent;}
