package com.smartcampus.workflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 任务统计视图对象
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "任务统计视图对象")
public class TaskStatisticsVO {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "待办任务数")
    private Long pendingCount;

    @Schema(description = "候选任务数")
    private Long candidateCount;

    @Schema(description = "已完成任务数")
    private Long completedCount;

    @Schema(description = "超时任务数")
    private Long overdueCount;

    @Schema(description = "平均处理时长（小时）")
    private Double averageHandleTime;

    @Schema(description = "最快处理时长（小时）")
    private Double minHandleTime;

    @Schema(description = "最慢处理时长（小时）")
    private Double maxHandleTime;

    @Schema(description = "总任务数")
    private Long totalCount;

    @Schema(description = "完成率（%）")
    private Double completionRate;
}
