package com.smartcampus.ai.adapter;

import com.fasterxml.jackson.databind.JsonNode;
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
 * OpenAI AI适配器实现
 *
 * <p>BaSui我实现这个OpenAI适配器，支持GPT系列模型的调用。
 * OpenAI的API最规范，其他厂商基本上都兼容它的格式，所以这个适配器可以作为参考模板！
 * 现在继承了抽象基类，代码更简洁了！
 *
 * <p>支持的模型：
 * <ul>
 *   <li>gpt-4 - GPT-4系列模型</li>
 *   <li>gpt-3.5-turbo - GPT-3.5系列模型</li>
 *   <li>text-davinci-003 - 文本补全模型</li>
 * </ul>
 *
 * <p>支持的功能：
 * <ul>
 *   <li>多轮对话</li>
 *   <li>流式传输</li>
 *   <li>函数调用</li>
 *   <li>JSON模式</li>
 * </ul>
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Slf4j
@Component
public class OpenAiAdapter extends AbstractAiAdapter {

    private final com.smartcampus.ai.service.AiConfigService aiConfigService;

    public OpenAiAdapter(RestTemplate restTemplate, WebClient webClient, ObjectMapper objectMapper,
                        com.smartcampus.ai.service.AiConfigService aiConfigService) {
        super(restTemplate, webClient, objectMapper);
        this.aiConfigService = aiConfigService;
    }

    @Override
    public List<AiModelInfo> getModels(AiProvider provider) throws Exception {
        if (!provider.isAvailable()) {
            throw new RuntimeException("OpenAI服务商不可用");
        }

        try {
            // 构建请求头
            HttpHeaders headers = buildHeaders(provider);
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            // 发送请求获取模型列表
            log.info("获取OpenAI模型列表");
            ResponseEntity<String> response = restTemplate.exchange(
                provider.getFullModelsUrl(),
                HttpMethod.GET,
                entity,
                String.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                return parseModelsResponse(response.getBody(), provider);
            } else {
                throw new RuntimeException("获取OpenAI模型列表失败: " + response.getStatusCode());
            }
        } catch (Exception e) {
            log.error("获取OpenAI模型列表失败", e);
            throw new RuntimeException("获取OpenAI模型列表失败: " + formatErrorMessage(e));
        }
    }

    @Override
    public List<String> getSupportedProviderCodes() {
        return Arrays.asList("openai", "gpt");
    }

    @Override
    public String getAdapterName() {
        return "OpenAI Adapter";
    }

    @Override
    public boolean supportsCapability(String capability) {
        return switch (capability) {
            case "text", "streaming", "function_call", "json_mode", "vision" -> true;
            default -> false;
        };
    }

    @Override
    protected void setAuthenticationHeaders(HttpHeaders headers, AiProvider provider) {
        headers.setBearerAuth(getApiKey(provider));
    }
    
    @Override
    protected String getDefaultTestModel() {
        return "gpt-3.5-turbo";
    }

    /**
     * 获取API密钥
     */
    @Override
    protected String getApiKey(AiProvider provider) {
        try {
            // 从配置服务获取API密钥
            String apiKey = aiConfigService.getConfig(provider.getProviderCode() + "_api_key");
            if (apiKey != null && !apiKey.trim().isEmpty()) {
                return apiKey;
            }

            // 备用方案：从环境变量获取
            String envKey = System.getenv("OPENAI_API_KEY");
            if (envKey != null && !envKey.trim().isEmpty()) {
                return envKey;
            }

            throw new RuntimeException("未找到OpenAI API密钥配置，请在配置中设置 " + provider.getProviderCode() + "_api_key");
        } catch (Exception e) {
            log.error("获取OpenAI API密钥失败", e);
            throw new RuntimeException("获取OpenAI API密钥失败: " + e.getMessage());
        }
    }

    /**
     * 解析模型列表响应
     */
    private List<AiModelInfo> parseModelsResponse(String responseBody, AiProvider provider) throws Exception {
        List<AiModelInfo> models = new ArrayList<>();
        JsonNode root = objectMapper.readTree(responseBody);
        JsonNode data = root.get("data");

        if (data != null && data.isArray()) {
            for (JsonNode modelNode : data) {
                String modelId = modelNode.get("id").asText();
                AiModelInfo modelInfo = AiModelInfo.builder()
                    .id(modelId)
                    .name(getModelDisplayName(modelId))
                    .providerCode(provider.getProviderCode())
                    .providerName(provider.getProviderName())
                    .type("text")
                    .status(getModelStatus(modelId))
                    .createdTime(LocalDateTime.now())
                    .updatedTime(LocalDateTime.now())
                    .capabilities(getModelCapabilities(modelId))
                    .contextLength(getModelContextLength(modelId))
                    .maxOutputTokens(getModelMaxTokens(modelId))
                    .inputPrice(getModelInputPrice(modelId))
                    .outputPrice(getModelOutputPrice(modelId))
                    .recommended(isRecommendedModel(modelId))
                    .tags(getModelTags(modelId))
                    .sortOrder(getModelSortOrder(modelId))
                    .build();
                models.add(modelInfo);
            }
        }

        // 按排序权重排序
        models.sort(Comparator.comparingInt(m -> m.getSortOrder() != null ? m.getSortOrder() : 999));

        return models;
    }

