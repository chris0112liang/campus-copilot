package com.smartcampus.edu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalTime;

/**
 * 课程排课数据传输对象
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于创建和更新课程排课信息
 */
@Data
@Schema(description = "课程排课数据传输对象")
public class CourseScheduleDTO {

    @Schema(description = "排课ID（更新时必填）")
    private Long id;

    @NotNull(message = "课程ID不能为空")
    @Schema(description = "课程ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long courseId;

    @NotNull(message = "学期不能为空")
    @Schema(description = "学期（如：2025-1）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String semester;

    @NotNull(message = "星期不能为空")
    @Schema(description = "星期几（1-7，1=周一，7=周日）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer weekDay;

    @NotNull(message = "开始周次不能为空")
    @Schema(description = "开始周次（1-20）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer startWeek;

    @NotNull(message = "结束周次不能为空")
    @Schema(description = "结束周次（1-20）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer endWeek;

    @NotNull(message = "开始时间不能为空")
    @Schema(description = "开始时间（如：08:00）", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalTime startTime;

    @NotNull(message = "结束时间不能为空")
    @Schema(description = "结束时间（如：09:40）", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalTime endTime;

    @Schema(description = "教室ID")
    private Long classroomId;

    @Schema(description = "教室名称（如：A101）")
    private String classroom;

    @Schema(description = "教学楼（如：教学楼A栋）")
    private String building;

    @Schema(description = "备注")
    private String remark;
}
