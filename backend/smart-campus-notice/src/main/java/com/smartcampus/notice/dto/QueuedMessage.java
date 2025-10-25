package com.smartcampus.notice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 队列消息DTO
 * <p>用于优先级队列中的消息排序</p>
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueuedMessage {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 优先级权重（数值越大优先级越高）
     */
    private Integer priority;

    /**
     * 时间戳（用于相同优先级的FIFO排序）
     */
    private Long timestamp;
}
