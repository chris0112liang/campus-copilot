package com.smartcampus.workflow.dto;

import com.smartcampus.workflow.enums.TaskOperationType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 加签请求
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "加签请求")
public class AddSignRequest {

    @NotBlank(message = "任务ID不能为空")
    @Schema(description = "任务ID")
    private String taskId;

    @NotNull(message = "操作人ID不能为空")
    @Schema(description = "操作人ID")
    private Long userId;

    @NotNull(message = "加签类型不能为空")
    @Schema(description = "加签类型（向前加签、向后加签、并行加签）")
    private TaskOperationType addSignType;

    @NotEmpty(message = "加签人员列表不能为空")
    @Schema(description = "加签人员ID列表")
    private List<Long> assigneeUserIds;

    @Schema(description = "加签原因")
    private String reason;

    @Schema(description = "加签任务名称")
    private String taskName;

    @Schema(description = "加签任务描述")
    private String taskDescription;

    public String getTaskId() {
        return taskId;
    }

    public Long getUserId() {
        return userId;
    }

    public TaskOperationType getAddSignType() {
        return addSignType;
    }

    public List<Long> getAssigneeUserIds() {
        return assigneeUserIds;
    }

    public String getReason() {
        return reason;
    }

    public String getTaskName() {
        return taskName;
    }

    public String getTaskDescription() {
        return taskDescription;
    }
}
