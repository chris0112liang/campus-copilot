package com.smartcampus.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * AI服务商DTO
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AI服务商DTO")
public class AiProviderDTO {

    /**
     * 服务商ID（更新时需要）
     */
    @Schema(description = "服务商ID")
    private Long id;

    /**
     * 服务商编码
     */
    @NotBlank(message = "服务商编码不能为空")
    @Size(max = 50, message = "服务商编码长度不能超过50个字符")
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "服务商编码只能包含字母、数字、下划线和横线")
    @Schema(description = "服务商编码", example = "openai", requiredMode = Schema.RequiredMode.REQUIRED)
    private String providerCode;

    /**
     * 服务商名称
     */
    @NotBlank(message = "服务商名称不能为空")
    @Size(max = 100, message = "服务商名称长度不能超过100个字符")
    @Schema(description = "服务商名称", example = "OpenAI", requiredMode = Schema.RequiredMode.REQUIRED)
    private String providerName;

    /**
     * 基础URL
     */
    @NotBlank(message = "基础URL不能为空")
    @Size(max = 500, message = "基础URL长度不能超过500个字符")
    @Schema(description = "基础URL", example = "https://api.openai.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String baseUrl;

    /**
     * API端点路径
     */
    @Size(max = 200, message = "API端点路径长度不能超过200个字符")
    @Schema(description = "API端点路径", example = "v1/chat/completions")
    private String apiEndpoint;

    /**
     * 模型列表API端点
     */
    @Size(max = 200, message = "模型列表API端点长度不能超过200个字符")
    @Schema(description = "模型列表API端点", example = "v1/models")
    private String modelsEndpoint;

    /**
     * 认证类型
     */
    @Schema(description = "认证类型", example = "bearer", allowableValues = {"bearer", "api_key", "custom"})
    private String authType;

    /**
     * 自定义请求头（JSON格式）
     */
    @Schema(description = "自定义请求头（JSON格式）", example = "{\"User-Agent\": \"SmartCampus-AI/1.0\"}")
    private String headersJson;

    /**
     * 服务商状态
     */
    @Schema(description = "服务商状态", example = "1", allowableValues = {"0", "1"})
    private Short status;

    /**
     * 排序字段
     */
    @Schema(description = "排序字段", example = "1")
    private Integer sortOrder;

    /**
     * 服务商描述
     */
    @Size(max = 1000, message = "服务商描述长度不能超过1000个字符")
    @Schema(description = "服务商描述", example = "OpenAI GPT系列模型，支持文本、图像、函数调用等多种能力")
    private String description;

    /**
     * 支持的功能（JSON数组格式）
     */
    @Schema(description = "支持的功能（JSON数组格式）", example = "[\"text\", \"vision\", \"function_call\", \"streaming\"]")
    private String capabilities;
}