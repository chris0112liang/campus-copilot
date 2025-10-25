package com.smartcampus.edu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 课程数据传输对象
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 用于创建和更新课程信息
 */
@Data
@Schema(description = "课程数据传输对象")
public class CourseDTO {

    @Schema(description = "课程ID，更新时必填")
    private Long id;

    @NotBlank(message = "课程名称不能为空")
    @Schema(description = "课程名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String courseName;

    @NotBlank(message = "课程编码不能为空")
    @Schema(description = "课程编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String courseCode;

    @Schema(description = "授课教师ID")
    private Long teacherId;

    @NotNull(message = "学分不能为空")
    @Schema(description = "学分", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer credit;

    @Schema(description = "总学时")
    private Integer totalHours;

    @NotBlank(message = "学期不能为空")
    @Schema(description = "学期", requiredMode = Schema.RequiredMode.REQUIRED)
    private String semester;

    @NotNull(message = "课程容量不能为空")
    @Schema(description = "课程容量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer capacity;

    @Schema(description = "课程简介")
    private String description;

    @Schema(description = "备注")
    private String remark;
}