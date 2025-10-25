package com.smartcampus.ai.agent.adapter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.smartcampus.ai.agent.AiTool;
import com.smartcampus.ai.agent.ToolDefinition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * OpenAI Function格式转换器
 *
 * 将AiTool转换为OpenAI API所需的格式
 * BaSui说：OpenAI有自己的格式规范，得按规矩来！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Component
public class OpenAiFunctionConverter {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 将AiTool列表转换为OpenAI Tools格式
     *
     * OpenAI格式示例：
     * {
     *   "type": "function",
     *   "function": {
     *     "name": "query_score",
     *     "description": "查询学生成绩",
     *     "parameters": { JSON Schema }
     *   }
     * }
     *
     * BaSui强调：这是给OpenAI看的，格式必须标准！
     *
     * @param tools AI工具列表
     * @return OpenAI Tools格式的JSON数组
     */
    public ArrayNode convertToOpenAiTools(List<AiTool> tools) {
        if (tools == null || tools.isEmpty()) {
            log.warn("艹！工具列表为空，转换个毛线！");
            return objectMapper.createArrayNode();
        }

        ArrayNode toolsArray = objectMapper.createArrayNode();

        for (AiTool tool : tools) {
            try {
                ObjectNode toolNode = convertSingleTool(tool);
                if (toolNode != null) {
                    toolsArray.add(toolNode);
                }
            } catch (Exception e) {
                log.error("⚠️ 转换工具 [{}] 失败: {}", tool.getName(), e.getMessage());
            }
        }

        log.info("✅ 成功转换 {} 个工具为OpenAI格式", toolsArray.size());
        return toolsArray;
    }

    /**
     * 转换单个工具
     *
     * @param tool AI工具
     * @return OpenAI格式的工具定义
     */
    private ObjectNode convertSingleTool(AiTool tool) {
        if (tool == null) {
            return null;
        }

        ObjectNode toolNode = objectMapper.createObjectNode();
        toolNode.put("type", "function");

        ObjectNode functionNode = objectMapper.createObjectNode();
        functionNode.put("name", tool.getName());
        functionNode.put("description", tool.getDescription());

        // 获取参数Schema
        JsonNode paramsSchema = tool.getParamsSchema();
        if (paramsSchema != null) {
            functionNode.set("parameters", paramsSchema);
        } else {
            // 如果没有参数Schema，创建一个空的
            ObjectNode emptySchema = objectMapper.createObjectNode();
            emptySchema.put("type", "object");
            emptySchema.set("properties", objectMapper.createObjectNode());
            functionNode.set("parameters", emptySchema);
        }

        toolNode.set("function", functionNode);

        return toolNode;
    }

    /**
     * 将ToolDefinition列表转换为OpenAI格式
     *
     * @param toolDefinitions 工具定义列表
     * @return OpenAI格式的JSON数组
     */
    public ArrayNode convertToolDefinitionsToOpenAi(List<ToolDefinition> toolDefinitions) {
        if (toolDefinitions == null || toolDefinitions.isEmpty()) {
            return objectMapper.createArrayNode();
        }

        ArrayNode toolsArray = objectMapper.createArrayNode();

        for (ToolDefinition def : toolDefinitions) {
            try {
                ObjectNode toolNode = objectMapper.createObjectNode();
                toolNode.put("type", def.getType());

                ObjectNode functionNode = objectMapper.createObjectNode();
                functionNode.put("name", def.getFunction().getName());
                functionNode.put("description", def.getFunction().getDescription());
                functionNode.set("parameters", def.getFunction().getParameters());

                toolNode.set("function", functionNode);
                toolsArray.add(toolNode);

            } catch (Exception e) {
                log.error("⚠️ 转换ToolDefinition失败: {}", e.getMessage());
            }
        }

        return toolsArray;
    }

