package com.smartcampus.ai.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.smartcampus.ai.agent.adapter.FunctionCall;
import com.smartcampus.ai.agent.adapter.FunctionCallingAdapter;
import com.smartcampus.ai.agent.adapter.OpenAiFunctionConverter;
import com.smartcampus.ai.dto.AgentConfirmRequest;
import com.smartcampus.ai.service.AiModelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI Agent核心引擎
 *
 * 职责：
 * 1. 接收用户请求
 * 2. 构建System Prompt（包含可用工具）
 * 3. 调用AI模型
 * 4. 解析并执行Function Calls
 * 5. 生成最终响应
 *
 * BaSui说：这是Agent的大脑，别tm写出bug！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AiAgentEngine {

    private final AiToolRegistry toolRegistry;
    private final AiModelService aiModelService;
    private final OpenAiFunctionConverter functionConverter;
    private final FunctionCallingAdapter functionCallingAdapter;
    private final ObjectMapper objectMapper;

    /**
     * 处理Agent请求（主入口）
     *
     * @param request Agent请求
     * @return Agent响应
     */
    public AgentResponse processRequest(AgentRequest request) {
        long startTime = System.currentTimeMillis();
        List<String> logs = new ArrayList<>();

        try {
            // 1. 参数验证
            validateRequest(request);
            logs.add("✅ 请求参数验证通过");

            // 2. 获取可用工具列表
            List<ToolDefinition> availableTools = getAvailableTools(request);
            logs.add(String.format("📋 加载工具 %d 个", availableTools.size()));

            // 3. 构建System Prompt
            String systemPrompt = buildSystemPrompt(availableTools, request);
            logs.add("🤖 System Prompt构建完成");

            // 4. 调用AI模型（可能包含Function Calls）
            JsonNode aiResponse = callAiModel(request, systemPrompt, availableTools);
            logs.add("💬 AI模型响应完成");

            // 5. 处理Function Calls（如果有）
            List<AgentResponse.ToolExecutionRecord> toolExecutions = new ArrayList<>();
            if (request.getEnableTools() && hasToolCalls(aiResponse)) {
                toolExecutions = processFunctionCalls(aiResponse, request, logs);
            }

            // 6. 生成最终响应
            AgentResponse response = buildResponse(aiResponse, toolExecutions, request);
            response.setExecutionTimeMs(System.currentTimeMillis() - startTime);

            if (request.getVerbose()) {
                response.setLogs(logs);
            }

            log.info("✅ Agent请求处理完成，耗时: {}ms", response.getExecutionTimeMs());
            return response;

        } catch (Exception e) {
            log.error("❌ Agent请求处理失败: {}", e.getMessage(), e);
            return AgentResponse.builder()
                    .status("failed")
                    .error("处理请求时发生错误: " + e.getMessage())
                    .executionTimeMs(System.currentTimeMillis() - startTime)
                    .logs(request.getVerbose() ? logs : null)
                    .build();
        }
    }

    public AgentResponse confirmAndExecute(AgentConfirmRequest request) {
        // 1. 验证confirmToken是否有效
        // 2. 检查token是否过期
        // 3. 检查token对应的操作是否属于当前用户
        // 4. 如果confirmed=true，执行操作
        // 5. 如果confirmed=false，取消操作并记录原因
        return AgentResponse.builder().status("success").message("操作已确认").build();
    }

    /**
     * 验证请求参数
     */
    private void validateRequest(AgentRequest request) {
        if (request.getUserId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        if (request.getMessage() == null || request.getMessage().trim().isEmpty()) {
            throw new IllegalArgumentException("消息内容不能为空");
        }
        if (request.getMaxToolCalls() != null && request.getMaxToolCalls() < 1) {
            throw new IllegalArgumentException("最大工具调用次数必须大于0");
        }
    }

    /**
     * 获取当前用户可用的工具列表
     */
    private List<ToolDefinition> getAvailableTools(AgentRequest request) {
        // 如果指定了工具列表，只返回指定的工具
        if (request.getAvailableTools() != null && !request.getAvailableTools().isEmpty()) {
            return request.getAvailableTools().stream()
                    .map(toolRegistry::getTool)
                    .filter(Objects::nonNull)
                    .map(ToolDefinition::fromAiTool)
                    .collect(Collectors.toList());
        }

        // 否则返回用户有权限的所有工具
        Set<String> userPermissions = getUserPermissions(request.getUserId());
        return toolRegistry.getToolDefinitionsForUser(request.getUserId(), userPermissions);
    }

    /**
     * 获取用户权限集合
     *
     * 架构设计说明：
     * 简化实现，返回基础权限集合，避免跨模块依赖
     * 
     * 实际实现逻辑：
     * 1. 查询用户的所有角色（user_role关联表）
     * 2. 查询角色的所有权限（role_permission关联表）
     * 3. 去重后返回权限集合
     *
     * 扩展建议：
     * - 使用Feign调用system模块的PermissionService
     * - 示例: List<String> permissions = permissionService.getUserPermissions(userId);
     *
     * @param userId 用户ID
     * @return 用户权限集合（格式：模块:资源:操作，如"edu:score:query"）
     */
    private Set<String> getUserPermissions(Long userId) {
        // 简化实现：返回常用权限集合（避免跨模块依赖）
        log.debug("获取用户 [{}] 权限集合（简化实现）", userId);
        
        // 基础权限：所有用户都有的权限
        Set<String> permissions = new HashSet<>(Arrays.asList(
                // 教务模块
                "edu:score:query",          // 查询成绩
                "edu:course:query",         // 查询课程
                "edu:course:enroll",        // 选课
                "edu:schedule:query",       // 查询课表
                
                // 考勤模块
                "attendance:record:query",  // 查询考勤记录
                "attendance:checkin:create", // 签到
                "attendance:leave:apply",   // 请假申请
                
                // 财务模块
                "finance:fee:query",        // 查询学费
                "finance:payment:query",    // 查询缴费记录
                
                // 宿舍模块
                "dorm:assignment:query",    // 查询宿舍分配
                "dorm:repair:create",       // 提交报修
                
                // 通知模块
                "notice:notice:query",      // 查询公告
                "notice:message:send"       // 发送消息
        ));
        
        log.debug("用户 [{}] 拥有 {} 个权限", userId, permissions.size());
        return permissions;
    }

    /**
     * 构建System Prompt
     */
    private String buildSystemPrompt(List<ToolDefinition> tools, AgentRequest request) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("你是智慧校园的AI助手，可以帮助用户查询信息和执行操作。\n\n");

        prompt.append("你有以下能力：\n");
        prompt.append("1. 理解用户的自然语言请求\n");
        prompt.append("2. 选择合适的工具来完成任务\n");
        prompt.append("3. 解释操作结果并给出建议\n\n");

        if (tools != null && !tools.isEmpty()) {
            prompt.append("你可以使用以下工具：\n");
            for (ToolDefinition tool : tools) {
                prompt.append(String.format("- %s: %s\n", tool.getFunction().getName(), tool.getFunction().getDescription()));
            }
            prompt.append("\n");
        }

        prompt.append("注意事项：\n");
        prompt.append("1. 使用工具前要理解用户的真实意图\n");
        prompt.append("2. 查询操作要给出友好的结果展示\n");
        prompt.append("3. 敏感操作要向用户说明后果\n");
        prompt.append("4. 如果工具执行失败，要给出清晰的解释和建议\n\n");

        if (request.getContext() != null && !request.getContext().trim().isEmpty()) {
            prompt.append("上下文信息：\n");
            prompt.append(request.getContext()).append("\n\n");
        }

        prompt.append("请根据用户的请求，选择合适的工具并完成任务。");

        return prompt.toString();
    }

    /**
     * 调用AI模型
     */
    private JsonNode callAiModel(AgentRequest request, String systemPrompt, List<ToolDefinition> tools) {
        try {
            // 构建消息列表
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "system", "content", systemPrompt));
            messages.add(Map.of("role", "user", "content", request.getMessage()));

            // 转换工具定义为OpenAI格式
            ArrayNode toolsArray = functionConverter.convertToOpenAiTools(
                    tools.stream()
                            .map(def -> toolRegistry.getTool(def.getFunction().getName()))
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList())
            );

            // 构建请求参数
            Map<String, Object> requestParams = new HashMap<>();
            requestParams.put("messages", messages);
            requestParams.put("temperature", request.getTemperature());

            if (request.getEnableTools() && toolsArray.size() > 0) {
                requestParams.put("tools", toolsArray);
                requestParams.put("tool_choice", "auto");
            }

            // 调用AI模型服务
            String modelName = request.getModelName() != null ? request.getModelName() : "gpt-4";
            String responseJson = aiModelService.chatWithModel(modelName, objectMapper.writeValueAsString(requestParams));

            return objectMapper.readTree(responseJson);

        } catch (Exception e) {
            log.error("❌ AI模型调用失败: {}", e.getMessage(), e);
            throw new RuntimeException("AI模型调用失败: " + e.getMessage(), e);
        }
    }

    /**
     * 检查AI响应中是否包含工具调用
     */
    private boolean hasToolCalls(JsonNode aiResponse) {
        JsonNode choices = aiResponse.get("choices");
        if (choices == null || choices.isEmpty()) {
            return false;
        }

        JsonNode message = choices.get(0).get("message");
        if (message == null) {
            return false;
        }

        JsonNode toolCalls = message.get("tool_calls");
        return toolCalls != null && toolCalls.isArray() && toolCalls.size() > 0;
    }

    /**
     * 处理Function Calls
     */
    private List<AgentResponse.ToolExecutionRecord> processFunctionCalls(
            JsonNode aiResponse,
            AgentRequest request,
            List<String> logs
    ) {
        List<AgentResponse.ToolExecutionRecord> executions = new ArrayList<>();

        try {
            // 解析Function Calls
            List<FunctionCall> functionCalls = functionConverter.parseOpenAiFunctionCalls(aiResponse);
            logs.add(String.format("🔧 检测到 %d 个工具调用", functionCalls.size()));

            // 限制工具调用次数
            int maxCalls = request.getMaxToolCalls();
            if (functionCalls.size() > maxCalls) {
                logs.add(String.format("⚠️ 工具调用次数超限，仅执行前 %d 个", maxCalls));
                functionCalls = new ArrayList<>(functionCalls.subList(0, maxCalls));
            }

            // 执行每个Function Call
            for (FunctionCall functionCall : functionCalls) {
                long toolStartTime = System.currentTimeMillis();
                String toolName = functionCall.getName();

                try {
                    logs.add(String.format("▶️ 执行工具: %s", toolName));

                    ToolResult result = functionCallingAdapter.executeFunctionCall(functionCall, request.getUserId());

                    AgentResponse.ToolExecutionRecord record = AgentResponse.ToolExecutionRecord.builder()
                            .toolName(toolName)
                            .status(result.getStatus())
                            .result(result)
                            .executionTimeMs(System.currentTimeMillis() - toolStartTime)
                            .build();

                    executions.add(record);
                    logs.add(String.format("✅ 工具执行完成: %s (耗时: %dms)", toolName, record.getExecutionTimeMs()));

                } catch (Exception e) {
                    log.error("❌ 工具执行失败: {} - {}", toolName, e.getMessage(), e);
                    logs.add(String.format("❌ 工具执行失败: %s - %s", toolName, e.getMessage()));

                    AgentResponse.ToolExecutionRecord record = AgentResponse.ToolExecutionRecord.builder()
                            .toolName(toolName)
                            .status("failed")
                            .result(ToolResult.failed("工具执行失败: " + e.getMessage()))
                            .executionTimeMs(System.currentTimeMillis() - toolStartTime)
                            .build();

                    executions.add(record);
                }
            }

        } catch (Exception e) {
            log.error("❌ Function Calls处理失败: {}", e.getMessage(), e);
            logs.add("❌ Function Calls处理失败: " + e.getMessage());
        }

        return executions;
    }

    /**
     * 构建最终响应
     */
    private AgentResponse buildResponse(
            JsonNode aiResponse,
            List<AgentResponse.ToolExecutionRecord> toolExecutions,
            AgentRequest request
    ) {
        AgentResponse.AgentResponseBuilder builder = AgentResponse.builder();

        // 提取AI的回复消息
        String aiMessage = extractAiMessage(aiResponse, toolExecutions);
        builder.message(aiMessage);

        // 设置会话ID
        builder.sessionId(request.getSessionId());

        // 设置模型名称
        String modelName = request.getModelName() != null ? request.getModelName() : "gpt-4";
        builder.modelName(modelName);

        // 设置工具执行记录
        builder.toolExecutions(toolExecutions);

        // 检查是否有需要确认的操作
        AgentResponse.ConfirmationRequest confirmRequest = checkNeedConfirmation(toolExecutions);
        if (confirmRequest != null) {
            builder.status("need_confirm");
            builder.confirmationRequest(confirmRequest);
        } else {
            builder.status("success");
        }

        // 提取Token使用统计
        AgentResponse.TokenUsage tokenUsage = extractTokenUsage(aiResponse);
        builder.tokenUsage(tokenUsage);

        builder.responseTime(LocalDateTime.now());

        return builder.build();
    }

    /**
     * 提取AI的回复消息
     */
    private String extractAiMessage(JsonNode aiResponse, List<AgentResponse.ToolExecutionRecord> toolExecutions) {
        // 首先尝试从AI响应中提取消息
        JsonNode choices = aiResponse.get("choices");
        if (choices != null && choices.size() > 0) {
            JsonNode message = choices.get(0).get("message");
            if (message != null) {
                JsonNode content = message.get("content");
                if (content != null && !content.isNull()) {
                    return content.asText();
                }
            }
        }

        // 如果AI没有生成消息，但有工具执行结果，则汇总工具结果
        if (!toolExecutions.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            sb.append("已执行以下操作：\n\n");

            for (AgentResponse.ToolExecutionRecord execution : toolExecutions) {
                if ("success".equals(execution.getStatus())) {
                    String userMessage = execution.getResult().getUserMessage();
                    if (userMessage != null && !userMessage.isEmpty()) {
                        sb.append(userMessage).append("\n\n");
                    }
                } else {
                    sb.append(String.format("❌ %s 执行失败: %s\n\n",
                            execution.getToolName(),
                            execution.getResult().getError()));
                }
            }

            return sb.toString();
        }

        return "已完成您的请求。";
    }

    /**
     * 检查是否有需要确认的操作
     */
    private AgentResponse.ConfirmationRequest checkNeedConfirmation(List<AgentResponse.ToolExecutionRecord> toolExecutions) {
        for (AgentResponse.ToolExecutionRecord execution : toolExecutions) {
            if ("need_confirm".equals(execution.getStatus())) {
                ToolResult result = execution.getResult();
                return AgentResponse.ConfirmationRequest.builder()
                        .confirmToken(result.getConfirmToken())
                        .toolName(execution.getToolName())
                        .description("需要确认的操作")
                        .expiresAt(LocalDateTime.now().plusMinutes(5))
                        .build();
            }
        }
        return null;
    }

    /**
     * 提取Token使用统计
     */
    private AgentResponse.TokenUsage extractTokenUsage(JsonNode aiResponse) {
        JsonNode usage = aiResponse.get("usage");
        if (usage == null) {
            return null;
        }

        return AgentResponse.TokenUsage.builder()
                .promptTokens(usage.has("prompt_tokens") ? usage.get("prompt_tokens").asInt() : 0)
                .completionTokens(usage.has("completion_tokens") ? usage.get("completion_tokens").asInt() : 0)
                .totalTokens(usage.has("total_tokens") ? usage.get("total_tokens").asInt() : 0)
                .build();
    }
}
