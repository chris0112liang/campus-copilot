package com.smartcampus.workflow.service;

import com.smartcampus.workflow.dto.ProcessDefinitionDeployRequest;
import com.smartcampus.workflow.vo.ProcessDefinitionVO;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.repository.ProcessDefinitionQuery;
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
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 流程定义服务测试类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@MockitoSettings(strictness = Strictness.LENIENT)
@ExtendWith(MockitoExtension.class)
@DisplayName("流程定义服务测试")
@ExtendWith(MockitoExtension.class)
class ProcessDefinitionServiceTest {

    @Mock
    private RepositoryService repositoryService;

    @InjectMocks
    private ProcessDefinitionService processDefinitionService;

    private ProcessDefinitionDeployRequest deployRequest;
    private static final String SIMPLE_BPMN_XML = """
        <?xml version="1.0" encoding="UTF-8"?>
        <definitions xmlns="http://www.omg.org/spec/BPMN/20100524/MODEL"
                     xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                     xmlns:flowable="http://flowable.org/bpmn"
                     targetNamespace="http://flowable.org/test">
          <process id="leaveProcess" name="请假流程" isExecutable="true">
            <startEvent id="startEvent"/>
            <userTask id="approveTask" name="审批" flowable:assignee="${approver}"/>
            <endEvent id="endEvent"/>
            <sequenceFlow sourceRef="startEvent" targetRef="approveTask"/>
            <sequenceFlow sourceRef="approveTask" targetRef="endEvent"/>
          </process>
        </definitions>
        """;

    @BeforeEach
    public void setUp() {
        deployRequest = new ProcessDefinitionDeployRequest();
        deployRequest.setName("请假流程");
        deployRequest.setKey("leaveProcess");
        deployRequest.setBpmnXml(SIMPLE_BPMN_XML);
        deployRequest.setDescription("学生请假审批流程");
        deployRequest.setCategory("leave");
        deployRequest.setTenantId(1L);
    }

    @Test
    @DisplayName("成功部署流程定义")
    void testDeployProcessDefinition_Success() {
        // Given
        Deployment deployment = mock(Deployment.class);
        when(deployment.getId()).thenReturn("deployment-1");
        when(deployment.getName()).thenReturn("请假流程");
        
        ProcessDefinition processDefinition = mock(ProcessDefinition.class);
        when(processDefinition.getId()).thenReturn("leaveProcess:1:def-1");
        when(processDefinition.getKey()).thenReturn("leaveProcess");
        when(processDefinition.getName()).thenReturn("请假流程");
        when(processDefinition.getVersion()).thenReturn(1);
        
        org.flowable.engine.repository.DeploymentBuilder deploymentBuilder = mock(org.flowable.engine.repository.DeploymentBuilder.class);
        when(repositoryService.createDeployment()).thenReturn(deploymentBuilder);
        when(deploymentBuilder.name(anyString())).thenReturn(deploymentBuilder);
        when(deploymentBuilder.category(anyString())).thenReturn(deploymentBuilder);
        when(deploymentBuilder.tenantId(anyString())).thenReturn(deploymentBuilder);
        when(deploymentBuilder.addString(anyString(), anyString())).thenReturn(deploymentBuilder);
        when(deploymentBuilder.deploy()).thenReturn(deployment);
        
        ProcessDefinitionQuery query = mock(ProcessDefinitionQuery.class);
        when(repositoryService.createProcessDefinitionQuery()).thenReturn(query);
        when(query.deploymentId(anyString())).thenReturn(query);
        when(query.singleResult()).thenReturn(processDefinition);

        // When
        ProcessDefinitionVO result = processDefinitionService.deployProcessDefinition(deployRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getKey()).isEqualTo("leaveProcess");
        assertThat(result.getName()).isEqualTo("请假流程");
        verify(repositoryService, atLeastOnce()).createDeployment();
    }

