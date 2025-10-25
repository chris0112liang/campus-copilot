package com.smartcampus.hr.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 绩效考核DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "绩效考核DTO")
public class PerformanceEvaluationDTO {

    @Schema(description = "考核ID")
    private Long id;

    @NotNull(message = "员工ID不能为空")
    @Schema(description = "员工ID")
    private Long employeeId;

    @NotNull(message = "考核周期不能为空")
    @Schema(description = "考核周期（0-月度，1-季度，2-年度）")
    private Integer evaluationCycle;

    @NotNull(message = "考核年份不能为空")
    @Schema(description = "考核年份")
    private Integer evaluationYear;

    @NotNull(message = "考核期数不能为空")
    @Schema(description = "考核期数（1-12月或1-4季度）")
    private Integer evaluationPeriod;

    @Schema(description = "自评分")
    private BigDecimal selfScore;

    @Schema(description = "上级评分")
    private BigDecimal supervisorScore;

    @Schema(description = "最终得分")
    private BigDecimal finalScore;

    @Schema(description = "考核状态（0-待自评，1-待上级评分，2-已完成）")
    private Integer evaluationStatus;

    @Schema(description = "评语")
    private String comments;

    @Schema(description = "上级ID")
    private Long supervisorId;
}
