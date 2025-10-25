package com.smartcampus.enrollment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 绿色通道申请DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "绿色通道申请DTO")
public class GreenChannelApplicationDTO {

    @Schema(description = "学生ID")
    @NotNull(message = "学生ID不能为空")
    private Long studentId;

    @Schema(description = "新生ID（新生申请时必填）")
    private Long freshmanId;

    @Schema(description = "学年")
    @NotBlank(message = "学年不能为空")
    private String academicYear;

    @Schema(description = "学期")
    @NotNull(message = "学期不能为空")
    private Integer semester;

    @Schema(description = "申请原因")
    @NotBlank(message = "申请原因不能为空")
    private String applicationReason;

    @Schema(description = "家庭情况说明")
    private String familySituation;

    @Schema(description = "缓缴金额")
    @NotNull(message = "缓缴金额不能为空")
    @Positive(message = "缓缴金额必须大于0")
    private BigDecimal deferAmount;

    @Schema(description = "缓缴截止日期")
    private LocalDate deferDeadline;
}
