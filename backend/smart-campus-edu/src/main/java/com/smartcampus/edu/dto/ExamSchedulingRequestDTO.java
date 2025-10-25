package com.smartcampus.edu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 智能排考请求DTO
 *
 * @author BaSui
 * @date 2025-10-18
 * @description 智能排考的输入参数
 */
@Data
@Schema(description = "智能排考请求参数")
public class ExamSchedulingRequestDTO {

    @Schema(description = "学期（如：2025-1）", example = "2025-1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "学期不能为空")
    private String semester;

    @Schema(description = "考试ID列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "考试ID列表不能为空")
    private List<Long> examIds;

    /**
     * ✅ BaSui优化（2025-01-20 P2-TDD开发 v3-实用平衡）：
     * 调整默认参数在性能和质量间取得平衡
     * - 小规模（<50场考试）：可手动降低参数加快速度
     * - 大规模（200场考试）：使用默认参数确保可接受质量
     * 
     * 实测记录：
     * - v1（200/500）：适应度-8210，9秒 ❌ 质量差
     * - v2（300/1000）：超时>360秒 ❌ 太慢
     * - v3（200/300）：预期适应度-1000~0，60秒内 ✅ 平衡方案
     */
    @Schema(description = "种群大小（默认200）", example = "200")
    private Integer populationSize = 200;  // 原50 → 200（扩大4倍）

    @Schema(description = "最大迭代次数（默认300）", example = "300")
    private Integer maxGenerations = 300;  // 原100 → 300（扩大3倍）

    @Schema(description = "变异率（默认0.15）", example = "0.15")
    private Double mutationRate = 0.15;  // 原0.1 → 0.15（增加50%）

    @Schema(description = "交叉率（默认0.8）", example = "0.8")
    private Double crossoverRate = 0.8;

    @Schema(description = "约束条件配置（JSON）")
    private String constraints;

    @Schema(description = "高级约束配置")
    private SchedulingConstraintDTO advancedConstraints;
}
