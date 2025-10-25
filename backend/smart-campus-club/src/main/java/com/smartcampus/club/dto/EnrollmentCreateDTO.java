package com.smartcampus.club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 活动报名DTO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 学生报名活动时的数据传输对象
 */
@Data
@Schema(description = "活动报名DTO")
public class EnrollmentCreateDTO {

    @NotNull(message = "活动ID不能为空")
    @Schema(description = "活动ID", example = "1")
    private Long activityId;

    @NotNull(message = "学生ID不能为空")
    @Schema(description = "学生ID", example = "1001")
    private Long studentId;

    @NotBlank(message = "学生姓名不能为空")
    @Schema(description = "学生姓名", example = "张三")
    private String studentName;

    @NotBlank(message = "学生手机号不能为空")
    @Schema(description = "学生手机号", example = "13800138000")
    private String studentPhone;

    @Schema(description = "报名理由", example = "对AI技术很感兴趣")
    private String enrollReason;
}