    /**
     * 获取模型显示名称
     */
    private String getModelDisplayName(String modelId) {
        return switch (modelId) {
            case "gpt-4" -> "GPT-4";
            case "gpt-4-turbo" -> "GPT-4 Turbo";
            case "gpt-4-turbo-preview" -> "GPT-4 Turbo Preview";
            case "gpt-3.5-turbo" -> "GPT-3.5 Turbo";
            case "gpt-3.5-turbo-16k" -> "GPT-3.5 Turbo 16K";
            default -> modelId.replace("-", " ").replace("_", " ");
        };
    }

    /**
     * 获取模型状态
     */
    private String getModelStatus(String modelId) {
        // 根据模型ID返回状态
        if (modelId.contains("preview")) {
            return "preview";
        } else if (modelId.startsWith("gpt-4")) {
            return "active";
        } else if (modelId.startsWith("gpt-3.5")) {
            return "active";
        }
        return "active";
    }

    /**
     * 获取模型功能
     */
    private List<String> getModelCapabilities(String modelId) {
        List<String> capabilities = new ArrayList<>();
        capabilities.add("text");
        capabilities.add("streaming");

        if (modelId.startsWith("gpt-4")) {
            capabilities.add("function_call");
            capabilities.add("json_mode");
        }

        if (modelId.contains("vision")) {
            capabilities.add("vision");
        }

        return capabilities;
    }

    /**
     * 获取模型上下文长度
     */
    private Integer getModelContextLength(String modelId) {
        return switch (modelId) {
            case "gpt-4-turbo", "gpt-4-turbo-preview" -> 128000;
            case "gpt-4" -> 8192;
            case "gpt-3.5-turbo-16k" -> 16385;
            case "gpt-3.5-turbo" -> 4096;
            default -> 4096;
        };
    }

    /**
     * 获取模型最大输出token数
     */
    private Integer getModelMaxTokens(String modelId) {
        return switch (modelId) {
            case "gpt-4-turbo", "gpt-4-turbo-preview" -> 4096;
            case "gpt-4" -> 4096;
            case "gpt-3.5-turbo-16k" -> 4096;
            case "gpt-3.5-turbo" -> 4096;
            default -> 4096;
        };
    }

    /**
     * 获取模型输入价格
     */
    private Double getModelInputPrice(String modelId) {
        return switch (modelId) {
            case "gpt-4-turbo", "gpt-4-turbo-preview" -> 10.0;
            case "gpt-4" -> 30.0;
            case "gpt-3.5-turbo-16k" -> 3.0;
            case "gpt-3.5-turbo" -> 1.0;
            default -> 1.0;
        };
    }

    /**
     * 获取模型输出价格
     */
    private Double getModelOutputPrice(String modelId) {
        return switch (modelId) {
            case "gpt-4-turbo", "gpt-4-turbo-preview" -> 30.0;
            case "gpt-4" -> 60.0;
            case "gpt-3.5-turbo-16k" -> 6.0;
            case "gpt-3.5-turbo" -> 2.0;
            default -> 2.0;
        };
    }

    /**
     * 是否为推荐模型
     */
    private Boolean isRecommendedModel(String modelId) {
        return switch (modelId) {
            case "gpt-4-turbo", "gpt-3.5-turbo" -> true;
            default -> false;
        };
    }

    /**
     * 获取模型标签
     */
    private List<String> getModelTags(String modelId) {
        List<String> tags = new ArrayList<>();
        if (modelId.contains("turbo")) {
            tags.add("latest");
        }
        if (isRecommendedModel(modelId)) {
            tags.add("recommended");
        }
        return tags;
    }

    /**
     * 获取模型排序权重
     */
    private Integer getModelSortOrder(String modelId) {
        return switch (modelId) {
            case "gpt-4-turbo" -> 1;
            case "gpt-4" -> 2;
            case "gpt-3.5-turbo" -> 3;
            case "gpt-3.5-turbo-16k" -> 4;
            default -> 999;
        };
    }
}