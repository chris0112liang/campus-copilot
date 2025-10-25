package com.smartcampus.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI模型信息DTO
 *
 * <p>BaSui我设计这个DTO，就是为了统一表示不同AI厂商的模型信息。
 * 不管是OpenAI的GPT-4、Anthropic的Claude、还是Google的Gemini，
 * 都通过这个DTO统一表示，方便管理！
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiModelInfo {

    /**
     * 模型唯一标识
     * 例如: gpt-4, claude-3-sonnet-20240229, gemini-pro
     */
    private String id;

    /**
     * 模型显示名称
     * 例如: GPT-4, Claude 3 Sonnet, Gemini Pro
     */
    private String name;

    /**
     * 模型描述
     */
    private String description;

    /**
     * 服务商编码
     * 例如: openai, anthropic, google
     */
    private String providerCode;

    /**
     * 服务商名称
     * 例如: OpenAI, Anthropic, Google AI
     */
    private String providerName;

    /**
     * 模型类型
     * text - 文本模型
     * vision - 视觉模型
     * multimodal - 多模态模型
     * embedding - 嵌入模型
     */
    private String type;

    /**
     * 上下文长度（token数量）
     */
    private Integer contextLength;

    /**
     * 最大输出token数
     */
    private Integer maxOutputTokens;

    /**
     * 输入价格（每1M tokens的美元价格）
     */
    private Double inputPrice;

    /**
     * 输出价格（每1M tokens的美元价格）
     */
    private Double outputPrice;

    /**
     * 支持的功能列表
     * 例如: ["streaming", "function_call", "vision", "json_mode"]
     */
    private List<String> capabilities;

    /**
     * 模型状态
     * active - 可用
     * deprecated - 已弃用
     * preview - 预览版
     */
    private String status;

    /**
     * 创建时间
     */
    private LocalDateTime createdTime;

    /**
     * 最后更新时间
     */
    private LocalDateTime updatedTime;

    /**
     * 模型标签
     * 例如: ["latest", "recommended", "high_performance"]
     */
    private List<String> tags;

    /**
     * 模型版本
     */
    private String version;

    /**
     * 模型大小（参数量）
     * 例如: "175B", "70B", "13B"
     */
    private String size;

    /**
     * 训练数据截止日期
     */
    private String trainingDataCutoff;

    /**
     * 是否推荐使用
     */
    private Boolean recommended;

    /**
     * 排序权重
     */
    private Integer sortOrder;

    /**
     * 检查模型是否支持指定功能
     *
     * @param capability 功能名称
     * @return 是否支持
     */
    public boolean hasCapability(String capability) {
        return capabilities != null && capabilities.contains(capability);
    }

    /**
     * 检查模型是否可用
     *
     * @return 是否可用
     */
    public boolean isAvailable() {
        return "active".equals(status);
    }

    /**
     * 检查是否为最新模型
     *
     * @return 是否为最新模型
     */
    public boolean isLatest() {
        return tags != null && tags.contains("latest");
    }

    /**
     * 检查是否为推荐模型
     *
     * @return 是否为推荐模型
     */
    public boolean isRecommended() {
        return Boolean.TRUE.equals(recommended) ||
               (tags != null && tags.contains("recommended"));
    }

    /**
     * 计算输入成本（给定token数量）
     *
     * @param tokens token数量
     * @return 成本（美元）
     */
    public Double calculateInputCost(Integer tokens) {
        if (inputPrice == null || tokens == null) {
            return null;
        }
        return inputPrice * tokens / 1_000_000.0;
    }

    /**
     * 计算输出成本（给定token数量）
     *
     * @param tokens token数量
     * @return 成本（美元）
     */
    public Double calculateOutputCost(Integer tokens) {
        if (outputPrice == null || tokens == null) {
            return null;
        }
        return outputPrice * tokens / 1_000_000.0;
    }

    /**
     * 获取显示用的价格信息
     *
     * @return 价格字符串
     */
    public String getPriceDisplay() {
        if (inputPrice == null || outputPrice == null) {
            return "价格未知";
        }
        return String.format("输入: $%.2f/1M tokens, 输出: $%.2f/1M tokens", inputPrice, outputPrice);
    }

    /**
     * 获取模型简要描述
     *
     * @return 简要描述
     */
    public String getBriefDescription() {
        if (description != null && description.length() > 100) {
            return description.substring(0, 100) + "...";
        }
        return description;
    }
}