package com.smartcampus.workflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

/**
 * 任务完成请求
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "任务完成请求")
public class TaskCompleteRequest {

    @NotBlank(message = "任务ID不能为空")
    @Schema(description = "任务ID")
    private String taskId;

    @NotNull(message = "处理人ID不能为空")
    @Schema(description = "处理人ID")
    private Long userId;

    @Schema(description = "审批意见")
    private String comment;

    @Schema(description = "是否同意（true同意，false驳回）")
    private Boolean approved;

    @Schema(description = "流程变量")
    private Map<String, Object> variables;
}
