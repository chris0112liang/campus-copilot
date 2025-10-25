package com.smartcampus.notice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 批量推送结果DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchPushResult {

    /**
     * 任务ID
     */
    private String taskId;

    /**
     * 总数
     */
    private Integer total;

    /**
     * 成功数
     */
    private Integer success;

    /**
     * 失败数
     */
    private Integer failed;

    /**
     * 失败的用户ID列表
     */
    private List<Long> failedUserIds;

    /**
     * 是否完成
     */
    private Boolean completed;

    /**
     * 是否取消
     */
    private Boolean cancelled;

    /**
     * 进度百分比（0-100）
     */
    private Integer progressPercentage;

    /**
     * 已处理的批次数
     */
    private Integer processedBatches;

    /**
     * 重试次数
     */
    private Integer retryCount;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 执行时长（毫秒）
     */
    private Long durationMillis;

    /**
     * 错误信息（如果有）
     */
    private String errorMessage;
}
