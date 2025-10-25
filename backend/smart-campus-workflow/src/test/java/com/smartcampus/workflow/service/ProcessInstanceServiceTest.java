package com.smartcampus.workflow.service;

import com.smartcampus.workflow.dto.ProcessInstanceStartRequest;
import com.smartcampus.workflow.enums.ProcessStatus;
import com.smartcampus.workflow.vo.ProcessInstanceVO;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.engine.runtime.ProcessInstanceBuilder;
import org.flowable.engine.runtime.ProcessInstanceQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 流程实例服务测试类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("流程实例服务测试")
@ExtendWith(MockitoExtension.class)
class ProcessInstanceServiceTest {

    @Mock
    private RuntimeService runtimeService;

    @InjectMocks
    private ProcessInstanceService processInstanceService;

    private ProcessInstanceStartRequest startRequest;

    @BeforeEach
    public void setUp() {
        startRequest = new ProcessInstanceStartRequest();
        startRequest.setProcessDefinitionKey("leaveProcess");
        startRequest.setBusinessKey("LEAVE-2025-001");
        startRequest.setStartUserId(1001L);
        startRequest.setProcessName("张三的请假申请");
        startRequest.setTenantId(1L);
        
        Map<String, Object> variables = new HashMap<>();
        variables.put("days", 3);
        variables.put("reason", "回家探亲");
        startRequest.setVariables(variables);
    }

    @Test
    @DisplayName("成功启动流程实例")
    @SuppressWarnings("unchecked") // Flowable ProcessInstanceBuilder.variables 类型擦除
    void testStartProcessInstance_Success() {
        // Given
        ProcessInstanceBuilder builder = mock(ProcessInstanceBuilder.class);
        when(runtimeService.createProcessInstanceBuilder()).thenReturn(builder);
        when(builder.processDefinitionKey(anyString())).thenReturn(builder);
        when(builder.businessKey(anyString())).thenReturn(builder);
        when(builder.name(anyString())).thenReturn(builder);
        when(builder.tenantId(anyString())).thenReturn(builder);
        when(builder.variables(any(Map.class))).thenReturn(builder);
        
        ProcessInstance processInstance = mock(ProcessInstance.class);
        when(processInstance.getId()).thenReturn("proc-inst-1");
        when(processInstance.getProcessDefinitionKey()).thenReturn("leaveProcess");
        when(processInstance.getBusinessKey()).thenReturn("LEAVE-2025-001");
        when(processInstance.getName()).thenReturn("张三的请假申请");
        when(processInstance.isSuspended()).thenReturn(false);
        when(processInstance.isEnded()).thenReturn(false);
        
        when(builder.start()).thenReturn(processInstance);

        // When
        ProcessInstanceVO result = processInstanceService.startProcessInstance(startRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("proc-inst-1");
        assertThat(result.getProcessDefinitionKey()).isEqualTo("leaveProcess");
        assertThat(result.getBusinessKey()).isEqualTo("LEAVE-2025-001");
        assertThat(result.getStatus()).isEqualTo(ProcessStatus.RUNNING);
        verify(runtimeService, times(1)).createProcessInstanceBuilder();
    }

    @Test
    @DisplayName("启动流程实例时流程定义Key为空应抛出异常")
    void testStartProcessInstance_EmptyProcessDefinitionKey() {
        // Given
        startRequest.setProcessDefinitionKey("");

        // When & Then
        assertThatThrownBy(() -> processInstanceService.startProcessInstance(startRequest))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("流程定义Key不能为空");
    }

    @Test
    @DisplayName("根据ID查询流程实例")
    void testGetProcessInstanceById_Success() {
        // Given
        ProcessInstance processInstance = mock(ProcessInstance.class);
        when(processInstance.getId()).thenReturn("proc-inst-1");
        when(processInstance.getProcessDefinitionKey()).thenReturn("leaveProcess");
        when(processInstance.getBusinessKey()).thenReturn("LEAVE-2025-001");
        when(processInstance.isSuspended()).thenReturn(false);
        when(processInstance.isEnded()).thenReturn(false);
        
        when(runtimeService.createProcessInstanceQuery()).thenReturn(mock(ProcessInstanceQuery.class));
        ProcessInstanceQuery query = runtimeService.createProcessInstanceQuery();
        when(query.processInstanceId(anyString())).thenReturn(query);
        when(query.singleResult()).thenReturn(processInstance);

        // When
        ProcessInstanceVO result = processInstanceService.getProcessInstanceById("proc-inst-1");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("proc-inst-1");
        assertThat(result.getStatus()).isEqualTo(ProcessStatus.RUNNING);
    }

    @Test
    @DisplayName("查询用户的流程实例列表")
    void testListProcessInstancesByUserId_Success() {
        // Given
        ProcessInstance pi1 = mock(ProcessInstance.class);
        when(pi1.getId()).thenReturn("proc-inst-1");
        when(pi1.getProcessDefinitionKey()).thenReturn("leaveProcess");
        when(pi1.isSuspended()).thenReturn(false);
        when(pi1.isEnded()).thenReturn(false);
        
        ProcessInstance pi2 = mock(ProcessInstance.class);
        when(pi2.getId()).thenReturn("proc-inst-2");
        when(pi2.getProcessDefinitionKey()).thenReturn("repairProcess");
        when(pi2.isSuspended()).thenReturn(false);
        when(pi2.isEnded()).thenReturn(false);
        
        when(runtimeService.createProcessInstanceQuery()).thenReturn(mock(ProcessInstanceQuery.class));
        ProcessInstanceQuery query = runtimeService.createProcessInstanceQuery();
        when(query.startedBy(anyString())).thenReturn(query);
        when(query.orderByStartTime()).thenReturn(query);
        when(query.desc()).thenReturn(query);
        when(query.list()).thenReturn(Arrays.asList(pi1, pi2));

        // When
        List<ProcessInstanceVO> result = processInstanceService.listProcessInstancesByUserId(1001L);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo("proc-inst-1");
        assertThat(result.get(1).getId()).isEqualTo("proc-inst-2");
    }

    @Test
    @DisplayName("挂起流程实例")
    void testSuspendProcessInstance_Success() {
        // Given
        String processInstanceId = "proc-inst-1";
        doNothing().when(runtimeService).suspendProcessInstanceById(processInstanceId);

        // When
        processInstanceService.suspendProcessInstance(processInstanceId);

        // Then
        verify(runtimeService, times(1)).suspendProcessInstanceById(processInstanceId);
    }

    @Test
    @DisplayName("激活流程实例")
    void testActivateProcessInstance_Success() {
        // Given
        String processInstanceId = "proc-inst-1";
        doNothing().when(runtimeService).activateProcessInstanceById(processInstanceId);

        // When
        processInstanceService.activateProcessInstance(processInstanceId);

        // Then
        verify(runtimeService, times(1)).activateProcessInstanceById(processInstanceId);
    }

    @Test
    @DisplayName("终止流程实例")
    void testTerminateProcessInstance_Success() {
        // Given
        String processInstanceId = "proc-inst-1";
        String reason = "用户取消";
        doNothing().when(runtimeService).deleteProcessInstance(processInstanceId, reason);

        // When
        processInstanceService.terminateProcessInstance(processInstanceId, reason);

        // Then
        verify(runtimeService, times(1)).deleteProcessInstance(processInstanceId, reason);
    }
}
