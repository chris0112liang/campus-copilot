package com.smartcampus.club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 手动签到DTO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团手动添加签到记录时的数据传输对象
 */
@Data
@Schema(description = "手动签到DTO")
public class ManualCheckInDTO {

    @NotNull(message = "活动ID不能为空")
    @Schema(description = "活动ID", example = "1")
    private Long activityId;

    @NotNull(message = "学生ID不能为空")
    @Schema(description = "学生ID", example = "1001")
    private Long studentId;

    @NotBlank(message = "学生姓名不能为空")
    @Schema(description = "学生姓名", example = "张三")
    private String studentName;
}
