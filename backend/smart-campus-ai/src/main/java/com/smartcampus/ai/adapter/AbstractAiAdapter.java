package com.smartcampus.ai.adapter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.ai.dto.ChatMessage;
import com.smartcampus.ai.entity.AiProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.*;

/**
 * AI适配器抽象基类，定义通用流程和共享逻辑
 * 
 * <p>BaSui我设计这个抽象基类，把所有AI适配器的公共逻辑都抽取出来了。
 * 子类只需要关注各自特有的实现细节就行，代码复用性大大提高！
 * 
 * @author BaSui 
 * @date 2025-10-11
 */
@Slf4j
@RequiredArgsConstructor
public abstract class AbstractAiAdapter implements AiAdapter {

    protected final RestTemplate restTemplate;
    protected final WebClient webClient;
    protected final ObjectMapper objectMapper;

    @Override
    public String chat(List<ChatMessage> messages, AiProvider provider, String model, Map<String, Object> options) throws Exception {
        if (!provider.isAvailable()) {
            throw new RuntimeException(getProviderUnavailableMessage());
        }

        long startTime = System.currentTimeMillis();
        try {
            // 构建请求头
            HttpHeaders headers = buildHeaders(provider);

            // 构建请求体
            Map<String, Object> requestBody = buildChatRequestBody(messages, model, options, false);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            // 发送请求
            log.info("调用{}聊天API: model={}, messageCount={}", getAdapterName(), model, messages.size());
            ResponseEntity<String> response = restTemplate.exchange(
                provider.getFullApiUrl(),
                HttpMethod.POST,
                entity,
                String.class
            );

            long responseTime = System.currentTimeMillis() - startTime;
            log.info("{} API调用成功: model={}, responseTime={}ms", getAdapterName(), model, responseTime);

            if (response.getStatusCode() == HttpStatus.OK) {
                return parseChatResponse(response.getBody());
            } else {
                throw new RuntimeException(getAdapterName() + " API调用失败: " + response.getStatusCode());
            }
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            log.error("{} API调用异常: model={}, responseTime={}ms", getAdapterName(), model, responseTime, e);
            throw new RuntimeException(getAdapterName() + "服务调用失败: " + formatErrorMessage(e));
        }
    }

    @Override
    public Flux<String> streamChat(List<ChatMessage> messages, AiProvider provider, String model, Map<String, Object> options) throws Exception {
        if (!provider.isAvailable()) {
            return Flux.error(new RuntimeException(getProviderUnavailableMessage()));
        }

        try {
            // 构建请求头
            HttpHeaders headers = buildHeaders(provider);

            // 构建请求体
            Map<String, Object> requestBody = buildChatRequestBody(messages, model, options, true);

            log.info("调用{}流式聊天API: model={}, messageCount={}", getAdapterName(), model, messages.size());

            return webClient.post()
                .uri(provider.getFullApiUrl())
                .headers(h -> h.setAll(headers.toSingleValueMap()))
                .bodyValue(requestBody)
                .retrieve()
                .onStatus(httpStatusCode -> httpStatusCode.isError(), response ->
                    response.bodyToMono(String.class)
                        .defaultIfEmpty("Unknown error")
                        .flatMap(body -> Mono.error(new RuntimeException(getAdapterName() + " API错误: " + body))))
                .bodyToFlux(String.class)
                .filter(line -> line.startsWith("data: "))
                .map(line -> line.substring(6)) // 移除 "data: " 前缀
                .filter(data -> !data.equals("[DONE]"))
                .map(this::parseStreamData)
                .doOnError(e -> log.error("{}流式传输异常", getAdapterName(), e))
                .doOnComplete(() -> log.info("{}流式传输完成", getAdapterName()));

        } catch (Exception e) {
            log.error("{}流式传输初始化失败", getAdapterName(), e);
            return Flux.error(new RuntimeException(getAdapterName() + "流式传输失败: " + formatErrorMessage(e)));
        }
    }

    @Override
    public Map<String, Object> testConnection(AiProvider provider) {
        Map<String, Object> result = new HashMap<>();

        try {
            if (!provider.isAvailable()) {
                result.put("success", false);
                result.put("error", getProviderUnavailableMessage());
                return result;
            }

            // 尝试发送简单的测试消息
            List<ChatMessage> testMessages = Arrays.asList(
                new ChatMessage("user", getTestMessage())
            );

            String response = chat(testMessages, provider, getDefaultTestModel(), new HashMap<>());

            result.put("success", true);
            result.put("providerCode", provider.getProviderCode());
            result.put("providerName", provider.getProviderName());
            result.put("message", getAdapterName() + "连接测试成功");
            result.put("testResponse", response.substring(0, Math.min(50, response.length())));

            log.info("{}连接测试成功", getAdapterName());
            return result;

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", formatErrorMessage(e));
            result.put("providerCode", provider.getProviderCode());
            result.put("providerName", provider.getProviderName());

            log.error("{}连接测试失败", getAdapterName(), e);
            return result;
        }
    }

