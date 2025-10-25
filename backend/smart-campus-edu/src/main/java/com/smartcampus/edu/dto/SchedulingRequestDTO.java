package com.smartcampus.edu.dto;

import lombok.Data;

import java.util.List;

/**
 * 智能排课请求DTO
 *
 * @author BaSui
 * @date 2025-10-18
 * @description 封装排课请求参数
 */
@Data
public class SchedulingRequestDTO {
    
    /**
     * 学期（如：2025-1）
     */
    private String semester;
    
    /**
     * 需要排课的课程ID列表
     */
    private List<Long> courseIds;
    
    /**
     * 种群大小（遗传算法参数，默认50）
     */
    private Integer populationSize = 50;
    
    /**
     * 最大迭代次数（遗传算法参数，默认100）
     */
    private Integer maxGenerations = 100;
    
    /**
     * 变异率（遗传算法参数，默认0.1，即10%）
     */
    private Double mutationRate = 0.1;
    
    /**
     * 交叉率（遗传算法参数，默认0.8，即80%）
     */
    private Double crossoverRate = 0.8;
    
    /**
     * 是否优先考虑连续排课（如实验课需要连上）
     */
    private Boolean preferContinuousScheduling = false;
    
    /**
     * 是否要求多媒体教室
     */
    private Boolean requireMultimedia = false;
    
    /**
     * 排课约束条件列表（如教师偏好时间等）
     */
    private List<SchedulingConstraintDTO> constraints;
}
