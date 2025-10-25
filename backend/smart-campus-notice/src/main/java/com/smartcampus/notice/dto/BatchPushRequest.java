package com.smartcampus.notice.dto;

import com.smartcampus.notice.enums.PushChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 批量推送请求DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchPushRequest {

    /**
     * 任务ID（可选，用于追踪）
     */
    private String taskId;

    /**
     * 目标用户ID列表
     */
    private List<Long> userIds;

    /**
     * 推送渠道
     */
    private PushChannel channel;

    /**
     * 消息标题
     */
    private String title;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 附加参数（如邮件模板参数、短信模板参数）
     */
    private Map<String, Object> params;

    /**
     * 是否追踪进度
     */
    private Boolean trackProgress;

    /**
     * 速率限制（每秒最多发送条数，0表示不限制）
     */
    private Integer rateLimit;

    /**
     * 失败时是否重试
     */
    private Boolean retryOnFailure;

    /**
     * 最大重试次数
     */
    private Integer maxRetries;
}
