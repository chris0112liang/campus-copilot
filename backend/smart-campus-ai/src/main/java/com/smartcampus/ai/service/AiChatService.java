package com.smartcampus.ai.service;

import com.smartcampus.ai.dto.ChatRequest;
import com.smartcampus.ai.entity.AiChatMessage;
import com.smartcampus.ai.entity.AiChatSession;

import java.util.List;

/**
 * AI聊天服务接口
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 提供AI智能对话相关的业务逻辑，包括会话管理、消息处理、多模型路由等功能
 */
public interface AiChatService {

    /**
     * 创建新的聊天会话
     *
     * @param userId 用户ID
     * @param title 会话标题
     * @return 会话ID
     */
    Long createChatSession(Long userId, String title);

    /**
     * 发送消息并获取AI回复
     *
     * @param request 聊天请求
     * @return AI回复消息
     */
    AiChatMessage sendMessage(ChatRequest request);

    /**
     * 获取会话历史消息
     *
     * @param sessionId 会话ID
     * @return 消息列表（按时间顺序）
     */
    List<AiChatMessage> getChatHistory(Long sessionId);

    /**
     * 获取用户的会话列表
     *
     * @param userId 用户ID
     * @return 会话列表
     */
    List<AiChatSession> getUserSessions(Long userId);

    /**
     * 删除会话
     *
     * @param sessionId 会话ID
     * @return 删除成功返回true
     */
    Boolean deleteSession(Long sessionId);

    /**
     * 清空会话消息
     *
     * @param sessionId 会话ID
     * @return 清空成功返回true
     */
    Boolean clearSessionMessages(Long sessionId);

    /**
     * 选择最适合的AI模型
     *
     * @param scenario 使用场景
     * @return 模型名称
     */
    String selectAiModel(String scenario);
}