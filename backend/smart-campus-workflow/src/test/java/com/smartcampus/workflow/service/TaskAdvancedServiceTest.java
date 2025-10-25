package com.smartcampus.workflow.service;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.workflow.dto.AddSignRequest;
import com.smartcampus.workflow.dto.CountersignRequest;
import com.smartcampus.workflow.enums.TaskOperationType;
import org.flowable.engine.RuntimeService;
import org.flowable.task.api.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 高级任务服务测试类（加签、会签等）
 *
 * @author BaSui
 * @date 2025-10-17
 */
@MockitoSettings(strictness = Strictness.LENIENT)
@ExtendWith(MockitoExtension.class)
@DisplayName("高级任务服务测试")
@ExtendWith(MockitoExtension.class)
class TaskAdvancedServiceTest {

    @Mock
    private org.flowable.engine.TaskService taskService;

    @Mock
    private RuntimeService runtimeService;

    @InjectMocks
    private TaskAdvancedService taskAdvancedService;

    private AddSignRequest addSignRequest;
    private CountersignRequest countersignRequest;

    @BeforeEach
    public void setUp() {
        // 初始化加签请求
        addSignRequest = new AddSignRequest();
        addSignRequest.setTaskId("task-001");
        addSignRequest.setUserId(1001L);
        addSignRequest.setAddSignType(TaskOperationType.ADD_SIGN_AFTER);
        addSignRequest.setAssigneeUserIds(Arrays.asList(2001L, 2002L));
        addSignRequest.setReason("需要技术部门审核");
        addSignRequest.setTaskName("技术审核");

        // 初始化会签请求
        countersignRequest = new CountersignRequest();
        countersignRequest.setTaskId("task-002");
        countersignRequest.setUserId(1001L);
        countersignRequest.setCountersignType(TaskOperationType.COUNTERSIGN_ALL);
        countersignRequest.setAssigneeUserIds(Arrays.asList(3001L, 3002L, 3003L));
        countersignRequest.setReason("需要多部门联合审批");
        countersignRequest.setTaskName("联合审批");
    }

    @Test
    @DisplayName("向后加签成功")
    void testAddSignAfter_Success() {
        // Given
        Task task = mock(Task.class);
        when(task.getId()).thenReturn("task-001");
        when(task.getProcessInstanceId()).thenReturn("proc-inst-001");
        when(task.getAssignee()).thenReturn("1001");
        
        org.flowable.task.api.TaskQuery query = mock(org.flowable.task.api.TaskQuery.class);
        when(taskService.createTaskQuery()).thenReturn(query);
        when(query.taskId(anyString())).thenReturn(query);
        when(query.singleResult()).thenReturn(task);

        // When
        taskAdvancedService.addSign(addSignRequest);

        // Then
        verify(taskService, atLeastOnce()).addComment(anyString(), anyString(), anyString());
        verify(runtimeService, atLeastOnce()).setVariables(anyString(), any());
    }

