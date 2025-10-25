package com.smartcampus.club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 签到DTO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 学生扫码签到时的数据传输对象
 */
@Data
@Schema(description = "签到DTO")
public class CheckInDTO {

    @NotBlank(message = "签到二维码不能为空")
    @Schema(description = "签到二维码", example = "CHECKIN_1_abc123")
    private String qrCode;

    @NotNull(message = "学生ID不能为空")
    @Schema(description = "学生ID", example = "1001")
    private Long studentId;

    @NotBlank(message = "学生姓名不能为空")
    @Schema(description = "学生姓名", example = "张三")
    private String studentName;

    @Schema(description = "签到位置（经纬度）", example = "39.9075,116.3972")
    private String checkInLocation;
}
