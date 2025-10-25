package com.smartcampus.ai.service.impl;

import com.smartcampus.ai.adapter.AiAdapter;
import com.smartcampus.ai.adapter.AiAdapterFactory;
import com.smartcampus.ai.dto.ChatMessage;
import com.smartcampus.ai.entity.AiChatMessage;
import com.smartcampus.ai.entity.AiChatSession;
import com.smartcampus.ai.entity.AiModel;
import com.smartcampus.ai.entity.AiProvider;
import com.smartcampus.ai.mapper.AiChatMessageMapper;
import com.smartcampus.ai.mapper.AiChatSessionMapper;
import com.smartcampus.ai.service.AiFallbackService;
import com.smartcampus.ai.service.AiStreamChatService;
import com.smartcampus.ai.service.AiProviderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * AI流式聊天服务实现类
 *
 * <p>BaSui我实现这个流式聊天服务,主要用于处理实时AI对话。
 * 使用Server-Sent Events (SSE)技术实现服务端推送,给用户提供流畅的AI对话体验。
 *
 * <p>核心功能:
 * <ul>
 *   <li>流式AI对话 - 实时推送AI响应内容</li>
 *   <li>会话管理 - 维护用户对话历史和上下文</li>
 *   <li>自动降级 - 主模型失败时切换备用模型</li>
 *   <li>连接管理 - 管理活跃的SSE连接,自动清理过期连接</li>
 *   <li>异常处理 - 优雅处理各种异常情况</li>
 * </ul>
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiStreamChatServiceImpl implements AiStreamChatService {

    private final AiAdapterFactory adapterFactory;
    private final AiFallbackService fallbackService;
    private final AiProviderService providerService;
    private final AiChatSessionMapper sessionMapper;
    private final AiChatMessageMapper messageMapper;

    // 活跃的流式连接管理
    private final Map<String, StreamContext> activeStreams = new ConcurrentHashMap<>();

    @Override
    public boolean streamChat(SseEmitter emitter, Long sessionId, Long userId,
                               List<ChatMessage> messages, String modelId) {
        String streamId = generateStreamId(userId, sessionId);
        long startTime = System.currentTimeMillis();

        try {
            log.info("开始流式对话: streamId={}, userId={}, sessionId={}, model={}",
                    streamId, userId, sessionId, modelId);

            // 创建流上下文
            StreamContext context = new StreamContext(emitter);
            activeStreams.put(streamId, context);

            // 发送开始事件
            sendStreamEvent(emitter, "start", Map.of(
                    "type", "start",
                    "streamId", streamId,
                    "message", "开始处理对话",
                    "timestamp", LocalDateTime.now()
            ));

            // 智能选择最优模型
            AiModel selectedModel = fallbackService.selectOptimalModel("chat", modelId, userId);
            if (selectedModel == null) {
                sendStreamError(emitter, "没有可用的AI模型");
                return false;
            }

            // 如果模型切换,发送通知
            if (!selectedModel.getModelId().equals(modelId)) {
                sendStreamEvent(emitter, "model_switch", Map.of(
                        "type", "model_switch",
                        "originalModel", modelId,
                        "selectedModel", selectedModel.getModelId(),
                        "reason", "原模型不可用,已自动切换",
                        "timestamp", LocalDateTime.now()
                ));
            }

            // 获取服务商配置
            AiProvider provider = providerService.getProviderById(selectedModel.getProviderId());
            if (provider == null || !provider.isAvailable()) {
                sendStreamError(emitter, "AI服务商不可用");
                return false;
            }

            // 获取适配器
            AiAdapter adapter = adapterFactory.getAdapter(provider.getProviderCode());
            if (adapter == null) {
                sendStreamError(emitter, "不支持的AI服务商");
                return false;
            }

            // 调用AI服务进行流式对话
            Map<String, Object> options = buildChatOptions();
            Flux<String> responseStream = adapter.streamChat(
                    messages, provider, selectedModel.getModelId(), options);

            // 处理流式响应
            StringBuilder fullResponse = new StringBuilder();
            responseStream.subscribe(
                    // onNext: 处理每个响应片段
                    chunk -> {
                        fullResponse.append(chunk);
                        sendStreamEvent(emitter, "message", Map.of(
                                "type", "chunk",
                                "content", chunk,
                                "fullContent", fullResponse.toString(),
                                "timestamp", LocalDateTime.now()
                        ));
                    },
                    // onError: 处理错误
                    error -> {
                        log.error("流式对话失败: streamId={}, error={}", streamId, error.getMessage(), error);
                        sendStreamError(emitter, "AI响应失败: " + error.getMessage());
                        activeStreams.remove(streamId);
                        // 艹！BaSui修复bug：sendStreamError已调用complete()，删除重复调用
                    },
                    // onComplete: 流完成
                    () -> {
                        try {
                            long responseTime = System.currentTimeMillis() - startTime;

                            // 保存对话消息
                            saveStreamMessage(userId, sessionId, messages, fullResponse.toString(),
                                    selectedModel.getModelId());

                            // 发送完成事件
                            sendStreamEvent(emitter, "complete", Map.of(
                                    "type", "complete",
                                    "message", "对话完成",
                                    "model", selectedModel.getModelId(),
                                    "responseTime", responseTime + "ms",
                                    "contentLength", fullResponse.length(),
                                    "timestamp", LocalDateTime.now()
                            ));

                            emitter.complete();
                            activeStreams.remove(streamId);

                            log.info("流式对话完成: streamId={}, responseTime={}ms, length={}",
                                    streamId, responseTime, fullResponse.length());

                        } catch (Exception e) {
                            log.error("完成流式对话失败: streamId={}", streamId, e);
                        }
                    }
            );

            return true;

        } catch (Exception e) {
            log.error("流式对话异常: streamId={}", streamId, e);
            sendStreamError(emitter, "系统异常: " + e.getMessage());
            activeStreams.remove(streamId);
            try {
                emitter.complete();
            } catch (Exception completeEx) {
                log.warn("完成emitter失败", completeEx);
            }
            return false;
        }
    }

    @Override
    public boolean interruptStreamChat(String emitterId) {
        StreamContext context = activeStreams.get(emitterId);
        if (context == null) {
            log.warn("流上下文不存在: emitterId={}", emitterId);
            return false;
        }

        try {
            SseEmitter emitter = context.getEmitter();
            sendStreamEvent(emitter, "interrupted", Map.of(
                    "type", "interrupted",
                    "message", "对话已中断",
                    "timestamp", LocalDateTime.now()
            ));
            emitter.complete();
            activeStreams.remove(emitterId);

            log.info("流式对话已中断: emitterId={}", emitterId);
            return true;

        } catch (Exception e) {
            log.error("中断流式对话失败: emitterId={}", emitterId, e);
            return false;
        }
    }

    @Override
    public void cleanupExpiredStreams() {
        long currentTime = System.currentTimeMillis();
        int cleanedCount = 0;

        for (Map.Entry<String, StreamContext> entry : activeStreams.entrySet()) {
            StreamContext context = entry.getValue();
            long duration = currentTime - context.getStartTime();

            // 超过5分钟的连接视为过期
            if (duration > TimeUnit.MINUTES.toMillis(5)) {
                try {
                    SseEmitter emitter = context.getEmitter();
                    sendStreamEvent(emitter, "timeout", Map.of(
                            "type", "timeout",
                            "message", "连接超时,已自动关闭",
                            "duration", duration + "ms",
                            "timestamp", LocalDateTime.now()
                    ));
                    emitter.complete();
                    activeStreams.remove(entry.getKey());
                    cleanedCount++;
                } catch (Exception e) {
                    log.warn("清理过期流失败: streamId={}", entry.getKey(), e);
                }
            }
        }

        if (cleanedCount > 0) {
            log.info("清理过期流完成: cleanedCount={}, remainingCount={}",
                    cleanedCount, activeStreams.size());
        }
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 生成流ID
     */
    private String generateStreamId(Long userId, Long sessionId) {
        return String.format("stream_%d_%d_%d", userId, sessionId, System.currentTimeMillis());
    }

    /**
     * 发送流事件
     */
    private void sendStreamEvent(SseEmitter emitter, String eventName, Object data) {
        try {
            emitter.send(SseEmitter.event()
                    .name(eventName)
                    .data(data));
        } catch (IOException e) {
            log.warn("发送流事件失败: event={}, error={}", eventName, e.getMessage());
            throw new RuntimeException("发送流事件失败", e);
        }
    }

    /**
     * 发送流错误
     */
    private void sendStreamError(SseEmitter emitter, String errorMessage) {
        try {
            sendStreamEvent(emitter, "error", Map.of(
                    "type", "error",
                    "message", errorMessage,
                    "timestamp", LocalDateTime.now()
            ));
            emitter.complete();
        } catch (Exception e) {
            log.warn("发送流错误失败", e);
        }
    }

    /**
     * 构建聊天选项
     */
    private Map<String, Object> buildChatOptions() {
        Map<String, Object> options = new HashMap<>();
        options.put("temperature", 0.7);
        options.put("max_tokens", 2000);
        options.put("top_p", 1.0);
        options.put("stream", true); // 启用流式传输
        return options;
    }

    /**
     * 保存流式消息到数据库
     */
    private void saveStreamMessage(Long userId, Long sessionId,
                                     List<ChatMessage> userMessages,
                                     String aiResponse, String modelId) {
        try {
            // 检查会话是否存在
            AiChatSession session = sessionMapper.selectById(sessionId);
            if (session == null) {
                log.warn("会话不存在: sessionId={}", sessionId);
                return;
            }

            // 保存用户消息（BaSui说：createTime由MyBatis-Plus自动填充，不要手动设置！）
            for (ChatMessage msg : userMessages) {
                if ("user".equals(msg.getRole())) {
                    AiChatMessage userMsg = AiChatMessage.builder()
                            .sessionId(sessionId)
                            .role("user")
                            .content(msg.getContent())
                            .tokens(msg.getContent().length()) // 简单估算token
                            .build();
                    messageMapper.insert(userMsg);
                }
            }

            // 保存AI回复
            AiChatMessage aiMsg = AiChatMessage.builder()
                    .sessionId(sessionId)
                    .role("assistant")
                    .content(aiResponse)
                    .tokens(aiResponse.length()) // 简单估算token
                    .build();
            messageMapper.insert(aiMsg);

            // 更新会话最后活动时间
            session.setUpdateTime(LocalDateTime.now());
            sessionMapper.updateById(session);

            log.debug("保存流式消息完成: sessionId={}, userMessages={}, aiResponseLength={}",
                    sessionId, userMessages.size(), aiResponse.length());

        } catch (Exception e) {
            log.error("保存流式消息失败: sessionId={}", sessionId, e);
        }
    }

    /**
     * 流上下文 - 用于管理活跃的流式连接
     */
    private static class StreamContext {
        private final SseEmitter emitter;
        private final long startTime;

        public StreamContext(SseEmitter emitter) {
            this.emitter = emitter;
            this.startTime = System.currentTimeMillis();
        }

        public SseEmitter getEmitter() {
            return emitter;
        }

        public long getStartTime() {
            return startTime;
        }
    }
}
