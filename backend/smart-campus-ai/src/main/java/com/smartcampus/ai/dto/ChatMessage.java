package com.smartcampus.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI对话消息DTO
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 用于AI对话的消息数据传输
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {

    /**
     * 角色（system/user/assistant）
     */
    private String role;

    /**
     * 消息内容
     */
    private String content;
}