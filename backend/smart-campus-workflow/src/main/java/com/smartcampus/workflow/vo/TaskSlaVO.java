package com.smartcampus.workflow.vo;

import com.smartcampus.workflow.enums.SlaStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 任务SLA视图对象
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "任务SLA视图对象")
public class TaskSlaVO {

    @Schema(description = "任务ID")
    private String taskId;

    @Schema(description = "任务名称")
    private String taskName;

    @Schema(description = "流程实例ID")
    private String processInstanceId;

    @Schema(description = "流程名称")
    private String processName;

    @Schema(description = "任务处理人ID")
    private String assigneeId;

    @Schema(description = "任务处理人名称")
    private String assigneeName;

    @Schema(description = "任务创建时间")
    private LocalDateTime createTime;

    @Schema(description = "预计完成时间")
    private LocalDateTime dueDate;

    @Schema(description = "已耗时（小时）")
    private Double elapsedHours;

    @Schema(description = "剩余时长（小时）")
    private Double remainingHours;

    @Schema(description = "SLA状态")
    private SlaStatus slaStatus;

    @Schema(description = "超时小时数")
    private Double overtimeHours;

    @Schema(description = "预警时长（小时）")
    private Integer warningHours;

    @Schema(description = "超时时长（小时）")
    private Integer timeoutHours;
}
