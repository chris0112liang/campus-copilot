package com.smartcampus.ai.service;

import com.smartcampus.ai.dto.ChatMessage;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;


/**
 * AI流式聊天服务接口
 *
 * @author BaSui 
 * @date 2025-10-10
 */
public interface AiStreamChatService {

    /**
     * 流式聊天处理
     * @param emitter SSE发射器
     * @param sessionId 会话ID
     * @param userId 用户ID
     * @param messages 消息列表
     * @param modelId 模型ID
     * @return 是否成功
     */
    boolean streamChat(SseEmitter emitter, Long sessionId, Long userId,
                        List<ChatMessage> messages, String modelId);

    /**
     * 中断流式聊天
     * @param emitterId 发射器ID
     * @return 是否成功
     */
    boolean interruptStreamChat(String emitterId);

    /**
     * 清理过期的流式连接
     */
    void cleanupExpiredStreams();

}