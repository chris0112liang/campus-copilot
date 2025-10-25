package com.smartcampus.ai.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.smartcampus.ai.security.AiToolPermissionChecker;

public abstract class BaseAiTool {

    protected final ObjectMapper objectMapper = new ObjectMapper();
    protected final AiToolPermissionChecker permissionChecker;

    public BaseAiTool(AiToolPermissionChecker permissionChecker) {
        this.permissionChecker = permissionChecker;
    }

    public abstract String getName();

    public abstract String getDescription();

    public abstract JsonNode getParamsSchema();

    protected ToolResult validateParams(JsonNode params) {
        return ToolResult.success("参数验证通过");
    }

    protected abstract ToolResult doExecute(JsonNode params, Long userId) throws Exception;

    protected ObjectNode createSchemaProperty(String type, String description) {
        ObjectNode property = objectMapper.createObjectNode();
        property.put("type", type);
        property.put("description", description);
        return property;
    }

    protected ToolResult checkRequiredParams(JsonNode params, String... requiredParams) {
        for (String param : requiredParams) {
            if (!params.has(param)) {
                return ToolResult.error("缺少必要参数: " + param);
            }
        }
        return ToolResult.success("必要参数检查通过");
    }

    protected Long getLongParam(JsonNode params, String name) {
        return params.has(name) ? params.get(name).asLong() : null;
    }

    public boolean isEnabled() {
        return true;
    }
}