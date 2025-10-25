package com.smartcampus.workflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流程统计视图对象
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "流程统计视图对象")
public class ProcessStatisticsVO {

    @Schema(description = "流程定义Key")
    private String processDefinitionKey;

    @Schema(description = "流程定义名称")
    private String processDefinitionName;

    @Schema(description = "运行中的流程实例数")
    private Long runningCount;

    @Schema(description = "已完成的流程实例数")
    private Long completedCount;

    @Schema(description = "已挂起的流程实例数")
    private Long suspendedCount;

    @Schema(description = "平均耗时（毫秒）")
    private Long averageDuration;

    @Schema(description = "最快耗时（毫秒）")
    private Long minDuration;

    @Schema(description = "最慢耗时（毫秒）")
    private Long maxDuration;

    @Schema(description = "总实例数")
    private Long totalCount;

    @Schema(description = "完成率（%）")
    private Double completionRate;
}
