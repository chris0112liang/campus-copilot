package com.smartcampus.ai.controller;

import com.smartcampus.ai.dto.ChatRequest;

import com.smartcampus.ai.entity.AiChatMessage;
import com.smartcampus.ai.entity.AiChatSession;
import com.smartcampus.ai.service.AiChatService;
import com.smartcampus.ai.service.AiModelService;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.util.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI智能对话Controller
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 提供AI智能对话相关的API接口
 */
@Slf4j
@RestController
@RequestMapping("/api/ai/chat")
@Tag(name = "AI智能对话", description = "AI智能对话相关接口")
@RequiredArgsConstructor
public class AiChatController {

    private final AiChatService aiChatService;
    private final AiModelService aiModelService;

    /**
     * 检查AI服务状态
     *
     * @return AI服务状态信息
     */
    @Operation(summary = "检查AI服务状态", description = "检查AI服务的配置和可用性状态")
    @GetMapping("/status")
    public ApiResult<Map<String, Object>> checkAiStatus() {
        Map<String, Object> status = new HashMap<>();

        // 检查支持的模型
        List<String> supportedModels = aiModelService.getSupportedModels();
        status.put("supportedModels", supportedModels);

        // 检查可用的模型
        List<String> availableModels = new ArrayList<>();
        boolean anyConfigured = false;

        for (String model : supportedModels) {
            boolean isAvailable = aiModelService.isModelAvailable(model);
            if (isAvailable) {
                availableModels.add(model);
                anyConfigured = true;
            }
        }

        status.put("availableModels", availableModels);
        status.put("anyConfigured", anyConfigured);
        status.put("serviceEnabled", anyConfigured);

        if (!anyConfigured) {
            status.put("message", "AI服务未配置：请配置至少一个AI服务的API密钥（OpenAI、DeepSeek、Gemini或z.ai）");
        } else {
            status.put("message", "AI服务已配置，可用模型：" + String.join(", ", availableModels));
        }

        return ApiResult.success(status);
    }

    /**
     * 创建新的聊天会话
     *
     * @param title 会话标题
     * @return 会话ID
     */
    @Operation(summary = "创建聊天会话", description = "创建一个新的AI对话会话")
    @RequirePermission("ai:chat:create")
    @PostMapping("/session/create")
    public ApiResult<Long> createSession(@RequestParam String title) {
        Long userId = SecurityUtils.getCurrentUserId();
        Long sessionId = aiChatService.createChatSession(userId, title);
        return ApiResult.success(sessionId);
    }

    /**
     * 发送消息
     *
     * @param request 聊天请求
     * @return AI回复消息
     */
    @Operation(summary = "发送消息", description = "发送消息给AI并获取回复")
    @RequirePermission("ai:chat:create")
    @PostMapping("/send")
    public ApiResult<AiChatMessage> sendMessage(@Valid @RequestBody ChatRequest request) {
        AiChatMessage response = aiChatService.sendMessage(request);
        return ApiResult.success(response);
    }

    /**
     * 获取会话历史
     *
     * @param sessionId 会话ID
     * @return 消息列表
     */
    @Operation(summary = "获取会话历史", description = "获取指定会话的所有消息记录")
    @RequirePermission("ai:chat:query")
    @GetMapping("/session/{sessionId}/history")
    public ApiResult<List<AiChatMessage>> getChatHistory(
            @Parameter(description = "会话ID") @PathVariable Long sessionId) {
        List<AiChatMessage> messages = aiChatService.getChatHistory(sessionId);
        return ApiResult.success(messages);
    }

    /**
     * 获取用户会话列表
     *
     * @return 会话列表
     */
    @Operation(summary = "获取用户会话列表", description = "获取当前用户的所有聊天会话")
    @RequirePermission("ai:chat:query")
    @GetMapping("/sessions")
    public ApiResult<List<AiChatSession>> getUserSessions() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<AiChatSession> sessions = aiChatService.getUserSessions(userId);
        return ApiResult.success(sessions);
    }

    /**
     * 删除会话
     *
     * @param sessionId 会话ID
     * @return 删除结果
     */
    @Operation(summary = "删除会话", description = "删除指定的聊天会话及其所有消息")
    @RequirePermission("ai:chat:delete")
    @DeleteMapping("/session/{sessionId}")
    public ApiResult<Boolean> deleteSession(
            @Parameter(description = "会话ID") @PathVariable Long sessionId) {
        Boolean result = aiChatService.deleteSession(sessionId);
        return ApiResult.success(result);
    }

    /**
     * 清空会话消息
     *
     * @param sessionId 会话ID
     * @return 清空结果
     */
    @Operation(summary = "清空会话消息", description = "清空指定会话的所有消息，但保留会话")
    @RequirePermission("ai:chat:delete")
    @DeleteMapping("/session/{sessionId}/messages")
    public ApiResult<Boolean> clearSessionMessages(
            @Parameter(description = "会话ID") @PathVariable Long sessionId) {
        Boolean result = aiChatService.clearSessionMessages(sessionId);
        return ApiResult.success(result);
    }
}