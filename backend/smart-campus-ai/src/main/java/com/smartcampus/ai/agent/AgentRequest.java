package com.smartcampus.ai.agent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Agent请求对象
 *
 * 封装用户发送给Agent的请求信息
 * BaSui说：请求参数要清晰，别tm乱传！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentRequest {

    /**
     * 用户ID（必填）
     */
    private Long userId;

    /**
     * 用户输入的消息（必填）
     */
    private String message;

    /**
     * 会话ID（可选，用于多轮对话）
     */
    private String sessionId;

    /**
     * AI模型名称（可选，默认使用配置的默认模型）
     * 支持：gpt-4, gemini-pro, deepseek, z-ai
     */
    private String modelName;

    /**
     * 是否启用工具调用（默认true）
     */
    @Builder.Default
    private Boolean enableTools = true;

    /**
     * 指定可用的工具列表（可选，为空则使用所有有权限的工具）
     */
    private List<String> availableTools;

    /**
     * 最大工具调用次数（防止死循环，默认5次）
     */
    @Builder.Default
    private Integer maxToolCalls = 5;

    /**
     * 是否流式输出（默认false）
     */
    @Builder.Default
    private Boolean stream = false;

    /**
     * 温度参数（0.0-2.0，默认0.7）
     * BaSui说：温度越高越随机，越低越确定
     */
    @Builder.Default
    private Double temperature = 0.7;

    /**
     * 额外的上下文信息（可选）
     * BaSui说：有时候需要传一些额外信息给AI
     */
    private String context;

    /**
     * 是否需要详细的执行日志（默认false）
     */
    @Builder.Default
    private Boolean verbose = false;
}
