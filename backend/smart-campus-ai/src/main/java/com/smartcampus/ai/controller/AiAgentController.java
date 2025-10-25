package com.smartcampus.ai.controller;

import com.smartcampus.ai.agent.AgentRequest;
import com.smartcampus.ai.agent.AgentResponse;
import com.smartcampus.ai.agent.AiAgentEngine;
import com.smartcampus.ai.agent.AiToolRegistry;
import com.smartcampus.ai.agent.ToolDefinition;
import com.smartcampus.ai.dto.AgentChatRequest;
import com.smartcampus.ai.dto.AgentConfirmRequest;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.util.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.smartcampus.system.service.MenuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * AI Agent控制器
 *
 * 提供Agent对话、工具查询、操作确认等功能
 * BaSui说：Agent是AI的大脑，必须稳定可靠！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
@Tag(name = "AI Agent", description = "AI Agent功能模块")
public class AiAgentController {

    private final AiAgentEngine agentEngine;
    private final AiToolRegistry toolRegistry;
    private final MenuService menuService;

    /**
     * Agent对话
     *
     * 核心API：接收用户消息，调用Agent处理，返回AI响应
     * 支持工具调用、多轮对话
     *
     * @param request 对话请求
     * @return Agent响应
     */
    @PostMapping("/chat")
    @PreAuthorize("hasAuthority('ai:agent:chat')")
    @Operation(summary = "Agent对话", description = "发送消息给Agent，Agent会自动选择工具完成任务")
    public ApiResult<AgentResponse> chat(@Valid @RequestBody AgentChatRequest request) {
        try {
            log.info("📨 收到Agent对话请求，userId: {}, message: {}", SecurityUtils.getCurrentUserId(), request.getMessage());

            // 构建Agent请求
            AgentRequest agentRequest = AgentRequest.builder()
                    .userId(SecurityUtils.getCurrentUserId())
                    .message(request.getMessage())
                    .sessionId(request.getSessionId())
                    .modelName(request.getModelName())
                    .enableTools(request.getEnableTools())
                    .availableTools(request.getAvailableTools())
                    .maxToolCalls(request.getMaxToolCalls())
                    .stream(request.getStream())
                    .temperature(request.getTemperature())
                    .context(request.getContext())
                    .verbose(request.getVerbose())
                    .build();

            // 调用Agent引擎处理
            AgentResponse response = agentEngine.processRequest(agentRequest);

            log.info("✅ Agent对话完成，status: {}, executionTime: {}ms",
                    response.getStatus(), response.getExecutionTimeMs());

            return ApiResult.success(response);

        } catch (Exception e) {
            log.error("❌ Agent对话失败: {}", e.getMessage(), e);
            return ApiResult.error("Agent处理失败: " + e.getMessage());
        }
    }

    /**
     * 确认敏感操作
     *
     * 当Agent执行敏感操作时，会返回need_confirm状态和confirmToken
     * 用户确认后，调用此API完成操作
     *
     * @param request 确认请求
     * @return 操作结果
     */
    @PostMapping("/confirm")
    @PreAuthorize("hasAuthority('ai:agent:confirm')")
    @Operation(summary = "确认敏感操作", description = "确认Agent需要执行的敏感操作")
    public ApiResult<AgentResponse> confirm(@Valid @RequestBody AgentConfirmRequest request) {
        try {
            log.info("🔐 收到操作确认请求，userId: {}, token: {}, confirmed: {}",
                    SecurityUtils.getCurrentUserId(), request.getConfirmToken(), request.getConfirmed());

            AgentResponse response = agentEngine.confirmAndExecute(request);

            log.info("✅ 操作确认完成");
            return ApiResult.success(response);

        } catch (Exception e) {
            log.error("❌ 操作确认失败: {}", e.getMessage(), e);
            return ApiResult.error("操作确认失败: " + e.getMessage());
        }
    }

    /**
     * 获取可用工具列表
     *
     * 返回当前用户有权限使用的所有工具
     * 前端可以用来展示Agent的能力
     *
     * @return 工具列表
     */
    @GetMapping("/tools")
    @PreAuthorize("hasAuthority('ai:agent:tools')")
    @Operation(summary = "获取可用工具列表", description = "查询当前用户可以使用的所有AI工具")
    public ApiResult<List<ToolDefinition>> getAvailableTools() {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            log.info("🔧 查询可用工具，userId: {}", userId);

            Set<String> userPermissions = getUserPermissions(userId);

            List<ToolDefinition> tools = toolRegistry.getToolDefinitionsForUser(userId, userPermissions);

            log.info("✅ 查询完成，可用工具数: {}", tools.size());
            return ApiResult.success(tools);

        } catch (Exception e) {
            log.error("❌ 查询可用工具失败: {}", e.getMessage(), e);
            return ApiResult.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取工具统计信息
     *
     * 返回所有工具的统计信息（工具数量、分类等）
     *
     * @return 统计信息
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('ai:agent:statistics')")
    @Operation(summary = "获取工具统计信息", description = "查询AI工具的统计信息")
    public ApiResult<Map<String, Object>> getStatistics() {
        try {
            log.info("📊 查询工具统计信息");

            Map<String, Object> stats = toolRegistry.getStatistics();

            log.info("✅ 查询完成");
            return ApiResult.success(stats);

        } catch (Exception e) {
            log.error("❌ 查询统计信息失败: {}", e.getMessage(), e);
            return ApiResult.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户权限集合
     */
    private Set<String> getUserPermissions(Long userId) {
        return new HashSet<>(menuService.getPermissionsByUserId(userId));
    }
}
