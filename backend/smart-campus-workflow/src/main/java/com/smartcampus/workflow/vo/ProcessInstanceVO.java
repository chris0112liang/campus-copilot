package com.smartcampus.workflow.vo;

import com.smartcampus.workflow.enums.ProcessStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 流程实例视图对象
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "流程实例视图对象")
public class ProcessInstanceVO {

    @Schema(description = "流程实例ID")
    private String id;

    @Schema(description = "流程定义ID")
    private String processDefinitionId;

    @Schema(description = "流程定义Key")
    private String processDefinitionKey;

    @Schema(description = "流程定义名称")
    private String processDefinitionName;

    @Schema(description = "业务Key")
    private String businessKey;

    @Schema(description = "流程名称")
    private String name;

    @Schema(description = "流程状态")
    private ProcessStatus status;

    @Schema(description = "发起人ID")
    private String startUserId;

    @Schema(description = "发起人名称")
    private String startUserName;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "流程变量")
    private Map<String, Object> variables;

    @Schema(description = "是否挂起")
    private Boolean suspended;

    @Schema(description = "租户ID")
    private String tenantId;
}
