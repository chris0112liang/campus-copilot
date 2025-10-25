package com.smartcampus.workflow.service;

import com.smartcampus.workflow.vo.ProcessVariableAuditVO;
import org.flowable.engine.HistoryService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricDetailQuery;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.history.HistoricProcessInstanceQuery;
import org.flowable.engine.history.HistoricVariableUpdate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class ProcessHistoryServiceTest {

    @Mock
    private HistoryService historyService;

    @Mock
    private TaskService taskService;

    @Mock
    private HistoricDetailQuery detailQuery;

    @Mock
    private HistoricVariableUpdate updateAmount;

    @Mock
    private HistoricVariableUpdate updateStatus;

    @Mock
    private HistoricProcessInstanceQuery historicProcessInstanceQuery;

    @Mock
    private HistoricProcessInstance historicProcessInstance;

    private ProcessHistoryService processHistoryService;

    @BeforeEach
    void setUp() {

        processHistoryService = new ProcessHistoryService(historyService, taskService);

        lenient().when(historyService.createHistoricDetailQuery()).thenReturn(detailQuery);
        lenient().when(detailQuery.variableUpdates()).thenReturn(detailQuery);
        lenient().when(detailQuery.processInstanceId(anyString())).thenReturn(detailQuery);
        lenient().when(detailQuery.taskId(anyString())).thenReturn(detailQuery);
        lenient().when(detailQuery.orderByTime()).thenReturn(detailQuery);
        lenient().when(detailQuery.desc()).thenReturn(detailQuery);

        lenient().when(historyService.createHistoricProcessInstanceQuery()).thenReturn(historicProcessInstanceQuery);
        lenient().when(historicProcessInstanceQuery.processInstanceId(anyString())).thenReturn(historicProcessInstanceQuery);
        lenient().when(historicProcessInstanceQuery.singleResult()).thenReturn(historicProcessInstance);
        lenient().when(historicProcessInstance.getProcessDefinitionId()).thenReturn("pd-001");

        lenient().when(updateAmount.getVariableName()).thenReturn("amount");
        lenient().when(updateAmount.getVariableTypeName()).thenReturn("Integer");
        lenient().when(updateAmount.getValue()).thenReturn(120);
        lenient().when(updateAmount.getProcessInstanceId()).thenReturn("pi-100");
        lenient().when(updateAmount.getTaskId()).thenReturn("task-1");
        lenient().when(updateAmount.getExecutionId()).thenReturn("exec-1");
        lenient().when(updateAmount.getActivityInstanceId()).thenReturn("act-1");
        lenient().when(updateAmount.getTime()).thenReturn(new Date());
        lenient().when(updateAmount.getRevision()).thenReturn(0);

        lenient().when(updateStatus.getVariableName()).thenReturn("status");
        lenient().when(updateStatus.getVariableTypeName()).thenReturn("String");
        lenient().when(updateStatus.getValue()).thenReturn("APPROVED");
        lenient().when(updateStatus.getProcessInstanceId()).thenReturn("pi-100");
        lenient().when(updateStatus.getTaskId()).thenReturn("task-2");
        lenient().when(updateStatus.getExecutionId()).thenReturn("exec-2");
        lenient().when(updateStatus.getActivityInstanceId()).thenReturn("act-2");
        lenient().when(updateStatus.getTime()).thenReturn(new Date());
        lenient().when(updateStatus.getRevision()).thenReturn(1);

        lenient().when(detailQuery.list()).thenReturn(List.of(updateAmount, updateStatus));
    }

    @Test
    void listVariableAudits_shouldFilterByVariableName() {
        List<ProcessVariableAuditVO> result = processHistoryService
            .listVariableAudits("pi-100", null, "amount");

        assertThat(result).hasSize(1);
        ProcessVariableAuditVO audit = result.get(0);
        assertThat(audit.getVariableName()).isEqualTo("amount");
        assertThat(audit.getVariableType()).isEqualTo("Integer");
        assertThat(audit.getProcessInstanceId()).isEqualTo("pi-100");
        assertThat(audit.getProcessDefinitionId()).isEqualTo("pd-001");
        assertThat(audit.getRevision()).isEqualTo(0);
        assertThat(audit.getTaskId()).isEqualTo("task-1");
        assertThat(audit.getInitialValue()).isTrue();

        verify(detailQuery).processInstanceId("pi-100");
        verify(detailQuery, never()).taskId(anyString());
    }
}
