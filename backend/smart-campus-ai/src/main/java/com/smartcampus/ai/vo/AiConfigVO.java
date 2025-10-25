package com.smartcampus.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * AI配置VO
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AI配置VO")
public class AiConfigVO {

    /**
     * 配置ID
     */
    @Schema(description = "配置ID", example = "1")
    private Long id;

    /**
     * 配置键
     */
    @Schema(description = "配置键", example = "openai_api_key")
    private String configKey;

    /**
     * 配置值（敏感配置会被掩码）
     */
    @Schema(description = "配置值", example = "sk-xxxx***xxx")
    private String configValue;

    /**
     * 配置类型
     */
    @Schema(description = "配置类型", example = "secret")
    private String configType;

    /**
     * 配置分组
     */
    @Schema(description = "配置分组", example = "provider")
    private String configGroup;

    /**
     * 配置描述
     */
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
    @Schema(description = "配置状态", example = "1")
    private Short status;

    /**
     * 状态描述
     */
    @Schema(description = "状态描述", example = "启用")
    private String statusDesc;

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
     * 配置版本号
     */
    @Schema(description = "配置版本号", example = "3")
    private Integer version;

    /**
     * 环境标识
     */
    @Schema(description = "环境标识", example = "dev")
    private String environment;

    /**
     * 是否已加密
     */
    @Schema(description = "是否已加密", example = "1")
    private Short isEncrypted;

    /**
     * 最后修改时间
     */
    @Schema(description = "最后修改时间", example = "2025-10-10T15:45:00")
    private LocalDateTime updatedTime;

    /**
     * 最后修改的IP地址
     */
    @Schema(description = "最后修改的IP地址", example = "192.168.1.100")
    private String updatedIp;

    /**
     * 变更原因
     */
    @Schema(description = "变更原因", example = "更新API密钥")
    private String changeReason;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间", example = "2025-10-10T10:30:00")
    private LocalDateTime createdTime;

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

    /**
     * 是否为系统配置
     */
    @Schema(description = "是否为系统配置", example = "false")
    private Boolean isSystemConfig;

    /**
     * 配置值类型描述
     */
    @Schema(description = "配置值类型描述", example = "敏感信息")
    private String configTypeDesc;

    /**
     * 是否显示原始值（仅用于前端判断）
     */
    @Schema(description = "是否显示原始值", example = "false")
    private Boolean showOriginalValue;

    /**
     * 验证规则描述
     */
    @Schema(description = "验证规则描述", example = "数值范围：1-100")
    private String validationRulesDesc;

    /**
     * 最后修改时间描述
     */
    @Schema(description = "最后修改时间描述", example = "2小时前")
    private String updatedTimeDesc;
}