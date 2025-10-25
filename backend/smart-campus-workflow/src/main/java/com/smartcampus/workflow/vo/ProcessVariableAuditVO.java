package com.smartcampus.workflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 流程变量审计视图对象
 *
 * @author BaSui
 * @date 2025-10-28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "流程变量审计记录")
public class ProcessVariableAuditVO {

    @Schema(description = "变量名称")
    private String variableName;

    @Schema(description = "变量值（字符串形式）")
    private String value;

    @Schema(description = "变量类型")
    private String variableType;

    @Schema(description = "流程实例ID")
    private String processInstanceId;

    @Schema(description = "流程定义ID")
    private String processDefinitionId;

    @Schema(description = "任务ID")
    private String taskId;

    @Schema(description = "执行ID")
    private String executionId;

    @Schema(description = "活动实例ID")
    private String activityInstanceId;

    @Schema(description = "操作用户ID")
    private String operatorId;

    @Schema(description = "变更时间")
    private LocalDateTime changeTime;

    @Schema(description = "变量版本号")
    private Integer revision;

    @Schema(description = "是否初始变量")
    private Boolean initialValue;
}
