package com.smartcampus.ai.adapter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.ai.dto.AiModelInfo;
import com.smartcampus.ai.dto.ChatMessage;
import com.smartcampus.ai.entity.AiProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Anthropic Claude AI适配器实现
 *
 * <p>BaSui我实现这个Anthropic适配器，支持Claude系列模型的调用。
 * Claude模型在长文本处理方面很牛逼，而且对中文支持也不错，是GPT的强力竞争者！
 * 现在继承了抽象基类，代码更简洁了！
 *
 * <p>支持的模型：
 * <ul>
 *   <li>claude-3-opus-20240229 - Claude 3 Opus (最强)</li>
 *   <li>claude-3-sonnet-20240229 - Claude 3 Sonnet (平衡)</li>
 *   <li>claude-3-haiku-20240307 - Claude 3 Haiku (快速)</li>
 *   <li>claude-2.1, claude-2.0 - Claude 2系列</li>
 * </ul>
 *
 * <p>支持的功能：
 * <ul>
 *   <li>超长上下文 (200K tokens)</li>
 *   <li>流式传输</li>
 *   <li>多模态 (Claude 3)</li>
 *   <li>工具调用</li>
 * </ul>
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Slf4j
@Component
public class AnthropicAdapter extends AbstractAiAdapter {

    public AnthropicAdapter(RestTemplate restTemplate, WebClient webClient, ObjectMapper objectMapper) {
        super(restTemplate, webClient, objectMapper);
    }

    @Override
    public List<AiModelInfo> getModels(AiProvider provider) throws Exception {
        if (!provider.isAvailable()) {
            throw new RuntimeException("Anthropic服务商不可用");
        }

        // Anthropic不提供动态模型列表API，返回预定义的模型
        return getPredefinedModels(provider);
    }

    @Override
    public List<String> getSupportedProviderCodes() {
        return Arrays.asList("anthropic", "claude");
    }

    @Override
    public String getAdapterName() {
        return "Anthropic Claude Adapter";
    }

    @Override
    public boolean supportsCapability(String capability) {
        return switch (capability) {
            case "text", "streaming", "tool_use", "vision" -> true;
            default -> false;
        };
    }

    @Override
    protected void setAuthenticationHeaders(HttpHeaders headers, AiProvider provider) {
        headers.set("x-api-key", getApiKey(provider));
        headers.set("anthropic-version", "2023-06-01");
    }
    
    @Override
    protected String getDefaultTestModel() {
        return "claude-3-haiku-20240307";
    }

    /**
     * 获取API密钥
     */
    @Override
    protected String getApiKey(AiProvider provider) {
        // 这里应该从安全的配置中获取API密钥
        return System.getenv("ANTHROPIC_API_KEY");
    }

    /**
     * 重写构建请求体方法，因为Anthropic的API格式有差异
     */
    @Override
    protected Map<String, Object> buildChatRequestBody(List<ChatMessage> messages, String model, Map<String, Object> options, boolean stream) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", convertMessages(messages));
        requestBody.put("max_tokens", 1000);
        requestBody.put("stream", stream);

        // 添加可选参数
        if (options != null) {
            requestBody.putAll(options);
        }

        // 设置默认参数
        if (!requestBody.containsKey("temperature")) {
            requestBody.put("temperature", 0.7);
        }
        if (!requestBody.containsKey("top_p")) {
            requestBody.put("top_p", 1.0);
        }
        if (!requestBody.containsKey("top_k")) {
            requestBody.put("top_k", -1);
        }

