package com.smartcampus.ai.service;

import com.smartcampus.ai.entity.AiChatMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * AI聊天缓存服务
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 使用Redis缓存会话历史，减少数据库查询，提升多轮对话性能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatCacheService {

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * Redis缓存键前缀
     */
    private static final String CACHE_PREFIX = "ai:chat:session:";

    /**
     * 最大缓存消息数量（从配置文件读取）
     */
    @Value("${ai.cache.max-cached-messages:20}")
    private int maxCachedMessages;

    /**
     * 缓存过期时间（秒）- 7天
     */
    @Value("${ai.cache.ttl:604800}")
    private long cacheTtl;

    /**
     * 缓存单条消息到会话历史
     *
     * @param sessionId 会话ID
     * @param message   消息对象
     */
    public void cacheMessage(Long sessionId, AiChatMessage message) {
        try {
            String key = CACHE_PREFIX + sessionId;

            // 将消息追加到列表末尾
            redisTemplate.opsForList().rightPush(key, message);

            // 保留最近N条消息
            Long size = redisTemplate.opsForList().size(key);
            if (size != null && size > maxCachedMessages) {
                redisTemplate.opsForList().trim(key, -maxCachedMessages, -1);
            }

            // 刷新过期时间
            redisTemplate.expire(key, cacheTtl, TimeUnit.SECONDS);

            log.debug("缓存消息成功: sessionId={}, messageId={}, role={}",
                sessionId, message.getId(), message.getRole());
        } catch (Exception e) {
            log.error("缓存消息失败: sessionId={}", sessionId, e);
        }
    }

    /**
     * 批量缓存消息（用于会话初始化）
     *
     * @param sessionId 会话ID
     * @param messages  消息列表
     */
    public void cacheMessages(Long sessionId, List<AiChatMessage> messages) {
        if (messages == null || messages.isEmpty()) {
            return;
        }

        try {
            String key = CACHE_PREFIX + sessionId;

            // 批量写入
            redisTemplate.opsForList().rightPushAll(key, messages.toArray());

            // 保留最近N条消息
            Long size = redisTemplate.opsForList().size(key);
            if (size != null && size > maxCachedMessages) {
                redisTemplate.opsForList().trim(key, -maxCachedMessages, -1);
            }

            // 设置过期时间
            redisTemplate.expire(key, cacheTtl, TimeUnit.SECONDS);

            log.info("批量缓存消息成功: sessionId={}, count={}", sessionId, messages.size());
        } catch (Exception e) {
            log.error("批量缓存消息失败: sessionId={}", sessionId, e);
        }
    }

    /**
     * 获取缓存的会话历史
     *
     * @param sessionId 会话ID
     * @return 消息列表（按时间顺序）
     */
    public List<AiChatMessage> getCachedMessages(Long sessionId) {
        try {
            String key = CACHE_PREFIX + sessionId;
            List<Object> cached = redisTemplate.opsForList().range(key, 0, -1);

            if (cached == null || cached.isEmpty()) {
                log.debug("缓存未命中: sessionId={}", sessionId);
                return Collections.emptyList();
            }

            List<AiChatMessage> messages = cached.stream()
                .map(obj -> (AiChatMessage) obj)
                .collect(Collectors.toList());

            log.debug("缓存命中: sessionId={}, count={}", sessionId, messages.size());
            return messages;
        } catch (Exception e) {
            log.error("获取缓存消息失败: sessionId={}", sessionId, e);
            return Collections.emptyList();
        }
    }

    /**
     * 获取最近N条缓存消息
     *
     * @param sessionId 会话ID
     * @param limit     消息数量
     * @return 消息列表
     */
    public List<AiChatMessage> getRecentMessages(Long sessionId, int limit) {
        try {
            String key = CACHE_PREFIX + sessionId;
            List<Object> cached = redisTemplate.opsForList().range(key, -limit, -1);

            if (cached == null || cached.isEmpty()) {
                return Collections.emptyList();
            }

            return cached.stream()
                .map(obj -> (AiChatMessage) obj)
                .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取最近消息失败: sessionId={}, limit={}", sessionId, limit, e);
            return Collections.emptyList();
        }
    }

    /**
     * 清除会话缓存
     *
     * @param sessionId 会话ID
     */
    public void clearCache(Long sessionId) {
        try {
            String key = CACHE_PREFIX + sessionId;
            Boolean deleted = redisTemplate.delete(key);
            log.info("清除缓存: sessionId={}, deleted={}", sessionId, deleted);
        } catch (Exception e) {
            log.error("清除缓存失败: sessionId={}", sessionId, e);
        }
    }

    /**
     * 检查缓存是否存在
     *
     * @param sessionId 会话ID
     * @return true-存在，false-不存在
     */
    public boolean isCached(Long sessionId) {
        try {
            String key = CACHE_PREFIX + sessionId;
            Boolean hasKey = redisTemplate.hasKey(key);
            return hasKey != null && hasKey;
        } catch (Exception e) {
            log.error("检查缓存失败: sessionId={}", sessionId, e);
            return false;
        }
    }

    /**
     * 获取缓存统计信息
     *
     * @param sessionId 会话ID
     * @return 缓存大小
     */
    public Long getCacheSize(Long sessionId) {
        try {
            String key = CACHE_PREFIX + sessionId;
            return redisTemplate.opsForList().size(key);
        } catch (Exception e) {
            log.error("获取缓存大小失败: sessionId={}", sessionId, e);
            return 0L;
        }
    }
}
