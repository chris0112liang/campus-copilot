package com.smartcampus.workflow.service;

import com.smartcampus.workflow.entity.ProcessSla;
import com.smartcampus.workflow.enums.SlaStatus;
import com.smartcampus.workflow.vo.TaskSlaVO;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.ProcessDefinitionQuery;
import org.flowable.task.api.Task;
import org.flowable.task.api.TaskQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 流程SLA服务测试类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("流程SLA服务测试")
@ExtendWith(MockitoExtension.class)
class ProcessSlaServiceTest {

    @Mock
    private org.flowable.engine.TaskService taskService;

    @Mock
    private RepositoryService repositoryService;

    @Mock
    private WorkflowNotificationService notificationService;

    @InjectMocks
    private ProcessSlaService processSlaService;

    private ProcessSla processSlaNormal;
    private ProcessSla processSlaWarning;
    private ProcessSla processSlaTimeout;
    private ProcessDefinitionQuery processDefinitionQuery;

    @BeforeEach
    public void setUp() {
        // 正常SLA配置
        processSlaNormal = new ProcessSla();
        processSlaNormal.setProcessDefinitionKey("leaveProcess");
        processSlaNormal.setWarningHours(24);
        processSlaNormal.setTimeoutHours(48);
        processSlaNormal.setEnabled(true);

        // 预警SLA配置
        processSlaWarning = new ProcessSla();
        processSlaWarning.setProcessDefinitionKey("repairProcess");
        processSlaWarning.setWarningHours(4);
        processSlaWarning.setTimeoutHours(8);
        processSlaWarning.setEnabled(true);

        // 超时SLA配置
        processSlaTimeout = new ProcessSla();
        processSlaTimeout.setProcessDefinitionKey("urgentProcess");
        processSlaTimeout.setWarningHours(1);
        processSlaTimeout.setTimeoutHours(2);
        processSlaTimeout.setEnabled(true);

        processDefinitionQuery = mock(ProcessDefinitionQuery.class);
        when(repositoryService.createProcessDefinitionQuery()).thenReturn(processDefinitionQuery);
        when(processDefinitionQuery.processDefinitionId(any())).thenReturn(processDefinitionQuery);
        when(processDefinitionQuery.singleResult()).thenReturn(null);
    }

