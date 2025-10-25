package com.smartcampus.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * AI配置DTO
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AI配置DTO")
public class AiConfigDTO {

    /**
     * 配置ID（更新时需要）
     */
    @Schema(description = "配置ID")
    private Long id;

    /**
     * 配置键
     */
    @NotBlank(message = "配置键不能为空")
    @Size(max = 100, message = "配置键长度不能超过100个字符")
    @Schema(description = "配置键", example = "openai_api_key", requiredMode = Schema.RequiredMode.REQUIRED)
    private String configKey;

    /**
     * 配置值
     */
    @Schema(description = "配置值", example = "sk-xxxxx")
    private String configValue;

    /**
     * 配置类型
     */
    @Schema(description = "配置类型", example = "secret", allowableValues = {"string", "number", "boolean", "json", "secret"})
    private String configType;

    /**
     * 配置分组
     */
    @Size(max = 50, message = "配置分组长度不能超过50个字符")
    @Schema(description = "配置分组", example = "provider")
    private String configGroup;

    /**
     * 配置描述
     */
    @Size(max = 500, message = "配置描述长度不能超过500个字符")
    @Schema(description = "配置描述", example = "OpenAI API密钥")
    private String description;

    /**
     * 默认值
     */
    @Schema(description = "默认值", example = "")
    private String defaultValue;

    /**
     * 是否敏感配置
     */
    @Schema(description = "是否敏感配置", example = "1")
    private Short isSensitive;

    /**
     * 配置状态
     */
    @Schema(description = "配置状态", example = "1", allowableValues = {"0", "1"})
    private Short status;

    /**
     * 是否只读
     */
    @Schema(description = "是否只读", example = "0")
    private Short isReadonly;

    /**
     * 是否需要重启生效
     */
    @Schema(description = "是否需要重启生效", example = "0")
    private Short requiresRestart;

    /**
     * 验证规则（JSON格式）
     */
    @Schema(description = "验证规则（JSON格式）", example = "{\"min\":1,\"max\":100}")
    private String validationRules;

    /**
     * 环境标识
     */
    @Schema(description = "环境标识", example = "dev")
    private String environment;

    /**
     * 变更原因
     */
    @Size(max = 200, message = "变更原因长度不能超过200个字符")
    @Schema(description = "变更原因", example = "更新API密钥")
    private String changeReason;
}