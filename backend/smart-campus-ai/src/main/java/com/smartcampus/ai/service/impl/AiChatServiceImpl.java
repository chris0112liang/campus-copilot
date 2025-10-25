package com.smartcampus.ai.service.impl;

import com.smartcampus.ai.dto.ChatRequest;
import com.smartcampus.ai.dto.ChatMessage;
import com.smartcampus.ai.entity.AiChatMessage;
import com.smartcampus.ai.entity.AiChatSession;
import com.smartcampus.ai.mapper.AiChatMessageMapper;
import com.smartcampus.ai.mapper.AiChatSessionMapper;
import com.smartcampus.ai.service.AiChatCacheService;
import com.smartcampus.ai.service.AiChatService;
import com.smartcampus.ai.service.AiModelService;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * AI聊天服务实现类
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 实现AI智能对话的业务逻辑，包括会话管理、消息处理、模型选择等功能
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AiChatServiceImpl implements AiChatService {

    private final AiChatSessionMapper sessionMapper;
    private final AiChatMessageMapper messageMapper;
    private final AiChatCacheService cacheService;
    private final AiModelService aiModelService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createChatSession(Long userId, String title) {
        // 1. 创建会话
        AiChatSession session = new AiChatSession();
        session.setUserId(userId);
        session.setTitle(title);
        session.setModel(selectAiModel("general"));
        session.setStatus("active"); // active-活跃

        // 2. 保存会话
        int rows = sessionMapper.insert(session);
        if (rows <= 0) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }

        log.info("创建聊天会话成功: sessionId={}, userId={}", session.getId(), userId);
        return session.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiChatMessage sendMessage(ChatRequest request) {
        // 1. 保存用户消息
        AiChatMessage userMessage = new AiChatMessage();
        userMessage.setSessionId(request.getSessionId());
        userMessage.setRole("user");
        userMessage.setContent(request.getMessage());
        userMessage.setCreateTime(java.time.LocalDateTime.now());
        messageMapper.insert(userMessage);

        // 2. 缓存用户消息
        cacheService.cacheMessage(request.getSessionId(), userMessage);

        // 3. 获取会话历史（用于上下文）
        List<AiChatMessage> history = cacheService.getRecentMessages(request.getSessionId(), 10);

        // 4. 转换历史消息格式
        List<ChatMessage> historyMessages = history.stream()
                .map(msg -> ChatMessage.builder()
                        .role(msg.getRole())
                        .content(msg.getContent())
                        .build())
                .toList();

        // 5. 调用AI模型获取回复
        String aiResponse = aiModelService.chat(historyMessages, request.getModel());

        // 6. 保存AI回复
        AiChatMessage aiMessage = new AiChatMessage();
        aiMessage.setSessionId(request.getSessionId());
        aiMessage.setRole("assistant");
        aiMessage.setContent(aiResponse);
        aiMessage.setCreateTime(java.time.LocalDateTime.now());
        messageMapper.insert(aiMessage);

        // 7. 缓存AI回复
        cacheService.cacheMessage(request.getSessionId(), aiMessage);

        return aiMessage;
    }

    @Override
    public List<AiChatMessage> getChatHistory(Long sessionId) {
        // 1. 先尝试从缓存获取
        List<AiChatMessage> cachedMessages = cacheService.getCachedMessages(sessionId);
        if (!cachedMessages.isEmpty()) {
            return cachedMessages;
        }

        // 2. 缓存未命中，从数据库获取
        List<AiChatMessage> messages = messageMapper.selectBySessionIdOrderByTime(sessionId);

        // 3. 缓存到Redis
        cacheService.cacheMessages(sessionId, messages);

        return messages;
    }

    @Override
    public List<AiChatSession> getUserSessions(Long userId) {
        return sessionMapper.selectByUserIdOrderByUpdateTime(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteSession(Long sessionId) {
        // 1. 删除会话消息
        messageMapper.deleteBySessionId(sessionId);

        // 2. 删除会话
        int rows = sessionMapper.deleteById(sessionId);

        // 3. 清除缓存
        cacheService.clearCache(sessionId);

        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean clearSessionMessages(Long sessionId) {
        // 1. 删除会话消息
        messageMapper.deleteBySessionId(sessionId);

        // 2. 清除缓存
        cacheService.clearCache(sessionId);

        return true;
    }

    @Override
    public String selectAiModel(String scenario) {
        return switch (scenario) {
            case "homework_grading" -> "gpt-4";
            case "customer_service" -> "deepseek";
            case "image_analysis" -> "gemini-pro";
            case "data_analysis" -> "deepseek";
            default -> "z-ai";
        };
    }
}