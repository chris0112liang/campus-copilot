package com.smartcampus.hr.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 绩效KPI DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "绩效KPI DTO")
public class PerformanceKPIDTO {

    @Schema(description = "KPI ID")
    private Long id;

    @NotBlank(message = "KPI名称不能为空")
    @Schema(description = "KPI名称")
    private String kpiName;

    @Schema(description = "描述")
    private String description;

    @NotNull(message = "权重不能为空")
    @Schema(description = "权重（0-100）")
    private BigDecimal weight;

    @Schema(description = "目标值")
    private BigDecimal targetValue;

    @Schema(description = "计量单位")
    private String unitOfMeasure;

    @NotNull(message = "考核周期不能为空")
    @Schema(description = "考核周期（0-月度，1-季度，2-年度）")
    private Integer evaluationCycle;

    @Schema(description = "状态（0-禁用，1-启用）")
    private Integer status = 1;
}
