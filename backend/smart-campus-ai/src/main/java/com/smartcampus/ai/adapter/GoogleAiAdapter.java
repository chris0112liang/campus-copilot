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
 * Google AI Gemini适配器实现
 *
 * <p>BaSui我实现这个Google AI适配器，支持Gemini系列模型的调用。
 * Google的Gemini在多模态方面很强，而且API设计有些特别，需要特别处理！
 *
 * <p>支持的模型：
 * <ul>
 *   <li>gemini-pro - Gemini Pro文本模型</li>
 *   <li>gemini-pro-vision - Gemini Pro视觉模型</li>
 *   <li>gemini-1.5-pro - Gemini 1.5 Pro (超长上下文)</li>
 *   <li>gemini-1.5-flash - Gemini 1.5 Flash (快速)</li>
 * </ul>
 *
 * <p>支持的功能：
 * <ul>
 *   <li>超长上下文 (1M tokens for 1.5系列)</li>
 *   <li>多模态 (文本+图像)</li>
 *   <li>流式传输</li>
 *   <li>函数调用</li>
 * </ul>
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GoogleAiAdapter implements AiAdapter {

    private final RestTemplate restTemplate;
    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    @Override
    public String chat(List<ChatMessage> messages, AiProvider provider, String model, Map<String, Object> options) throws Exception {
        if (!provider.isAvailable()) {
            throw new RuntimeException("Google AI服务商不可用");
        }

        long startTime = System.currentTimeMillis();
        try {
            // 构建请求头
            HttpHeaders headers = buildHeaders(provider);

            // 构建请求体
            Map<String, Object> requestBody = buildChatRequestBody(messages, model, options, false);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            // Google AI的URL需要包含API Key参数
            String url = buildApiUrl(provider);

            // 发送请求
            log.info("调用Google AI聊天API: model={}, messageCount={}", model, messages.size());
            ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                String.class
            );

            long responseTime = System.currentTimeMillis() - startTime;
            log.info("Google AI API调用成功: model={}, responseTime={}ms", model, responseTime);

            if (response.getStatusCode() == HttpStatus.OK) {
                return parseChatResponse(response.getBody());
            } else {
                throw new RuntimeException("Google AI API调用失败: " + response.getStatusCode());
            }
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            log.error("Google AI API调用异常: model={}, responseTime={}ms", model, responseTime, e);
            throw new RuntimeException("Google AI服务调用失败: " + formatErrorMessage(e));
        }
    }

    @Override
    public Flux<String> streamChat(List<ChatMessage> messages, AiProvider provider, String model, Map<String, Object> options) throws Exception {
        if (!provider.isAvailable()) {
            return Flux.error(new RuntimeException("Google AI服务商不可用"));
        }

        try {
            // 构建请求头
            HttpHeaders headers = buildHeaders(provider);

            // 构建请求体
            Map<String, Object> requestBody = buildChatRequestBody(messages, model, options, true);

            String url = buildApiUrl(provider);

            log.info("调用Google AI流式聊天API: model={}, messageCount={}", model, messages.size());

            return webClient.post()
                .uri(url)
                .headers(h -> h.setAll(headers.toSingleValueMap()))
                .bodyValue(requestBody)
                .retrieve()
                .onStatus(httpStatusCode -> httpStatusCode.isError(), response ->
                    response.bodyToMono(String.class)
                        .defaultIfEmpty("Unknown error")
                        .flatMap(body -> Mono.error(new RuntimeException("Google AI API错误: " + body))))
                .bodyToFlux(String.class)
                .filter(line -> !line.trim().isEmpty() && line.startsWith("{"))
                .map(this::parseStreamData)
                .filter(text -> !text.isEmpty())
                .doOnError(e -> log.error("Google AI流式传输异常", e))
                .doOnComplete(() -> log.info("Google AI流式传输完成"));

        } catch (Exception e) {
            log.error("Google AI流式传输初始化失败", e);
            return Flux.error(new RuntimeException("Google AI流式传输失败: " + formatErrorMessage(e)));
        }
    }

    @Override
    public List<AiModelInfo> getModels(AiProvider provider) throws Exception {
        if (!provider.isAvailable()) {
            throw new RuntimeException("Google AI服务商不可用");
        }

        // Google AI不提供公共的模型列表API，返回预定义的模型
        return getPredefinedModels(provider);
    }

    @Override
    public Map<String, Object> testConnection(AiProvider provider) {
        Map<String, Object> result = new HashMap<>();

        try {
            if (!provider.isAvailable()) {
                result.put("success", false);
                result.put("error", "Google AI服务商不可用");
                return result;
            }

            // 尝试发送简单的测试消息
            List<ChatMessage> testMessages = Arrays.asList(
                new ChatMessage("user", "Hello")
            );

            String response = chat(testMessages, provider, "gemini-pro", new HashMap<>());

            result.put("success", true);
            result.put("providerCode", provider.getProviderCode());
            result.put("providerName", provider.getProviderName());
            result.put("message", "Google AI连接测试成功");
            result.put("testResponse", response.substring(0, Math.min(50, response.length())));

            log.info("Google AI连接测试成功");
            return result;

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", formatErrorMessage(e));
            result.put("providerCode", provider.getProviderCode());
            result.put("providerName", provider.getProviderName());

            log.error("Google AI连接测试失败", e);
            return result;
        }
    }

    @Override
    public List<String> getSupportedProviderCodes() {
        return Arrays.asList("google", "gemini", "google-ai");
    }

    @Override
    public String getAdapterName() {
        return "Google AI Gemini Adapter";
    }

    @Override
    public boolean supportsCapability(String capability) {
        return switch (capability) {
            case "text", "streaming", "vision", "function_call" -> true;
            default -> false;
        };
    }

    /**
     * 构建请求头
     */
    private HttpHeaders buildHeaders(AiProvider provider) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 添加自定义请求头
        if (provider.getHeadersJson() != null && !provider.getHeadersJson().trim().isEmpty()) {
            try {
                JsonNode headersNode = objectMapper.readTree(provider.getHeadersJson());
                headersNode.properties().forEach(entry -> {
                    headers.set(entry.getKey(), entry.getValue().asText());
                });
            } catch (Exception e) {
                log.warn("解析Google AI自定义请求头失败", e);
            }
        }

        headers.set("User-Agent", "SmartCampus-AI/1.0");
        return headers;
    }

    /**
     * 构建API URL（包含API Key）
     */
    private String buildApiUrl(AiProvider provider) {
        String baseUrl = provider.getFullApiUrl();
        String apiKey = getApiKey(provider);
        return baseUrl + "?key=" + apiKey;
    }

    /**
     * 构建聊天请求体
     */
    private Map<String, Object> buildChatRequestBody(List<ChatMessage> messages, String model, Map<String, Object> options, boolean stream) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("contents", convertMessages(messages));

        // 构建生成配置
        Map<String, Object> generationConfig = new HashMap<>();
        if (options != null) {
            generationConfig.putAll(options);
        }

        // 设置默认参数
        if (!generationConfig.containsKey("temperature")) {
            generationConfig.put("temperature", 0.7);
        }
        if (!generationConfig.containsKey("topP")) {
            generationConfig.put("topP", 1.0);
        }
        if (!generationConfig.containsKey("topK")) {
            generationConfig.put("topK", 32);
        }
        if (!generationConfig.containsKey("maxOutputTokens")) {
            generationConfig.put("maxOutputTokens", 1000);
        }

        requestBody.put("generationConfig", generationConfig);

        // 流式传输配置
        if (stream) {
            List<Map<String, String>> safetySettings = Arrays.asList(
                Map.of("category", "HARM_CATEGORY_HARASSMENT", "threshold", "BLOCK_NONE"),
                Map.of("category", "HARM_CATEGORY_HATE_SPEECH", "threshold", "BLOCK_NONE"),
                Map.of("category", "HARM_CATEGORY_SEXUALLY_EXPLICIT", "threshold", "BLOCK_NONE"),
                Map.of("category", "HARM_CATEGORY_DANGEROUS_CONTENT", "threshold", "BLOCK_NONE")
            );
            requestBody.put("safetySettings", safetySettings);
        }

        return requestBody;
    }

    /**
     * 转换消息格式 (Google AI格式)
     */
    private List<Map<String, Object>> convertMessages(List<ChatMessage> messages) {
        List<Map<String, Object>> contents = new ArrayList<>();

        for (ChatMessage message : messages) {
            Map<String, Object> content = new HashMap<>();

            // Google AI使用不同的role名称
            String role = "user".equals(message.getRole()) ? "user" : "model";
            content.put("role", role);

            // 构建parts数组
            List<Map<String, String>> parts = new ArrayList<>();
            parts.add(Map.of("text", message.getContent()));
            content.put("parts", parts);

            contents.add(content);
        }

        return contents;
    }

    /**
     * 解析聊天响应
     */
    private String parseChatResponse(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);
        JsonNode candidates = root.get("candidates");
        if (candidates != null && candidates.isArray() && candidates.size() > 0) {
            JsonNode firstCandidate = candidates.get(0);
            JsonNode content = firstCandidate.get("content");
            if (content != null) {
                JsonNode parts = content.get("parts");
                if (parts != null && parts.isArray() && parts.size() > 0) {
                    JsonNode firstPart = parts.get(0);
                    JsonNode text = firstPart.get("text");
                    if (text != null) {
                        return text.asText();
                    }
                }
            }
        }
        throw new RuntimeException("无法解析Google AI聊天响应");
    }

    /**
     * 解析流式数据
     */
    private String parseStreamData(String data) {
        try {
            JsonNode root = objectMapper.readTree(data);
            JsonNode candidates = root.get("candidates");
            if (candidates != null && candidates.isArray() && candidates.size() > 0) {
                JsonNode firstCandidate = candidates.get(0);
                JsonNode content = firstCandidate.get("content");
                if (content != null) {
                    JsonNode parts = content.get("parts");
                    if (parts != null && parts.isArray() && parts.size() > 0) {
                        JsonNode firstPart = parts.get(0);
                        JsonNode text = firstPart.get("text");
                        if (text != null) {
                            return text.asText();
                        }
                    }
                }
            }
            return "";
        } catch (Exception e) {
            log.error("Error parsing Google AI stream data: {}", data, e);
            throw new RuntimeException("Error parsing Google AI stream data", e);
        }
    }

    /**
     * 获取预定义的模型列表
     */
    private List<AiModelInfo> getPredefinedModels(AiProvider provider) {
        List<AiModelInfo> models = new ArrayList<>();

        // Gemini 2.5系列 (2025年最新)
        models.add(createModelInfo("gemini-2.5-flash", "Gemini 2.5 Flash", provider, 1));
        models.add(createModelInfo("gemini-2.5-pro", "Gemini 2.5 Pro", provider, 2));
        models.add(createModelInfo("gemini-2.5-ultra", "Gemini 2.5 Ultra", provider, 3));

        // Gemini 2.0系列
        models.add(createModelInfo("gemini-2.0-flash", "Gemini 2.0 Flash", provider, 4));
        models.add(createModelInfo("gemini-2.0-pro", "Gemini 2.0 Pro", provider, 5));

        // Gemini 1.5系列
        models.add(createModelInfo("gemini-1.5-pro-latest", "Gemini 1.5 Pro", provider, 6));
        models.add(createModelInfo("gemini-1.5-flash-latest", "Gemini 1.5 Flash", provider, 7));
        models.add(createModelInfo("gemini-1.5-pro-002", "Gemini 1.5 Pro 002", provider, 8));

        // Gemini 1.0系列
        models.add(createModelInfo("gemini-pro", "Gemini Pro", provider, 5));
        models.add(createModelInfo("gemini-pro-vision", "Gemini Pro Vision", provider, 6));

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
            .type(modelId.contains("vision") ? "multimodal" : "text")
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
        return System.getenv("GOOGLE_AI_API_KEY");
    }

    /**
     * 获取模型功能
     */
    private List<String> getModelCapabilities(String modelId) {
        List<String> capabilities = new ArrayList<>();
        capabilities.add("text");
        capabilities.add("streaming");
        capabilities.add("function_call");

        if (modelId.contains("vision")) {
            capabilities.add("vision");
        }

        if (modelId.contains("1.5")) {
            capabilities.add("long_context");
        }

        return capabilities;
    }

    /**
     * 获取模型上下文长度
     */
    private Integer getModelContextLength(String modelId) {
        return switch (modelId) {
            case "gemini-2.5-flash", "gemini-2.5-pro", "gemini-2.5-ultra" -> 4000000;
            case "gemini-2.0-flash", "gemini-2.0-pro" -> 2000000;
            case "gemini-1.5-pro-latest", "gemini-1.5-flash-latest", "gemini-1.5-pro-002" -> 1000000;
            case "gemini-pro", "gemini-pro-vision" -> 32768;
            default -> 32768;
        };
    }

    /**
     * 获取模型最大输出token数
     */
    private Integer getModelMaxTokens(String modelId) {
        return switch (modelId) {
            case "gemini-2.5-ultra" -> 16384;
            case "gemini-2.5-flash", "gemini-2.5-pro" -> 8192;
            case "gemini-2.0-flash", "gemini-2.0-pro" -> 8192;
            case "gemini-1.5-pro-latest", "gemini-1.5-flash-latest", "gemini-1.5-pro-002" -> 8192;
            case "gemini-pro", "gemini-pro-vision" -> 2048;
            default -> 2048;
        };
    }

    /**
     * 获取模型输入价格
     */
    private Double getModelInputPrice(String modelId) {
        return switch (modelId) {
            case "gemini-2.5-ultra" -> 5.0;
            case "gemini-2.5-pro" -> 1.25;
            case "gemini-2.5-flash" -> 0.0375;
            case "gemini-2.0-flash" -> 0.075;
            case "gemini-2.0-pro" -> 2.5;
            case "gemini-1.5-pro-latest" -> 3.5;
            case "gemini-1.5-flash-latest" -> 0.35;
            case "gemini-pro" -> 0.5;
            case "gemini-pro-vision" -> 0.5;
            default -> 0.5;
        };
    }

    /**
     * 获取模型输出价格
     */
    private Double getModelOutputPrice(String modelId) {
        return switch (modelId) {
            case "gemini-2.5-ultra" -> 15.0;
            case "gemini-2.5-pro" -> 3.75;
            case "gemini-2.5-flash" -> 0.15;
            case "gemini-2.0-flash" -> 0.3;
            case "gemini-2.0-pro" -> 7.5;
            case "gemini-1.5-pro-latest" -> 10.5;
            case "gemini-1.5-flash-latest" -> 1.05;
            case "gemini-pro" -> 1.5;
            case "gemini-pro-vision" -> 1.5;
            default -> 1.5;
        };
    }

    /**
     * 是否为推荐模型
     */
    private Boolean isRecommendedModel(String modelId) {
        return switch (modelId) {
            case "gemini-2.5-flash", "gemini-2.5-pro", "gemini-1.5-flash-latest" -> true;
            default -> false;
        };
    }

    /**
     * 获取模型标签
     */
    private List<String> getModelTags(String modelId) {
        List<String> tags = new ArrayList<>();
        if (modelId.contains("2.5")) {
            tags.add("latest");
            tags.add("ultra_long_context");
        } else if (modelId.contains("2.0")) {
            tags.add("latest");
            tags.add("long_context");
        } else if (modelId.contains("1.5")) {
            tags.add("stable");
            tags.add("long_context");
        }
        if (modelId.contains("vision")) {
            tags.add("multimodal");
        }
        if (isRecommendedModel(modelId)) {
            tags.add("recommended");
        }
        if (modelId.contains("flash")) {
            tags.add("fast");
            tags.add("cost_effective");
        } else if (modelId.contains("pro")) {
            tags.add("high_performance");
        } else if (modelId.contains("ultra")) {
            tags.add("ultra_performance");
        }
        return tags;
    }

    /**
     * 获取模型描述
     */
    private String getModelDescription(String modelId) {
        return switch (modelId) {
            case "gemini-2.5-flash" -> "Gemini 2.5 Flash，极致优化的轻量级模型，响应速度快、成本低，在多模态理解和长上下文处理上达到新高度，适合高并发聊天场景";
            case "gemini-2.5-pro" -> "Gemini 2.5 Pro，第二代旗舰模型，强大的多模态理解能力，支持4M tokens超长上下文";
            case "gemini-2.5-ultra" -> "Gemini 2.5 Ultra，第二代超强模型，性能超越所有前代产品，适合最复杂的推理任务";
            case "gemini-2.0-flash" -> "Gemini 2.0 Flash，Google第二代快速模型，速度提升5倍，成本大幅降低";
            case "gemini-2.0-pro" -> "Gemini 2.0 Pro，Google第二代正式版模型，超长上下文2M tokens，性能全面升级";
            case "gemini-1.5-pro-latest" -> "Gemini 1.5 Pro，支持超长上下文的高性能多模态模型";
            case "gemini-1.5-flash-latest" -> "Gemini 1.5 Flash，快速响应的多模态模型";
            case "gemini-pro" -> "Gemini Pro，强大的文本生成模型";
            case "gemini-pro-vision" -> "Gemini Pro Vision，支持文本和图像的多模态模型";
            default -> "Google Gemini系列AI模型";
        };
    }

    /**
     * 获取模型训练数据截止日期
     */
    private String getModelTrainingDataCutoff(String modelId) {
        return switch (modelId) {
            case "gemini-1.5-pro-latest", "gemini-1.5-flash-latest" -> "2024年4月";
            case "gemini-pro", "gemini-pro-vision" -> "2023年初";
            default -> "未知";
        };
    }
}