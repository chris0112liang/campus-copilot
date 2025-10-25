package com.smartcampus.ai.agent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Agent响应对象
 *
 * 封装Agent处理请求后的响应信息
 * BaSui说：响应要详细，让用户知道发生了什么！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentResponse {

    /**
     * 响应状态：success, failed, need_confirm
     * BaSui说：状态要明确，别tm含糊不清！
     */
    private String status;

    /**
     * AI生成的回复内容
     */
    private String message;

    /**
     * 会话ID（用于多轮对话）
     */
    private String sessionId;

    /**
     * 使用的AI模型名称
     */
    private String modelName;

    /**
     * 执行的工具调用列表
     */
    private List<ToolExecutionRecord> toolExecutions;

    /**
     * 需要确认的操作（如果有敏感操作）
     */
    private ConfirmationRequest confirmationRequest;

    /**
     * Token消耗统计
     */
    private TokenUsage tokenUsage;

    /**
     * 总执行时间（毫秒）
     */
    private Long executionTimeMs;

    /**
     * 响应时间
     */
    @Builder.Default
    private LocalDateTime responseTime = LocalDateTime.now();

    /**
     * 错误信息（如果失败）
     */
    private String error;

    /**
     * 详细的执行日志（如果verbose=true）
     */
    private List<String> logs;

    /**
     * 工具执行记录
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ToolExecutionRecord {
        /**
         * 工具名称
         */
        private String toolName;

        /**
         * 执行状态
         */
        private String status;

        /**
         * 执行结果
         */
        private ToolResult result;

        /**
         * 执行时间（毫秒）
         */
        private Long executionTimeMs;
    }

    /**
     * 确认请求（敏感操作需要用户确认）
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConfirmationRequest {
        /**
         * 确认令牌
         */
        private String confirmToken;

        /**
         * 需要确认的工具名称
         */
        private String toolName;

        /**
         * 需要确认的操作描述
         */
        private String description;

        /**
         * 工具参数
         */
        private Object params;

        /**
         * 过期时间
         */
        private LocalDateTime expiresAt;
    }

    /**
     * Token使用统计
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TokenUsage {
        /**
         * 输入Token数
         */
        private Integer promptTokens;

        /**
         * 输出Token数
         */
        private Integer completionTokens;

        /**
         * 总Token数
         */
        private Integer totalTokens;

        /**
         * 预估费用（美元）
         */
        private Double estimatedCost;
    }

    /**
     * 快速创建成功响应
     */
    public static AgentResponse success(String message) {
        return AgentResponse.builder()
                .status("success")
                .message(message)
                .build();
    }

    /**
     * 快速创建失败响应
     */
    public static AgentResponse failed(String error) {
        return AgentResponse.builder()
                .status("failed")
                .error(error)
                .build();
    }

    /**
     * 快速创建需要确认的响应
     */
    public static AgentResponse needConfirm(String message, ConfirmationRequest confirmationRequest) {
        return AgentResponse.builder()
                .status("need_confirm")
                .message(message)
                .confirmationRequest(confirmationRequest)
                .build();
    }
}
