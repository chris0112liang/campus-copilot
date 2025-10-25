package com.smartcampus.club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 预算创建DTO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 创建年度预算时的数据传输对象
 */
@Data
@Schema(description = "预算创建DTO")
public class BudgetCreateDTO {

    @NotNull(message = "社团ID不能为空")
    @Schema(description = "社团ID", example = "1")
    private Long clubId;

    @NotNull(message = "年度不能为空")
    @Schema(description = "年度", example = "2025")
    private Integer year;

    @NotNull(message = "总预算不能为空")
    @Schema(description = "总预算", example = "10000.00")
    private BigDecimal totalBudget;

    @Schema(description = "预算说明", example = "2025年度社团活动预算")
    private String budgetDescription;
}
