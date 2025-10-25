package com.smartcampus.attendance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 学生签到DTO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
@Schema(description = "学生签到请求")
public class CheckInDTO {

    @NotNull(message = "课程ID不能为空")
    @Schema(description = "课程ID")
    private Long courseId;

    @NotBlank(message = "签到码不能为空")
    @Schema(description = "6位签到码")
    private String signCode;

    @Schema(description = "GPS位置（经度,纬度）")
    private String location;
}
