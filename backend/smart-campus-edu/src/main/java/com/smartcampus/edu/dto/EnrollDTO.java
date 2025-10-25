package com.smartcampus.edu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 学生选课数据传输对象
 *
 * @author BaSui
 * @date 2025-10-08
 */
@Data
@Schema(description = "学生选课请求")
public class EnrollDTO {
    @NotNull(message = "课程ID不能为空")
    @Schema(description = "要选择的课程ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long courseId;
}