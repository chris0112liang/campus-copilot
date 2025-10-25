package com.smartcampus.ai.integration;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * AI流式对话服务接口
 * 用于对接第三方AI服务提供商
 *
 * @author BaSui
 * @date 2025-10-23
 */
public interface AiStreamService {
    
    /**
     * 流式对话
     *
     * @param emitter SSE发射器
     * @param modelId 模型ID
     * @param message 用户消息
     * @param userId 用户ID
     */
    void streamChat(SseEmitter emitter, String modelId, String message, Long userId);
    
    /**
     * 取消流式对话
     *
     * @param requestId 请求ID
     */
    void cancelStream(String requestId);
    
    /**
     * 检查服务是否可用
     *
     * @return 是否可用
     */
    boolean isAvailable();
}