    /**
     * 构建通用的请求头
     * 子类可以重写此方法来自定义请求头
     */
    protected HttpHeaders buildHeaders(AiProvider provider) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        // 调用子类实现的方法来设置认证信息
        setAuthenticationHeaders(headers, provider);

        // 添加自定义请求头
        if (provider.getHeadersJson() != null && !provider.getHeadersJson().trim().isEmpty()) {
            try {
                JsonNode headersNode = objectMapper.readTree(provider.getHeadersJson());
                headersNode.properties().forEach(entry -> {
                    headers.set(entry.getKey(), entry.getValue().asText());
                });
            } catch (Exception e) {
                log.warn("解析{}自定义请求头失败", getAdapterName(), e);
            }
        }

        headers.set("User-Agent", "SmartCampus-AI/1.0");
        return headers;
    }

    /**
     * 构建聊天请求体（通用实现）
     * 大多数API都遵循OpenAI格式，子类可以重写此方法
     */
    protected Map<String, Object> buildChatRequestBody(List<ChatMessage> messages, String model, Map<String, Object> options, boolean stream) {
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
            requestBody.put("max_tokens", getDefaultMaxTokens());
        }
        if (!requestBody.containsKey("temperature")) {
            requestBody.put("temperature", getDefaultTemperature());
        }
        if (!requestBody.containsKey("top_p")) {
            requestBody.put("top_p", getDefaultTopP());
        }

        return requestBody;
    }

    /**
     * 转换消息格式（通用实现）
     * 大多数API都使用相同的消息格式
     */
    protected List<Map<String, Object>> convertMessages(List<ChatMessage> messages) {
        List<Map<String, Object>> converted = new ArrayList<>();
        for (ChatMessage message : messages) {
            Map<String, Object> msg = new HashMap<>();
            msg.put("role", message.getRole());
            msg.put("content", message.getContent());
            converted.add(msg);
        }
        return converted;
    }

    /**
     * 解析聊天响应（通用实现）
     * 适用于OpenAI格式的响应
     */
    protected String parseChatResponse(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);
        
        // 首先尝试OpenAI格式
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
        
        // 如果不是OpenAI格式，让子类处理
        return parseCustomChatResponse(responseBody);
    }

    /**
     * 解析流式数据（通用实现）
     * 适用于OpenAI格式的流式响应
     */
    protected String parseStreamData(String data) {
        try {
            JsonNode root = objectMapper.readTree(data);
            
            // 尝试OpenAI格式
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
            
            // 如果不是OpenAI格式，让子类处理
            return parseCustomStreamData(data);
        } catch (Exception e) {
            log.error("解析{}流式数据失败: {}", getAdapterName(), data, e);
            throw new RuntimeException("解析" + getAdapterName() + "流式数据失败", e);
        }
    }

    /**
     * 获取API密钥（抽象方法，子类必须实现）
     */
    protected abstract String getApiKey(AiProvider provider);

    /**
     * 设置认证请求头（抽象方法，子类必须实现）
     * 不同的API使用不同的认证方式
     */
    protected abstract void setAuthenticationHeaders(HttpHeaders headers, AiProvider provider);

    /**
     * 获取提供商不可用的错误信息
     */
    protected String getProviderUnavailableMessage() {
        return getAdapterName() + "服务商不可用";
    }

    /**
     * 获取测试消息
     */
    protected String getTestMessage() {
        return "你好";
    }

    /**
     * 获取默认测试模型
     */
    protected abstract String getDefaultTestModel();

    /**
     * 获取默认最大token数
     */
    protected int getDefaultMaxTokens() {
        return 1000;
    }

    /**
     * 获取默认温度参数
     */
    protected double getDefaultTemperature() {
        return 0.7;
    }

    /**
     * 获取默认top_p参数
     */
    protected double getDefaultTopP() {
        return 1.0;
    }

    /**
     * 解析自定义聊天响应（子类可重写）
     * 用于处理非OpenAI格式的响应
     */
    protected String parseCustomChatResponse(String responseBody) throws Exception {
        throw new RuntimeException("无法解析" + getAdapterName() + "聊天响应");
    }

    /**
     * 解析自定义流式数据（子类可重写）
     * 用于处理非OpenAI格式的流式响应
     */
    protected String parseCustomStreamData(String data) {
        return "";
    }
}