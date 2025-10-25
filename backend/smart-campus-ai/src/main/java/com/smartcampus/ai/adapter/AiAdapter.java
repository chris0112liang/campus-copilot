package com.smartcampus.ai.adapter;

import com.smartcampus.ai.dto.ChatMessage;
import com.smartcampus.ai.dto.AiModelInfo;
import com.smartcampus.ai.entity.AiProvider;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

/**
 * AI适配器接口
 *
 * <p>BaSui我设计这个适配器接口，就是为了统一不同AI厂商的API调用方式。
 * 不管是OpenAI、Anthropic、Google AI还是智谱AI，都通过这个接口统一调用，
 * 这样系统就可以灵活切换不同的AI服务，牛逼得很！
 *
 * <p>核心功能：
 * <ul>
 *   <li>聊天补全 - 支持多轮对话</li>
 *   <li>流式传输 - 实时响应用户输入</li>
 *   <li>模型列表 - 获取厂商支持的所有模型</li>
 *   <li>连接测试 - 验证API配置是否正确</li>
 * </ul>
 *
 * @author BaSui 
 * @date 2025-10-10
 */
public interface AiAdapter {

    /**
     * 聊天补全
     *
     * @param messages 消息列表
     * @param provider AI服务商配置
     * @param model    模型名称
     * @param options  额外选项（temperature、max_tokens等）
     * @return AI回复内容
     * @throws Exception 调用失败时抛出异常
     */
    String chat(List<ChatMessage> messages, AiProvider provider, String model, Map<String, Object> options) throws Exception;

    /**
     * 流式聊天补全
     *
     * @param messages 消息列表
     * @param provider AI服务商配置
     * @param model    模型名称
     * @param options  额外选项
     * @return 流式响应
     * @throws Exception 调用失败时抛出异常
     */
    Flux<String> streamChat(List<ChatMessage> messages, AiProvider provider, String model, Map<String, Object> options) throws Exception;

    /**
     * 使用原始请求体调用聊天补全
     *
     * @param provider AI服务商配置
     * @param model    模型名称
     * @param rawRequestJson 原始请求JSON字符串
     * @return AI回复的JSON字符串
     * @throws Exception 调用失败时抛出异常
     */
    /**
     * 使用原始请求JSON调用AI服务
     *
     * <p>BaSui我加这个方法是为了支持Agent功能，可以直接发送原始JSON请求！
     * 给开发者更大的灵活性，想咋玩就咋玩！
     *
     * @param requestJson 原始请求JSON字符串
     * @param provider    AI服务商配置
     * @param model       模型名称
     * @return AI服务的原始响应JSON
     * @throws Exception 调用失败时抛出异常
     */
    default String chatWithRawRequest(String requestJson, AiProvider provider, String model) throws Exception {
        throw new UnsupportedOperationException(
                "当前适配器不支持原始请求调用，请使用chat()方法");
    }

    /**
     * 获取模型列表
     *
     * @param provider AI服务商配置
     * @return 模型信息列表
     * @throws Exception 调用失败时抛出异常
     */
    List<AiModelInfo> getModels(AiProvider provider) throws Exception;

    /**
     * 测试连接
     *
     * @param provider AI服务商配置
     * @return 测试结果信息
     */
    Map<String, Object> testConnection(AiProvider provider);

    /**
     * 获取适配器支持的厂商编码
     *
     * @return 厂商编码列表
     */
    List<String> getSupportedProviderCodes();

    /**
     * 获取适配器名称
     *
     * @return 适配器名称
     */
    String getAdapterName();

    /**
     * 检查是否支持指定功能
     *
     * @param capability 功能名称（streaming、vision、function_call等）
     * @return 是否支持
     */
    default boolean supportsCapability(String capability) {
        return switch (capability) {
            case "text" -> true;  // 所有适配器都支持文本
            case "streaming" -> true;  // 默认支持流式传输
            default -> false;
        };
    }

    /**
     * 获取默认模型
     *
     * @param provider AI服务商配置
     * @return 默认模型名称
     */
    default String getDefaultModel(AiProvider provider) {
        try {
            List<AiModelInfo> models = getModels(provider);
            if (models != null && !models.isEmpty()) {
                return models.stream()
                    .filter(m -> m.getRecommended() != null && m.getRecommended())
                    .findFirst()
                    .map(AiModelInfo::getId)
                    .orElse(models.get(0).getId());
            }
        } catch (Exception e) {
            // 在获取模型列表失败时，返回一个已知的、可能存在的默认模型
            // 或者返回null，让调用方处理
            return null;
        }
        return null;
    }

    /**
     * 格式化错误消息
     *
     * @param e 异常对象
     * @return 格式化后的错误消息
     */
    default String formatErrorMessage(Exception e) {
        String message = e.getMessage();
        if (message == null) {
            return "AI服务调用失败：未知错误";
        }

        // 根据不同的错误类型返回用户友好的消息
        if (message.contains("timeout")) {
            return "AI服务响应超时，请稍后重试";
        } else if (message.contains("rate limit")) {
            return "AI服务调用频率过高，请稍后重试";
        } else if (message.contains("authentication") || message.contains("unauthorized")) {
            return "AI服务认证失败，请检查API密钥配置";
        } else if (message.contains("quota") || message.contains("billing")) {
            return "AI服务配额不足，请检查账户余额";
        } else if (message.contains("model")) {
            return "指定的AI模型不可用，请选择其他模型";
        } else {
            return "AI服务调用失败：" + message;
        }
    }
}