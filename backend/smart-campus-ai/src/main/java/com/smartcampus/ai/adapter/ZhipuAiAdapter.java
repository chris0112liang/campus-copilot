package com.smartcampus.ai.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.ai.dto.AiModelInfo;
import com.smartcampus.ai.entity.AiProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 智谱AI ChatGLM适配器实现
 *
 * <p>BaSui我实现这个智谱AI适配器，支持ChatGLM系列模型的调用。
 * 智谱AI的模型对中文支持特别好，而且API格式基本上兼容OpenAI，很好用！
 * 现在继承了抽象基类，代码更简洁了！
 *
 * <p>支持的模型：
 * <ul>
 *   <li>glm-4 - ChatGLM-4，最新一代模型</li>
 *   <li>glm-4v - ChatGLM-4V，视觉模型</li>
 *   <li>glm-3-turbo - ChatGLM-3 Turbo</li>
 *   <li>glm-3 - ChatGLM-3 基础版</li>
 *   <li>chatglm3-6b - ChatGLM3-6B 开源版</li>
 * </ul>
 *
 * <p>支持的功能：
 * <ul>
 *   <li>优秀的中文理解</li>
 *   <li>流式传输</li>
 *   <li>函数调用</li>
 *   <li>视觉理解 (glm-4v)</li>
 * </ul>
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Slf4j
@Component
public class ZhipuAiAdapter extends AbstractAiAdapter {

    public ZhipuAiAdapter(RestTemplate restTemplate, WebClient webClient, ObjectMapper objectMapper) {
        super(restTemplate, webClient, objectMapper);
    }

    @Override
    public List<AiModelInfo> getModels(AiProvider provider) throws Exception {
        if (!provider.isAvailable()) {
            throw new RuntimeException("智谱AI服务商不可用");
        }

        // 智谱AI不提供公共的模型列表API，返回预定义的模型
        return getPredefinedModels(provider);
    }

    @Override
    public List<String> getSupportedProviderCodes() {
        return Arrays.asList("zhipuai", "chatglm", "glm");
    }

    @Override
    public String getAdapterName() {
        return "智谱AI ChatGLM Adapter";
    }

    @Override
    public boolean supportsCapability(String capability) {
        return switch (capability) {
            case "text", "streaming", "function_call", "vision" -> true;
            default -> false;
        };
    }

    @Override
    protected void setAuthenticationHeaders(HttpHeaders headers, AiProvider provider) {
        headers.setBearerAuth(getApiKey(provider));
    }
    
    @Override
    protected String getDefaultTestModel() {
        return "glm-4";
    }

    /**
     * 获取API密钥
     */
    @Override
    protected String getApiKey(AiProvider provider) {
        // 这里应该从安全的配置中获取API密钥
        return System.getenv("ZHIPUAI_API_KEY");
    }

    /**
     * 获取预定义的模型列表
     */
    private List<AiModelInfo> getPredefinedModels(AiProvider provider) {
        List<AiModelInfo> models = new ArrayList<>();

        // ChatGLM-4最新系列 (2024年最新)
        models.add(createModelInfo("glm-4.6", "GLM-4.6", provider, 1));
        models.add(createModelInfo("glm-4.5", "GLM-4.5", provider, 2));
        models.add(createModelInfo("glm-4.05", "GLM-4.05", provider, 3));
        models.add(createModelInfo("glm-4", "GLM-4", provider, 4));
        models.add(createModelInfo("glm-4v", "GLM-4V", provider, 5));
        models.add(createModelInfo("glm-4-air", "GLM-4 Air", provider, 6));
        models.add(createModelInfo("glm-4-airx", "GLM-4 AirX", provider, 7));

        // ChatGLM-3系列
        models.add(createModelInfo("glm-3-turbo", "GLM-3 Turbo", provider, 8));
        models.add(createModelInfo("glm-3", "GLM-3", provider, 9));
        models.add(createModelInfo("chatglm3-6b", "ChatGLM3-6B", provider, 10));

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
            .type(modelId.contains("v") ? "multimodal" : "text")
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
        capabilities.add("function_call");

        if (modelId.contains("v")) {
            capabilities.add("vision");
        }

        if (modelId.startsWith("glm-4")) {
            capabilities.add("code_generation");
            capabilities.add("reasoning");
        }

        return capabilities;
    }

    /**
     * 获取模型上下文长度
     */
    private Integer getModelContextLength(String modelId) {
        return switch (modelId) {
            case "glm-4.6", "glm-4.5", "glm-4.05", "glm-4", "glm-4v" -> 128000;
            case "glm-4-air", "glm-4-airx" -> 128000;
            case "glm-3-turbo" -> 128000;
            case "glm-3" -> 8192;
            case "chatglm3-6b" -> 8192;
            default -> 8192;
        };
    }

