package com.smartcampus.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

/**
 * AI对话请求DTO
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 用于接收前端发送的AI对话请求参数
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AI对话请求DTO")
public class ChatRequest {

    /**
     * 会话ID（如果为null则创建新会话）
     */
    @Schema(description = "会话ID（如果为null则创建新会话）")
    private Long sessionId;

    /**
     * 用户消息内容
     */
    @NotBlank(message = "消息内容不能为空")
    @Schema(description = "用户消息内容", requiredMode = Schema.RequiredMode.REQUIRED)
    private String message;

    /**
     * AI模型（默认gpt-3.5-turbo）
     */
    @Schema(description = "AI模型", example = "gpt-3.5-turbo")
    private String model;

    /**
     * 是否使用流式响应
     */
    @Schema(description = "是否使用流式响应", example = "false")
    private Boolean stream;
}