    @Test
    @DisplayName("部署流程定义时BPMN XML为空应抛出异常")
    void testDeployProcessDefinition_EmptyBpmnXml() {
        // Given
        deployRequest.setBpmnXml("");

        // When & Then
        assertThatThrownBy(() -> processDefinitionService.deployProcessDefinition(deployRequest))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("BPMN内容不能为空");
    }

    @Test
    @DisplayName("根据Key查询流程定义")
    void testGetProcessDefinitionByKey_Success() {
        // Given
        ProcessDefinition processDefinition = mock(ProcessDefinition.class);
        when(processDefinition.getId()).thenReturn("leaveProcess:1:def-1");
        when(processDefinition.getKey()).thenReturn("leaveProcess");
        when(processDefinition.getName()).thenReturn("请假流程");
        when(processDefinition.getVersion()).thenReturn(1);
        
        ProcessDefinitionQuery query = mock(ProcessDefinitionQuery.class);
        when(repositoryService.createProcessDefinitionQuery()).thenReturn(query);
        when(query.processDefinitionKey(anyString())).thenReturn(query);
        when(query.latestVersion()).thenReturn(query);
        when(query.singleResult()).thenReturn(processDefinition);

        // When
        ProcessDefinitionVO result = processDefinitionService.getProcessDefinitionByKey("leaveProcess");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getKey()).isEqualTo("leaveProcess");
        verify(repositoryService, atLeastOnce()).createProcessDefinitionQuery();
    }

    @Test
    @DisplayName("查询所有流程定义")
    void testListProcessDefinitions_Success() {
        // Given
        ProcessDefinition pd1 = mock(ProcessDefinition.class);
        when(pd1.getId()).thenReturn("leaveProcess:1:def-1");
        when(pd1.getKey()).thenReturn("leaveProcess");
        when(pd1.getName()).thenReturn("请假流程");
        
        ProcessDefinition pd2 = mock(ProcessDefinition.class);
        when(pd2.getId()).thenReturn("repairProcess:1:def-2");
        when(pd2.getKey()).thenReturn("repairProcess");
        when(pd2.getName()).thenReturn("报修流程");
        
        when(repositoryService.createProcessDefinitionQuery()).thenReturn(mock(ProcessDefinitionQuery.class));
        ProcessDefinitionQuery query = repositoryService.createProcessDefinitionQuery();
        when(query.latestVersion()).thenReturn(query);
        when(query.orderByProcessDefinitionKey()).thenReturn(query);
        when(query.asc()).thenReturn(query);
        when(query.list()).thenReturn(Arrays.asList(pd1, pd2));

        // When
        List<ProcessDefinitionVO> result = processDefinitionService.listProcessDefinitions();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getKey()).isEqualTo("leaveProcess");
        assertThat(result.get(1).getKey()).isEqualTo("repairProcess");
    }

    @Test
    @DisplayName("删除流程定义")
    void testDeleteProcessDefinition_Success() {
        // Given
        String deploymentId = "deployment-1";
        doNothing().when(repositoryService).deleteDeployment(deploymentId, true);

        // When
        processDefinitionService.deleteProcessDefinition(deploymentId);

        // Then
        verify(repositoryService, times(1)).deleteDeployment(deploymentId, true);
    }

    @Test
    @DisplayName("挂起流程定义")
    void testSuspendProcessDefinition_Success() {
        // Given
        String processDefinitionId = "leaveProcess:1:def-1";
        doNothing().when(repositoryService).suspendProcessDefinitionById(processDefinitionId);

        // When
        processDefinitionService.suspendProcessDefinition(processDefinitionId);

        // Then
        verify(repositoryService, times(1)).suspendProcessDefinitionById(processDefinitionId);
    }

    @Test
    @DisplayName("激活流程定义")
    void testActivateProcessDefinition_Success() {
        // Given
        String processDefinitionId = "leaveProcess:1:def-1";
        doNothing().when(repositoryService).activateProcessDefinitionById(processDefinitionId);

        // When
        processDefinitionService.activateProcessDefinition(processDefinitionId);

        // Then
        verify(repositoryService, times(1)).activateProcessDefinitionById(processDefinitionId);
    }
}
