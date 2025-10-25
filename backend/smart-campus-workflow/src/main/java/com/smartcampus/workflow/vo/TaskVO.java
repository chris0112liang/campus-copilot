package com.smartcampus.workflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 任务视图对象
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "任务视图对象")
public class TaskVO {

    @Schema(description = "任务ID")
    private String id;

    @Schema(description = "任务名称")
    private String name;

    @Schema(description = "任务描述")
    private String description;

    @Schema(description = "流程实例ID")
    private String processInstanceId;

    @Schema(description = "流程定义ID")
    private String processDefinitionId;

    @Schema(description = "流程定义Key")
    private String processDefinitionKey;

    @Schema(description = "流程定义名称")
    private String processDefinitionName;

    @Schema(description = "业务Key")
    private String businessKey;

    @Schema(description = "任务处理人ID")
    private String assignee;

    @Schema(description = "任务处理人名称")
    private String assigneeName;

    @Schema(description = "任务候选组")
    private String candidateGroups;

    @Schema(description = "任务所有者（委派前的原处理人）")
    private String owner;

    @Schema(description = "任务分类")
    private String category;

    @Schema(description = "任务创建时间")
    private LocalDateTime createTime;

    @Schema(description = "任务到期时间")
    private LocalDateTime dueDate;

    @Schema(description = "任务完成时间")
    private LocalDateTime completeTime;

    @Schema(description = "任务优先级")
    private Integer priority;

    @Schema(description = "是否挂起")
    private Boolean suspended;

    @Schema(description = "任务状态（PENDING/COMPLETED/DELEGATED等）")
    private String status;

    @Schema(description = "任务持续时长（毫秒）")
    private Long durationInMillis;

    @Schema(description = "流程变量")
    private Map<String, Object> variables;
}