    @Test
    @DisplayName("向后加签时任务不存在应抛出异常")
    void testAddSignAfter_TaskNotFound() {
        // Given
        when(taskService.createTaskQuery()).thenReturn(mock(org.flowable.task.api.TaskQuery.class));
        org.flowable.task.api.TaskQuery query = taskService.createTaskQuery();
        when(query.taskId(anyString())).thenReturn(query);
        when(query.singleResult()).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> taskAdvancedService.addSign(addSignRequest))
            .hasMessageContaining("任务不存在");
    }

    @Test
    @DisplayName("向前加签成功")
    void testAddSignBefore_Success() {
        // Given
        addSignRequest.setAddSignType(TaskOperationType.ADD_SIGN_BEFORE);
        
        Task task = mock(Task.class);
        when(task.getId()).thenReturn("task-001");
        when(task.getProcessInstanceId()).thenReturn("proc-inst-001");
        when(task.getAssignee()).thenReturn("1001");
        when(task.getName()).thenReturn("原任务");
        
        org.flowable.task.api.TaskQuery query = mock(org.flowable.task.api.TaskQuery.class);
        when(taskService.createTaskQuery()).thenReturn(query);
        when(query.taskId(anyString())).thenReturn(query);
        when(query.singleResult()).thenReturn(task);
        
        Task newTask = mock(Task.class);
        when(taskService.newTask()).thenReturn(newTask);

        // When
        taskAdvancedService.addSign(addSignRequest);

        // Then
        verify(taskService, atLeastOnce()).addComment(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("并行加签成功")
    void testAddSignParallel_Success() {
        // Given
        addSignRequest.setAddSignType(TaskOperationType.ADD_SIGN_PARALLEL);
        
        Task task = mock(Task.class);
        when(task.getId()).thenReturn("task-001");
        when(task.getProcessInstanceId()).thenReturn("proc-inst-001");
        when(task.getAssignee()).thenReturn("1001");
        when(task.getName()).thenReturn("原任务");
        
        org.flowable.task.api.TaskQuery query = mock(org.flowable.task.api.TaskQuery.class);
        when(taskService.createTaskQuery()).thenReturn(query);
        when(query.taskId(anyString())).thenReturn(query);
        when(query.singleResult()).thenReturn(task);

        Task newTask = mock(Task.class);
        when(newTask.getId()).thenReturn("task-new");
        when(taskService.newTask()).thenReturn(newTask);

        // When
        taskAdvancedService.addSign(addSignRequest);

        // Then
        verify(taskService, times(addSignRequest.getAssigneeUserIds().size())).saveTask(any(Task.class));
    }

    @Test
    @DisplayName("会签（全部同意）成功")
    void testCountersignAll_Success() {
        // Given
        Task task = mock(Task.class);
        when(task.getId()).thenReturn("task-002");
        when(task.getProcessInstanceId()).thenReturn("proc-inst-002");
        when(task.getAssignee()).thenReturn("1001");
        when(task.getName()).thenReturn("审批");
        
        org.flowable.task.api.TaskQuery query = mock(org.flowable.task.api.TaskQuery.class);
        when(taskService.createTaskQuery()).thenReturn(query);
        when(query.taskId(anyString())).thenReturn(query);
        when(query.singleResult()).thenReturn(task);

        Task newTask = mock(Task.class);
        when(newTask.getId()).thenReturn("task-countersign");
        when(taskService.newTask()).thenReturn(newTask);

        // When
        taskAdvancedService.countersign(countersignRequest);

        // Then
        verify(taskService, times(countersignRequest.getAssigneeUserIds().size())).saveTask(any(Task.class));
        verify(runtimeService, atLeastOnce()).setVariable(anyString(), anyString(), any());
    }

    @Test
    @DisplayName("会签（一人同意）成功")
    void testCountersignAny_Success() {
        // Given
        countersignRequest.setCountersignType(TaskOperationType.COUNTERSIGN_ANY);
        
        Task task = mock(Task.class);
        when(task.getId()).thenReturn("task-002");
        when(task.getProcessInstanceId()).thenReturn("proc-inst-002");
        when(task.getAssignee()).thenReturn("1001");
        when(task.getName()).thenReturn("审批");
        
        org.flowable.task.api.TaskQuery query = mock(org.flowable.task.api.TaskQuery.class);
        when(taskService.createTaskQuery()).thenReturn(query);
        when(query.taskId(anyString())).thenReturn(query);
        when(query.singleResult()).thenReturn(task);

        Task newTask = mock(Task.class);
        when(taskService.newTask()).thenReturn(newTask);

        // When
        taskAdvancedService.countersign(countersignRequest);

        // Then
        verify(taskService, times(countersignRequest.getAssigneeUserIds().size())).saveTask(any(Task.class));
    }

    @Test
    @DisplayName("会签（按比例）成功")
    void testCountersignPercentage_Success() {
        // Given
        countersignRequest.setCountersignType(TaskOperationType.COUNTERSIGN_PERCENTAGE);
        countersignRequest.setPassPercentage(0.67); // 需要67%同意
        
        Task task = mock(Task.class);
        when(task.getId()).thenReturn("task-002");
        when(task.getProcessInstanceId()).thenReturn("proc-inst-002");
        when(task.getAssignee()).thenReturn("1001");
        when(task.getName()).thenReturn("审批");
        
        org.flowable.task.api.TaskQuery query = mock(org.flowable.task.api.TaskQuery.class);
        when(taskService.createTaskQuery()).thenReturn(query);
        when(query.taskId(anyString())).thenReturn(query);
        when(query.singleResult()).thenReturn(task);

        Task newTask = mock(Task.class);
        when(taskService.newTask()).thenReturn(newTask);

        // When
        taskAdvancedService.countersign(countersignRequest);

        // Then
        verify(taskService, times(countersignRequest.getAssigneeUserIds().size())).saveTask(any(Task.class));
        verify(runtimeService, atLeastOnce()).setVariable(anyString(), anyString(), any());
    }

    @Test
    @DisplayName("会签时任务不存在应抛出异常")
    void testCountersign_TaskNotFound() {
        // Given
        when(taskService.createTaskQuery()).thenReturn(mock(org.flowable.task.api.TaskQuery.class));
        org.flowable.task.api.TaskQuery query = taskService.createTaskQuery();
        when(query.taskId(anyString())).thenReturn(query);
        when(query.singleResult()).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> taskAdvancedService.countersign(countersignRequest))
            .hasMessageContaining("任务不存在");
    }

    @Test
    @DisplayName("会签（按比例）时未设置比例应抛出异常")
    void testCountersignPercentage_NoPercentage() {
        // Given
        countersignRequest.setCountersignType(TaskOperationType.COUNTERSIGN_PERCENTAGE);
        countersignRequest.setPassPercentage(null);
        
        Task task = mock(Task.class);
        when(task.getId()).thenReturn("task-002");
        when(task.getAssignee()).thenReturn("1001");
        when(task.getProcessInstanceId()).thenReturn("proc-inst-002");
        when(task.getName()).thenReturn("审批");
        
        org.flowable.task.api.TaskQuery query = mock(org.flowable.task.api.TaskQuery.class);
        when(taskService.createTaskQuery()).thenReturn(query);
        when(query.taskId(anyString())).thenReturn(query);
        when(query.singleResult()).thenReturn(task);

        // When & Then
        assertThatThrownBy(() -> taskAdvancedService.countersign(countersignRequest))
            .hasMessageContaining("通过比例不能为空");
    }

    @Test
    @DisplayName("完成会签任务时遇到非会签类型应抛出异常")
    void testCompleteCountersignTask_InvalidCountersignType() {
        // Given
        Task countersignTask = mock(Task.class);
        when(countersignTask.getId()).thenReturn("task-counter-001");
        when(countersignTask.getProcessInstanceId()).thenReturn("proc-counter-001");
        when(countersignTask.getAssignee()).thenReturn("4001");

        org.flowable.task.api.TaskQuery query = mock(org.flowable.task.api.TaskQuery.class);
        when(taskService.createTaskQuery()).thenReturn(query);
        when(query.taskId(anyString())).thenReturn(query);
        when(query.singleResult()).thenReturn(countersignTask);

        when(runtimeService.getVariable("proc-counter-001", "countersign_type"))
            .thenReturn(TaskOperationType.DELEGATE.getCode());
        when(runtimeService.getVariable("proc-counter-001", "countersign_total"))
            .thenReturn(2);
        when(runtimeService.getVariable("proc-counter-001", "countersign_approved"))
            .thenReturn(0);
        when(runtimeService.getVariable("proc-counter-001", "countersign_rejected"))
            .thenReturn(0);

        // When & Then
        assertThatThrownBy(() -> taskAdvancedService.completeCountersignTask("task-counter-001", 4001L, Boolean.TRUE))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("不支持的会签类型");

        verify(taskService, never()).complete(anyString());
    }
}
