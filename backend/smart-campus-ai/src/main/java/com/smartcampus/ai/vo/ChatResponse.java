package com.smartcampus.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI对话响应VO
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 返回给前端的AI对话响应结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AI对话响应VO")
public class ChatResponse {

    /**
     * 会话ID
     */
    @Schema(description = "会话ID")
    private Long sessionId;

    /**
     * 消息ID
     */
    @Schema(description = "消息ID")
    private Long messageId;

    /**
     * AI回复内容
     */
    @Schema(description = "AI回复内容")
    private String content;

    /**
     * Token消耗
     */
    @Schema(description = "Token消耗")
    private Integer tokens;

    /**
     * 响应时间（毫秒）
     */
    @Schema(description = "响应时间（毫秒）")
    private Long responseTime;
}
