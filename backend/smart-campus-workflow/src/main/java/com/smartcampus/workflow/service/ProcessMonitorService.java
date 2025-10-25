package com.smartcampus.workflow.service;

import com.smartcampus.workflow.vo.ProcessStatisticsVO;
import com.smartcampus.workflow.vo.TaskStatisticsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 流程监控服务实现
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessMonitorService {

    private final RuntimeService runtimeService;
    private final HistoryService historyService;
    private final org.flowable.engine.TaskService taskService;

    /**
     * 获取流程统计信息
     *
     * @param processDefinitionKey 流程定义Key
     * @return 流程统计信息
     */
    public ProcessStatisticsVO getProcessStatistics(String processDefinitionKey) {
        // 运行中的流程实例数
        long runningCount = runtimeService.createProcessInstanceQuery()
            .processDefinitionKey(processDefinitionKey)
            .active()
            .count();

        // 已挂起的流程实例数
        long suspendedCount = runtimeService.createProcessInstanceQuery()
            .processDefinitionKey(processDefinitionKey)
            .suspended()
            .count();

        // 已完成的流程实例数
        long completedCount = historyService.createHistoricProcessInstanceQuery()
            .processDefinitionKey(processDefinitionKey)
            .finished()
            .count();

        // 查询历史流程实例（用于计算耗时）
        List<HistoricProcessInstance> historicInstances = historyService
            .createHistoricProcessInstanceQuery()
            .processDefinitionKey(processDefinitionKey)
            .finished()
            .list();

        // 计算耗时统计
        Long averageDuration = null;
        Long minDuration = null;
        Long maxDuration = null;

        if (!historicInstances.isEmpty()) {
            List<Long> durations = historicInstances.stream()
                .filter(h -> h.getDurationInMillis() != null)
                .map(HistoricProcessInstance::getDurationInMillis)
                .sorted()
                .collect(Collectors.toList());

            if (!durations.isEmpty()) {
                averageDuration = (long) durations.stream()
                    .mapToLong(Long::longValue)
                    .average()
                    .orElse(0);
                minDuration = durations.get(0);
                maxDuration = durations.get(durations.size() - 1);
            }
        }

        // 总实例数
        long totalCount = runningCount + suspendedCount + completedCount;

        // 完成率
        double completionRate = totalCount > 0 ? (completedCount * 100.0 / totalCount) : 0;

        return ProcessStatisticsVO.builder()
            .processDefinitionKey(processDefinitionKey)
            .runningCount(runningCount)
            .suspendedCount(suspendedCount)
            .completedCount(completedCount)
            .averageDuration(averageDuration)
            .minDuration(minDuration)
            .maxDuration(maxDuration)
            .totalCount(totalCount)
            .completionRate(Math.round(completionRate * 100.0) / 100.0)
            .build();
    }

    /**
     * 获取所有流程的统计信息列表
     *
     * @return 流程统计信息列表
     */
    public List<ProcessStatisticsVO> listAllProcessStatistics() {
        // 获取所有不同的流程定义Key
        Set<String> processDefinitionKeys = runtimeService.createProcessInstanceQuery()
            .list()
            .stream()
            .map(pi -> pi.getProcessDefinitionKey())
            .collect(Collectors.toSet());

        // 同时查询历史流程中的流程定义Key
        Set<String> historicKeys = historyService.createHistoricProcessInstanceQuery()
            .list()
            .stream()
            .map(HistoricProcessInstance::getProcessDefinitionKey)
            .collect(Collectors.toSet());

        processDefinitionKeys.addAll(historicKeys);

        // 为每个流程定义Key获取统计信息
        return processDefinitionKeys.stream()
            .map(this::getProcessStatistics)
            .sorted(Comparator.comparing(ProcessStatisticsVO::getTotalCount).reversed())
            .collect(Collectors.toList());
    }

    /**
     * 获取用户任务统计信息
     *
     * @param userId 用户ID
     * @return 任务统计信息
     */
    public TaskStatisticsVO getTaskStatisticsByUserId(Long userId) {
        String userIdStr = String.valueOf(userId);

        // 待办任务数
        long pendingCount = taskService.createTaskQuery()
            .taskAssignee(userIdStr)
            .active()
            .count();

        // 候选任务数
        long candidateCount = taskService.createTaskQuery()
            .taskCandidateUser(userIdStr)
            .active()
            .count();

        // 已完成任务数
        long completedCount = historyService.createHistoricTaskInstanceQuery()
            .taskAssignee(userIdStr)
            .finished()
            .count();

        // 查询已完成的任务（用于计算处理时长）
        List<HistoricTaskInstance> completedTasks = historyService
            .createHistoricTaskInstanceQuery()
            .taskAssignee(userIdStr)
            .finished()
            .list();

        // 计算处理时长统计（单位：小时）
        Double averageHandleTime = null;
        Double minHandleTime = null;
        Double maxHandleTime = null;

        if (!completedTasks.isEmpty()) {
            List<Double> handleTimes = completedTasks.stream()
                .filter(t -> t.getDurationInMillis() != null && t.getDurationInMillis() > 0)
                .map(t -> t.getDurationInMillis() / 3600000.0) // 转换为小时
                .sorted()
                .collect(Collectors.toList());

            if (!handleTimes.isEmpty()) {
                averageHandleTime = handleTimes.stream()
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .orElse(0);
                minHandleTime = handleTimes.get(0);
                maxHandleTime = handleTimes.get(handleTimes.size() - 1);

                // 保留2位小数
                averageHandleTime = Math.round(averageHandleTime * 100.0) / 100.0;
                minHandleTime = Math.round(minHandleTime * 100.0) / 100.0;
                maxHandleTime = Math.round(maxHandleTime * 100.0) / 100.0;
            }
        }

        // 超时任务数（到期时间已过且未完成）
        long overdueCount = taskService.createTaskQuery()
            .taskAssignee(userIdStr)
            .taskDueBefore(new Date())
            .active()
            .count();

        // 总任务数
        long totalCount = pendingCount + candidateCount + completedCount;

        // 完成率
        double completionRate = totalCount > 0 ? (completedCount * 100.0 / totalCount) : 0;

        return TaskStatisticsVO.builder()
            .userId(userId)
            .pendingCount(pendingCount)
            .candidateCount(candidateCount)
            .completedCount(completedCount)
            .overdueCount(overdueCount)
            .averageHandleTime(averageHandleTime)
            .minHandleTime(minHandleTime)
            .maxHandleTime(maxHandleTime)
            .totalCount(totalCount)
            .completionRate(Math.round(completionRate * 100.0) / 100.0)
            .build();
    }

    /**
     * 获取超时任务列表
     *
     * @param userId 用户ID（可选）
     * @return 超时任务数量
     */
    public long getOverdueTaskCount(Long userId) {
        var query = taskService.createTaskQuery()
            .taskDueBefore(new Date())
            .active();

        if (userId != null) {
            query.taskAssignee(String.valueOf(userId));
        }

        return query.count();
    }

    /**
     * 获取流程平均耗时（毫秒）
     *
     * @param processDefinitionKey 流程定义Key
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 平均耗时
     */
    public Long getAverageProcessDuration(String processDefinitionKey, Date startDate, Date endDate) {
        var query = historyService.createHistoricProcessInstanceQuery()
            .processDefinitionKey(processDefinitionKey)
            .finished();

        if (startDate != null) {
            query.startedAfter(startDate);
        }

        if (endDate != null) {
            query.startedBefore(endDate);
        }

        List<HistoricProcessInstance> instances = query.list();

        if (instances.isEmpty()) {
            return null;
        }

        return (long) instances.stream()
            .filter(h -> h.getDurationInMillis() != null)
            .mapToLong(HistoricProcessInstance::getDurationInMillis)
            .average()
            .orElse(0);
    }

    /**
     * 获取流程通过率
     *
     * @param processDefinitionKey 流程定义Key
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 通过率（0-100）
     */
    public Double getProcessApprovalRate(String processDefinitionKey, Date startDate, Date endDate) {
        var query = historyService.createHistoricProcessInstanceQuery()
            .processDefinitionKey(processDefinitionKey)
            .finished();

        if (startDate != null) {
            query.startedAfter(startDate);
        }

        if (endDate != null) {
            query.startedBefore(endDate);
        }

        List<HistoricProcessInstance> instances = query.list();

        if (instances.isEmpty()) {
            return null;
        }

        long approvedCount = instances.stream()
            .filter(h -> {
                Object result = historyService.createHistoricVariableInstanceQuery()
                    .processInstanceId(h.getId())
                    .variableName("approved")
                    .singleResult();
                return result != null && Boolean.TRUE.equals(result);
            })
            .count();

        double rate = (approvedCount * 100.0) / instances.size();
        return Math.round(rate * 100.0) / 100.0;
    }
}
