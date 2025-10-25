package com.smartcampus.common.persistence.service.impl;

import com.smartcampus.common.persistence.service.OnlineUserDTO;
import com.smartcampus.common.persistence.service.OnlineUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 在线用户服务实现
 *
 * @author BaSui
 * @date 2025-10-20
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OnlineUserServiceImpl implements OnlineUserService {

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * Redis Key前缀
     */
    private static final String ONLINE_USER_KEY_PREFIX = "online:user:";
    private static final String ONLINE_USER_INDEX_KEY_PREFIX = "online:user:index:";

    /**
     * 默认会话过期时间（2小时）
     */
    private static final long DEFAULT_SESSION_TIMEOUT_HOURS = 2;

    @Override
    public boolean addOnlineUser(OnlineUserDTO userDTO) {
        // 参数校验
        validateOnlineUserDTO(userDTO);

        try {
            String userKey = ONLINE_USER_KEY_PREFIX + userDTO.getSessionId();
            String indexKey = ONLINE_USER_INDEX_KEY_PREFIX + userDTO.getUserId();

            // 检查是否是同一用户的重复登录
            if (isUserOnline(userDTO.getUserId())) {
                log.info("用户{}已在线，将踢出旧会话", userDTO.getUserId());
                removeOnlineUserByUserId(userDTO.getUserId());
            }

            // 计算过期时间
            long expireSeconds = calculateExpireSeconds(userDTO.getExpireTime());

            // 保存用户信息到Redis
            redisTemplate.opsForValue().set(userKey, userDTO, expireSeconds, TimeUnit.SECONDS);

            // 添加用户索引（userId -> sessionId映射）
            redisTemplate.opsForSet().add(indexKey, userDTO.getSessionId());
            redisTemplate.expire(indexKey, expireSeconds, TimeUnit.SECONDS);

            log.info("添加在线用户成功: userId={}, sessionId={}, expireIn={}秒",
                    userDTO.getUserId(), userDTO.getSessionId(), expireSeconds);
            return true;

        } catch (Exception e) {
            log.error("添加在线用户失败: userId={}, sessionId={}",
                    userDTO.getUserId(), userDTO.getSessionId(), e);
            return false;
        }
    }

    @Override
    public boolean removeOnlineUserBySessionId(String sessionId) {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            log.warn("removeOnlineUserBySessionId: sessionId为空");
            return false;
        }

        try {
            String userKey = ONLINE_USER_KEY_PREFIX + sessionId;

            // 先获取用户信息，以便删除索引
            Object obj = redisTemplate.opsForValue().get(userKey);
            if (obj instanceof OnlineUserDTO) {
                OnlineUserDTO userDTO = (OnlineUserDTO) obj;
                String indexKey = ONLINE_USER_INDEX_KEY_PREFIX + userDTO.getUserId();
                redisTemplate.opsForSet().remove(indexKey, sessionId);

                // 如果索引为空，删除整个索引集合
                Long indexSize = redisTemplate.opsForSet().size(indexKey);
                if (indexSize != null && indexSize == 0) {
                    redisTemplate.delete(indexKey);
                }
            }

            // 删除用户会话
            Boolean result = redisTemplate.delete(userKey);
            log.info("移除在线用户: sessionId={}, result={}", sessionId, result);
            return result != null && result;

        } catch (Exception e) {
            log.error("移除在线用户失败: sessionId={}", sessionId, e);
            return false;
        }
    }

    @Override
    public int removeOnlineUserByUserId(Long userId) {
        if (userId == null) {
            log.warn("removeOnlineUserByUserId: userId为空");
            return 0;
        }

        try {
            String indexKey = ONLINE_USER_INDEX_KEY_PREFIX + userId;

            // 获取该用户的所有sessionId
            Set<Object> sessionIds = redisTemplate.opsForSet().members(indexKey);
            if (sessionIds == null || sessionIds.isEmpty()) {
                log.debug("用户{}没有在线会话", userId);
                return 0;
            }

            int removedCount = 0;
            for (Object sessionIdObj : sessionIds) {
                String sessionId = sessionIdObj.toString();
                String userKey = ONLINE_USER_KEY_PREFIX + sessionId;
                Boolean deleted = redisTemplate.delete(userKey);
                if (Boolean.TRUE.equals(deleted)) {
                    removedCount++;
                }
            }

            // 删除索引
            redisTemplate.delete(indexKey);

            log.info("移除用户所有在线会话: userId={}, removedCount={}", userId, removedCount);
            return removedCount;

        } catch (Exception e) {
            log.error("移除用户在线会话失败: userId={}", userId, e);
            return 0;
        }
    }

    @Override
    public boolean refreshLastAccessTime(String sessionId) {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            log.warn("refreshLastAccessTime: sessionId为空");
            return false;
        }

        try {
            String userKey = ONLINE_USER_KEY_PREFIX + sessionId;

            // 获取用户信息
            Object obj = redisTemplate.opsForValue().get(userKey);
            if (!(obj instanceof OnlineUserDTO)) {
                log.debug("会话不存在或已过期: sessionId={}", sessionId);
                return false;
            }

            OnlineUserDTO userDTO = (OnlineUserDTO) obj;
            userDTO.setLastAccessTime(LocalDateTime.now());

            // 刷新过期时间
            long expireSeconds = calculateExpireSeconds(userDTO.getExpireTime());
            redisTemplate.opsForValue().set(userKey, userDTO, expireSeconds, TimeUnit.SECONDS);

            log.debug("刷新用户活跃时间: sessionId={}", sessionId);
            return true;

        } catch (Exception e) {
            log.error("刷新用户活跃时间失败: sessionId={}", sessionId, e);
            return false;
        }
    }

    @Override
    public long getOnlineUserCount() {
        try {
            Set<String> keys = redisTemplate.keys(ONLINE_USER_KEY_PREFIX + "*");
            long count = keys != null ? keys.size() : 0;
            log.debug("当前在线用户数: {}", count);
            return count;
        } catch (Exception e) {
            log.error("获取在线用户数失败", e);
            return 0;
        }
    }

    @Override
    public boolean isUserOnline(Long userId) {
        if (userId == null) {
            return false;
        }

        try {
            String indexKey = ONLINE_USER_INDEX_KEY_PREFIX + userId;
            Boolean exists = redisTemplate.hasKey(indexKey);
            return exists != null && exists;
        } catch (Exception e) {
            log.error("检查用户是否在线失败: userId={}", userId, e);
            return false;
        }
    }

    @Override
    public int cleanExpiredUsers() {
        try {
            Set<String> keys = redisTemplate.keys(ONLINE_USER_KEY_PREFIX + "*");
            if (keys == null || keys.isEmpty()) {
                log.debug("没有在线用户需要清理");
                return 0;
            }

            int cleanedCount = 0;
            LocalDateTime now = LocalDateTime.now();

            for (String key : keys) {
                try {
                    Object obj = redisTemplate.opsForValue().get(key);
                    if (obj instanceof OnlineUserDTO) {
                        OnlineUserDTO userDTO = (OnlineUserDTO) obj;
                        if (userDTO.getExpireTime() != null && userDTO.getExpireTime().isBefore(now)) {
                            // 会话已过期，删除
                            String sessionId = key.replace(ONLINE_USER_KEY_PREFIX, "");
                            removeOnlineUserBySessionId(sessionId);
                            cleanedCount++;
                        }
                    }
                } catch (Exception e) {
                    log.warn("清理过期用户失败: key={}", key, e);
                }
            }

            if (cleanedCount > 0) {
                log.info("清理过期在线用户: cleanedCount={}", cleanedCount);
            }
            return cleanedCount;

        } catch (Exception e) {
            log.error("清理过期用户失败", e);
            return 0;
        }
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 校验OnlineUserDTO参数
     */
    private void validateOnlineUserDTO(OnlineUserDTO userDTO) {
        if (userDTO == null) {
            throw new IllegalArgumentException("OnlineUserDTO不能为空");
        }
        if (userDTO.getUserId() == null) {
            throw new IllegalArgumentException("userId不能为空");
        }
        if (userDTO.getUsername() == null || userDTO.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("username不能为空");
        }
        if (userDTO.getSessionId() == null || userDTO.getSessionId().trim().isEmpty()) {
            throw new IllegalArgumentException("sessionId不能为空");
        }
        if (userDTO.getToken() == null || userDTO.getToken().trim().isEmpty()) {
            throw new IllegalArgumentException("token不能为空");
        }
    }

    /**
     * 计算Redis过期时间（秒）
     */
    private long calculateExpireSeconds(LocalDateTime expireTime) {
        if (expireTime == null) {
            // 如果未指定过期时间，使用默认值（2小时）
            return TimeUnit.HOURS.toSeconds(DEFAULT_SESSION_TIMEOUT_HOURS);
        }

        LocalDateTime now = LocalDateTime.now();
        if (expireTime.isBefore(now)) {
            // 过期时间已过，使用默认值
            log.warn("过期时间已过，使用默认值: expireTime={}", expireTime);
            return TimeUnit.HOURS.toSeconds(DEFAULT_SESSION_TIMEOUT_HOURS);
        }

        // 计算剩余时间（秒）
        long seconds = Duration.between(now, expireTime).getSeconds();
        return Math.max(seconds, 60); // 最少1分钟
    }
}
