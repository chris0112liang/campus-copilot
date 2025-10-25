package com.smartcampus.edu.service;

import com.smartcampus.edu.dto.SchedulingRequestDTO;
import com.smartcampus.edu.dto.SchedulingResultDTO;
import com.smartcampus.edu.entity.CourseSchedule;

import java.util.List;

/**
 * 智能排课服务接口
 *
 * @author BaSui
 * @date 2025-10-18
 * @description 基于遗传算法的智能排课核心服务
 */
public interface CourseSchedulingService {
    
    /**
     * 自动排课（主方法）
     * 
     * @param request 排课请求（包含课程列表、算法参数、约束条件等）
     * @return 排课结果（包含生成的排课方案、冲突率、适应度等信息）
     */
    SchedulingResultDTO autoSchedule(SchedulingRequestDTO request);
    
    /**
     * 验证排课方案的合法性
     * 
     * @param schedules 待验证的排课方案列表
     * @return 冲突列表（空列表表示无冲突）
     */
    List<String> validateSchedule(List<CourseSchedule> schedules);
    
    /**
     * 优化现有排课方案
     * 
     * @param existingSchedules 现有排课方案
     * @param request 优化请求（包含优化目标、约束等）
     * @return 优化后的排课结果
     */
    SchedulingResultDTO optimizeSchedule(List<CourseSchedule> existingSchedules, 
                                         SchedulingRequestDTO request);
    
    /**
     * 检测指定学期的排课冲突
     * 
     * @param semester 学期（如：2025-1）
     * @return 冲突详情列表
     */
    List<String> detectConflicts(String semester);
    
    /**
     * 预览指定学期的排课情况
     * 
     * @param semester 学期
     * @return 排课结果（包含现有排课方案）
     */
    SchedulingResultDTO previewSchedule(String semester);
    
    /**
     * 计算排课方案的适应度分数
     * 
     * @param schedules 排课方案
     * @return 适应度分数（越高越好，负数表示有违反约束）
     */
    double calculateFitness(List<CourseSchedule> schedules);
    
    /**
     * 交叉操作（遗传算法）
     * 
     * @param parent1 父代1
     * @param parent2 父代2
     * @return 子代排课方案
     */
    List<CourseSchedule> crossover(List<CourseSchedule> parent1, List<CourseSchedule> parent2);
    
    /**
     * 变异操作（遗传算法）
     * 
     * @param individual 个体排课方案
     * @param mutationRate 变异率（0.0-1.0）
     * @return 变异后的排课方案
     */
    List<CourseSchedule> mutate(List<CourseSchedule> individual, double mutationRate);
}
