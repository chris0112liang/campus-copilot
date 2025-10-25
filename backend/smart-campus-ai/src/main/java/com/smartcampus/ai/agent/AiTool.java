package com.smartcampus.ai.agent;

import com.fasterxml.jackson.databind.JsonNode;

public interface AiTool {
    String getName();
    String getDescription();
    JsonNode getParamsSchema();
    ToolResult execute(JsonNode params, Long userId) throws Exception;
    String getCategory();
    boolean isSensitive();
    boolean isEnabled();
    String[] getRequiredPermissions();
}
