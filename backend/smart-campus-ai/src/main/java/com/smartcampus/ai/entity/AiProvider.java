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
 * AI服务商实体类
 *
 * <p>BaSui我设计这个实体类的时候,考虑了以下几点:
 * <ul>
 *   <li>支持多种AI服务商的统一管理</li>
 *   <li>灵活的API端点配置，支持不同服务商的路径规范</li>
 *   <li>支持多种认证方式(Bearer Token, API Key等)</li>
 *   <li>自定义请求头支持，适配各种API规范</li>
 *   <li>软删除和排序功能</li>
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
@TableName("ai_provider")
public class AiProvider extends BaseEntity {

    private static final long serialVersionUID = 1L;

    // BaSui说：id、createTime、updateTime、deleted继承自BaseEntity，不要重复定义！💡

    /**
     * 服务商编码（唯一标识）
     * 例如: openai, deepseek, gemini, zai
     */
    @TableField("provider_code")
    private String providerCode;

    /**
     * 服务商名称
     * 例如: OpenAI, DeepSeek, Gemini Pro, z.ai
     */
    @TableField("provider_name")
    private String providerName;

    /**
     * 基础URL
     * 例如: https://api.openai.com, https://api.deepseek.com
     */
    @TableField("base_url")
    private String baseUrl;

    /**
     * API端点路径
     * 例如: v1/chat/completions
     */
    @TableField("api_endpoint")
    private String apiEndpoint;

    /**
     * 模型列表API端点
     * 例如: v1/models
     */
    @TableField("models_endpoint")
    private String modelsEndpoint;

    /**
     * 认证类型
     * bearer - Bearer Token认证
     * api_key - API Key认证
     * custom - 自定义认证
     */
    @TableField("auth_type")
    private String authType;

    /**
     * 自定义请求头（JSON格式）
     * 存储额外的HTTP头部信息，如Content-Type, User-Agent等
     */
    @TableField("headers_json")
    private String headersJson;

    /**
     * 服务商状态
     * 1-启用, 0-禁用
     */
    @TableField("status")
    @Builder.Default
    private Short status = 1;

    /**
     * 排序字段
     * 数值越小越靠前
     */
    @TableField("sort_order")
    @Builder.Default
    private Integer sortOrder = 0;

    /**
     * 服务商描述
     */
    @TableField("description")
    private String description;

    /**
     * 支持的功能（JSON数组格式）
     * 例如: ["text", "vision", "function_call", "streaming"]
     */
    @TableField("capabilities")
    private String capabilities;

    // BaSui说：deleted、createTime、updateTime已经在BaseEntity中定义，删除重复定义！😎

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
     * 获取完整的API URL
     */
    public String getFullApiUrl() {
        if (baseUrl == null || apiEndpoint == null) {
            return null;
        }

        String baseUrl = this.baseUrl;
        if (!baseUrl.endsWith("/")) {
            baseUrl += "/";
        }

        String endpoint = apiEndpoint;
        if (endpoint.startsWith("/")) {
            endpoint = endpoint.substring(1);
        }

        return baseUrl + endpoint;
    }

    /**
     * 获取完整的模型列表API URL
     */
    public String getFullModelsUrl() {
        if (baseUrl == null || modelsEndpoint == null) {
            return null;
        }

        String baseUrl = this.baseUrl;
        if (!baseUrl.endsWith("/")) {
            baseUrl += "/";
        }

        String endpoint = modelsEndpoint;
        if (endpoint.startsWith("/")) {
            endpoint = endpoint.substring(1);
        }

        return baseUrl + endpoint;
    }

    /**
     * 检查服务商是否可用（BaSui说：deleted是Integer类型，0-未删除，1-已删除）
     */
    public boolean isAvailable() {
        return status != null && status == 1 && (getDeleted() == null || getDeleted() == 0);
    }

    /**
     * 检查是否支持指定功能
     */
    public boolean hasCapability(String capability) {
        if (capabilities == null || capabilities.trim().isEmpty()) {
            return false;
        }

        // 简单的JSON数组解析
        return capabilities.contains("\"" + capability + "\"");
    }
}