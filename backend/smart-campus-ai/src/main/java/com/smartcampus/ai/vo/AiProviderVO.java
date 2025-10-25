package com.smartcampus.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * AI服务商VO
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AI服务商VO")
public class AiProviderVO {

    /**
     * 服务商ID
     */
    @Schema(description = "服务商ID", example = "1")
    private Long id;

    /**
     * 服务商编码
     */
    @Schema(description = "服务商编码", example = "openai")
    private String providerCode;

    /**
     * 服务商名称
     */
    @Schema(description = "服务商名称", example = "OpenAI")
    private String providerName;

    /**
     * 基础URL
     */
    @Schema(description = "基础URL", example = "https://api.openai.com")
    private String baseUrl;

    /**
     * API端点路径
     */
    @Schema(description = "API端点路径", example = "v1/chat/completions")
    private String apiEndpoint;

    /**
     * 模型列表API端点
     */
    @Schema(description = "模型列表API端点", example = "v1/models")
    private String modelsEndpoint;

    /**
     * 认证类型
     */
    @Schema(description = "认证类型", example = "bearer")
    private String authType;

    /**
     * 服务商状态
     */
    @Schema(description = "服务商状态", example = "1")
    private Short status;

    /**
     * 状态描述
     */
    @Schema(description = "状态描述", example = "启用")
    private String statusDesc;

    /**
     * 排序字段
     */
    @Schema(description = "排序字段", example = "1")
    private Integer sortOrder;

    /**
     * 服务商描述
     */
    @Schema(description = "服务商描述", example = "OpenAI GPT系列模型，支持文本、图像、函数调用等多种能力")
    private String description;

    /**
     * 支持的功能列表
     */
    @Schema(description = "支持的功能列表", example = "[\"text\", \"vision\", \"function_call\", \"streaming\"]")
    private java.util.List<String> capabilitiesList;

    /**
     * 完整的API URL
     */
    @Schema(description = "完整的API URL", example = "https://api.openai.com/v1/chat/completions")
    private String fullApiUrl;

    /**
     * 完整的模型列表API URL
     */
    @Schema(description = "完整的模型列表API URL", example = "https://api.openai.com/v1/models")
    private String fullModelsUrl;

    /**
     * 是否已配置API密钥
     */
    @Schema(description = "是否已配置API密钥", example = "true")
    private Boolean hasApiKey;

    /**
     * 是否可用
     */
    @Schema(description = "是否可用", example = "true")
    private Boolean available;

    /**
     * 模型数量
     */
    @Schema(description = "模型数量", example = "5")
    private Integer modelCount;

    /**
     * 活跃模型数量
     */
    @Schema(description = "活跃模型数量", example = "3")
    private Integer activeModelCount;

    /**
     * 总请求数
     */
    @Schema(description = "总请求数", example = "10000")
    private Long totalRequests;

    /**
     * 成功率
     */
    @Schema(description = "成功率", example = "99.5")
    private Double successRate;

    /**
     * 平均响应时间
     */
    @Schema(description = "平均响应时间(ms)", example = "1500")
    private Double avgResponseTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间", example = "2025-10-10T10:30:00")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间", example = "2025-10-10T15:45:00")
    private LocalDateTime updatedTime;

    /**
     * 创建者名称
     */
    @Schema(description = "创建者名称", example = "管理员")
    private String createdByName;

    /**
     * 更新者名称
     */
    @Schema(description = "更新者名称", example = "管理员")
    private String updatedByName;
}