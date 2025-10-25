package com.smartcampus.ai.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

/**
 * AI聊天消息MongoDB文档
 *
 * <p>BaSui我设计这个文档结构的时候,考虑了以下几点:
 * <ul>
 *   <li>聊天记录量大,关系型数据库不适合存储</li>
 *   <li>MongoDB的动态Schema适合AI返回的各种格式</li>
 *   <li>方便做全文搜索和历史记录查询</li>
 * </ul>
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "ai_chat_messages")
public class AiChatMessageDocument {

    /**
     * MongoDB文档ID (自动生成,这个SB规则必须遵守)
     */
    @Id
    private String id;

    /**
     * 会话ID (关联到PostgreSQL/MySQL的ai_chat_session表)
     */
    @Indexed
    @Field("session_id")
    private Long sessionId;

    /**
     * 用户ID (方便按用户查询历史)
     */
    @Indexed
    @Field("user_id")
    private Long userId;

    /**
     * 消息角色: user/assistant/system
     */
    @Field("role")
    private String role;

    /**
     * 消息内容 (这个可以很长,TEXT在MongoDB里无限制)
     */
    @Field("content")
    private String content;

    /**
     * AI模型名称: gpt-4/gemini/deepseek/z.ai
     */
    @Indexed
    @Field("model_name")
    private String modelName;

    /**
     * Token消耗 (用于统计成本)
     */
    @Field("tokens_used")
    private Integer tokensUsed;

    /**
     * AI响应时间 (毫秒)
     */
    @Field("response_time_ms")
    private Long responseTimeMs;

    /**
     * 消息元数据 (JSON格式,存储额外信息)
     */
    @Field("metadata")
    private String metadata;

    /**
     * 创建时间 (索引,方便按时间查询)
     */
    @Indexed
    @Field("created_at")
    private LocalDateTime createdAt;

    /**
     * 是否已删除 (软删除)
     */
    @Field("deleted")
    @Builder.Default
    private Boolean deleted = false;

    /**
     * 消息来源: web/mobile/api
     */
    @Field("source")
    private String source;

    /**
     * IP地址 (审计用)
     */
    @Field("ip_address")
    private String ipAddress;
}
