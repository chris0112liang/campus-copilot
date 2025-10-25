package com.smartcampus.attendance.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 请假申请创建DTO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
@Schema(description = "请假申请创建请求")
public class LeaveRequestCreateDTO {

    @NotBlank(message = "请假类型不能为空")
    @Schema(description = "请假类型: PERSONAL(事假), SICK(病假), OFFICIAL(公假)")
    private String leaveType;

    @NotNull(message = "开始时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "请假开始时间")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "请假结束时间")
    private LocalDateTime endTime;

    @NotBlank(message = "请假原因不能为空")
    @Schema(description = "请假原因")
    private String reason;

    @Schema(description = "附件ID列表（逗号分隔）")
    private String attachmentIds;
}
