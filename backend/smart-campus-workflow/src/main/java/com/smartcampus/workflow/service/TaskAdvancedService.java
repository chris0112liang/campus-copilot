package com.smartcampus.workflow.service;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.workflow.dto.AddSignRequest;
import com.smartcampus.workflow.dto.CountersignRequest;
import com.smartcampus.workflow.enums.TaskOperationType;
import lombok.RequiredArgsConstructor;
import org.flowable.engine.RuntimeService;
import org.flowable.task.api.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * 高级任务服务实现（加签、会签等）
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Service
@RequiredArgsConstructor
public class TaskAdvancedService {

    private final org.flowable.engine.TaskService taskService;
    private final RuntimeService runtimeService;

    private static final Logger log = LoggerFactory.getLogger(TaskAdvancedService.class);

    /**
     * 加签
     *
     * @param request 加签请求
     */
    @Transactional(rollbackFor = Exception.class)
    public void addSign(AddSignRequest request) {
        // 查询原任务
        Task originalTask = taskService.createTaskQuery()
            .taskId(request.getTaskId())
            .singleResult();

        if (originalTask == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "任务不存在: " + request.getTaskId());
        }

        // 验证操作权限
        if (!String.valueOf(request.getUserId()).equals(originalTask.getAssignee())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权限对此任务进行加签");
        }

