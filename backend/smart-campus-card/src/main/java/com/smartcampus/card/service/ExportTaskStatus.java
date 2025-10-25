package com.smartcampus.card.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 导出任务状态 - A3任务
 *
 * @author BaSui
 * @date 2025-10-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class ExportTaskStatus {
    private String taskId;
    private String status; // PENDING, RUNNING, SUCCESS, FAILED, CANCELLED, TIMEOUT
    private Integer progress; // 0-100
    private String downloadUrl;
    private String errorMessage;
    private LocalDateTime createTime;
    private LocalDateTime completeTime;
}
