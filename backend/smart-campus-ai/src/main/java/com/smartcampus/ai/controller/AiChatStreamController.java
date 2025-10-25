package com.smartcampus.ai.controller;

import com.smartcampus.ai.dto.ChatRequest;
import com.smartcampus.ai.service.AiFallbackService;
import com.smartcampus.ai.service.AiUsageAnalyticsService;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.util.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


/**
 * AI流式对话Controller
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Slf4j
@RestController
@RequestMapping("/api/ai/chat/stream")
@Tag(name = "AI流式对话", description = "AI流式对话相关接口")
@RequiredArgsConstructor
public class AiChatStreamController {

    private final AiFallbackService fallbackService;
    private final AiUsageAnalyticsService usageAnalyticsService;
    private final com.smartcampus.ai.integration.AiStreamService aiStreamService;

    // SSE连接管理
    private final Map<String, SseEmitter> activeEmitters = new ConcurrentHashMap<>();
    private final ExecutorService executorService = Executors.newCachedThreadPool();

    /**
     * 流式对话接口
     *
     * @param request 对话请求
     * @return SSE响应
     */
    @Operation(summary = "流式对话", description = "使用Server-Sent Events实现流式AI对话")
    @RequirePermission("ai:chat:create")
    @PostMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamChat(@Valid @RequestBody ChatRequest request) {
        log.info("开始流式对话: userId={}, sessionId={}, model={}",
                SecurityUtils.getCurrentUserId(), request.getSessionId(), request.getModel());

        // 创建SSE发射器，设置超时时间
        SseEmitter emitter = new SseEmitter(60000L); // 60秒超时
        String emitterId = generateEmitterId();
        activeEmitters.put(emitterId, emitter);

        try {
            // 设置连接完成和超时处理
            emitter.onCompletion(() -> {
                activeEmitters.remove(emitterId);
                log.debug("SSE连接完成: emitterId={}", emitterId);
            });

            emitter.onTimeout(() -> {
                activeEmitters.remove(emitterId);
                log.debug("SSE连接超时: emitterId={}", emitterId);
                try {
                    emitter.send(SseEmitter.event()
                            .name("error")
                            .data(Map.of(
                                    "type", "timeout",
                                    "message", "连接超时",
                                    "timestamp", LocalDateTime.now()
                            )));
                    emitter.complete();
                } catch (IOException e) {
                    log.warn("发送超时消息失败", e);
                }
            });

            // 异步处理流式对话
            executorService.submit(() -> processStreamChat(emitter, emitterId, request));

        } catch (Exception e) {
            activeEmitters.remove(emitterId);
            log.error("创建SSE连接失败", e);
            try {
                emitter.send(SseEmitter.event()
                        .name("error")
                        .data(Map.of(
                                "type", "error",
                                "message", "创建连接失败: " + e.getMessage(),
                                "timestamp", LocalDateTime.now()
                        )));
                emitter.complete();
            } catch (IOException ioException) {
                log.warn("发送错误消息失败", ioException);
            }
        }

        return emitter;
    }

    /**
     * 取消流式对话
     *
     * @param emitterId 发射器ID
     * @return 操作结果
     */
    @Operation(summary = "取消流式对话", description = "取消正在进行的流式对话")
    @DeleteMapping("/{emitterId}")
    public ResponseEntity<Map<String, Object>> cancelStream(
            @Parameter(description = "发射器ID") @PathVariable String emitterId) {
        SseEmitter emitter = activeEmitters.get(emitterId);
        if (emitter == null) {
            return ResponseEntity.ok(Map.of(
                    "success", false,
                    "message", "连接不存在或已关闭"
            ));
        }

        try {
            emitter.send(SseEmitter.event()
                    .name("cancelled")
                    .data(Map.of(
                            "type", "cancelled",
                            "message", "对话已取消",
                            "timestamp", LocalDateTime.now()
                    )));
            emitter.complete();
            activeEmitters.remove(emitterId);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "对话已成功取消"
            ));

        } catch (Exception e) {
            log.error("取消流式对话失败: emitterId={}", emitterId, e);
            return ResponseEntity.ok(Map.of(
                    "success", false,
                    "message", "取消失败: " + e.getMessage()
            ));
        }
    }

    /**
     * 获取活跃连接状态
     *
     * @return 连接状态
     */
    @Operation(summary = "获取活跃连接状态", description = "获取当前活跃的流式连接数量")
    @RequirePermission("ai:chat:query")
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStreamStatus() {
        return ResponseEntity.ok(Map.of(
                "activeConnections", activeEmitters.size(),
                "maxConnections", 100, // 可配置
                "timestamp", LocalDateTime.now()
        ));
    }

    /**
     * 批量取消所有连接
     *
     * @return 操作结果
     */
    @Operation(summary = "批量取消所有连接", description = "关闭所有活跃的流式连接")
    @RequirePermission("ai:chat:manage")
    @DeleteMapping("/all")
    public ResponseEntity<Map<String, Object>> cancelAllStreams() {
        int cancelledCount = 0;

        for (Map.Entry<String, SseEmitter> entry : activeEmitters.entrySet()) {
            try {
                SseEmitter emitter = entry.getValue();
                emitter.send(SseEmitter.event()
                        .name("system_shutdown")
                        .data(Map.of(
                                "type", "system_shutdown",
                                "message", "系统维护，所有连接已关闭",
                                "timestamp", LocalDateTime.now()
                        )));
                emitter.complete();
                cancelledCount++;
            } catch (Exception e) {
                log.warn("关闭连接失败: emitterId={}", entry.getKey(), e);
            }
        }

        activeEmitters.clear();

        return ResponseEntity.ok(Map.of(
                "success", true,
                "cancelledCount", cancelledCount,
                "message", "已关闭所有活跃连接"
        ));
    }

    /**
     * 测试流式连接
     *
     * @return SSE测试响应
     */
    @Operation(summary = "测试流式连接", description = "测试SSE连接是否正常工作")
    @GetMapping("/test")
    public SseEmitter testStream() {
        SseEmitter emitter = new SseEmitter(10000L); // 10秒超时
        String emitterId = generateEmitterId();
        activeEmitters.put(emitterId, emitter);

        emitter.onCompletion(() -> activeEmitters.remove(emitterId));
        emitter.onTimeout(() -> {
            activeEmitters.remove(emitterId);
            try {
                emitter.complete();
            } catch (Exception e) {
                log.warn("测试连接超时处理失败", e);
            }
        });

        executorService.submit(() -> {
            try {
                // 发送测试消息
                for (int i = 1; i <= 5; i++) {
                    emitter.send(SseEmitter.event()
                            .name("test")
                            .data(Map.of(
                                    "message", "测试消息 " + i,
                                    "sequence", i,
                                    "timestamp", LocalDateTime.now()
                            )));

                    Thread.sleep(1000);
                }

                // 发送完成消息
                emitter.send(SseEmitter.event()
                        .name("complete")
                        .data(Map.of(
                                "message", "测试完成",
                                "timestamp", LocalDateTime.now()
                        )));

                emitter.complete();

            } catch (Exception e) {
                log.error("发送测试消息失败", e);
                try {
                    emitter.send(SseEmitter.event()
                            .name("error")
                            .data(Map.of(
                                    "message", "测试失败: " + e.getMessage(),
                                    "timestamp", LocalDateTime.now()
                            )));
                    emitter.complete();
                } catch (IOException ioException) {
                    log.warn("发送错误消息失败", ioException);
                }
            }
        });

        return emitter;
    }

    // ==================== 私有方法 ====================

    /**
     * 处理流式对话
     */
    private void processStreamChat(SseEmitter emitter, String emitterId, ChatRequest request) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            String sessionId = String.valueOf(request.getSessionId());

            // 发送开始事件
            sendEvent(emitter, "start", Map.of(
                    "type", "start",
                    "message", "开始处理对话请求",
                    "sessionId", sessionId,
                    "model", request.getModel(),
                    "timestamp", LocalDateTime.now()
            ));

            // 智能选择模型
            com.smartcampus.ai.entity.AiModel selectedModel = fallbackService.selectOptimalModel(
                    "chat", request.getModel(), userId);

            if (selectedModel == null) {
                sendEvent(emitter, "error", Map.of(
                        "type", "error",
                        "message", "没有可用的AI模型",
                        "timestamp", LocalDateTime.now()
                ));
                emitter.complete();
                return;
            }

            // 如果选择的模型与请求的不同，发送模型切换通知
            if (!selectedModel.getModelId().equals(request.getModel())) {
                sendEvent(emitter, "model_switch", Map.of(
                        "type", "model_switch",
                        "message", "已切换到可用模型",
                        "originalModel", request.getModel(),
                        "selectedModel", selectedModel.getModelId(),
                        "reason", "原模型不可用",
                        "timestamp", LocalDateTime.now()
                ));
            }

            // 记录使用日志开始
            AiUsageAnalyticsService.AiUsageLog usageLog = new AiUsageAnalyticsService.AiUsageLog();
            usageLog.setUserId(userId);
            usageLog.setProviderId(selectedModel.getProviderId());
            usageLog.setModelId(selectedModel.getModelId());
            usageLog.setRequestType("CHAT");
            usageLog.setResponseTime(0L);
            usageLog.setCreatedTime(LocalDateTime.now());

            // ✅ 调用真实AI服务（配置驱动，自动选择Real或Mock实现）
            aiStreamService.streamChat(emitter, selectedModel.getModelId(), request.getMessage(), 
                    SecurityUtils.getCurrentUserId());

            // 更新使用统计
            usageLog.setStatus("SUCCESS");
            usageLog.setTotalTokens(150); // 示例token数
            usageLog.setInputTokens(50);
            usageLog.setOutputTokens(100);
            usageLog.setResponseTime(2000L); // 示例响应时间
            usageAnalyticsService.recordUsage(usageLog);

            // 发送完成事件
            sendEvent(emitter, "complete", Map.of(
                    "type", "complete",
                    "message", "对话完成",
                    "model", selectedModel.getModelId(),
                    "tokens", 150,
                    "responseTime", "2000ms",
                    "timestamp", LocalDateTime.now()
            ));

            emitter.complete();

        } catch (Exception e) {
            log.error("处理流式对话失败: emitterId={}", emitterId, e);
            try {
                sendEvent(emitter, "error", Map.of(
                        "type", "error",
                        "message", "处理对话失败: " + e.getMessage(),
                        "timestamp", LocalDateTime.now()
                ));
                emitter.complete();
            } catch (Exception finalException) {
                log.warn("发送最终错误消息失败", finalException);
            }
        } finally {
            activeEmitters.remove(emitterId);
        }
    }

    /**
     * 发送SSE事件
     */
    private void sendEvent(SseEmitter emitter, String eventName, Object data) {
        try {
            emitter.send(SseEmitter.event().name(eventName).data(data));
        } catch (IOException e) {
            log.warn("发送SSE事件失败: event={}", eventName, e);
        }
    }

    /**
     * 生成发射器ID
     */
    private String generateEmitterId() {
        return "emitter_" + System.currentTimeMillis() + "_" +
               UUID.randomUUID().toString().substring(0, 8);
    }
}