    @Test
    @DisplayName("计算任务SLA状态 - 正常")
    void testCalculateTaskSlaStatus_Normal() {
        // Given - 创建时间为1小时前
        Date createTime = Date.from(LocalDateTime.now().minusHours(1)
            .atZone(ZoneId.systemDefault()).toInstant());
        
        Task task = mock(Task.class);
        when(task.getId()).thenReturn("task-001");
        when(task.getName()).thenReturn("审批任务");
        when(task.getCreateTime()).thenReturn(createTime);
        when(task.getAssignee()).thenReturn("1001");

        // When
        TaskSlaVO result = processSlaService.calculateTaskSla(task, processSlaNormal);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getSlaStatus()).isEqualTo(SlaStatus.NORMAL);
        assertThat(result.getElapsedHours()).isLessThan(24.0);
        assertThat(result.getRemainingHours()).isGreaterThan(0);
    }

    @Test
    @DisplayName("计算任务SLA状态 - 预警")
    void testCalculateTaskSlaStatus_Warning() {
        // Given - 创建时间为5小时前（超过4小时预警线，但未超过8小时超时线）
        Date createTime = Date.from(LocalDateTime.now().minusHours(5)
            .atZone(ZoneId.systemDefault()).toInstant());
        
        Task task = mock(Task.class);
        when(task.getId()).thenReturn("task-002");
        when(task.getName()).thenReturn("维修任务");
        when(task.getCreateTime()).thenReturn(createTime);
        when(task.getAssignee()).thenReturn("2001");

        // When
        TaskSlaVO result = processSlaService.calculateTaskSla(task, processSlaWarning);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getSlaStatus()).isEqualTo(SlaStatus.WARNING);
        assertThat(result.getElapsedHours()).isGreaterThan(4.0);
        assertThat(result.getElapsedHours()).isLessThan(8.0);
    }

    @Test
    @DisplayName("计算任务SLA状态 - 超时")
    void testCalculateTaskSlaStatus_Timeout() {
        // Given - 创建时间为3小时前（超过2小时超时线）
        Date createTime = Date.from(LocalDateTime.now().minusHours(3)
            .atZone(ZoneId.systemDefault()).toInstant());
        
        Task task = mock(Task.class);
        when(task.getId()).thenReturn("task-003");
        when(task.getName()).thenReturn("紧急任务");
        when(task.getCreateTime()).thenReturn(createTime);
        when(task.getAssignee()).thenReturn("3001");

        // When
        TaskSlaVO result = processSlaService.calculateTaskSla(task, processSlaTimeout);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getSlaStatus()).isEqualTo(SlaStatus.TIMEOUT);
        assertThat(result.getElapsedHours()).isGreaterThan(2.0);
        assertThat(result.getOvertimeHours()).isGreaterThan(0);
    }

    @Test
    @DisplayName("查询所有预警任务")
    void testFindWarningTasks_Success() {
        // Given
        Date createTime1 = Date.from(LocalDateTime.now().minusHours(5)
            .atZone(ZoneId.systemDefault()).toInstant());
        Date createTime2 = Date.from(LocalDateTime.now().minusHours(6)
            .atZone(ZoneId.systemDefault()).toInstant());

        Task task1 = mock(Task.class);
        when(task1.getId()).thenReturn("task-w1");
        when(task1.getCreateTime()).thenReturn(createTime1);
        when(task1.getAssignee()).thenReturn("1001");

        Task task2 = mock(Task.class);
        when(task2.getId()).thenReturn("task-w2");
        when(task2.getCreateTime()).thenReturn(createTime2);
        when(task2.getAssignee()).thenReturn("2001");

        TaskQuery query = mock(TaskQuery.class);
        when(taskService.createTaskQuery()).thenReturn(query);
        when(query.active()).thenReturn(query);
        when(query.list()).thenReturn(Arrays.asList(task1, task2));

        // When
        List<TaskSlaVO> result = processSlaService.findWarningTasks(processSlaWarning);

        // Then
        assertThat(result).isNotEmpty();
        // 验证至少有一个任务处于预警或超时状态
        assertThat(result.stream().anyMatch(t -> 
            t.getSlaStatus() == SlaStatus.WARNING || t.getSlaStatus() == SlaStatus.TIMEOUT
        )).isTrue();
    }

    @Test
    @DisplayName("查询所有超时任务")
    void testFindTimeoutTasks_Success() {
        // Given
        Date createTime = Date.from(LocalDateTime.now().minusHours(10)
            .atZone(ZoneId.systemDefault()).toInstant());

        Task task = mock(Task.class);
        when(task.getId()).thenReturn("task-timeout");
        when(task.getCreateTime()).thenReturn(createTime);
        when(task.getAssignee()).thenReturn("1001");

        TaskQuery query = mock(TaskQuery.class);
        when(taskService.createTaskQuery()).thenReturn(query);
        when(query.active()).thenReturn(query);
        when(query.list()).thenReturn(Arrays.asList(task));

        // When
        List<TaskSlaVO> result = processSlaService.findTimeoutTasks(processSlaWarning);

        // Then
        assertThat(result).isNotEmpty();
        assertThat(result.get(0).getSlaStatus()).isEqualTo(SlaStatus.TIMEOUT);
        assertThat(result.get(0).getOvertimeHours()).isGreaterThan(0);
    }

    @Test
    @DisplayName("查询用户的超时任务")
    void testFindUserTimeoutTasks_Success() {
        // Given
        Long userId = 1001L;
        Date createTime = Date.from(LocalDateTime.now().minusHours(10)
            .atZone(ZoneId.systemDefault()).toInstant());

        Task task = mock(Task.class);
        when(task.getId()).thenReturn("task-user-timeout");
        when(task.getCreateTime()).thenReturn(createTime);
        when(task.getAssignee()).thenReturn("1001");

        TaskQuery query = mock(TaskQuery.class);
        when(taskService.createTaskQuery()).thenReturn(query);
        when(query.taskAssignee(anyString())).thenReturn(query);
        when(query.active()).thenReturn(query);
        when(query.list()).thenReturn(Arrays.asList(task));

        // When
        List<TaskSlaVO> result = processSlaService.findUserTimeoutTasks(userId, processSlaWarning);

        // Then
        assertThat(result).isNotEmpty();
        assertThat(result.get(0).getAssigneeId()).isEqualTo("1001");
        assertThat(result.get(0).getSlaStatus()).isEqualTo(SlaStatus.TIMEOUT);
    }
}