        return requestBody;
    }

    /**
     * 重写转换消息格式，因为Claude支持复杂的内容结构
     */
    @Override
    protected List<Map<String, Object>> convertMessages(List<ChatMessage> messages) {
        List<Map<String, Object>> converted = new ArrayList<>();
        for (ChatMessage message : messages) {
            Map<String, Object> msg = new HashMap<>();
            msg.put("role", message.getRole());

            // Claude支持复杂的内容结构
            List<Map<String, String>> content = new ArrayList<>();
            content.add(Map.of("type", "text", "text", message.getContent()));
            msg.put("content", content);

            converted.add(msg);
        }
        return converted;
    }

    /**
     * 重写解析聊天响应，因为Anthropic的响应格式不同
     */
    @Override
    protected String parseChatResponse(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);
        JsonNode content = root.get("content");
        if (content != null && content.isArray() && content.size() > 0) {
            JsonNode firstContent = content.get(0);
            JsonNode text = firstContent.get("text");
            if (text != null) {
                return text.asText();
            }
        }
        throw new RuntimeException("无法解析Anthropic聊天响应");
    }

    /**
     * 重写解析流式数据，因为Anthropic的流式格式不同
     */
    @Override
    protected String parseStreamData(String data) {
        try {
            JsonNode root = objectMapper.readTree(data);
            JsonNode type = root.get("type");

            if (type != null && "content_block_delta".equals(type.asText())) {
                JsonNode delta = root.get("delta");
                if (delta != null) {
                    JsonNode text = delta.get("text");
                    if (text != null) {
                        return text.asText();
                    }
                }
            }
            return "";
        } catch (Exception e) {
            log.error("Error parsing Anthropic stream data: {}", data, e);
            // 在流中传播错误
            throw new RuntimeException("Error parsing Anthropic stream data", e);
        }
    }

    /**
     * 获取预定义的模型列表
     */
    private List<AiModelInfo> getPredefinedModels(AiProvider provider) {
        List<AiModelInfo> models = new ArrayList<>();

        // Claude 3.5系列 (2024年最新)
        models.add(createModelInfo("claude-3-5-sonnet-20241022", "Claude 3.5 Sonnet (Latest)", provider, 1));
        models.add(createModelInfo("claude-3-5-sonnet-20240620", "Claude 3.5 Sonnet", provider, 2));
        models.add(createModelInfo("claude-3-5-haiku-20241022", "Claude 3.5 Haiku", provider, 3));

        // Claude 3系列
        models.add(createModelInfo("claude-3-opus-20240229", "Claude 3 Opus", provider, 4));
        models.add(createModelInfo("claude-3-sonnet-20240229", "Claude 3 Sonnet", provider, 5));
        models.add(createModelInfo("claude-3-haiku-20240307", "Claude 3 Haiku", provider, 6));

        // Claude 2系列
        models.add(createModelInfo("claude-2.1", "Claude 2.1", provider, 7));
        models.add(createModelInfo("claude-2.0", "Claude 2.0", provider, 8));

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

        if (modelId.startsWith("claude-3")) {
            capabilities.add("vision");
            capabilities.add("tool_use");
        }

        return capabilities;
    }

    /**
     * 获取模型上下文长度
     */
    private Integer getModelContextLength(String modelId) {
        return switch (modelId) {
            case "claude-3-5-sonnet-20241022", "claude-3-5-sonnet-20240620", "claude-3-5-haiku-20241022" -> 200000;
            case "claude-3-opus-20240229", "claude-3-sonnet-20240229", "claude-3-haiku-20240307" -> 200000;
            case "claude-2.1" -> 200000;
            case "claude-2.0" -> 100000;
            default -> 100000;
        };
    }

    /**
     * 获取模型最大输出token数
     */
    private Integer getModelMaxTokens(String modelId) {
        return switch (modelId) {
            case "claude-3-opus-20240229" -> 4096;
            case "claude-3-sonnet-20240229" -> 4096;
            case "claude-3-haiku-20240307" -> 4096;
            case "claude-2.1", "claude-2.0" -> 4096;
            default -> 4096;
        };
    }

    /**
     * 获取模型输入价格
     */
    private Double getModelInputPrice(String modelId) {
        return switch (modelId) {
            case "claude-3-opus-20240229" -> 15.0;
            case "claude-3-sonnet-20240229" -> 3.0;
            case "claude-3-haiku-20240307" -> 0.25;
            case "claude-2.1" -> 8.0;
            case "claude-2.0" -> 8.0;
            default -> 8.0;
        };
    }

    /**
     * 获取模型输出价格
     */
    private Double getModelOutputPrice(String modelId) {
        return switch (modelId) {
            case "claude-3-opus-20240229" -> 75.0;
            case "claude-3-sonnet-20240229" -> 15.0;
            case "claude-3-haiku-20240307" -> 1.25;
            case "claude-2.1" -> 24.0;
            case "claude-2.0" -> 24.0;
            default -> 24.0;
        };
    }

    /**
     * 是否为推荐模型
     */
    private Boolean isRecommendedModel(String modelId) {
        return switch (modelId) {
            case "claude-3-sonnet-20240229", "claude-3-haiku-20240307" -> true;
            default -> false;
        };
    }

    /**
     * 获取模型标签
     */
    private List<String> getModelTags(String modelId) {
        List<String> tags = new ArrayList<>();
        if (modelId.startsWith("claude-3")) {
            tags.add("latest");
            tags.add("multimodal");
        }
        if (isRecommendedModel(modelId)) {
            tags.add("recommended");
        }
        if (modelId.contains("opus")) {
            tags.add("high_performance");
        } else if (modelId.contains("haiku")) {
            tags.add("fast");
        }
        return tags;
    }

    /**
     * 获取模型描述
     */
    private String getModelDescription(String modelId) {
        return switch (modelId) {
            case "claude-3-opus-20240229" -> "Claude 3系列最强大的模型，适用于复杂任务";
            case "claude-3-sonnet-20240229" -> "Claude 3系列平衡型模型，适用于大多数任务";
            case "claude-3-haiku-20240307" -> "Claude 3系列快速模型，适用于实时响应";
            case "claude-2.1" -> "Claude 2.1模型，支持长文本处理";
            case "claude-2.0" -> "Claude 2.0模型，性能稳定";
            default -> "Claude系列AI模型";
        };
    }

    /**
     * 获取模型训练数据截止日期
     */
    private String getModelTrainingDataCutoff(String modelId) {
        return switch (modelId) {
            case "claude-3-opus-20240229", "claude-3-sonnet-20240229", "claude-3-haiku-20240307" -> "2024年初";
            case "claude-2.1", "claude-2.0" -> "2023年初";
            default -> "未知";
        };
    }
}