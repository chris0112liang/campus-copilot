package com.smartcampus.workflow.service;

import com.smartcampus.workflow.vo.ProcessStatisticsVO;
import com.smartcampus.workflow.vo.TaskStatisticsVO;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.history.HistoricProcessInstanceQuery;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.engine.runtime.ProcessInstanceQuery;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.flowable.task.api.history.HistoricTaskInstanceQuery;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 流程监控服务测试类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@MockitoSettings(strictness = Strictness.LENIENT)
@ExtendWith(MockitoExtension.class)
@DisplayName("流程监控服务测试")
@ExtendWith(MockitoExtension.class)
class ProcessMonitorServiceTest {

    @Mock
    private RuntimeService runtimeService;

    @Mock
    private HistoryService historyService;

    @Mock
    private org.flowable.engine.TaskService taskService;

    @InjectMocks
    private ProcessMonitorService processMonitorService;

    @Test
    @DisplayName("获取流程统计信息")
    void testGetProcessStatistics_Success() {
        // Given
        String processDefinitionKey = "leaveApprovalProcess";

        // Mock active process instances
        ProcessInstanceQuery activeQuery = mock(ProcessInstanceQuery.class);
        when(activeQuery.processDefinitionKey(anyString())).thenReturn(activeQuery);
        when(activeQuery.active()).thenReturn(activeQuery);
        when(activeQuery.count()).thenReturn(10L);

        // Mock suspended process instances
        ProcessInstanceQuery suspendedQuery = mock(ProcessInstanceQuery.class);
        when(suspendedQuery.processDefinitionKey(anyString())).thenReturn(suspendedQuery);
        when(suspendedQuery.suspended()).thenReturn(suspendedQuery);
        when(suspendedQuery.count()).thenReturn(2L);
        
        // Mock runtime service to return different queries
        when(runtimeService.createProcessInstanceQuery())
            .thenReturn(activeQuery)
            .thenReturn(suspendedQuery);

        // Mock historic process instances
        HistoricProcessInstanceQuery historicQuery = mock(HistoricProcessInstanceQuery.class);
        when(historicQuery.processDefinitionKey(anyString())).thenReturn(historicQuery);
        when(historicQuery.finished()).thenReturn(historicQuery);
        when(historicQuery.count()).thenReturn(50L);

        HistoricProcessInstance hpi1 = mock(HistoricProcessInstance.class);
        when(hpi1.getDurationInMillis()).thenReturn(3600000L); // 1小时
        HistoricProcessInstance hpi2 = mock(HistoricProcessInstance.class);
        when(hpi2.getDurationInMillis()).thenReturn(7200000L); // 2小时
        
        when(historicQuery.list()).thenReturn(Arrays.asList(hpi1, hpi2));
        when(historyService.createHistoricProcessInstanceQuery()).thenReturn(historicQuery);

        // When
        ProcessStatisticsVO result = processMonitorService.getProcessStatistics(processDefinitionKey);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getProcessDefinitionKey()).isEqualTo(processDefinitionKey);
        assertThat(result.getRunningCount()).isEqualTo(10L);
        assertThat(result.getSuspendedCount()).isEqualTo(2L);
        assertThat(result.getCompletedCount()).isEqualTo(50L);
        assertThat(result.getTotalCount()).isEqualTo(62L);
    }

    @Test
    @DisplayName("获取用户任务统计信息")
    void testGetTaskStatisticsByUserId_Success() {
        // Given
        Long userId = 1001L;

        // Mock pending tasks
        org.flowable.task.api.TaskQuery pendingQuery = mock(org.flowable.task.api.TaskQuery.class);
        when(pendingQuery.taskAssignee(anyString())).thenReturn(pendingQuery);
        when(pendingQuery.active()).thenReturn(pendingQuery);
        when(pendingQuery.count()).thenReturn(5L);

        // Mock candidate tasks
        org.flowable.task.api.TaskQuery candidateQuery = mock(org.flowable.task.api.TaskQuery.class);
        when(candidateQuery.taskCandidateUser(anyString())).thenReturn(candidateQuery);
        when(candidateQuery.active()).thenReturn(candidateQuery);
        when(candidateQuery.count()).thenReturn(3L);
        
        // Mock overdue tasks
        org.flowable.task.api.TaskQuery overdueQuery = mock(org.flowable.task.api.TaskQuery.class);
        when(overdueQuery.taskAssignee(anyString())).thenReturn(overdueQuery);
        when(overdueQuery.taskDueBefore(any(Date.class))).thenReturn(overdueQuery);
        when(overdueQuery.active()).thenReturn(overdueQuery);
        when(overdueQuery.count()).thenReturn(2L);
        
        // Mock task service to return different queries
        when(taskService.createTaskQuery())
            .thenReturn(pendingQuery)
            .thenReturn(candidateQuery)
            .thenReturn(overdueQuery);

        // Mock historic tasks
        HistoricTaskInstanceQuery historicQuery = mock(HistoricTaskInstanceQuery.class);
        when(historicQuery.taskAssignee(anyString())).thenReturn(historicQuery);
        when(historicQuery.finished()).thenReturn(historicQuery);
        when(historicQuery.count()).thenReturn(20L);

        HistoricTaskInstance hti1 = mock(HistoricTaskInstance.class);
        when(hti1.getDurationInMillis()).thenReturn(1800000L); // 0.5小时
        when(hti1.getEndTime()).thenReturn(new Date());
        
        HistoricTaskInstance hti2 = mock(HistoricTaskInstance.class);
        when(hti2.getDurationInMillis()).thenReturn(3600000L); // 1小时
        when(hti2.getEndTime()).thenReturn(new Date());
        
        when(historicQuery.list()).thenReturn(Arrays.asList(hti1, hti2));
        when(historyService.createHistoricTaskInstanceQuery()).thenReturn(historicQuery);

        // When
        TaskStatisticsVO result = processMonitorService.getTaskStatisticsByUserId(userId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getUserId()).isEqualTo(userId);
        assertThat(result.getPendingCount()).isEqualTo(5L);
        assertThat(result.getCandidateCount()).isEqualTo(3L);
        assertThat(result.getCompletedCount()).isEqualTo(20L);
        assertThat(result.getTotalCount()).isEqualTo(28L);
    }

    @Test
    @DisplayName("获取所有流程统计列表")
    void testListAllProcessStatistics_Success() {
        // Given
        ProcessInstance pi1 = mock(ProcessInstance.class);
        when(pi1.getProcessDefinitionKey()).thenReturn("leaveProcess");
        
        ProcessInstance pi2 = mock(ProcessInstance.class);
        when(pi2.getProcessDefinitionKey()).thenReturn("repairProcess");

        ProcessInstanceQuery listQuery = mock(ProcessInstanceQuery.class);
        when(listQuery.list()).thenReturn(Arrays.asList(pi1, pi2));

        // For leaveProcess - running
        ProcessInstanceQuery activeQuery1 = mock(ProcessInstanceQuery.class);
        when(activeQuery1.processDefinitionKey(anyString())).thenReturn(activeQuery1);
        when(activeQuery1.active()).thenReturn(activeQuery1);
        when(activeQuery1.count()).thenReturn(5L);
        
        // For leaveProcess - suspended
        ProcessInstanceQuery suspendedQuery1 = mock(ProcessInstanceQuery.class);
        when(suspendedQuery1.processDefinitionKey(anyString())).thenReturn(suspendedQuery1);
        when(suspendedQuery1.suspended()).thenReturn(suspendedQuery1);
        when(suspendedQuery1.count()).thenReturn(1L);
        
        // For repairProcess - running
        ProcessInstanceQuery activeQuery2 = mock(ProcessInstanceQuery.class);
        when(activeQuery2.processDefinitionKey(anyString())).thenReturn(activeQuery2);
        when(activeQuery2.active()).thenReturn(activeQuery2);
        when(activeQuery2.count()).thenReturn(3L);
        
        // For repairProcess - suspended
        ProcessInstanceQuery suspendedQuery2 = mock(ProcessInstanceQuery.class);
        when(suspendedQuery2.processDefinitionKey(anyString())).thenReturn(suspendedQuery2);
        when(suspendedQuery2.suspended()).thenReturn(suspendedQuery2);
        when(suspendedQuery2.count()).thenReturn(1L);
        
        // Return different query instances for each call
        when(runtimeService.createProcessInstanceQuery())
            .thenReturn(listQuery)        // First call: list all
            .thenReturn(activeQuery1)     // leaveProcess running
            .thenReturn(suspendedQuery1)  // leaveProcess suspended
            .thenReturn(activeQuery2)     // repairProcess running
            .thenReturn(suspendedQuery2); // repairProcess suspended

        // Mock historical data for both processes
        HistoricProcessInstanceQuery historicQuery1 = mock(HistoricProcessInstanceQuery.class);
        when(historicQuery1.processDefinitionKey(anyString())).thenReturn(historicQuery1);
        when(historicQuery1.finished()).thenReturn(historicQuery1);
        when(historicQuery1.count()).thenReturn(10L);
        when(historicQuery1.list()).thenReturn(Arrays.asList());
        
        HistoricProcessInstanceQuery historicQuery2 = mock(HistoricProcessInstanceQuery.class);
        when(historicQuery2.processDefinitionKey(anyString())).thenReturn(historicQuery2);
        when(historicQuery2.finished()).thenReturn(historicQuery2);
        when(historicQuery2.count()).thenReturn(8L);
        when(historicQuery2.list()).thenReturn(Arrays.asList());
        
        // Return different historic query instances for each call
        when(historyService.createHistoricProcessInstanceQuery())
            .thenReturn(historicQuery1)   // leaveProcess history
            .thenReturn(historicQuery2);  // repairProcess history

        // When
        List<ProcessStatisticsVO> result = processMonitorService.listAllProcessStatistics();

        // Then
        assertThat(result).isNotNull();
        assertThat(result.size()).isGreaterThan(0);
    }
}
