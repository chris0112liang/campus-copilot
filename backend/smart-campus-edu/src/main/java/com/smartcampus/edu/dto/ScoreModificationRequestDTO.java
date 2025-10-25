package com.smartcampus.edu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 成绩修改申请DTO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 教师提交成绩修改申请的请求对象
 */
@Data
@Schema(description = "成绩修改申请DTO")
public class ScoreModificationRequestDTO {

    @Schema(description = "成绩ID", example = "1")
    @NotNull(message = "成绩ID不能为空")
    private Long scoreId;

    @Schema(description = "新成绩", example = "90.00")
    @NotNull(message = "新成绩不能为空")
    @DecimalMin(value = "0.00", message = "新成绩不能小于0")
    @DecimalMax(value = "100.00", message = "新成绩不能大于100")
    private BigDecimal newScore;

    @Schema(description = "修改原因", example = "录入错误，应为90分")
    @NotBlank(message = "修改原因不能为空")
    private String reason;

    @Schema(description = "证明材料URL（可选）", example = "http://example.com/proof.pdf")
    private String attachmentUrl;
}
