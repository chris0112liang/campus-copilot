package com.smartcampus.edu.vo;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 课程视图对象
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 用于展示课程详细信息
 */
@Data
@Schema(description = "课程视图对象")
public class CourseVO {

    @Schema(description = "课程ID")
    private Long id;

    @Schema(description = "课程名称")
    private String courseName;

    @Schema(description = "课程编码")
    private String courseCode;

    @Schema(description = "授课教师ID")
    private Long teacherId;

    @Schema(description = "授课教师姓名")
    private String teacherName;

    @Schema(description = "学分")
    private Integer credit;

    @Schema(description = "总学时")
    private Integer totalHours;

    @Schema(description = "学期")
    private String semester;

    @Schema(description = "课程容量")
    private Integer capacity;

    @Schema(description = "已选人数")
    private Integer enrolled;

    @Schema(description = "课程状态（0-未开课，1-开课中，2-已结课）")
    private Integer status;

    @Schema(description = "课程简介")
    private String description;
}