    /**
     * 解析OpenAI返回的Function Call
     *
     * OpenAI返回格式示例：
     * {
     *   "tool_calls": [{
     *     "id": "call_xxx",
     *     "type": "function",
     *     "function": {
     *       "name": "query_score",
     *       "arguments": "{\"student_id\":123}"
     *     }
     *   }]
     * }
     *
     * BaSui说：AI返回的格式得正确解析，不然执行不了工具！
     *
     * @param responseJson OpenAI返回的JSON
     * @return FunctionCall列表
     */
    public List<FunctionCall> parseOpenAiFunctionCalls(JsonNode responseJson) {
        if (responseJson == null) {
            log.warn("艹！OpenAI返回的JSON为空");
            return java.util.Collections.emptyList();
        }

        try {
            // 检查是否有tool_calls
            if (!responseJson.has("tool_calls")) {
                log.debug("响应中没有tool_calls，AI没有调用工具");
                return java.util.Collections.emptyList();
            }

            JsonNode toolCallsNode = responseJson.get("tool_calls");
            if (!toolCallsNode.isArray()) {
                log.warn("⚠️ tool_calls不是数组格式");
                return java.util.Collections.emptyList();
            }

            List<FunctionCall> functionCalls = new java.util.ArrayList<>();

            for (JsonNode callNode : toolCallsNode) {
                FunctionCall call = parseSingleFunctionCall(callNode);
                if (call != null) {
                    functionCalls.add(call);
                }
            }

            log.info("✅ 解析到 {} 个Function Call", functionCalls.size());
            return functionCalls;

        } catch (Exception e) {
            log.error("❌ 解析OpenAI Function Calls失败: {}", e.getMessage(), e);
            return java.util.Collections.emptyList();
        }
    }

    /**
     * 解析单个Function Call
     *
     * @param callNode Function Call节点
     * @return FunctionCall对象
     */
    private FunctionCall parseSingleFunctionCall(JsonNode callNode) {
        try {
            String id = callNode.has("id") ? callNode.get("id").asText() : null;
            String type = callNode.has("type") ? callNode.get("type").asText() : "function";

            JsonNode functionNode = callNode.get("function");
            if (functionNode == null) {
                log.warn("⚠️ Function Call缺少function字段");
                return null;
            }

            String name = functionNode.has("name") ? functionNode.get("name").asText() : null;
            String arguments = functionNode.has("arguments") ?
                    functionNode.get("arguments").asText() : "{}";

            if (name == null || name.trim().isEmpty()) {
                log.warn("⚠️ Function名称为空");
                return null;
            }

            // 解析参数
            JsonNode parsedArgs = null;
            try {
                parsedArgs = objectMapper.readTree(arguments);
            } catch (Exception e) {
                log.error("⚠️ 解析Function参数失败: {}", e.getMessage());
            }

            return FunctionCall.builder()
                    .id(id)
                    .type(type)
                    .name(name)
                    .arguments(arguments)
                    .parsedArguments(parsedArgs)
                    .build();

        } catch (Exception e) {
            log.error("❌ 解析单个Function Call失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 构建工具结果消息（OpenAI格式）
     *
     * 用于将工具执行结果反馈给OpenAI
     *
     * @param toolCallId 工具调用ID
     * @param result 工具执行结果
     * @return OpenAI格式的消息
     */
    public ObjectNode buildToolResultMessage(String toolCallId, com.smartcampus.ai.agent.ToolResult result) {
        ObjectNode message = objectMapper.createObjectNode();
        message.put("role", "tool");
        message.put("tool_call_id", toolCallId);

        // 构建content
        ObjectNode content = objectMapper.createObjectNode();
        content.put("status", result.getStatus());

        if (result.getData() != null) {
            try {
                String dataJson = objectMapper.writeValueAsString(result.getData());
                content.put("data", dataJson);
            } catch (Exception e) {
                log.error("⚠️ 序列化结果数据失败: {}", e.getMessage());
            }
        }

        if (result.getMessage() != null) {
            content.put("message", result.getMessage());
        }

        if (result.getError() != null) {
            content.put("error", result.getError().toString());
        }

        try {
            message.put("content", objectMapper.writeValueAsString(content));
        } catch (Exception e) {
            message.put("content", "{\"status\":\"failed\",\"error\":\"序列化失败\"}");
        }

        return message;
    }

    /**
     * 创建标准的JSON Schema模板
     *
     * BaSui说：这是个工具方法，方便快速创建Schema！
     *
     * @param properties 属性Map（属性名 -> 属性类型）
     * @param required 必填字段列表
     * @return JSON Schema
     */
    public ObjectNode createJsonSchema(
            java.util.Map<String, String> properties,
            List<String> required) {

        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");

        ObjectNode propsNode = objectMapper.createObjectNode();
        properties.forEach((name, type) -> {
            ObjectNode propNode = objectMapper.createObjectNode();
            propNode.put("type", type);
            propsNode.set(name, propNode);
        });

        schema.set("properties", propsNode);

        if (required != null && !required.isEmpty()) {
            ArrayNode requiredArray = objectMapper.createArrayNode();
            required.forEach(requiredArray::add);
            schema.set("required", requiredArray);
        }

        return schema;
    }
}
