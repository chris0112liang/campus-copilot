package com.smartcampus.workflow.service;

import com.smartcampus.workflow.dto.TaskBatchCompleteRequest;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.history.HistoricProcessInstanceQuery;
import org.flowable.engine.runtime.ProcessInstanceQuery;
import org.flowable.task.api.Task;
import org.flowable.task.api.TaskQuery;
import com.smartcampus.system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
@org.mockito.junit.jupiter.MockitoSettings(strictness = org.mockito.quality.Strictness.LENIENT)
class TaskServiceTest {

    @Mock
    private org.flowable.engine.TaskService flowableTaskService;

    @Mock
    private RuntimeService runtimeService;

    @Mock
    private HistoryService historyService;

    @Mock
    private RepositoryService repositoryService;

    @Mock
    private WorkflowNotificationService notificationService;

    @Mock
    private UserService userService;

    @Mock
    private ProcessInstanceQuery processInstanceQuery;

    @Mock
    private HistoricProcessInstanceQuery historicProcessInstanceQuery;

    private TaskService workflowTaskService;

    @BeforeEach
    void setUp() {
        workflowTaskService = new TaskService(
            flowableTaskService,
            runtimeService,
            historyService,
            repositoryService,
            notificationService,
            userService
        );

        lenient().when(runtimeService.createProcessInstanceQuery()).thenReturn(processInstanceQuery);
        lenient().when(processInstanceQuery.processInstanceId(anyString())).thenReturn(processInstanceQuery);
        lenient().when(processInstanceQuery.singleResult()).thenReturn(null);

        lenient().when(historyService.createHistoricProcessInstanceQuery()).thenReturn(historicProcessInstanceQuery);
        lenient().when(historicProcessInstanceQuery.processInstanceId(anyString())).thenReturn(historicProcessInstanceQuery);
        lenient().when(historicProcessInstanceQuery.singleResult()).thenReturn(null);
    }

    @Test
    void batchCompleteTasks_shouldCompleteEveryTaskAndMergeVariables() {
        Task task1 = mock(Task.class);
        lenient().when(task1.getId()).thenReturn("task-1");
        lenient().when(task1.getName()).thenReturn("审批任务1");
        lenient().when(task1.getProcessInstanceId()).thenReturn("pi-1");

        Task task2 = mock(Task.class);
        lenient().when(task2.getId()).thenReturn("task-2");
        lenient().when(task2.getName()).thenReturn("审批任务2");
        lenient().when(task2.getProcessInstanceId()).thenReturn("pi-2");

        TaskQuery taskQuery = mock(TaskQuery.class);
        lenient().when(flowableTaskService.createTaskQuery()).thenReturn(taskQuery);
        lenient().when(taskQuery.taskId(anyString())).thenReturn(taskQuery);
        lenient().when(taskQuery.taskAssignee(anyString())).thenReturn(taskQuery);
        lenient().when(taskQuery.singleResult()).thenReturn(task1, task2);

        TaskBatchCompleteRequest request = new TaskBatchCompleteRequest();
        request.setTaskIds(List.of("task-1", "task-2"));
        request.setUserId(2001L);
        request.setApproved(Boolean.TRUE);
        request.setComment("同意");
        request.setVariables(Map.of("globalKey", "globalValue"));
        request.setTaskVariables(Map.of("task-2", Map.of("extra", "value2")));

        workflowTaskService.batchCompleteTasks(request);

        verify(flowableTaskService, times(2)).complete(anyString());
        verify(flowableTaskService, times(2)).addComment(anyString(), anyString(), eq("同意"));
        verify(flowableTaskService, times(2)).setVariable(anyString(), eq("approved"), eq(Boolean.TRUE));

        // 泛型擦除导致的类型安全警告，这里是安全的（BaSui注：Mockito的ArgumentCaptor设计如此）
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Map<String, Object>> varsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(flowableTaskService, times(2)).setVariables(anyString(), varsCaptor.capture());

        Map<String, Object> firstCallVars = varsCaptor.getAllValues().get(0);
        assertThat(firstCallVars)
            .containsEntry("globalKey", "globalValue")
            .doesNotContainKey("extra");

        Map<String, Object> secondCallVars = varsCaptor.getAllValues().get(1);
        assertThat(secondCallVars)
            .containsEntry("globalKey", "globalValue")
            .containsEntry("extra", "value2");

        verify(notificationService, never()).sendTaskCompleteNotification(anyString(), anyString(), anyString());
    }
}
