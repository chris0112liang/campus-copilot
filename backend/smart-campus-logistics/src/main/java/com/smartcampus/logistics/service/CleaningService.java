package com.smartcampus.logistics.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.logistics.dto.CleaningTaskDTO;
import com.smartcampus.logistics.dto.CleaningTaskQueryDTO;
import com.smartcampus.logistics.entity.CleaningTask;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 保洁管理服务接口
 *
 * @author BaSui
 * @date 2025-10-19
 */
public interface CleaningService {
    
    /**
     * 创建保洁任务
     */
    CleaningTask createTask(CleaningTaskDTO taskDTO);
    
    /**
     * 分配任务
     */
    CleaningTask assignTask(Long id, Long assignedTo, String assignedName);
    
    /**
     * 开始任务
     */
    CleaningTask startTask(Long id);
    
    /**
     * 完成任务
     */
    CleaningTask completeTask(Long id, List<String> photos);
    
    /**
     * 评价任务质量
     */
    CleaningTask evaluateTask(Long id, Integer qualityScore, String remark);
    
    /**
     * 查询任务列表
     */
    List<CleaningTask> listTasks(CleaningTaskQueryDTO queryDTO);

    /**
     * 分页查询任务列表
     */
    IPage<CleaningTask> listTasks(Page<CleaningTask> page, CleaningTaskQueryDTO queryDTO);
    
    /**
     * 任务统计
     */
    Map<String, Object> getTaskStatistics(LocalDate startDate, LocalDate endDate);

    /**
     * 计算完成率
     */
    Double calculateCompletionRate(LocalDate startDate, LocalDate endDate);

    /**
     * 计算平均评分
     */
    Double calculateAverageScore(LocalDate startDate, LocalDate endDate);

    /**
     * 生成工作量报表
     */
    Map<Long, Map<String, Object>> generateWorkloadReport(LocalDate startDate, LocalDate endDate);

    /**
     * 待办任务
     */
    List<CleaningTask> listPendingTasks();
}
