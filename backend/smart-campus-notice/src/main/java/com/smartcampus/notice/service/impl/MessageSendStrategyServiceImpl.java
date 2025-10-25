package com.smartcampus.notice.service.impl;

import com.smartcampus.notice.dto.QueuedMessage;
import com.smartcampus.notice.enums.MessagePriority;
import com.smartcampus.notice.service.MessageSendStrategyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * 消息发送策略服务实现
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageSendStrategyServiceImpl implements MessageSendStrategyService {

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 消息去重时间窗口（秒）
     * <p>在此时间内，相同用户+相同内容+相同类型的消息只能发送一次</p>
     */
    private static final int DEDUP_WINDOW_SECONDS = 300; // 5分钟

    /**
     * 限流时间窗口（秒）
     */
    private static final int RATE_LIMIT_WINDOW_SECONDS = 60; // 1分钟

    /**
     * 限流阈值（每个时间窗口内的最大消息数）
     */
    private static final int RATE_LIMIT_THRESHOLD = 5;

    /**
     * 优先级队列（按优先级和时间排序）
     * <p>容量设置为1000，防止内存溢出</p>
     */
    private final PriorityBlockingQueue<QueuedMessage> priorityQueue = new PriorityBlockingQueue<>(
            1000,
            Comparator.comparing(QueuedMessage::getPriority, Comparator.reverseOrder())
                    .thenComparing(QueuedMessage::getTimestamp)
    );

    @Override
    public boolean checkDuplication(Long userId, String messageContent, String messageType) {
        try {
            // 生成去重key
            String dedupKey = generateDedupKey(userId, messageContent, messageType);
            String redisKey = "message:dedup:" + dedupKey;

            // 检查Redis中是否存在该key
            Boolean hasKey = redisTemplate.hasKey(redisKey);
            if (Boolean.TRUE.equals(hasKey)) {
                log.debug("检测到重复消息，userId={}, type={}, key={}", userId, messageType, dedupKey);
                return false; // 重复消息
            }

            // 设置去重标记，并设置过期时间
            redisTemplate.opsForValue().set(redisKey, "1", DEDUP_WINDOW_SECONDS, TimeUnit.SECONDS);
            return true; // 非重复消息

        } catch (Exception e) {
            log.error("消息去重检查失败，userId={}, type={}", userId, messageType, e);
            // 发生异常时，为了不影响消息发送，返回true
            return true;
        }
    }

    @Override
    public boolean checkRateLimit(Long userId) {
        try {
            String redisKey = "message:ratelimit:" + userId;

            // 获取当前计数
            Integer count = (Integer) redisTemplate.opsForValue().get(redisKey);

            if (count == null) {
                // 首次发送，设置计数为1
                redisTemplate.opsForValue().set(redisKey, 1, RATE_LIMIT_WINDOW_SECONDS, TimeUnit.SECONDS);
                return true;
            }

            if (count >= RATE_LIMIT_THRESHOLD) {
                log.warn("用户消息发送频率超限，userId={}, count={}", userId, count);
                return false; // 超过限流阈值
            }

            // 增加计数
            redisTemplate.opsForValue().increment(redisKey);
            return true;

        } catch (Exception e) {
            log.error("限流检查失败，userId={}", userId, e);
            // 发生异常时，为了不影响消息发送，返回true
            return true;
        }
    }

    @Override
    public void addToQueue(Long userId, String messageContent, MessagePriority priority) {
        QueuedMessage queuedMessage = QueuedMessage.builder()
                .userId(userId)
                .content(messageContent)
                .priority(priority.getWeight())
                .timestamp(System.currentTimeMillis())
                .build();

        boolean added = priorityQueue.offer(queuedMessage);
        if (added) {
            log.debug("消息已加入优先级队列，userId={}, priority={}, queueSize={}",
                    userId, priority.name(), priorityQueue.size());
        } else {
            log.warn("消息加入队列失败，队列可能已满，userId={}, priority={}", userId, priority.name());
        }
    }

    @Override
    public String pollFromQueue() {
        QueuedMessage message = priorityQueue.poll();
        if (message != null) {
            log.debug("从队列取出消息，userId={}, priority={}, remainingSize={}",
                    message.getUserId(), message.getPriority(), priorityQueue.size());
            return message.getContent();
        }
        return null;
    }

    @Override
    public int getQueueSize() {
        return priorityQueue.size();
    }

    @Override
    public void clearQueue() {
        priorityQueue.clear();
        log.info("优先级队列已清空");
    }

    /**
     * 生成消息去重key
     * <p>使用MD5哈希（userId + content + type）</p>
     *
     * @param userId         用户ID
     * @param messageContent 消息内容
     * @param messageType    消息类型
     * @return 去重key（MD5哈希值）
     */
    private String generateDedupKey(Long userId, String messageContent, String messageType) {
        try {
            String raw = userId + ":" + messageContent + ":" + messageType;
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hash = md.digest(raw.getBytes(StandardCharsets.UTF_8));

            // 转换为十六进制字符串
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {
            log.error("MD5算法不可用", e);
            // 降级方案：直接拼接
            return userId + ":" + messageContent.hashCode() + ":" + messageType;
        }
    }
}
