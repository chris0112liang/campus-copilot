package com.smartcampus.ai.agent;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 工具定义（OpenAI Function格式）
 *
 * 将AiTool转换为OpenAI Function Calling所需的格式
 * BaSui说：这是给AI模型看的说明书，得写标准点！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ToolDefinition {

    /**
     * 类型（固定为function）
     */
    @Builder.Default
    private String type = "function";

    /**
     * 函数定义
     */
    private FunctionDefinition function;

    /**
     * 函数定义内部类
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FunctionDefinition {
        /**
         * 函数名称
         */
        private String name;

        /**
         * 函数描述
         */
        private String description;

        /**
         * 参数Schema（JSON Schema格式）
         */
        private JsonNode parameters;

        /**
         * 是否严格模式
         * BaSui说：严格模式下参数校验更严格，推荐开启
         */
        @Builder.Default
        private Boolean strict = false;
    }

    /**
     * 从AiTool创建ToolDefinition
     *
     * BaSui提醒：这个方法很重要，是连接我们的工具和OpenAI的桥梁！
     *
     * @param tool AI工具
     * @return 工具定义
     */
    public static ToolDefinition fromAiTool(AiTool tool) {
        return ToolDefinition.builder()
                .type("function")
                .function(FunctionDefinition.builder()
                        .name(tool.getName())
                        .description(tool.getDescription())
                        .parameters(tool.getParamsSchema())
                        .strict(false)
                        .build())
                .build();
    }

    /**
     * 批量转换
     *
     * @param tools AI工具列表
     * @return 工具定义列表
     */
    public static java.util.List<ToolDefinition> fromAiTools(java.util.List<AiTool> tools) {
        return tools.stream()
                .map(ToolDefinition::fromAiTool)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 获取工具名称（便捷方法）
     *
     * @return 工具名称
     */
    public String getName() {
        return function != null ? function.getName() : null;
    }

    /**
     * 获取工具描述（便捷方法）
     *
     * @return 工具描述
     */
    public String getDescription() {
        return function != null ? function.getDescription() : null;
    }
}
