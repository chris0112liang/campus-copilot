package com.smartcampus.workflow.service;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.workflow.dto.TaskCompleteRequest;
import com.smartcampus.workflow.dto.TaskBatchCompleteRequest;
import com.smartcampus.workflow.vo.TaskVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.flowable.identitylink.api.IdentityLink;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 任务服务实现
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TaskService {

    private final org.flowable.engine.TaskService taskService;
    private final RuntimeService runtimeService;
    private final HistoryService historyService;
    private final RepositoryService repositoryService;
    private final WorkflowNotificationService notificationService;
    private final UserService userService;

    /**
     * 查询用户的待办任务列表
     *
     * @param userId 用户ID
     * @return 任务列表
     */
    public List<TaskVO> listPendingTasksByUserId(Long userId) {
        List<Task> tasks = taskService.createTaskQuery()
            .taskAssignee(String.valueOf(userId))
            .active()
            .orderByTaskCreateTime()
            .desc()
            .list();

        return tasks.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    /**
     * 查询用户的候选任务列表（可认领）
     *
     * @param userId 用户ID
     * @return 任务列表
     */
    public List<TaskVO> listCandidateTasksByUserId(Long userId) {
        List<Task> tasks = taskService.createTaskQuery()
            .taskCandidateUser(String.valueOf(userId))
            .active()
            .orderByTaskCreateTime()
            .desc()
            .list();

        return tasks.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    /**
     * 查询用户组的候选任务列表
     *
     * @param groupId 用户组ID
     * @return 任务列表
     */
    public List<TaskVO> listCandidateTasksByGroupId(String groupId) {
        List<Task> tasks = taskService.createTaskQuery()
            .taskCandidateGroup(groupId)
            .active()
            .orderByTaskCreateTime()
            .desc()
            .list();

        return tasks.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    /**
     * 查询用户已办任务列表
     *
     * @param userId 用户ID
     * @return 已完成任务列表
     */
    public List<TaskVO> listCompletedTasksByUserId(Long userId) {
        List<HistoricTaskInstance> historicTasks = historyService.createHistoricTaskInstanceQuery()
            .taskAssignee(String.valueOf(userId))
            .finished()
            .includeProcessVariables()
            .includeTaskLocalVariables()
            .orderByHistoricTaskInstanceEndTime()
            .desc()
            .list();

        return historicTasks.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    /**
     * 认领任务
     *
     * @param taskId 任务ID
     * @param userId 用户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void claimTask(String taskId, Long userId) {
        try {
            Task task = getTaskOrThrow(taskId);
            taskService.claim(taskId, String.valueOf(userId));
            log.info("任务认领成功: taskId={}, userId={}", taskId, userId);
            notificationService.sendTaskAssignNotification(taskId, task.getName(), String.valueOf(userId));
        } catch (Exception e) {
            log.error("认领任务失败: taskId={}, userId={}", taskId, userId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "认领任务失败: " + e.getMessage());
        }
    }

    /**
     * 取消认领任务
     *
     * @param taskId 任务ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void unclaimTask(String taskId) {
        try {
            taskService.unclaim(taskId);
            log.info("取消认领任务成功: taskId={}", taskId);
        } catch (Exception e) {
            log.error("取消认领任务失败: taskId={}", taskId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "取消认领任务失败: " + e.getMessage());
        }
    }

    /**
     * 完成任务
     *
     * @param request 完成请求
     */
    @Transactional(rollbackFor = Exception.class)
    public void completeTask(TaskCompleteRequest request) {
        try {
            // 验证任务是否分配给当前用户
            Task task = taskService.createTaskQuery()
                .taskId(request.getTaskId())
                .taskAssignee(String.valueOf(request.getUserId()))
                .singleResult();

            if (task == null) {
                throw new BusinessException(ErrorCode.FORBIDDEN, "无权限完成此任务");
            }

            // 添加审批意见
            if (request.getComment() != null) {
                taskService.addComment(request.getTaskId(), task.getProcessInstanceId(), request.getComment());
            }

            // 设置流程变量（审批结果）
            if (request.getVariables() != null && !request.getVariables().isEmpty()) {
                taskService.setVariables(request.getTaskId(), request.getVariables());
            }

            // 设置审批状态
            if (request.getApproved() != null) {
                taskService.setVariable(request.getTaskId(), "approved", request.getApproved());
            }

            // 记录流程发起人，用于后续通知
            String initiatorId = resolveProcessInitiator(task.getProcessInstanceId());

            // 完成任务
            taskService.complete(request.getTaskId());
            log.info("任务完成成功: taskId={}, userId={}", request.getTaskId(), request.getUserId());

            if (initiatorId != null) {
                notificationService.sendTaskCompleteNotification(
                    request.getTaskId(), task.getName(), initiatorId);
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("完成任务失败: taskId={}, userId={}", request.getTaskId(), request.getUserId(), e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "完成任务失败: " + e.getMessage());
        }
    }

    /**
     * 委派任务
     *
     * @param taskId 任务ID
     * @param userId 被委派人ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void delegateTask(String taskId, Long userId) {
        try {
            Task task = getTaskOrThrow(taskId);
            taskService.delegateTask(taskId, String.valueOf(userId));
            log.info("任务委派成功: taskId={}, userId={}", taskId, userId);
            notificationService.sendTaskAssignNotification(taskId, task.getName(), String.valueOf(userId));
        } catch (Exception e) {
            log.error("委派任务失败: taskId={}, userId={}", taskId, userId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "委派任务失败: " + e.getMessage());
        }
    }

    /**
     * 批量完成任务
     *
     * @param request 批量完成请求
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchCompleteTasks(TaskBatchCompleteRequest request) {
        if (request.getTaskIds() == null || request.getTaskIds().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "任务ID列表不能为空");
        }

        Map<String, Map<String, Object>> perTaskVariables =
            request.getTaskVariables() != null ? request.getTaskVariables() : Map.of();

        for (String taskId : request.getTaskIds()) {
            TaskCompleteRequest single = new TaskCompleteRequest();
            single.setTaskId(taskId);
            single.setUserId(request.getUserId());
            single.setApproved(request.getApproved());
            single.setComment(request.getComment());

            Map<String, Object> mergedVariables = new HashMap<>();
            if (request.getVariables() != null) {
                mergedVariables.putAll(request.getVariables());
            }
            if (perTaskVariables.containsKey(taskId) && perTaskVariables.get(taskId) != null) {
                mergedVariables.putAll(perTaskVariables.get(taskId));
            }
            single.setVariables(mergedVariables.isEmpty() ? null : mergedVariables);

            completeTask(single);
        }
    }

    /**
     * 转办任务
     *
     * @param taskId 任务ID
     * @param userId 被转办人ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void transferTask(String taskId, Long userId) {
        try {
            Task task = getTaskOrThrow(taskId);
            taskService.setAssignee(taskId, String.valueOf(userId));
            log.info("任务转办成功: taskId={}, userId={}", taskId, userId);
            notificationService.sendTaskAssignNotification(taskId, task.getName(), String.valueOf(userId));
        } catch (Exception e) {
            log.error("转办任务失败: taskId={}, userId={}", taskId, userId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "转办任务失败: " + e.getMessage());
        }
    }

    /**
     * 根据ID查询任务
     *
     * @param taskId 任务ID
     * @return 任务视图对象
     */
    public TaskVO getTaskById(String taskId) {
        Task task = taskService.createTaskQuery()
            .taskId(taskId)
            .singleResult();

        if (task != null) {
            return convertToVO(task);
        }

        HistoricTaskInstance historicTask = historyService.createHistoricTaskInstanceQuery()
            .taskId(taskId)
            .includeProcessVariables()
            .includeTaskLocalVariables()
            .singleResult();

        if (historicTask != null) {
            return convertToVO(historicTask);
        }

        throw new BusinessException(ErrorCode.NOT_FOUND, "任务不存在: " + taskId);
    }

    /**
     * 转换为视图对象
     */
    private TaskVO convertToVO(Task task) {
        ProcessDefinition definition = resolveProcessDefinition(task.getProcessDefinitionId());
        String businessKey = resolveBusinessKey(task.getProcessInstanceId());
        Map<String, Object> variables = toSafeMap(taskService.getVariables(task.getId()));

        return TaskVO.builder()
            .id(task.getId())
            .name(task.getName())
            .description(task.getDescription())
            .processInstanceId(task.getProcessInstanceId())
            .processDefinitionId(task.getProcessDefinitionId())
            .processDefinitionKey(definition != null ? definition.getKey() : null)
            .processDefinitionName(definition != null ? definition.getName() : null)
            .businessKey(businessKey)
            .assignee(task.getAssignee())
            .assigneeName(resolveUserName(task.getAssignee()))
            .candidateGroups(joinCandidateGroups(task.getId()))
            .owner(task.getOwner())
            .category(task.getCategory())
            .createTime(toLocalDateTime(task.getCreateTime()))
            .dueDate(toLocalDateTime(task.getDueDate()))
            .priority(task.getPriority())
            .suspended(task.isSuspended())
            .status("PENDING")
            .variables(variables)
            .build();
    }

    private TaskVO convertToVO(HistoricTaskInstance task) {
        ProcessDefinition definition = resolveProcessDefinition(task.getProcessDefinitionId());
        String businessKey = resolveBusinessKey(task.getProcessInstanceId());
        Map<String, Object> variables = mergeHistoricVariables(task);

        return TaskVO.builder()
            .id(task.getId())
            .name(task.getName())
            .description(task.getDescription())
            .processInstanceId(task.getProcessInstanceId())
            .processDefinitionId(task.getProcessDefinitionId())
            .processDefinitionKey(definition != null ? definition.getKey() : null)
            .processDefinitionName(definition != null ? definition.getName() : null)
            .businessKey(businessKey)
            .assignee(task.getAssignee())
            .assigneeName(resolveUserName(task.getAssignee()))
            .owner(task.getOwner())
            .category(task.getCategory())
            .createTime(toLocalDateTime(task.getCreateTime()))
            .dueDate(toLocalDateTime(task.getDueDate()))
            .completeTime(toLocalDateTime(task.getEndTime()))
            .priority(task.getPriority())
            .suspended(Boolean.FALSE)
            .status("COMPLETED")
            .durationInMillis(task.getDurationInMillis())
            .variables(variables)
            .build();
    }

    private Task getTaskOrThrow(String taskId) {
        Task task = taskService.createTaskQuery()
            .taskId(taskId)
            .singleResult();

        if (task == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "任务不存在: " + taskId);
        }
        return task;
    }

    private String joinCandidateGroups(String taskId) {
        List<IdentityLink> links = taskService.getIdentityLinksForTask(taskId);
        if (links == null || links.isEmpty()) {
            return null;
        }
        String result = links.stream()
            .map(IdentityLink::getGroupId)
            .filter(StringUtils::hasText)
            .distinct()
            .collect(Collectors.joining(","));
        return StringUtils.hasText(result) ? result : null;
    }

    private LocalDateTime toLocalDateTime(java.util.Date date) {
        return date == null ? null :
            LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }

    private ProcessDefinition resolveProcessDefinition(String processDefinitionId) {
        if (!StringUtils.hasText(processDefinitionId)) {
            return null;
        }
        try {
            return repositoryService.createProcessDefinitionQuery()
                .processDefinitionId(processDefinitionId)
                .singleResult();
        } catch (Exception e) {
            log.warn("查询流程定义失败: {}", processDefinitionId, e);
            return null;
        }
    }

    private String resolveBusinessKey(String processInstanceId) {
        if (!StringUtils.hasText(processInstanceId)) {
            return null;
        }

        ProcessInstance runtimeInstance = runtimeService.createProcessInstanceQuery()
            .processInstanceId(processInstanceId)
            .singleResult();
        if (runtimeInstance != null) {
            return runtimeInstance.getBusinessKey();
        }

        HistoricProcessInstance historicInstance = historyService
            .createHistoricProcessInstanceQuery()
            .processInstanceId(processInstanceId)
            .singleResult();
        return historicInstance != null ? historicInstance.getBusinessKey() : null;
    }

    private String resolveProcessInitiator(String processInstanceId) {
        if (!StringUtils.hasText(processInstanceId)) {
            return null;
        }

        ProcessInstance runtimeInstance = runtimeService.createProcessInstanceQuery()
            .processInstanceId(processInstanceId)
            .singleResult();
        if (runtimeInstance != null && StringUtils.hasText(runtimeInstance.getStartUserId())) {
            return runtimeInstance.getStartUserId();
        }

        HistoricProcessInstance historicInstance = historyService
            .createHistoricProcessInstanceQuery()
            .processInstanceId(processInstanceId)
            .singleResult();
        return historicInstance != null ? historicInstance.getStartUserId() : null;
    }

    private String resolveUserName(String userId) {
        if (!StringUtils.hasText(userId)) {
            return null;
        }
        try {
            Long id = Long.parseLong(userId);
            User user = userService.getUserById(id);
            return user != null ? user.getRealName() : null;
        } catch (NumberFormatException ex) {
            log.debug("无法解析用户ID为数字: {}", userId);
            return null;
        } catch (Exception e) {
            log.warn("查询用户名称失败: {}", userId, e);
            return null;
        }
    }

    private Map<String, Object> mergeHistoricVariables(HistoricTaskInstance task) {
        Map<String, Object> variables = new HashMap<>();
        if (task.getProcessVariables() != null) {
            variables.putAll(task.getProcessVariables());
        }
        if (task.getTaskLocalVariables() != null) {
            variables.putAll(task.getTaskLocalVariables());
        }
        return variables.isEmpty() ? Map.of() : Map.copyOf(variables);
    }

    private Map<String, Object> toSafeMap(Map<String, Object> source) {
        if (source == null || source.isEmpty()) {
            return Map.of();
        }
        return Map.copyOf(source);
    }
}
