package com.smartcampus.edu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 成绩数据传输对象
 *
 * @author BaSui
 * @date 2025-10-08
 */
@Data
@Schema(description = "成绩录入请求")
public class ScoreDTO {

    @NotNull(message = "课程ID不能为空")
    @Schema(description = "课程ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long courseId;

    @NotNull(message = "学生ID不能为空")
    @Schema(description = "学生ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long studentId;

    @Schema(description = "平时成绩")
    private BigDecimal usualScore;

    @Schema(description = "考试成绩")
    private BigDecimal examScore;

    @Schema(description = "教师评语")
    private String comment;
}