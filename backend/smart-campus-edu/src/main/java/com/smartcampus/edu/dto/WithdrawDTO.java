package com.smartcampus.edu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 学生退课数据传输对象
 *
 * @author BaSui
 * @date 2025-10-08
 */
@Data
@Schema(description = "学生退课请求")
public class WithdrawDTO {
    @NotNull(message = "选课记录ID不能为空")
    @Schema(description = "要退选的选课记录ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long enrollmentId;
}