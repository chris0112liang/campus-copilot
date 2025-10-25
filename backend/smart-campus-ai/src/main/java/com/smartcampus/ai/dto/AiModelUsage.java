package com.smartcampus.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI模型使用统计DTO
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 用于统计AI模型的使用情况
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiModelUsage {

    /**
     * 模型名称
     */
    private String model;

    /**
     * 总请求数
     */
    private Long totalRequests;

    /**
     * 总Token数
     */
    private Long totalTokens;

    /**
     * 成功请求数
     */
    private Long successRequests;

    /**
     * 失败请求数
     */
    private Long failedRequests;

    /**
     * 平均响应时间（毫秒）
     */
    private Double avgResponseTime;
}