    /**
     * 获取模型最大输出token数
     */
    private Integer getModelMaxTokens(String modelId) {
        return switch (modelId) {
            case "glm-4.6", "glm-4.5", "glm-4.05", "glm-4", "glm-4v" -> 4096;
            case "glm-4-air", "glm-4-airx" -> 4096;
            case "glm-3-turbo" -> 4096;
            case "glm-3" -> 2048;
            case "chatglm3-6b" -> 2048;
            default -> 2048;
        };
    }

    /**
     * 获取模型输入价格
     */
    private Double getModelInputPrice(String modelId) {
        return switch (modelId) {
            case "glm-4.6" -> 12.0;
            case "glm-4.5" -> 11.0;
            case "glm-4.05" -> 10.5;
            case "glm-4", "glm-4v" -> 10.0;
            case "glm-4-air" -> 5.0;
            case "glm-4-airx" -> 7.0;
            case "glm-3-turbo" -> 5.0;
            case "glm-3" -> 1.0;
            case "chatglm3-6b" -> 0.5;
            default -> 1.0;
        };
    }

    /**
     * 获取模型输出价格
     */
    private Double getModelOutputPrice(String modelId) {
        return switch (modelId) {
            case "glm-4.6" -> 12.0;
            case "glm-4.5" -> 11.0;
            case "glm-4.05" -> 10.5;
            case "glm-4", "glm-4v" -> 10.0;
            case "glm-4-air" -> 5.0;
            case "glm-4-airx" -> 7.0;
            case "glm-3-turbo" -> 5.0;
            case "glm-3" -> 1.0;
            case "chatglm3-6b" -> 0.5;
            default -> 1.0;
        };
    }

    /**
     * 是否为推荐模型
     */
    private Boolean isRecommendedModel(String modelId) {
        return switch (modelId) {
            case "glm-4.6", "glm-4.5", "glm-3-turbo" -> true;
            default -> false;
        };
    }

    /**
     * 获取模型标签
     */
    private List<String> getModelTags(String modelId) {
        List<String> tags = new ArrayList<>();
        if (modelId.startsWith("glm-4.6") || modelId.startsWith("glm-4.5") || modelId.startsWith("glm-4.05")) {
            tags.add("latest");
            tags.add("high_performance");
        } else if (modelId.startsWith("glm-4")) {
            tags.add("latest");
            tags.add("high_performance");
        }
        if (modelId.contains("v")) {
            tags.add("multimodal");
        }
        if (modelId.contains("air")) {
            tags.add("lightweight");
            tags.add("cost_effective");
        }
        if (isRecommendedModel(modelId)) {
            tags.add("recommended");
        }
        if (modelId.contains("turbo")) {
            tags.add("fast");
        }
        if (modelId.contains("6b")) {
            tags.add("open_source");
        }
        return tags;
    }

    /**
     * 获取模型描述
     */
    private String getModelDescription(String modelId) {
        return switch (modelId) {
            case "glm-4.6" -> "GLM-4.6，智谱AI最新旗舰模型，支持强大的中文理解和推理能力，性能全面升级";
            case "glm-4.5" -> "GLM-4.5，智谱AI高性能模型，在复杂推理任务上表现卓越";
            case "glm-4.05" -> "GLM-4.05，GLM-4系列的增强版本，性能和稳定性进一步提升";
            case "glm-4" -> "GLM-4，智谱AI新一代大模型，支持强大的中文理解和推理能力";
            case "glm-4v" -> "GLM-4V，智谱AI多模态大模型，支持文本和图像理解";
            case "glm-4-air" -> "GLM-4 Air，轻量级GLM-4模型，成本更低，响应更快";
            case "glm-4-airx" -> "GLM-4 AirX，增强版轻量模型，平衡性能和成本";
            case "glm-3-turbo" -> "GLM-3 Turbo，平衡性能和成本的优秀模型";
            case "glm-3" -> "GLM-3基础版，稳定可靠的文本生成模型";
            case "chatglm3-6b" -> "ChatGLM3-6B开源模型，轻量级部署";
            default -> "智谱AI ChatGLM系列模型";
        };
    }

    /**
     * 获取模型训练数据截止日期
     */
    private String getModelTrainingDataCutoff(String modelId) {
        return switch (modelId) {
            case "glm-4.6", "glm-4.5", "glm-4.05" -> "2024年10月";
            case "glm-4", "glm-4v", "glm-4-air", "glm-4-airx" -> "2024年5月";
            case "glm-3-turbo", "glm-3", "chatglm3-6b" -> "2023年10月";
            default -> "未知";
        };
    }
}