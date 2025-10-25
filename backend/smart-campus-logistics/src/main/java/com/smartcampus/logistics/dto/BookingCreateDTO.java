package com.smartcampus.logistics.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会议室预约创建DTO
 *
 * @author BaSui
 * @date 2025-10-20
 */
@Data
@Schema(description = "会议室预约创建DTO")
public class BookingCreateDTO {

    @Schema(description = "会议室ID")
    @NotNull(message = "会议室ID不能为空")
    private Long meetingRoomId;

    @Schema(description = "会议主题")
    @NotBlank(message = "会议主题不能为空")
    private String meetingTitle;

    @Schema(description = "开始时间")
    @NotNull(message = "开始时间不能为空")
    @Future(message = "开始时间必须是未来时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    @Schema(description = "参会人数")
    @NotNull(message = "参会人数不能为空")
    @Positive(message = "参会人数必须大于0")
    private Integer participantCount;

    @Schema(description = "会议描述")
    private String description;

    @Schema(description = "预约人ID")
    private Long bookerId;

    @Schema(description = "预约人姓名")
    private String bookerName;
}
