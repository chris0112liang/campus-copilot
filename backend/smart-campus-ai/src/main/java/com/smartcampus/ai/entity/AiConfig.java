package com.smartcampus.ai.entity;

import com.smartcampus.common.model.entity.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI配置实体类
 *
 * <p>BaSui我设计这个实体类的时候,考虑了以下几点:
 * <ul>
 *   <li>支持动态配置管理，替代硬编码配置</li>
 *   <li>敏感配置加密存储，提高安全性</li>
 *   <li>支持多种配置类型（字符串、数字、布尔值、JSON）</li>
 *   <li>配置变更审计和版本管理</li>
 *   <li>支持环境隔离配置</li>
 * </ul>
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("ai_config")
public class AiConfig extends BaseEntity {

    private static final long serialVersionUID = 1L;

    // BaSui说：id、createTime、updateTime、deleted继承自BaseEntity，不要重复定义！💡

    /**
     * 配置键（唯一标识）
     * 例如: openai_api_key, deepseek_base_url, ai_request_timeout
     */
    @TableField("config_key")
    private String configKey;

    /**
     * 配置值
     * 敏感配置会加密存储
     */
    @TableField("config_value")
    private String configValue;

    /**
     * 配置类型
     * string - 字符串
     * number - 数字
     * boolean - 布尔值
     * json - JSON对象/数组
     * secret - 敏感信息（自动加密）
     */
    @TableField("config_type")
    @Builder.Default
    private String configType = "string";

    /**
     * 配置分组
     * 例如: provider, model, security, performance
     */
    @TableField("config_group")
    private String configGroup;

    /**
     * 配置描述
     */
    @TableField("description")
    private String description;

    /**
     * 默认值
     */
    @TableField("default_value")
    private String defaultValue;

    /**
     * 是否加密存储
     * 1-加密, 0-不加密
     */
    @TableField("is_encrypted")
    @Builder.Default
    private Short isEncrypted = 0;

    /**
     * 是否为敏感配置
     * 1-敏感, 0-非敏感
     * 敏感配置在前端显示时会被遮蔽
     */
    @TableField("is_sensitive")
    @Builder.Default
    private Short isSensitive = 0;

    /**
     * 配置状态
     * 1-启用, 0-禁用
     */
    @TableField("status")
    @Builder.Default
    private Short status = 1;

    /**
     * 是否只读
     * 1-只读, 0-可编辑
     * 只读配置不能通过API修改
     */
    @TableField("is_readonly")
    @Builder.Default
    private Short isReadonly = 0;

    /**
     * 是否需要重启生效
     * 1-需要, 0-不需要
     */
    @TableField("requires_restart")
    @Builder.Default
    private Short requiresRestart = 0;

    /**
     * 验证规则（JSON格式）
     * 例如: {"min":1,"max":100,"pattern":"^[a-zA-Z0-9]+$"}
     */
    @TableField("validation_rules")
    private String validationRules;

    /**
     * 配置版本号
     * 用于配置变更追踪
     */
    @TableField("version")
    @Builder.Default
    private Integer version = 1;

    /**
     * 环境标识
     * dev-开发, test-测试, prod-生产
     */
    @TableField("environment")
    @Builder.Default
    private String environment = "dev";

    // BaSui说：deleted、createTime、updateTime已经在BaseEntity中定义，这里删除重复定义！😎

    /**
     * 创建者ID（扩展字段，非BaseEntity标准字段）
     */
    @TableField("created_by")
    private Long createdBy;

    /**
     * 更新者ID（扩展字段，非BaseEntity标准字段）
     */
    @TableField("updated_by")
    private Long updatedBy;

    /**
     * 最后一次修改的IP地址
     */
    @TableField("updated_ip")
    private String updatedIp;

    /**
     * 配置变更原因
     */
    @TableField("change_reason")
    private String changeReason;

    /**
     * 检查配置是否可用（BaSui说：deleted是Integer类型，0-未删除，1-已删除）
     */
    public boolean isActive() {
        return status != null && status == 1 && (getDeleted() == null || getDeleted() == 0);
    }

    /**
     * 检查是否为敏感配置
     */
    public boolean isSensitiveConfig() {
        return isSensitive != null && isSensitive == 1;
    }

    /**
     * 检查是否已加密
     */
    public boolean isEncryptedConfig() {
        return isEncrypted != null && isEncrypted == 1;
    }

    /**
     * 检查是否为只读配置
     */
    public boolean isReadonlyConfig() {
        return isReadonly != null && isReadonly == 1;
    }

    /**
     * 检查是否需要重启生效
     */
    public boolean requiresRestart() {
        return requiresRestart != null && requiresRestart == 1;
    }

    /**
     * 检查配置键是否为敏感配置
     * 根据配置键名称自动判断
     */
    public boolean isSensitiveByKey() {
        if (configKey == null) {
            return false;
        }
        String lowerKey = configKey.toLowerCase();
        return lowerKey.contains("api_key") ||
               lowerKey.contains("secret") ||
               lowerKey.contains("token") ||
               lowerKey.contains("password") ||
               lowerKey.contains("private_key");
    }

    /**
     * 获取掩码后的配置值（用于前端显示敏感配置）
     */
    public String getMaskedValue() {
        if (!isSensitiveConfig() || configValue == null) {
            return configValue;
        }

        if (configValue.length() <= 8) {
            return "******";
        }

        // 显示前3位和后3位，中间用*代替
        return configValue.substring(0, 3) + "******" + configValue.substring(configValue.length() - 3);
    }

    /**
     * 检查配置值是否符合指定的环境
     */
    public boolean matchesEnvironment(String env) {
        if (environment == null) {
            return true; // 如果没有指定环境，则适用于所有环境
        }
        return environment.equals(env) || "all".equals(environment);
    }

    /**
     * 获取类型转换后的值
     */
    public <T> T getTypedValue(Class<T> type) {
        if (configValue == null) {
            return null;
        }

        try {
            if (type == String.class) {
                return type.cast(configValue);
            } else if (type == Integer.class || type == int.class) {
                Integer v = Integer.valueOf(configValue);
                if (type == Integer.class) return type.cast(v);
                @SuppressWarnings("unchecked") T r = (T) v; return r;
            } else if (type == Long.class || type == long.class) {
                Long v = Long.valueOf(configValue);
                if (type == Long.class) return type.cast(v);
                @SuppressWarnings("unchecked") T r = (T) v; return r;
            } else if (type == Double.class || type == double.class) {
                Double v = Double.valueOf(configValue);
                if (type == Double.class) return type.cast(v);
                @SuppressWarnings("unchecked") T r = (T) v; return r;
            } else if (type == Boolean.class || type == boolean.class) {
                Boolean v = Boolean.valueOf(configValue);
                if (type == Boolean.class) return type.cast(v);
                @SuppressWarnings("unchecked") T r = (T) v; return r;
            }
        } catch (Exception e) {
            // 转换失败，返回null
            return null;
        }

        return null;
    }
}