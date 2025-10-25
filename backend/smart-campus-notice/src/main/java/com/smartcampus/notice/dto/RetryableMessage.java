package com.smartcampus.notice.dto;

import com.smartcampus.notice.enums.PushChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 可重试消息DTO
 * <p>用于RabbitMQ消息队列传输</p>
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RetryableMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 消息ID（唯一标识）
     */
    private String messageId;

    /**
     * 推送渠道
     */
    private PushChannel channel;

    /**
     * 消息负载（包含发送所需的所有参数）
     * <p>例如：{userId, to, subject, content}</p>
     */
    private Map<String, Object> payload;

    /**
     * 当前重试次数
     */
    private Integer retryCount;

    /**
     * 最大重试次数
     */
    private Integer maxRetries;

    /**
     * 下次重试时间
     */
    private LocalDateTime nextRetryTime;

    /**
     * 最后一次错误信息
     */
    private String lastError;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
