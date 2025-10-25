package com.smartcampus.ai.entity;

import com.smartcampus.common.model.entity.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * AI聊天消息实体类
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 存储AI对话的具体消息内容，包括角色、内容、Token消耗等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("ai_chat_message")
public class AiChatMessage extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    /**
     * 会话ID
     */
    private Long sessionId;

    /**
     * 角色（system/user/assistant）
     */
    private String role;

    /**
     * 消息内容
     */
    private String content;

    /**
     * Token消耗
     */
    private Integer tokens;

    /**
     * 创建时间
     */}
