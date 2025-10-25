package com.smartcampus.ai.adapter;

import com.smartcampus.ai.dto.AiModelInfo;
import com.smartcampus.ai.entity.AiProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.*;

/**
 * DeepSeek AI适配器实现
 *
 * <p>BaSui我实现这个DeepSeek适配器，支持深度求索AI模型的调用。
 * DeepSeek的模型性价比很高，特别适合代码生成和数学推理，API完全兼容OpenAI！
 * 现在继承了抽象基类，代码更简洁了！
 *
 * <p>支持的模型：
 * <ul>
 *   <li>deepseek-chat - DeepSeek Chat通用对话模型</li>
 *   <li>deepseek-coder - DeepSeek Coder代码生成模型</li>
 * </ul>
 *
 * <p>支持的功能：
 * <ul>
 *   <li>强大的代码生成能力</li>
 *   <li>优秀的数学推理</li>
 *   <li>流式传输</li>
 *   <li>中文理解优秀</li>
 * </ul>
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Slf4j
@Component
public class DeepSeekAdapter extends AbstractAiAdapter {

    public DeepSeekAdapter(RestTemplate restTemplate, WebClient webClient, ObjectMapper objectMapper) {
        super(restTemplate, webClient, objectMapper);
    }

    @Override
    public List<AiModelInfo> getModels(AiProvider provider) throws Exception {
        if (!provider.isAvailable()) {
            throw new RuntimeException("DeepSeek服务商不可用");
        }

        // DeepSeek不提供公共的模型列表API，返回预定义的模型
        return getPredefinedModels(provider);
    }

    @Override
    public List<String> getSupportedProviderCodes() {
        return Arrays.asList("deepseek", "deepseek-ai");
    }

    @Override
    public String getAdapterName() {
        return "DeepSeek AI Adapter";
    }

    @Override
    public boolean supportsCapability(String capability) {
        return switch (capability) {
            case "text", "streaming", "code_generation", "reasoning" -> true;
            default -> false;
        };
    }

    @Override
    protected void setAuthenticationHeaders(HttpHeaders headers, AiProvider provider) {
        headers.setBearerAuth(getApiKey(provider));
    }
    
    @Override
    protected String getDefaultTestModel() {
        return "deepseek-chat";
    }

    /**
     * 获取API密钥
     */
    @Override
    protected String getApiKey(AiProvider provider) {
        // 这里应该从安全的配置中获取API密钥
        return System.getenv("DEEPSEEK_API_KEY");
    }

    /**
     * 获取预定义的模型列表
     */
    private List<AiModelInfo> getPredefinedModels(AiProvider provider) {
        List<AiModelInfo> models = new ArrayList<>();

        models.add(createModelInfo("deepseek-chat", "DeepSeek Chat", provider, 1));
        models.add(createModelInfo("deepseek-coder", "DeepSeek Coder", provider, 2));

        return models;
    }

    /**
     * 创建模型信息
     */
    private AiModelInfo createModelInfo(String modelId, String displayName, AiProvider provider, int sortOrder) {
        return AiModelInfo.builder()
            .id(modelId)
            .name(displayName)
            .providerCode(provider.getProviderCode())
            .providerName(provider.getProviderName())
            .type("text")
            .status("active")
            .createdTime(LocalDateTime.now())
            .updatedTime(LocalDateTime.now())
            .capabilities(getModelCapabilities(modelId))
            .contextLength(getModelContextLength(modelId))
            .maxOutputTokens(getModelMaxTokens(modelId))
            .inputPrice(getModelInputPrice(modelId))
            .outputPrice(getModelOutputPrice(modelId))
            .recommended(isRecommendedModel(modelId))
            .tags(getModelTags(modelId))
            .sortOrder(sortOrder)
            .description(getModelDescription(modelId))
            .trainingDataCutoff(getModelTrainingDataCutoff(modelId))
            .build();
    }

    /**
     * 获取模型功能
     */
    private List<String> getModelCapabilities(String modelId) {
        List<String> capabilities = new ArrayList<>();
        capabilities.add("text");
        capabilities.add("streaming");
        capabilities.add("reasoning");

        if (modelId.contains("coder")) {
            capabilities.add("code_generation");
        }

        return capabilities;
    }

    /**
     * 获取模型上下文长度
     */
    private Integer getModelContextLength(String modelId) {
        return switch (modelId) {
            case "deepseek-chat", "deepseek-coder" -> 4096;
            default -> 4096;
        };
    }

    /**
     * 获取模型最大输出token数
     */
    private Integer getModelMaxTokens(String modelId) {
        return switch (modelId) {
            case "deepseek-chat", "deepseek-coder" -> 4096;
            default -> 4096;
        };
    }

    /**
     * 获取模型输入价格
     */
    private Double getModelInputPrice(String modelId) {
        return switch (modelId) {
            case "deepseek-chat" -> 1.0;
            case "deepseek-coder" -> 1.0;
            default -> 1.0;
        };
    }

    /**
     * 获取模型输出价格
     */
    private Double getModelOutputPrice(String modelId) {
        return switch (modelId) {
            case "deepseek-chat" -> 2.0;
            case "deepseek-coder" -> 2.0;
            default -> 2.0;
        };
    }

    /**
     * 是否为推荐模型
     */
    private Boolean isRecommendedModel(String modelId) {
        return "deepseek-chat".equals(modelId);
    }

    /**
     * 获取模型标签
     */
    private List<String> getModelTags(String modelId) {
        List<String> tags = new ArrayList<>();
        if (isRecommendedModel(modelId)) {
            tags.add("recommended");
        }
        if (modelId.contains("coder")) {
            tags.add("code");
            tags.add("programming");
        }
        tags.add("cost_effective");
        return tags;
    }

    /**
     * 获取模型描述
     */
    private String getModelDescription(String modelId) {
        return switch (modelId) {
            case "deepseek-chat" -> "DeepSeek通用对话模型，性价比极高，适合日常对话和推理";
            case "deepseek-coder" -> "DeepSeek代码生成模型，支持多种编程语言，适合代码生成和解释";
            default -> "DeepSeek AI模型";
        };
    }

    /**
     * 获取模型训练数据截止日期
     */
    private String getModelTrainingDataCutoff(String modelId) {
        return "2024年初";
    }
}