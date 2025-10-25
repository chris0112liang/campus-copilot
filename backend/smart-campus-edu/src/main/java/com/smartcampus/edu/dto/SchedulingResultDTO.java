package com.smartcampus.edu.dto;

import com.smartcampus.edu.entity.CourseSchedule;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 智能排课结果DTO
 *
 * @author BaSui
 * @date 2025-10-18
 * @description 封装排课结果信息
 */
@Data
public class SchedulingResultDTO {
    
    /**
     * 排课是否成功
     */
    private boolean success;
    
    /**
     * 错误信息（如果失败）
     */
    private String errorMessage;
    
    /**
     * 生成的排课方案列表
     */
    private List<CourseSchedule> schedules = new ArrayList<>();
    
    /**
     * 成功排课的课程数量
     */
    private Integer scheduledCount;
    
    /**
     * 总课程数量
     */
    private Integer totalCourseCount;
    
    /**
     * 冲突率（0.00-1.00，越小越好）
     */
    private Double conflictRate;
    
    /**
     * 最优解适应度分数
     */
    private Double bestFitness;
    
    /**
     * 迭代次数
     */
    private Integer generations;
    
    /**
     * 执行时长（毫秒）
     */
    private Long executionTimeMs;
    
    /**
     * 冲突详情列表
     */
    private List<String> conflicts = new ArrayList<>();
}
