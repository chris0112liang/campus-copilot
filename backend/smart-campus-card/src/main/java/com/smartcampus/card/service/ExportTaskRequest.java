package com.smartcampus.card.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 导出任务请求 - A3任务
 *
 * @author BaSui
 * @date 2025-10-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class ExportTaskRequest {
    private LocalDate startDate;
    private LocalDate endDate;
    @Builder.Default
    private String format = "EXCEL";
    @Builder.Default
    private Integer timeoutMinutes = 30;
    private String userId;
}
