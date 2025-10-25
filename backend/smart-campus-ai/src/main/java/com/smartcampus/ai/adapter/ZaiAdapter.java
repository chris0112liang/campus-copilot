package com.smartcampus.ai.adapter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.ai.dto.AiModelInfo;
import com.smartcampus.ai.dto.ChatMessage;
import com.smartcampus.ai.entity.AiProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.*;

/**
 * z.ai适配器实现
 *
 * <p>BaSui我实现这个z.ai适配器，支持z.ai模型的调用。
 * z.ai是国产AI服务商，API格式兼容OpenAI，性价比很高，适合预算有限的项目！
 *
 * <p>支持的模型：
 * <ul>
 *   <li>z-ai-default - z.ai默认模型</li>
 *   <li>z-ai-chat - z.ai对话模型</li>
 *   <li>z-ai-pro - z.ai专业版模型</li>
 * </ul>
 *
 * <p>支持的功能：
 * <ul>
 *   <li>中文对话优化</li>
 *   <li>流式传输</li>
 *   <li>成本控制</li>
 * </ul>
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ZaiAdapter implements AiAdapter {

    private final RestTemplate restTemplate;
    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    @Override
    public String chat(List<ChatMessage> messages, AiProvider provider, String model, Map<String, Object> options) throws Exception {
        if (!provider.isAvailable()) {
            throw new RuntimeException("z.ai服务商不可用");
        }

        long startTime = System.currentTimeMillis();
        try {
            // 构建请求头
            HttpHeaders headers = buildHeaders(provider);

            // 构建请求体
            Map<String, Object> requestBody = buildChatRequestBody(messages, model, options, false);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            // 发送请求
            log.info("调用z.ai聊天API: model={}, messageCount={}", model, messages.size());
            ResponseEntity<String> response = restTemplate.exchange(
                provider.getFullApiUrl(),
                HttpMethod.POST,
                entity,
                String.class
            );

            long responseTime = System.currentTimeMillis() - startTime;
            log.info("z.ai API调用成功: model={}, responseTime={}ms", model, responseTime);

            if (response.getStatusCode() == HttpStatus.OK) {
                return parseChatResponse(response.getBody());
            } else {
                throw new RuntimeException("z.ai API调用失败: " + response.getStatusCode());
            }
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            log.error("z.ai API调用异常: model={}, responseTime={}ms", model, responseTime, e);
            throw new RuntimeException("z.ai服务调用失败: " + formatErrorMessage(e));
        }
    }

    @Override
    public Flux<String> streamChat(List<ChatMessage> messages, AiProvider provider, String model, Map<String, Object> options) throws Exception {
        if (!provider.isAvailable()) {
            return Flux.error(new RuntimeException("z.ai服务商不可用"));
        }

        try {
            // 构建请求头
            HttpHeaders headers = buildHeaders(provider);

            // 构建请求体
            Map<String, Object> requestBody = buildChatRequestBody(messages, model, options, true);

            log.info("调用z.ai流式聊天API: model={}, messageCount={}", model, messages.size());

            return webClient.post()
                .uri(provider.getFullApiUrl())
                .headers(h -> h.setAll(headers.toSingleValueMap()))
                .bodyValue(requestBody)
                .retrieve()
                .onStatus(httpStatusCode -> httpStatusCode.isError(), response ->
                    response.bodyToMono(String.class)
                        .defaultIfEmpty("Unknown error")
                        .flatMap(body -> Mono.error(new RuntimeException("z.ai API错误: " + body))))
                .bodyToFlux(String.class)
                .filter(line -> line.startsWith("data: "))
                .map(line -> line.substring(6)) // 移除 "data: " 前缀
                .filter(data -> !data.equals("[DONE]"))
                .map(this::parseStreamData)
                .doOnError(e -> log.error("z.ai流式传输异常", e))
                .doOnComplete(() -> log.info("z.ai流式传输完成"));

        } catch (Exception e) {
            log.error("z.ai流式传输初始化失败", e);
            return Flux.error(new RuntimeException("z.ai流式传输失败: " + formatErrorMessage(e)));
        }
    }

    @Override
    public List<AiModelInfo> getModels(AiProvider provider) throws Exception {
        if (!provider.isAvailable()) {
            throw new RuntimeException("z.ai服务商不可用");
        }

        // z.ai不提供公共的模型列表API，返回预定义的模型
        return getPredefinedModels(provider);
    }

    @Override
    public Map<String, Object> testConnection(AiProvider provider) {
        Map<String, Object> result = new HashMap<>();

        try {
            if (!provider.isAvailable()) {
                result.put("success", false);
                result.put("error", "z.ai服务商不可用");
                return result;
            }

            // 尝试发送简单的测试消息
            ChatMessage testMessage = ChatMessage.builder()
                .role("user")
                .content("你好")
                .build();
            List<ChatMessage> testMessages = Arrays.asList(testMessage);

            String response = chat(testMessages, provider, "z-ai-default", new HashMap<>());

            result.put("success", true);
            result.put("providerCode", provider.getProviderCode());
            result.put("providerName", provider.getProviderName());
            result.put("message", "z.ai连接测试成功");
            result.put("testResponse", response.substring(0, Math.min(50, response.length())));

            log.info("z.ai连接测试成功");
            return result;

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", formatErrorMessage(e));
            result.put("providerCode", provider.getProviderCode());
            result.put("providerName", provider.getProviderName());

            log.error("z.ai连接测试失败", e);
            return result;
        }
    }

    @Override
    public List<String> getSupportedProviderCodes() {
        return Arrays.asList("zai", "z-ai");
    }

    @Override
    public String getAdapterName() {
        return "z.ai Adapter";
    }

    @Override
    public boolean supportsCapability(String capability) {
        return switch (capability) {
            case "text", "streaming" -> true;
            default -> false;
        };
    }

    /**
     * 构建请求头
     */
    private HttpHeaders buildHeaders(AiProvider provider) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(getApiKey(provider));

        // 添加自定义请求头
        if (provider.getHeadersJson() != null && !provider.getHeadersJson().trim().isEmpty()) {
            try {
                JsonNode headersNode = objectMapper.readTree(provider.getHeadersJson());
                headersNode.properties().forEach(entry -> {
                    headers.set(entry.getKey(), entry.getValue().asText());
                });
            } catch (Exception e) {
                log.warn("解析z.ai自定义请求头失败", e);
            }
        }

        headers.set("User-Agent", "SmartCampus-AI/1.0");
        return headers;
    }

    /**
     * 构建聊天请求体
     */
    private Map<String, Object> buildChatRequestBody(List<ChatMessage> messages, String model, Map<String, Object> options, boolean stream) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", convertMessages(messages));
        requestBody.put("stream", stream);

        // 添加可选参数
        if (options != null) {
            requestBody.putAll(options);
        }

        // 设置默认参数
        if (!requestBody.containsKey("max_tokens")) {
            requestBody.put("max_tokens", 1000);
        }
        if (!requestBody.containsKey("temperature")) {
            requestBody.put("temperature", 0.7);
        }
        if (!requestBody.containsKey("top_p")) {
            requestBody.put("top_p", 1.0);
        }

        return requestBody;
    }

    /**
     * 转换消息格式
     */
    private List<Map<String, String>> convertMessages(List<ChatMessage> messages) {
        List<Map<String, String>> converted = new ArrayList<>();
        for (ChatMessage message : messages) {
            Map<String, String> msg = new HashMap<>();
            msg.put("role", message.getRole());
            msg.put("content", message.getContent());
            converted.add(msg);
        }
        return converted;
    }

    /**
     * 解析聊天响应
     */
    private String parseChatResponse(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);
        JsonNode choices = root.get("choices");
        if (choices != null && choices.isArray() && choices.size() > 0) {
            JsonNode firstChoice = choices.get(0);
            JsonNode message = firstChoice.get("message");
            if (message != null) {
                JsonNode content = message.get("content");
                if (content != null) {
                    return content.asText();
                }
            }
        }
        throw new RuntimeException("无法解析z.ai聊天响应");
    }

    /**
     * 解析流式数据
     */
    private String parseStreamData(String data) {
        try {
            JsonNode root = objectMapper.readTree(data);
            JsonNode choices = root.get("choices");
            if (choices != null && choices.isArray() && choices.size() > 0) {
                JsonNode firstChoice = choices.get(0);
                JsonNode delta = firstChoice.get("delta");
                if (delta != null) {
                    JsonNode content = delta.get("content");
                    if (content != null && !content.isNull()) {
                        return content.asText();
                    }
                }
            }
            return "";
        } catch (Exception e) {
            log.error("Error parsing z.ai stream data: {}", data, e);
            throw new RuntimeException("Error parsing z.ai stream data", e);
        }
    }

    /**
     * 获取预定义的模型列表
     */
    private List<AiModelInfo> getPredefinedModels(AiProvider provider) {
        List<AiModelInfo> models = new ArrayList<>();

        models.add(createModelInfo("z-ai-default", "z.ai Default", provider, 1));
        models.add(createModelInfo("z-ai-chat", "z.ai Chat", provider, 2));
        models.add(createModelInfo("z-ai-pro", "z.ai Pro", provider, 3));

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
     * 获取API密钥
     */
    private String getApiKey(AiProvider provider) {
        // 这里应该从安全的配置中获取API密钥
        return System.getenv("ZAI_API_KEY");
    }

    /**
     * 获取模型功能
     */
    private List<String> getModelCapabilities(String modelId) {
        List<String> capabilities = new ArrayList<>();
        capabilities.add("text");
        capabilities.add("streaming");

        if (modelId.contains("pro")) {
            capabilities.add("reasoning");
        }

        return capabilities;
    }

    /**
     * 获取模型上下文长度
     */
    private Integer getModelContextLength(String modelId) {
        return switch (modelId) {
            case "z-ai-pro" -> 8192;
            case "z-ai-chat" -> 4096;
            case "z-ai-default" -> 4096;
            default -> 4096;
        };
    }

    /**
     * 获取模型最大输出token数
     */
    private Integer getModelMaxTokens(String modelId) {
        return switch (modelId) {
            case "z-ai-pro" -> 2048;
            case "z-ai-chat" -> 1024;
            case "z-ai-default" -> 1024;
            default -> 1024;
        };
    }

    /**
     * 获取模型输入价格
     */
    private Double getModelInputPrice(String modelId) {
        return switch (modelId) {
            case "z-ai-pro" -> 2.0;
            case "z-ai-chat" -> 1.0;
            case "z-ai-default" -> 0.5;
            default -> 1.0;
        };
    }

    /**
     * 获取模型输出价格
     */
    private Double getModelOutputPrice(String modelId) {
        return switch (modelId) {
            case "z-ai-pro" -> 4.0;
            case "z-ai-chat" -> 2.0;
            case "z-ai-default" -> 1.0;
            default -> 2.0;
        };
    }

    /**
     * 是否为推荐模型
     */
    private Boolean isRecommendedModel(String modelId) {
        return "z-ai-chat".equals(modelId);
    }

    /**
     * 获取模型标签
     */
    private List<String> getModelTags(String modelId) {
        List<String> tags = new ArrayList<>();
        if (isRecommendedModel(modelId)) {
            tags.add("recommended");
        }
        if (modelId.contains("pro")) {
            tags.add("high_performance");
        }
        tags.add("cost_effective");
        tags.add("chinese_optimized");
        return tags;
    }

    /**
     * 获取模型描述
     */
    private String getModelDescription(String modelId) {
        return switch (modelId) {
            case "z-ai-default" -> "z.ai默认模型，适合基础对话任务，性价比高";
            case "z-ai-chat" -> "z.ai对话模型，专为中文对话优化";
            case "z-ai-pro" -> "z.ai专业版模型，支持更复杂的推理任务";
            default -> "z.ai AI模型";
        };
    }

    /**
     * 获取模型训练数据截止日期
     */
    private String getModelTrainingDataCutoff(String modelId) {
        return "2024年初";
    }
}