package com.smartcampus.ai.dto;

import lombok.Data;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

/**
 * 作业批改结果DTO
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 用于传递AI作业批改的结果数据
 */
@Data
public class HomeworkGradingDTO {

    /**
     * 批改结果详情
     */
    private String gradingResult;

    /**
     * 得分（0-100）
     */
    @NotNull(message = "得分不能为空")
    @DecimalMin(value = "0.0", message = "得分不能小于0")
    @DecimalMax(value = "100.0", message = "得分不能大于100")
    private Double score;

    /**
     * 反馈建议
     */
    private String feedback;

    /**
     * Token使用量
     */
    private Integer tokenUsage;

    /**
     * 处理耗时（毫秒）
     */
    private Long processingTime;
}