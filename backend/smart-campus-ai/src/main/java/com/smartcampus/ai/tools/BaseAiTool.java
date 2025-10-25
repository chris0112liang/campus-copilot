package com.smartcampus.ai.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.smartcampus.ai.agent.AiTool;
import com.smartcampus.ai.agent.ToolResult;
import com.smartcampus.ai.security.AiToolPermissionChecker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * AI工具基类
 *
 * 提供通用的工具实现方法
 * BaSui说：公共逻辑抽取到基类，别tm每个工具都重复写！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@RequiredArgsConstructor
public abstract class BaseAiTool implements AiTool {

    protected final AiToolPermissionChecker permissionChecker;
    protected final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 执行工具（模板方法）
     *
     * BaSui说：这是模板方法模式，先检查权限，再执行具体逻辑！
     *
     * @param params 工具参数
     * @param userId 当前用户ID
     * @return 执行结果
     */
    @Override
    public ToolResult execute(JsonNode params, Long userId) throws Exception {
        long startTime = System.currentTimeMillis();

        try {
            // 1. 参数校验
            ToolResult validationResult = validateParams(params);
            if (validationResult != null && !validationResult.isSuccess()) {
                return validationResult;
            }

            // 2. 权限校验
            if (!permissionChecker.checkPermission(userId, this, params)) {
                log.warn("⚠️ 用户 [{}] 权限不足，拒绝执行工具 [{}]", userId, getName());
                return ToolResult.denied("您没有权限执行此操作");
            }

            // 3. 敏感操作检查
            if (isSensitive() && !permissionChecker.checkSensitiveOperation(userId, this, params)) {
                log.warn("⚠️ 用户 [{}] 敏感操作权限不足，拒绝执行工具 [{}]", userId, getName());
                return ToolResult.denied("敏感操作权限不足");
            }

            // 4. 执行具体业务逻辑
            log.info("🚀 执行工具 [{}]，用户: {}", getName(), userId);
            ToolResult result = doExecute(params, userId);

            // 5. 记录执行时间
            long executionTime = System.currentTimeMillis() - startTime;
            result.setExecutionTime(executionTime);

            log.info("✅ 工具 [{}] 执行成功，耗时: {}ms", getName(), executionTime);
            return result;

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("❌ 工具 [{}] 执行失败，用户: {}, 耗时: {}ms, 错误: {}",
                    getName(), userId, executionTime, e.getMessage(), e);

            return ToolResult.builder()
                    .status("failed")
                    .error(e.getMessage())
                    .message("执行失败: " + e.getMessage())
                    .userMessage("操作失败，请稍后重试")
                    .executionTime(executionTime)
                    .build();
        }
    }

    /**
     * 参数校验（子类可覆盖）
     *
     * @param params 参数
     * @return 校验结果，null表示通过
     */
    protected ToolResult validateParams(JsonNode params) {
        // 默认不校验，子类可覆盖
        return null;
    }

    /**
     * 执行具体业务逻辑（子类必须实现）
     *
     * BaSui强调：这是抽象方法，每个工具必须实现自己的逻辑！
     *
     * @param params 工具参数
     * @param userId 当前用户ID
     * @return 执行结果
     * @throws Exception 执行异常
     */
    protected abstract ToolResult doExecute(JsonNode params, Long userId) throws Exception;

    /**
     * 工具是否启用（默认启用）
     *
     * @return true表示启用
     */
    @Override
    public boolean isEnabled() {
        return true; // 默认所有工具启用
    }

    /**
     * 从参数中获取Long类型值
     *
     * @param params 参数
     * @param fieldName 字段名
     * @return Long值，不存在返回null
     */
    protected Long getLongParam(JsonNode params, String fieldName) {
        if (params == null || !params.has(fieldName)) {
            return null;
        }
        return params.get(fieldName).asLong();
    }

    /**
     * 从参数中获取String类型值
     *
     * @param params 参数
     * @param fieldName 字段名
     * @return String值，不存在返回null
     */
    protected String getStringParam(JsonNode params, String fieldName) {
        if (params == null || !params.has(fieldName)) {
            return null;
        }
        return params.get(fieldName).asText();
    }

    /**
     * 从参数中获取Integer类型值
     *
     * @param params 参数
     * @param fieldName 字段名
     * @return Integer值，不存在返回null
     */
    protected Integer getIntParam(JsonNode params, String fieldName) {
        if (params == null || !params.has(fieldName)) {
            return null;
        }
        return params.get(fieldName).asInt();
    }

    /**
     * 从参数中获取Boolean类型值
     *
     * @param params 参数
     * @param fieldName 字段名
     * @return Boolean值，不存在返回null
     */
    protected Boolean getBooleanParam(JsonNode params, String fieldName) {
        if (params == null || !params.has(fieldName)) {
            return null;
        }
        return params.get(fieldName).asBoolean();
    }

    /**
     * 检查必填参数
     *
     * @param params 参数
     * @param requiredFields 必填字段列表
     * @return 校验结果，null表示通过
     */
    protected ToolResult checkRequiredParams(JsonNode params, String... requiredFields) {
        if (params == null) {
            return ToolResult.failed("参数不能为空");
        }

        for (String field : requiredFields) {
            if (!params.has(field) || params.get(field).isNull()) {
                return ToolResult.failed("缺少必填参数: " + field);
            }
        }

        return null;
    }

    /**
     * 创建JSON Schema的属性节点
     *
     * BaSui说：这个方法简化JSON Schema创建，别tm每次都手写！
     *
     * @param type 类型
     * @param description 描述
     * @return 属性节点
     */
    protected ObjectNode createSchemaProperty(String type, String description) {
        ObjectNode prop = objectMapper.createObjectNode();
        prop.put("type", type);
        prop.put("description", description);
        return prop;
    }

    /**
     * 创建带枚举的JSON Schema属性
     *
     * @param type 类型
     * @param description 描述
     * @param enumValues 枚举值
     * @return 属性节点
     */
    protected ObjectNode createEnumProperty(String type, String description, String... enumValues) {
        ObjectNode prop = createSchemaProperty(type, description);
        var enumArray = objectMapper.createArrayNode();
        for (String value : enumValues) {
            enumArray.add(value);
        }
        prop.set("enum", enumArray);
        return prop;
    }
}
