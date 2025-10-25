package com.smartcampus.workflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

/**
 * 流程实例启动请求
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "流程实例启动请求")
public class ProcessInstanceStartRequest {

    @NotBlank(message = "流程定义Key不能为空")
    @Schema(description = "流程定义Key")
    private String processDefinitionKey;

    @NotBlank(message = "业务Key不能为空")
    @Schema(description = "业务Key（关联业务数据）")
    private String businessKey;

    @NotNull(message = "发起人ID不能为空")
    @Schema(description = "发起人ID")
    private Long startUserId;

    @Schema(description = "流程变量")
    private Map<String, Object> variables;

    @Schema(description = "流程名称")
    private String processName;

    @NotNull(message = "租户ID不能为空")
    @Schema(description = "租户ID")
    private Long tenantId;
}
