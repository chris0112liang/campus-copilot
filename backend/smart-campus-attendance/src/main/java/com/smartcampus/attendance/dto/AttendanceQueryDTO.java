package com.smartcampus.attendance.dto;

import com.smartcampus.common.model.dto.request.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 考勤查询DTO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "考勤查询请求")
public class AttendanceQueryDTO extends PageQuery {

    @Schema(description = "课程ID")
    private Long courseId;

    @Schema(description = "学生ID")
    private Long studentId;

    @Schema(description = "教师ID")
    private Long teacherId;

    @Schema(description = "考勤状态")
    private String attendanceStatus;

    @Schema(description = "开始日期")
    private LocalDate startDate;

    @Schema(description = "结束日期")
    private LocalDate endDate;
}
