package com.smartcampus.ai.agent.adapter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.ai.agent.AiTool;
import com.smartcampus.ai.agent.AiToolRegistry;
import com.smartcampus.ai.agent.ToolResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Function Calling适配器
 *
 * 处理AI模型的Function Calling请求，执行对应的工具
 * BaSui说：这是AI和工具之间的翻译官！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FunctionCallingAdapter {

    private final AiToolRegistry toolRegistry;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 执行Function Call
     *
     * BaSui强调：这是核心方法，必须处理好异常，别tm让系统崩了！
     *
     * @param functionCall Function Call对象
     * @param userId 当前用户ID
     * @return 工具执行结果
     */
    public ToolResult executeFunctionCall(FunctionCall functionCall, Long userId) {
        long startTime = System.currentTimeMillis();

        try {
            // 1. 校验参数
            if (functionCall == null) {
                log.error("艹！FunctionCall为空，这是哪个SB传的参数？");
                return ToolResult.failed("Function Call参数为空");
            }

            String functionName = functionCall.getName();
            if (functionName == null || functionName.trim().isEmpty()) {
                log.error("艹！Function名称为空，AI模型抽风了？");
                return ToolResult.failed("Function名称为空");
            }

            // 2. 获取工具
            AiTool tool = toolRegistry.getTool(functionName);
            if (tool == null) {
                log.error("⚠️ 工具 [{}] 不存在，AI调用了不存在的工具！", functionName);
                return ToolResult.failed("工具不存在: " + functionName);
            }

            // 3. 检查工具是否启用
            if (!tool.isEnabled()) {
                log.warn("⚠️ 工具 [{}] 已禁用，拒绝执行", functionName);
                return ToolResult.failed("工具已禁用: " + functionName);
            }

            // 4. 解析参数
            JsonNode params = parseArguments(functionCall.getArguments());
            if (params == null) {
                log.error("艹！参数解析失败，AI给的参数格式不对！arguments: {}",
                        functionCall.getArguments());
                return ToolResult.failed("参数解析失败");
            }

            // 5. 执行工具
            log.info("🚀 开始执行工具 [{}]，用户ID: {}，参数: {}",
                    functionName, userId, params.toString());

            ToolResult result = tool.execute(params, userId);

            // 6. 记录执行时间
            long executionTime = System.currentTimeMillis() - startTime;
            result.setExecutionTime(executionTime);

            log.info("✅ 工具 [{}] 执行完成，耗时: {}ms，状态: {}",
                    functionName, executionTime, result.getStatus());

            return result;

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("❌ 工具执行失败，Function: {}，用户: {}，耗时: {}ms，错误: {}",
                    (functionCall != null ? functionCall.getName() : "unknown"), userId, executionTime, e.getMessage(), e);

            return ToolResult.builder()
                    .status("failed")
                    .error(e.getMessage())
                    .message("工具执行异常: " + e.getMessage())
                    .userMessage("操作失败，请稍后重试")
                    .executionTime(executionTime)
                    .build();
        }
    }

    /**
     * 批量执行Function Calls
     *
     * BaSui说：有时候AI一次要调用多个工具，得批量处理！
     *
     * @param functionCalls Function Call列表
     * @param userId 当前用户ID
     * @return 工具执行结果列表
     */
    public java.util.List<ToolResult> executeFunctionCalls(
            java.util.List<FunctionCall> functionCalls, Long userId) {

        if (functionCalls == null || functionCalls.isEmpty()) {
            log.warn("艹！Function Call列表为空，没有工具需要执行");
            return java.util.Collections.emptyList();
        }

        log.info("🚀 批量执行工具，共 {} 个，用户ID: {}", functionCalls.size(), userId);

        return functionCalls.stream()
                .map(call -> executeFunctionCall(call, userId))
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 解析参数字符串为JsonNode
     *
     * BaSui提醒：AI返回的参数是JSON字符串，得解析成对象！
     *
     * @param arguments 参数字符串
     * @return JsonNode对象
     */
    private JsonNode parseArguments(String arguments) {
        if (arguments == null || arguments.trim().isEmpty()) {
            log.debug("参数为空，返回空对象");
            return objectMapper.createObjectNode();
        }

        try {
            return objectMapper.readTree(arguments);
        } catch (Exception e) {
            log.error("艹！参数解析失败，JSON格式不对！arguments: {}, error: {}",
                    arguments, e.getMessage());
            return null;
        }
    }

    /**
     * 验证Function Call格式
     *
     * @param functionCall Function Call对象
     * @return true-格式正确，false-格式错误
     */
    public boolean validateFunctionCall(FunctionCall functionCall) {
        if (functionCall == null) {
            return false;
        }

        if (functionCall.getName() == null || functionCall.getName().trim().isEmpty()) {
            log.warn("⚠️ Function名称为空");
            return false;
        }

        if (!toolRegistry.hasTool(functionCall.getName())) {
            log.warn("⚠️ 工具 [{}] 不存在", functionCall.getName());
            return false;
        }

        return true;
    }

    /**
     * 构建Function Call结果消息
     *
     * 将工具执行结果转换为AI模型需要的格式
     * BaSui说：AI执行完工具后，得把结果反馈给它！
     *
     * @param functionCall 原始Function Call
     * @param result 工具执行结果
     * @return 结果消息（JSON字符串）
     */
    public String buildFunctionResultMessage(FunctionCall functionCall, ToolResult result) {
        try {
            java.util.Map<String, Object> resultMap = new java.util.HashMap<>();
            resultMap.put("name", functionCall.getName());
            resultMap.put("status", result.getStatus());

            if (result.getData() != null) {
                resultMap.put("data", result.getData());
            }

            if (result.getMessage() != null) {
                resultMap.put("message", result.getMessage());
            }

            if (result.getError() != null) {
                resultMap.put("error", result.getError());
            }

            return objectMapper.writeValueAsString(resultMap);

        } catch (Exception e) {
            log.error("艹！构建结果消息失败: {}", e.getMessage());
            return "{\"status\":\"failed\",\"error\":\"结果序列化失败\"}";
        }
    }
}
