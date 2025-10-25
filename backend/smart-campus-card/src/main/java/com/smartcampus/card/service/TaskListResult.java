package com.smartcampus.card.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 任务列表结果 - A3任务
 *
 * @author BaSui
 * @date 2025-10-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class TaskListResult {
    private List<ExportTaskStatus> items;
    private Long total;
    private Integer page;
    private Integer pageSize;
}
