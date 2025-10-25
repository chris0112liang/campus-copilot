package com.smartcampus.attendance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 教师发起签到码DTO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
@Schema(description = "教师发起签到请求")
public class GenerateSignCodeDTO {

    @NotNull(message = "课程ID不能为空")
    @Schema(description = "课程ID")
    private Long courseId;

    @Schema(description = "签到码有效时长（分钟，默认5分钟）")
    private Integer validMinutes = 5;
}
