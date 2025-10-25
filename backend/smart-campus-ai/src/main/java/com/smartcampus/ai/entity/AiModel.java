package com.smartcampus.ai.entity;

import com.smartcampus.common.model.entity.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * AI模型实体类
 *
 * <p>BaSui我设计这个实体类的时候,考虑了以下几点:
 * <ul>
 *   <li>动态管理各AI服务商的模型列表</li>
 *   <li>支持模型定价信息管理</li>
 *   <li>支持模型能力标识(文本、图像、函数调用等)</li>
 *   <li>支持上下文长度限制配置</li>
 *   <li>支持模型降级策略配置</li>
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
@TableName("ai_model")
public class AiModel extends BaseEntity {

    private static final long serialVersionUID = 1L;

    // BaSui说：id、createTime、updateTime、deleted继承自BaseEntity，不要重复定义！💡

    /**
     * 服务商ID
     */
    @TableField("provider_id")
    private Long providerId;

    /**
     * 模型标识符
     * 例如: gpt-4, gpt-3.5-turbo, deepseek-chat, gemini-pro
     */
    @TableField("model_id")
    private String modelId;

    /**
     * 模型显示名称
     * 例如: GPT-4, GPT-3.5 Turbo, DeepSeek Chat, Gemini Pro
     */
    @TableField("model_name")
    private String modelName;

    /**
     * 模型描述
     */
    @TableField("description")
    private String description;

    /**
     * 上下文长度限制
     * 单位: tokens
     */
    @TableField("context_limit")
    @Builder.Default
    private Integer contextLimit = 4096;

    /**
     * 最大输出token数
     */
    @TableField("max_tokens")
    @Builder.Default
    private Integer maxTokens = 4096;

    /**
     * 输入价格（每1000 tokens）
     * 单位: USD
     */
    @TableField("input_price")
    private BigDecimal inputPrice;

    /**
     * 输出价格（每1000 tokens）
     * 单位: USD
     */
    @TableField("output_price")
    private BigDecimal outputPrice;

    /**
     * 模型能力（JSON数组格式）
     * 例如: ["text", "vision", "function_call", "streaming", "json"]
     */
    @TableField("capabilities")
    private String capabilities;

    /**
     * 适用场景（JSON数组格式）
     * 例如: ["chat", "completion", "embedding", "translation", "summarization"]
     */
    @TableField("use_cases")
    private String useCases;

    /**
     * 降级优先级
     * 数值越小优先级越高，用于降级策略
     */
    @TableField("fallback_priority")
    @Builder.Default
    private Integer fallbackPriority = 999;

    /**
     * 模型状态
     * 1-启用, 0-禁用
     */
    @TableField("status")
    @Builder.Default
    private Short status = 1;

    /**
     * 是否为默认模型
     * 1-是, 0-否
     */
    @TableField("is_default")
    @Builder.Default
    private Short isDefault = 0;

    /**
     * 是否支持流式输出
     * 1-支持, 0-不支持
     */
    @TableField("supports_streaming")
    @Builder.Default
    private Short supportsStreaming = 0;

    /**
     * 是否支持图像输入
     * 1-支持, 0-不支持
     */
    @TableField("supports_vision")
    @Builder.Default
    private Short supportsVision = 0;

    /**
     * 是否支持函数调用
     * 1-支持, 0-不支持
     */
    @TableField("supports_function_call")
    @Builder.Default
    private Short supportsFunctionCall = 0;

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
     * 检查模型是否可用（BaSui说：deleted是Integer类型，0-未删除，1-已删除）
     */
    public boolean isAvailable() {
        return status != null && status == 1 && (getDeleted() == null || getDeleted() == 0);
    }

    /**
     * 检查是否支持指定能力
     */
    public boolean hasCapability(String capability) {
        if (capabilities == null || capabilities.trim().isEmpty()) {
            return false;
        }
        return capabilities.contains("\"" + capability + "\"");
    }

    /**
     * 检查是否适用于指定场景
     */
    public boolean hasUseCase(String useCase) {
        if (useCases == null || useCases.trim().isEmpty()) {
            return false;
        }
        return useCases.contains("\"" + useCase + "\"");
    }

    /**
     * 检查是否支持流式输出
     */
    public boolean supportsStreaming() {
        return supportsStreaming != null && supportsStreaming == 1;
    }

    /**
     * 检查是否支持图像输入
     */
    public boolean supportsVision() {
        return supportsVision != null && supportsVision == 1;
    }

    /**
     * 检查是否支持函数调用
     */
    public boolean supportsFunctionCall() {
        return supportsFunctionCall != null && supportsFunctionCall == 1;
    }

    /**
     * 计算输入成本
     * @param tokens token数量
     * @return 成本（USD）
     */
    public BigDecimal calculateInputCost(Integer tokens) {
        if (inputPrice == null || tokens == null) {
            return BigDecimal.ZERO;
        }
        return inputPrice.multiply(new BigDecimal(tokens)).divide(new BigDecimal(1000), 6, java.math.RoundingMode.HALF_UP);
    }

    /**
     * 计算输出成本
     * @param tokens token数量
     * @return 成本（USD）
     */
    public BigDecimal calculateOutputCost(Integer tokens) {
        if (outputPrice == null || tokens == null) {
            return BigDecimal.ZERO;
        }
        return outputPrice.multiply(new BigDecimal(tokens)).divide(new BigDecimal(1000), 6, java.math.RoundingMode.HALF_UP);
    }

    /**
     * 计算总成本
     * @param inputTokens 输入token数量
     * @param outputTokens 输出token数量
     * @return 总成本（USD）
     */
    public BigDecimal calculateTotalCost(Integer inputTokens, Integer outputTokens) {
        return calculateInputCost(inputTokens).add(calculateOutputCost(outputTokens));
    }
}