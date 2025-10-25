package com.smartcampus.ai.integration.impl;

import com.smartcampus.ai.integration.AiStreamService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * AI流式对话服务Mock实现（开发测试环境）
 *
 * @author BaSui
 * @date 2025-10-23
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "ai.stream.mock-mode", havingValue = "true", matchIfMissing = true)
public class AiStreamServiceMock implements AiStreamService {

    @Override
    public void streamChat(SseEmitter emitter, String modelId, String message, Long userId) {
        log.info("【Mock AI】流式对话: model={}, user={}, message={}", modelId, userId, message);
        
        try {
            // Mock流式响应
            String[] words = message.split(" ");
            StringBuilder response = new StringBuilder();

            for (int i = 0; i < words.length; i++) {
                response.append(words[i]);
                if (i < words.length - 1) response.append(" ");

                emitter.send(SseEmitter.event()
                        .name("message")
                        .data(Map.of(
                                "type", "message",
                                "content", response.toString(),
                                "model", modelId,
                                "timestamp", LocalDateTime.now()
                        )));

                Thread.sleep(100 + (int) (Math.random() * 200));
            }

            emitter.send(SseEmitter.event()
                    .name("complete")
                    .data(Map.of(
                            "type", "complete",
                            "message", "对话完成",
                            "timestamp", LocalDateTime.now()
                    )));

            emitter.complete();

        } catch (Exception e) {
            log.error("【Mock AI】流式响应失败", e);
            try {
                emitter.completeWithError(e);
            } catch (Exception ex) {
                log.error("完成失败", ex);
            }
        }
    }

    @Override
    public void cancelStream(String requestId) {
        log.info("【Mock AI】取消流式对话: requestId={}", requestId);
    }

    @Override
    public boolean isAvailable() {
        return true;  // Mock总是可用
    }
}
