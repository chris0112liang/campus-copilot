package com.smartcampus.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 作业批改响应DTO
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 用于传递作业批改的响应数据
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HomeworkGradingResponse {

    /**
     * 得分（0-100）
     */
    private Double score;

    /**
     * 反馈意见
     */
    private String feedback;

    /**
     * 批改结果详情
     */
    private String gradingResult;

    /**
     * Token使用量
     */
    private Integer tokenUsage;

    /**
     * 处理耗时（毫秒）
     */
    private Long processingTime;
}