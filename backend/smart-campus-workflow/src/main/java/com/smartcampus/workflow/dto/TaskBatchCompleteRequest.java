package com.smartcampus.workflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 批量任务完成请求
 *
 * @author BaSui
 * @date 2025-10-28
 */
@Data
@Schema(description = "批量任务完成请求")
public class TaskBatchCompleteRequest {

    @NotEmpty(message = "任务ID列表不能为空")
    @Schema(description = "任务ID列表")
    private List<String> taskIds;

    @NotNull(message = "处理人ID不能为空")
    @Schema(description = "处理人ID")
    private Long userId;

    @Schema(description = "审批意见")
    private String comment;

    @Schema(description = "是否同意（true同意，false驳回）")
    private Boolean approved;

    @Schema(description = "全局流程变量")
    private Map<String, Object> variables;

    @Schema(description = "按任务ID指定的流程变量")
    private Map<String, Map<String, Object>> taskVariables;
}
