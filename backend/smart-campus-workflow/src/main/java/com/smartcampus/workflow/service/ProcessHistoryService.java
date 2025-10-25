package com.smartcampus.workflow.service;

import com.smartcampus.workflow.vo.ActivityHistoryVO;
import com.smartcampus.workflow.vo.CommentVO;
import com.smartcampus.workflow.vo.ProcessHistoryVO;
import com.smartcampus.workflow.vo.ProcessVariableAuditVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.HistoryService;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.history.HistoricDetail;
import org.flowable.engine.history.HistoricVariableUpdate;
import org.flowable.engine.task.Comment;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 流程历史服务实现
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessHistoryService {

    private final HistoryService historyService;
    private final org.flowable.engine.TaskService taskService;

    /**
     * 获取流程历史详情
     *
     * @param processInstanceId 流程实例ID
     * @return 流程历史视图对象
     */
    public ProcessHistoryVO getProcessHistory(String processInstanceId) {
        // 查询历史流程实例
        HistoricProcessInstance historicProcess = historyService
            .createHistoricProcessInstanceQuery()
            .processInstanceId(processInstanceId)
            .singleResult();

        if (historicProcess == null) {
            return null;
        }

        // 查询历史活动
        List<HistoricActivityInstance> activities = historyService
            .createHistoricActivityInstanceQuery()
            .processInstanceId(processInstanceId)
            .orderByHistoricActivityInstanceStartTime()
            .asc()
            .list();

        List<ActivityHistoryVO> activityHistories = activities.stream()
            .map(this::convertToActivityHistoryVO)
            .collect(Collectors.toList());

        // 查询评论
        List<Comment> comments = taskService.getProcessInstanceComments(processInstanceId);
        List<CommentVO> commentVOs = comments.stream()
            .map(this::convertToCommentVO)
            .collect(Collectors.toList());

        return ProcessHistoryVO.builder()
            .processInstanceId(historicProcess.getId())
            .processDefinitionKey(historicProcess.getProcessDefinitionKey())
            .processDefinitionName(historicProcess.getProcessDefinitionName())
            .businessKey(historicProcess.getBusinessKey())
            .startUserId(historicProcess.getStartUserId())
            .startTime(LocalDateTime.ofInstant(
                historicProcess.getStartTime().toInstant(), ZoneId.systemDefault()))
            .endTime(historicProcess.getEndTime() != null ?
                LocalDateTime.ofInstant(historicProcess.getEndTime().toInstant(), ZoneId.systemDefault()) : null)
            .durationInMillis(historicProcess.getDurationInMillis())
            .deleteReason(historicProcess.getDeleteReason())
            .activities(activityHistories)
            .comments(commentVOs)
            .build();
    }

    /**
     * 查询用户的历史流程实例
     *
     * @param userId 用户ID
     * @return 流程历史列表
     */
    public List<ProcessHistoryVO> listUserHistoricProcesses(Long userId) {
        List<HistoricProcessInstance> historicProcesses = historyService
            .createHistoricProcessInstanceQuery()
            .startedBy(String.valueOf(userId))
            .orderByProcessInstanceStartTime()
            .desc()
            .list();

        return historicProcesses.stream()
            .map(hp -> ProcessHistoryVO.builder()
                .processInstanceId(hp.getId())
                .processDefinitionKey(hp.getProcessDefinitionKey())
                .processDefinitionName(hp.getProcessDefinitionName())
                .businessKey(hp.getBusinessKey())
                .startUserId(hp.getStartUserId())
                .startTime(LocalDateTime.ofInstant(
                    hp.getStartTime().toInstant(), ZoneId.systemDefault()))
                .endTime(hp.getEndTime() != null ?
                    LocalDateTime.ofInstant(hp.getEndTime().toInstant(), ZoneId.systemDefault()) : null)
                .durationInMillis(hp.getDurationInMillis())
                .deleteReason(hp.getDeleteReason())
                .build())
            .collect(Collectors.toList());
    }

    /**
     * 查询流程定义的历史实例
     *
     * @param processDefinitionKey 流程定义Key
     * @return 流程历史列表
     */
    public List<ProcessHistoryVO> listProcessDefinitionHistory(String processDefinitionKey) {
        List<HistoricProcessInstance> historicProcesses = historyService
            .createHistoricProcessInstanceQuery()
            .processDefinitionKey(processDefinitionKey)
            .orderByProcessInstanceStartTime()
            .desc()
            .list();

        return historicProcesses.stream()
            .map(hp -> ProcessHistoryVO.builder()
                .processInstanceId(hp.getId())
                .processDefinitionKey(hp.getProcessDefinitionKey())
                .processDefinitionName(hp.getProcessDefinitionName())
                .businessKey(hp.getBusinessKey())
                .startUserId(hp.getStartUserId())
                .startTime(LocalDateTime.ofInstant(
                    hp.getStartTime().toInstant(), ZoneId.systemDefault()))
                .endTime(hp.getEndTime() != null ?
                    LocalDateTime.ofInstant(hp.getEndTime().toInstant(), ZoneId.systemDefault()) : null)
                .durationInMillis(hp.getDurationInMillis())
                .deleteReason(hp.getDeleteReason())
                .build())
            .collect(Collectors.toList());
    }

    /**
     * 查询用户的历史任务
     *
     * @param userId 用户ID
     * @return 历史任务列表
     */
    public List<ActivityHistoryVO> listUserHistoricTasks(Long userId) {
        List<HistoricTaskInstance> historicTasks = historyService
            .createHistoricTaskInstanceQuery()
            .taskAssignee(String.valueOf(userId))
            .finished()
            .orderByHistoricTaskInstanceEndTime()
            .desc()
            .list();

        return historicTasks.stream()
            .map(ht -> ActivityHistoryVO.builder()
                .activityId(ht.getId())
                .activityName(ht.getName())
                .activityType("userTask")
                .assignee(ht.getAssignee())
                .startTime(LocalDateTime.ofInstant(
                    ht.getCreateTime().toInstant(), ZoneId.systemDefault()))
                .endTime(ht.getEndTime() != null ?
                    LocalDateTime.ofInstant(ht.getEndTime().toInstant(), ZoneId.systemDefault()) : null)
                .durationInMillis(ht.getDurationInMillis())
                .build())
            .collect(Collectors.toList());
    }

    /**
     * 查询流程变量审计记录
     *
     * @param processInstanceId 流程实例ID，可选
     * @param taskId 任务ID，可选
     * @param variableName 变量名称，可选
     * @return 变量审计记录
     */
    public List<ProcessVariableAuditVO> listVariableAudits(String processInstanceId, String taskId, String variableName) {
        var query = historyService.createHistoricDetailQuery().variableUpdates();

        if (StringUtils.hasText(processInstanceId)) {
            query.processInstanceId(processInstanceId);
        }
        if (StringUtils.hasText(taskId)) {
            query.taskId(taskId);
        }
        List<HistoricDetail> details = query
            .orderByTime()
            .desc()
            .list();

        Map<String, String> processDefinitionCache = new HashMap<>();
        return details.stream()
            .filter(detail -> detail instanceof HistoricVariableUpdate)
            .map(detail -> (HistoricVariableUpdate) detail)
            .filter(update -> !StringUtils.hasText(variableName) ||
                variableName.equals(update.getVariableName()))
            .map(update -> convertToVariableAuditVO(update, processDefinitionCache))
            .collect(Collectors.toList());
    }

    /**
     * 转换为活动历史VO
     */
    private ActivityHistoryVO convertToActivityHistoryVO(HistoricActivityInstance activity) {
        return ActivityHistoryVO.builder()
            .activityId(activity.getActivityId())
            .activityName(activity.getActivityName())
            .activityType(activity.getActivityType())
            .assignee(activity.getAssignee())
            .startTime(LocalDateTime.ofInstant(
                activity.getStartTime().toInstant(), ZoneId.systemDefault()))
            .endTime(activity.getEndTime() != null ?
                LocalDateTime.ofInstant(activity.getEndTime().toInstant(), ZoneId.systemDefault()) : null)
            .durationInMillis(activity.getDurationInMillis())
            .build();
    }

    /**
     * 转换为评论VO
     */
    private CommentVO convertToCommentVO(Comment comment) {
        return CommentVO.builder()
            .id(comment.getId())
            .message(comment.getFullMessage())
            .userId(comment.getUserId())
            .time(LocalDateTime.ofInstant(
                comment.getTime().toInstant(), ZoneId.systemDefault()))
            .taskId(comment.getTaskId())
            .build();
    }

    /**
     * 转换为变量审计VO
     */
    private ProcessVariableAuditVO convertToVariableAuditVO(HistoricVariableUpdate update,
                                                           Map<String, String> definitionCache) {
        String processInstanceId = update.getProcessInstanceId();
        String processDefinitionId = null;

        if (StringUtils.hasText(processInstanceId)) {
            processDefinitionId = definitionCache.computeIfAbsent(processInstanceId, id -> {
                HistoricProcessInstance instance = historyService
                    .createHistoricProcessInstanceQuery()
                    .processInstanceId(id)
                    .singleResult();
                return instance != null ? instance.getProcessDefinitionId() : null;
            });
        }

        int revision = update.getRevision();

        return ProcessVariableAuditVO.builder()
            .variableName(update.getVariableName())
            .value(formatVariableValue(update.getValue()))
            .variableType(update.getVariableTypeName())
            .processInstanceId(processInstanceId)
            .processDefinitionId(processDefinitionId)
            .taskId(update.getTaskId())
            .executionId(update.getExecutionId())
            .activityInstanceId(update.getActivityInstanceId())
            .operatorId(null)
            .changeTime(toLocalDateTime(update.getTime()))
            .revision(revision)
            .initialValue(revision == 0)
            .build();
    }

    private String formatVariableValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof byte[] bytes) {
            return new String(bytes);
        }
        return String.valueOf(value);
    }

    private LocalDateTime toLocalDateTime(java.util.Date date) {
        if (date == null) {
            return null;
        }
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }
}
