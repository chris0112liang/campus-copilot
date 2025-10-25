package com.smartcampus.club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 活动创建DTO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团创建活动时的数据传输对象
 */
@Data
@Schema(description = "活动创建DTO")
public class ActivityCreateDTO {

    @NotNull(message = "社团ID不能为空")
    @Schema(description = "社团ID", example = "1")
    private Long clubId;

    @NotBlank(message = "社团名称不能为空")
    @Schema(description = "社团名称", example = "计算机协会")
    private String clubName;

    @NotBlank(message = "活动名称不能为空")
    @Schema(description = "活动名称", example = "AI技术讲座")
    private String activityName;

    @NotNull(message = "活动类型不能为空")
    @Schema(description = "活动类型（1-讲座，2-竞赛，3-文艺，4-体育，5-志愿服务）", example = "1")
    private Integer activityType;

    @Schema(description = "活动描述", example = "人工智能技术分享与交流")
    private String description;

    @Schema(description = "封面图片URL", example = "http://example.com/cover.jpg")
    private String coverUrl;

    @NotNull(message = "开始时间不能为空")
    @Schema(description = "开始时间", example = "2025-10-25T14:00:00")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    @Schema(description = "结束时间", example = "2025-10-25T16:00:00")
    private LocalDateTime endTime;

    @NotBlank(message = "活动地点不能为空")
    @Schema(description = "活动地点", example = "学术报告厅")
    private String location;

    @Schema(description = "最大参与人数（0表示不限制）", example = "100")
    private Integer maxParticipants;

    @Schema(description = "第二课堂学分", example = "2")
    private Integer secondClassCredit;

    @Schema(description = "是否需要审核（0-否，1-是）", example = "1")
    private Integer requireApproval;

    @Schema(description = "备注")
    private String remark;
}