        try {
            // 添加加签记录（评论）
            String comment = String.format("加签: %s, 原因: %s", 
                request.getAddSignType().getDescription(), 
                request.getReason());
            taskService.addComment(request.getTaskId(), originalTask.getProcessInstanceId(), comment);

            // 根据加签类型执行不同操作
            switch (request.getAddSignType()) {
                case ADD_SIGN_BEFORE:
                    addSignBefore(originalTask, request);
                    break;
                case ADD_SIGN_AFTER:
                    addSignAfter(originalTask, request);
                    break;
                case ADD_SIGN_PARALLEL:
                    addSignParallel(originalTask, request);
                    break;
                default:
                    throw new BusinessException(ErrorCode.PARAM_ERROR, "不支持的加签类型");
            }

            log.info("加签成功: taskId={}, addSignType={}, assigneeUserIds={}", 
                request.getTaskId(), request.getAddSignType(), request.getAssigneeUserIds());
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("加签失败: taskId={}", request.getTaskId(), e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "加签失败: " + e.getMessage());
        }
    }

    /**
     * 向前加签（在当前任务之前插入新任务）
     */
    private void addSignBefore(Task originalTask, AddSignRequest request) {
        // 挂起原任务
        taskService.setVariable(originalTask.getId(), "suspended_for_add_sign", true);
        
        // 设置流程变量，标记需要前置审批
        Map<String, Object> variables = new HashMap<>();
        variables.put("add_sign_before_users", request.getAssigneeUserIds());
        variables.put("add_sign_before_task_id", originalTask.getId());
        variables.put("add_sign_before_completed", false);
        
        runtimeService.setVariables(originalTask.getProcessInstanceId(), variables);

        // 创建新的前置任务
        for (Long userId : request.getAssigneeUserIds()) {
            Task newTask = taskService.newTask();
            newTask.setName(request.getTaskName() != null ? request.getTaskName() : "加签审批");
            newTask.setDescription(request.getTaskDescription());
            newTask.setAssignee(String.valueOf(userId));
            newTask.setParentTaskId(originalTask.getId());
            // Note: 手动创建的任务没有流程实例ID，只有通过BPMN流程创建的任务才有
            taskService.saveTask(newTask);
            
            // 关联到流程实例（通过变量）
            runtimeService.setVariable(originalTask.getProcessInstanceId(), 
                "add_sign_task_" + newTask.getId(), userId);
        }
    }

    /**
     * 向后加签（在当前任务之后插入新任务）
     */
    private void addSignAfter(Task originalTask, AddSignRequest request) {
        // 设置流程变量，标记需要后置审批
        Map<String, Object> variables = new HashMap<>();
        variables.put("add_sign_after_users", request.getAssigneeUserIds());
        variables.put("add_sign_after_task_name", request.getTaskName());
        variables.put("add_sign_after_completed", false);
        
        runtimeService.setVariables(originalTask.getProcessInstanceId(), variables);
        
        log.info("向后加签设置成功，将在当前任务完成后生效");
    }

    /**
     * 并行加签（创建并行任务）
     */
    private void addSignParallel(Task originalTask, AddSignRequest request) {
        // 创建并行任务
        for (Long userId : request.getAssigneeUserIds()) {
            Task newTask = taskService.newTask();
            newTask.setName(request.getTaskName() != null ? request.getTaskName() : originalTask.getName() + "-加签");
            newTask.setDescription(request.getTaskDescription());
            newTask.setAssignee(String.valueOf(userId));
            // Note: 手动创建的任务没有流程实例ID
            taskService.saveTask(newTask);
            
            // 关联到流程实例（通过变量）
            runtimeService.setVariable(originalTask.getProcessInstanceId(), 
                "parallel_task_" + newTask.getId(), userId);
        }

        // 设置流程变量，标记有并行加签任务
        Map<String, Object> variables = new HashMap<>();
        variables.put("parallel_add_sign_count", request.getAssigneeUserIds().size());
        variables.put("parallel_add_sign_completed", 0);
        
        runtimeService.setVariables(originalTask.getProcessInstanceId(), variables);
    }

    /**
     * 会签
     *
     * @param request 会签请求
     */
    @Transactional(rollbackFor = Exception.class)
    public void countersign(CountersignRequest request) {
        // 查询原任务
        Task originalTask = taskService.createTaskQuery()
            .taskId(request.getTaskId())
            .singleResult();

        if (originalTask == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "任务不存在: " + request.getTaskId());
        }

        // 验证操作权限
        if (!String.valueOf(request.getUserId()).equals(originalTask.getAssignee())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权限对此任务进行会签");
        }

        // 如果是按比例会签，验证比例参数
        if (request.getCountersignType() == TaskOperationType.COUNTERSIGN_PERCENTAGE) {
            if (request.getPassPercentage() == null || request.getPassPercentage() <= 0 || request.getPassPercentage() > 1) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "通过比例不能为空且必须在0-1之间");
            }
        }

        try {
            // 添加会签记录（评论）
            String comment = String.format("会签: %s, 原因: %s", 
                request.getCountersignType().getDescription(), 
                request.getReason());
            taskService.addComment(request.getTaskId(), originalTask.getProcessInstanceId(), comment);

            // 创建会签任务
            createCountersignTasks(originalTask, request);

            // 设置会签流程变量
            setCountersignVariables(originalTask, request);

            log.info("会签创建成功: taskId={}, countersignType={}, assigneeCount={}", 
                request.getTaskId(), request.getCountersignType(), request.getAssigneeUserIds().size());
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("会签失败: taskId={}", request.getTaskId(), e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "会签失败: " + e.getMessage());
        }
    }

    /**
     * 创建会签任务
     */
    private void createCountersignTasks(Task originalTask, CountersignRequest request) {
        for (Long userId : request.getAssigneeUserIds()) {
            Task countersignTask = taskService.newTask();
            countersignTask.setName(request.getTaskName() != null ? request.getTaskName() : originalTask.getName() + "-会签");
            countersignTask.setDescription("会签任务");
            countersignTask.setAssignee(String.valueOf(userId));
            countersignTask.setParentTaskId(originalTask.getId());
            // Note: 手动创建的任务没有流程实例ID
            taskService.saveTask(countersignTask);
            
            // 关联到流程实例（通过变量）
            runtimeService.setVariable(originalTask.getProcessInstanceId(), 
                "countersign_task_" + countersignTask.getId(), userId);
        }
    }

    /**
     * 设置会签流程变量
     */
    private void setCountersignVariables(Task originalTask, CountersignRequest request) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("countersign_type", request.getCountersignType().getCode());
        variables.put("countersign_total", request.getAssigneeUserIds().size());
        variables.put("countersign_approved", 0);
        variables.put("countersign_rejected", 0);
        variables.put("countersign_completed", false);
        
        if (request.getCountersignType() == TaskOperationType.COUNTERSIGN_PERCENTAGE) {
            variables.put("countersign_pass_percentage", request.getPassPercentage());
            int requiredApprovals = (int) Math.ceil(request.getAssigneeUserIds().size() * request.getPassPercentage());
            variables.put("countersign_required_approvals", requiredApprovals);
        }
        
        runtimeService.setVariables(originalTask.getProcessInstanceId(), variables);
    }

    /**
     * 完成会签任务
     *
     * @param taskId 会签任务ID
     * @param userId 用户ID
     * @param approved 是否同意
     */
    @Transactional(rollbackFor = Exception.class)
    public void completeCountersignTask(String taskId, Long userId, Boolean approved) {
        Task task = taskService.createTaskQuery()
            .taskId(taskId)
            .singleResult();

        if (task == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "任务不存在: " + taskId);
        }

        if (!String.valueOf(userId).equals(task.getAssignee())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权限完成此任务");
        }

        try {
            String processInstanceId = task.getProcessInstanceId();
            
            // 更新会签计数
            Integer approvedCount = (Integer) runtimeService.getVariable(processInstanceId, "countersign_approved");
            Integer rejectedCount = (Integer) runtimeService.getVariable(processInstanceId, "countersign_rejected");
            
            if (approved) {
                runtimeService.setVariable(processInstanceId, "countersign_approved", approvedCount + 1);
            } else {
                runtimeService.setVariable(processInstanceId, "countersign_rejected", rejectedCount + 1);
            }

            // 检查是否满足会签完成条件
            checkCountersignCompletion(processInstanceId);

            // 完成当前会签任务
            taskService.complete(taskId);

            log.info("会签任务完成: taskId={}, userId={}, approved={}", taskId, userId, approved);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("完成会签任务失败: taskId={}", taskId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "完成会签任务失败: " + e.getMessage());
        }
    }

    /**
     * 检查会签是否完成
     */
    private void checkCountersignCompletion(String processInstanceId) {
        String countersignType = (String) runtimeService.getVariable(processInstanceId, "countersign_type");
        Integer total = (Integer) runtimeService.getVariable(processInstanceId, "countersign_total");
        Integer approvedCount = (Integer) runtimeService.getVariable(processInstanceId, "countersign_approved");
        Integer rejectedCount = (Integer) runtimeService.getVariable(processInstanceId, "countersign_rejected");

        boolean completed = false;
        boolean approved = false;

        TaskOperationType type = TaskOperationType.fromCode(countersignType);
        switch (type) {
            case COUNTERSIGN_ALL:
                // 全部同意才通过
                if (approvedCount.equals(total)) {
                    completed = true;
                    approved = true;
                } else if (rejectedCount > 0) {
                    // 有一个拒绝就失败
                    completed = true;
                    approved = false;
                }
                break;
            case COUNTERSIGN_ANY:
                // 一人同意即通过
                if (approvedCount > 0) {
                    completed = true;
                    approved = true;
                } else if (approvedCount + rejectedCount >= total) {
                    completed = true;
                    approved = false;
                }
                break;
            case COUNTERSIGN_PERCENTAGE:
                // 按比例
                Integer requiredApprovals = (Integer) runtimeService.getVariable(processInstanceId, "countersign_required_approvals");
                if (approvedCount >= requiredApprovals) {
                    completed = true;
                    approved = true;
                } else if (total - rejectedCount < requiredApprovals) {
                    // 即使剩余全部同意也无法达到要求
                    completed = true;
                    approved = false;
                }
                break;
            default:
                throw new BusinessException(ErrorCode.PARAM_ERROR, "不支持的会签类型: " + type.getCode());
        }

        if (completed) {
            runtimeService.setVariable(processInstanceId, "countersign_completed", true);
            runtimeService.setVariable(processInstanceId, "countersign_result", approved);
            log.info("会签完成: processInstanceId={}, result={}", processInstanceId, approved);
        }
    }
}
