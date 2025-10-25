package com.smartcampus.workflow.dto;

import com.smartcampus.workflow.enums.TaskOperationType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 会签请求
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "会签请求")
public class CountersignRequest {

    @NotBlank(message = "任务ID不能为空")
    @Schema(description = "任务ID")
    private String taskId;

    @NotNull(message = "操作人ID不能为空")
    @Schema(description = "操作人ID")
    private Long userId;

    @NotNull(message = "会签类型不能为空")
    @Schema(description = "会签类型（全部同意、一人同意、按比例）")
    private TaskOperationType countersignType;

    @NotEmpty(message = "会签人员列表不能为空")
    @Schema(description = "会签人员ID列表")
    private List<Long> assigneeUserIds;

    @Schema(description = "会签通过比例（0-1之间，如0.5表示50%）", example = "0.5")
    private Double passPercentage;

    @Schema(description = "会签原因")
    private String reason;

    @Schema(description = "会签任务名称")
    private String taskName;

    public String getTaskId() {
        return taskId;
    }

    public Long getUserId() {
        return userId;
    }

    public TaskOperationType getCountersignType() {
        return countersignType;
    }

    public List<Long> getAssigneeUserIds() {
        return assigneeUserIds;
    }

    public Double getPassPercentage() {
        return passPercentage;
    }

    public String getReason() {
        return reason;
    }

    public String getTaskName() {
        return taskName;
    }
}
