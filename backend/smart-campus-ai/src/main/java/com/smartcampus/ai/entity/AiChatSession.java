package com.smartcampus.ai.entity;

import com.smartcampus.common.model.entity.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * AI聊天会话实体类
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 存储AI对话会话的基本信息，包括用户ID、模型、Token消耗等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("ai_chat_session")
public class AiChatSession extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 会话标题
     */
    private String title;

    /**
     * AI模型（gpt-4/deepseek/z.ai等）
     */
    private String model;

    /**
     * 总Token消耗
     */
    private Integer totalTokens;

    /**
     * 状态（active-活跃，archived-已归档）
     */
    private String status;

    /**
     * 创建时间
     */    /**
     * 更新时间
     */    /**
     * 逻辑删除（0-未删除，1-已删除）
     */}
