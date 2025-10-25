package com.smartcampus.workflow.service;

import com.smartcampus.workflow.entity.ProcessSla;
import com.smartcampus.workflow.enums.SlaStatus;
import com.smartcampus.workflow.vo.TaskSlaVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.task.api.Task;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 流程SLA服务实现
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessSlaService {

    private final org.flowable.engine.TaskService taskService;
    private final WorkflowNotificationService notificationService;
    private final RepositoryService repositoryService;

    /**
     * 计算任务SLA状态
     *
     * @param task 任务
     * @param slaConfig SLA配置
     * @return 任务SLA视图对象
     */
    public TaskSlaVO calculateTaskSla(Task task, ProcessSla slaConfig) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime createTime = LocalDateTime.ofInstant(
            task.getCreateTime().toInstant(), 
            ZoneId.systemDefault()
        );

        // 计算已耗时（小时）
        Duration elapsed = Duration.between(createTime, now);
        double elapsedHours = elapsed.toMinutes() / 60.0;

        // 计算剩余时长
        double remainingHours = slaConfig.getTimeoutHours() - elapsedHours;

        // 判断SLA状态
        SlaStatus slaStatus;
        Double overtimeHours = null;

        if (elapsedHours >= slaConfig.getTimeoutHours()) {
            slaStatus = SlaStatus.TIMEOUT;
            overtimeHours = elapsedHours - slaConfig.getTimeoutHours();
        } else if (elapsedHours >= slaConfig.getWarningHours()) {
            slaStatus = SlaStatus.WARNING;
        } else {
            slaStatus = SlaStatus.NORMAL;
        }

        ProcessDefinition definition = repositoryService.createProcessDefinitionQuery()
            .processDefinitionId(task.getProcessDefinitionId())
            .singleResult();
        String processName = definition != null && StringUtils.hasText(definition.getName())
            ? definition.getName() : null;

        // 构建返回对象
        return TaskSlaVO.builder()
            .taskId(task.getId())
            .taskName(task.getName())
            .processInstanceId(task.getProcessInstanceId())
            .processName(processName)
            .assigneeId(task.getAssignee())
            .createTime(createTime)
            .dueDate(task.getDueDate() != null ? 
                LocalDateTime.ofInstant(task.getDueDate().toInstant(), ZoneId.systemDefault()) : null)
            .elapsedHours(Math.round(elapsedHours * 100.0) / 100.0)
            .remainingHours(Math.round(remainingHours * 100.0) / 100.0)
            .slaStatus(slaStatus)
            .overtimeHours(overtimeHours != null ? Math.round(overtimeHours * 100.0) / 100.0 : null)
            .warningHours(slaConfig.getWarningHours())
            .timeoutHours(slaConfig.getTimeoutHours())
            .build();
    }

    /**
     * 查找预警任务
     *
     * @param slaConfig SLA配置
     * @return 预警任务列表
     */
    public List<TaskSlaVO> findWarningTasks(ProcessSla slaConfig) {
        if (!slaConfig.getEnabled()) {
            return new ArrayList<>();
        }

        List<Task> tasks = taskService.createTaskQuery()
            .active()
            .list();

        return tasks.stream()
            .map(task -> calculateTaskSla(task, slaConfig))
            .filter(taskSla -> taskSla.getSlaStatus() == SlaStatus.WARNING || 
                              taskSla.getSlaStatus() == SlaStatus.TIMEOUT)
            .collect(Collectors.toList());
    }

    /**
     * 查找超时任务
     *
     * @param slaConfig SLA配置
     * @return 超时任务列表
     */
    public List<TaskSlaVO> findTimeoutTasks(ProcessSla slaConfig) {
        if (!slaConfig.getEnabled()) {
            return new ArrayList<>();
        }

        List<Task> tasks = taskService.createTaskQuery()
            .active()
            .list();

        return tasks.stream()
            .map(task -> calculateTaskSla(task, slaConfig))
            .filter(taskSla -> taskSla.getSlaStatus() == SlaStatus.TIMEOUT)
            .collect(Collectors.toList());
    }

    /**
     * 查找用户的超时任务
     *
     * @param userId 用户ID
     * @param slaConfig SLA配置
     * @return 超时任务列表
     */
    public List<TaskSlaVO> findUserTimeoutTasks(Long userId, ProcessSla slaConfig) {
        if (!slaConfig.getEnabled()) {
            return new ArrayList<>();
        }

        List<Task> tasks = taskService.createTaskQuery()
            .taskAssignee(String.valueOf(userId))
            .active()
            .list();

        return tasks.stream()
            .map(task -> calculateTaskSla(task, slaConfig))
            .filter(taskSla -> taskSla.getSlaStatus() == SlaStatus.TIMEOUT)
            .collect(Collectors.toList());
    }

    /**
     * 检查并发送SLA通知（定时任务调用）
     *
     * @param slaConfig SLA配置
     */
    public void checkAndNotify(ProcessSla slaConfig) {
        if (!slaConfig.getEnabled()) {
            return;
        }

        // 查找预警任务
        List<TaskSlaVO> warningTasks = findWarningTasks(slaConfig);
        if (!warningTasks.isEmpty()) {
            log.warn("发现 {} 个预警任务: processDefinitionKey={}", 
                warningTasks.size(), slaConfig.getProcessDefinitionKey());
            
            // 发送预警通知
            warningTasks.forEach(task -> {
                if (task.getSlaStatus() == SlaStatus.WARNING) {
                    sendWarningNotification(task, slaConfig);
                } else if (task.getSlaStatus() == SlaStatus.TIMEOUT) {
                    sendTimeoutNotification(task, slaConfig);
                }
            });
        }
    }

    /**
     * 发送预警通知
     */
    private void sendWarningNotification(TaskSlaVO task, ProcessSla slaConfig) {
        log.info("发送预警通知: taskId={}, assigneeId={}, elapsedHours={}", 
            task.getTaskId(), task.getAssigneeId(), task.getElapsedHours());
        
        // 调用通知服务
        if (Boolean.TRUE.equals(slaConfig.getEmailNotification()) || 
            Boolean.TRUE.equals(slaConfig.getMessageNotification())) {
            notificationService.sendWarningNotification(task);
        }
    }

    /**
     * 发送超时通知
     */
    private void sendTimeoutNotification(TaskSlaVO task, ProcessSla slaConfig) {
        log.warn("发送超时通知: taskId={}, assigneeId={}, overtimeHours={}", 
            task.getTaskId(), task.getAssigneeId(), task.getOvertimeHours());
        
        // 调用通知服务
        if (Boolean.TRUE.equals(slaConfig.getEmailNotification()) || 
            Boolean.TRUE.equals(slaConfig.getMessageNotification())) {
            notificationService.sendTimeoutNotification(task);
        }
    }

    /**
     * 获取任务的SLA状态
     *
     * @param taskId 任务ID
     * @param slaConfig SLA配置
     * @return 任务SLA视图对象
     */
    public TaskSlaVO getTaskSlaStatus(String taskId, ProcessSla slaConfig) {
        Task task = taskService.createTaskQuery()
            .taskId(taskId)
            .singleResult();

        if (task == null) {
            return null;
        }

        return calculateTaskSla(task, slaConfig);
    }
}
