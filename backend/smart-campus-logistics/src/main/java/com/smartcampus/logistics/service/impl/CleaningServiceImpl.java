package com.smartcampus.logistics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.logistics.dto.CleaningTaskDTO;
import com.smartcampus.logistics.dto.CleaningTaskQueryDTO;
import com.smartcampus.logistics.entity.CleaningTask;
import com.smartcampus.logistics.enums.TaskStatus;
import com.smartcampus.logistics.mapper.CleaningTaskMapper;
import com.smartcampus.logistics.service.CleaningService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 保洁管理服务实现
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Service
@RequiredArgsConstructor
public class CleaningServiceImpl implements CleaningService {
    
    private final CleaningTaskMapper cleaningTaskMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CleaningTask createTask(CleaningTaskDTO taskDTO) {
        CleaningTask task = new CleaningTask();
        task.setTaskName(taskDTO.getTaskName());
        task.setArea(taskDTO.getArea());
        task.setTaskType(taskDTO.getTaskType());
        task.setScheduledDate(taskDTO.getScheduledDate());
        task.setStatus(TaskStatus.PENDING.name());
        
        cleaningTaskMapper.insert(task);
        return task;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CleaningTask assignTask(Long id, Long assignedTo, String assignedName) {
        CleaningTask task = cleaningTaskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if (!TaskStatus.PENDING.name().equals(task.getStatus())) {
            throw new BusinessException("只能分配待处理状态的任务");
        }
        
        task.setAssignedTo(assignedTo);
        task.setAssignedName(assignedName);
        
        cleaningTaskMapper.updateById(task);
        return task;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CleaningTask startTask(Long id) {
        CleaningTask task = cleaningTaskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if (task.getAssignedTo() == null) {
            throw new BusinessException("任务未分配，无法开始");
        }
        
        task.setStatus(TaskStatus.IN_PROGRESS.name());
        task.setActualStartTime(LocalDateTime.now());
        
        cleaningTaskMapper.updateById(task);
        return task;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CleaningTask completeTask(Long id, List<String> photos) {
        CleaningTask task = cleaningTaskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if (!TaskStatus.IN_PROGRESS.name().equals(task.getStatus())) {
            throw new BusinessException("只能完成进行中的任务");
        }
        
        task.setStatus(TaskStatus.COMPLETED.name());
        task.setActualEndTime(LocalDateTime.now());
        task.setPhotos(photos != null ? String.join(",", photos) : null);
        
        cleaningTaskMapper.updateById(task);
        return task;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CleaningTask evaluateTask(Long id, Integer qualityScore, String remark) {
        CleaningTask task = cleaningTaskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if (!TaskStatus.COMPLETED.name().equals(task.getStatus())) {
            throw new BusinessException("只能评价已完成的任务");
        }
        
        // 校验评分范围
        if (qualityScore < 1 || qualityScore > 5) {
            throw new BusinessException("评分必须在1-5分之间");
        }
        
        task.setQualityScore(qualityScore);
        task.setQualityRemark(remark);
        
        cleaningTaskMapper.updateById(task);
        return task;
    }
    
    @Override
    public List<CleaningTask> listTasks(CleaningTaskQueryDTO queryDTO) {
        LambdaQueryWrapper<CleaningTask> wrapper = buildTaskQueryWrapper(queryDTO);
        wrapper.orderByDesc(CleaningTask::getScheduledDate);
        return cleaningTaskMapper.selectList(wrapper);
    }

    @Override
    public IPage<CleaningTask> listTasks(Page<CleaningTask> page, CleaningTaskQueryDTO queryDTO) {
        LambdaQueryWrapper<CleaningTask> wrapper = buildTaskQueryWrapper(queryDTO);
        wrapper.orderByDesc(CleaningTask::getScheduledDate);
        return cleaningTaskMapper.selectPage(page, wrapper);
    }

    private LambdaQueryWrapper<CleaningTask> buildTaskQueryWrapper(CleaningTaskQueryDTO queryDTO) {
        LambdaQueryWrapper<CleaningTask> wrapper = new LambdaQueryWrapper<>();

        if (queryDTO == null) {
            return wrapper;
        }

        if (StringUtils.hasText(queryDTO.getArea())) {
            wrapper.eq(CleaningTask::getArea, queryDTO.getArea());
        }
        if (queryDTO.getAssignedTo() != null) {
            wrapper.eq(CleaningTask::getAssignedTo, queryDTO.getAssignedTo());
        }
        if (StringUtils.hasText(queryDTO.getStatus())) {
            wrapper.eq(CleaningTask::getStatus, queryDTO.getStatus());
        }
        if (StringUtils.hasText(queryDTO.getTaskType())) {
            wrapper.eq(CleaningTask::getTaskType, queryDTO.getTaskType());
        }
        if (queryDTO.getStartDate() != null) {
            wrapper.ge(CleaningTask::getScheduledDate, queryDTO.getStartDate());
        }
        if (queryDTO.getEndDate() != null) {
            wrapper.le(CleaningTask::getScheduledDate, queryDTO.getEndDate());
        }
        return wrapper;
    }
    
    @Override
    public Map<String, Object> getTaskStatistics(LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<CleaningTask> wrapper = new LambdaQueryWrapper<>();

        if (startDate != null) {
            wrapper.ge(CleaningTask::getScheduledDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(CleaningTask::getScheduledDate, endDate);
        }
        List<CleaningTask> tasks = cleaningTaskMapper.selectList(wrapper);
        
        long totalCount = tasks.size();
        long completedCount = tasks.stream()
                .filter(t -> TaskStatus.COMPLETED.name().equals(t.getStatus()))
                .count();
        
        double completionRate = totalCount > 0 ? (double) completedCount / totalCount * 100 : 0.0;
        
        double avgQualityScore = tasks.stream()
                .filter(t -> t.getQualityScore() != null)
                .mapToInt(CleaningTask::getQualityScore)
                .average()
                .orElse(0.0);
        
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalCount", totalCount);
        statistics.put("completedCount", completedCount);
        statistics.put("completionRate", Math.round(completionRate * 10) / 10.0);
        statistics.put("avgQualityScore", Math.round(avgQualityScore * 10) / 10.0);
        
        return statistics;
    }

    @Override
    public Double calculateCompletionRate(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> statistics = getTaskStatistics(startDate, endDate);
        Object value = statistics.get("completionRate");
        return value instanceof Double ? (Double) value : 0.0;
    }

    @Override
    public Double calculateAverageScore(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> statistics = getTaskStatistics(startDate, endDate);
        Object value = statistics.get("avgQualityScore");
        return value instanceof Double ? (Double) value : 0.0;
    }

    @Override
    public Map<Long, Map<String, Object>> generateWorkloadReport(LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<CleaningTask> wrapper = new LambdaQueryWrapper<>();
        if (startDate != null) {
            wrapper.ge(CleaningTask::getScheduledDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(CleaningTask::getScheduledDate, endDate);
        }

        List<CleaningTask> tasks = cleaningTaskMapper.selectList(wrapper);
        Map<Long, Map<String, Object>> report = new HashMap<>();

        for (CleaningTask task : tasks) {
            Long assignedTo = task.getAssignedTo();
            if (assignedTo == null) {
                continue;
            }

            Map<String, Object> data = report.computeIfAbsent(assignedTo, key -> {
                Map<String, Object> init = new HashMap<>();
                init.put("totalTasks", 0);
                init.put("completedTasks", 0);
                init.put("pendingTasks", 0);
                init.put("inProgressTasks", 0);
                init.put("qualityScores", new ArrayList<Integer>());
                return init;
            });

            data.put("totalTasks", ((Integer) data.get("totalTasks")) + 1);
            if (TaskStatus.COMPLETED.name().equals(task.getStatus())) {
                data.put("completedTasks", ((Integer) data.get("completedTasks")) + 1);
                if (task.getQualityScore() != null) {
                    @SuppressWarnings("unchecked")
                    List<Integer> scores = (List<Integer>) data.get("qualityScores");
                    scores.add(task.getQualityScore());
                }
            } else if (TaskStatus.IN_PROGRESS.name().equals(task.getStatus())) {
                data.put("inProgressTasks", ((Integer) data.get("inProgressTasks")) + 1);
            } else if (TaskStatus.PENDING.name().equals(task.getStatus())) {
                data.put("pendingTasks", ((Integer) data.get("pendingTasks")) + 1);
            }
        }

        for (Map<String, Object> data : report.values()) {
            @SuppressWarnings("unchecked")
            List<Integer> scores = (List<Integer>) data.get("qualityScores");
            double averageQuality = scores.isEmpty() ? 0.0 : scores.stream().mapToInt(Integer::intValue).average().orElse(0.0);
            data.put("averageQuality", Math.round(averageQuality * 10) / 10.0);
            data.remove("qualityScores");
        }

        return report;
    }

    @Override
    public List<CleaningTask> listPendingTasks() {
        LambdaQueryWrapper<CleaningTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(CleaningTask::getStatus, TaskStatus.PENDING.name(), TaskStatus.IN_PROGRESS.name());
        wrapper.orderByAsc(CleaningTask::getScheduledDate);
        return cleaningTaskMapper.selectList(wrapper);
    }
}
