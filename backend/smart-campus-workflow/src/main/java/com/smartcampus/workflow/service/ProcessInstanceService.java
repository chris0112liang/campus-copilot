package com.smartcampus.workflow.service;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.workflow.dto.ProcessInstanceStartRequest;
import com.smartcampus.workflow.enums.ProcessStatus;
import com.smartcampus.workflow.vo.ProcessInstanceVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.runtime.ProcessInstance;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 流程实例服务实现
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessInstanceService {

    private final RuntimeService runtimeService;

    /**
     * 启动流程实例
     *
     * @param request 启动请求
     * @return 流程实例视图对象
     */
    @Transactional(rollbackFor = Exception.class)
    public ProcessInstanceVO startProcessInstance(ProcessInstanceStartRequest request) {
        if (!StringUtils.hasText(request.getProcessDefinitionKey())) {
            throw new IllegalArgumentException("流程定义Key不能为空");
        }

        if (!StringUtils.hasText(request.getBusinessKey())) {
            throw new IllegalArgumentException("业务Key不能为空");
        }

        try {
            // 创建流程实例构建器
            var builder = runtimeService.createProcessInstanceBuilder()
                .processDefinitionKey(request.getProcessDefinitionKey())
                .businessKey(request.getBusinessKey());

            // 设置流程名称
            if (StringUtils.hasText(request.getProcessName())) {
                builder.name(request.getProcessName());
            }

            // 设置租户ID
            if (request.getTenantId() != null) {
                builder.tenantId(String.valueOf(request.getTenantId()));
            }

            // 设置流程变量
            if (request.getVariables() != null && !request.getVariables().isEmpty()) {
                builder.variables(request.getVariables());
            }

            // 设置发起人（可用于流程中的审批分配）
            if (request.getStartUserId() != null) {
                builder.variable("startUserId", request.getStartUserId());
            }

            // 启动流程实例
            ProcessInstance processInstance = builder.start();
            log.info("流程实例启动成功: processInstanceId={}, processDefinitionKey={}, businessKey={}",
                processInstance.getId(), request.getProcessDefinitionKey(), request.getBusinessKey());

            return convertToVO(processInstance);
        } catch (Exception e) {
            log.error("启动流程实例失败: processDefinitionKey={}, businessKey={}",
                request.getProcessDefinitionKey(), request.getBusinessKey(), e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "启动流程实例失败: " + e.getMessage());
        }
    }

    /**
     * 根据ID查询流程实例
     *
     * @param processInstanceId 流程实例ID
     * @return 流程实例视图对象
     */
    public ProcessInstanceVO getProcessInstanceById(String processInstanceId) {
        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery()
            .processInstanceId(processInstanceId)
            .singleResult();

        if (processInstance == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "流程实例不存在: " + processInstanceId);
        }

        return convertToVO(processInstance);
    }

    /**
     * 根据业务Key查询流程实例
     *
     * @param businessKey 业务Key
     * @return 流程实例视图对象
     */
    public ProcessInstanceVO getProcessInstanceByBusinessKey(String businessKey) {
        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery()
            .processInstanceBusinessKey(businessKey)
            .singleResult();

        if (processInstance == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "流程实例不存在: " + businessKey);
        }

        return convertToVO(processInstance);
    }

    /**
     * 查询用户发起的流程实例列表
     *
     * @param userId 用户ID
     * @return 流程实例列表
     */
    public List<ProcessInstanceVO> listProcessInstancesByUserId(Long userId) {
        List<ProcessInstance> processInstances = runtimeService.createProcessInstanceQuery()
            .startedBy(String.valueOf(userId))
            .orderByStartTime()
            .desc()
            .list();

        return processInstances.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    /**
     * 查询所有运行中的流程实例
     *
     * @return 流程实例列表
     */
    public List<ProcessInstanceVO> listActiveProcessInstances() {
        List<ProcessInstance> processInstances = runtimeService.createProcessInstanceQuery()
            .active()
            .orderByStartTime()
            .desc()
            .list();

        return processInstances.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    /**
     * 挂起流程实例
     *
     * @param processInstanceId 流程实例ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void suspendProcessInstance(String processInstanceId) {
        try {
            runtimeService.suspendProcessInstanceById(processInstanceId);
            log.info("流程实例挂起成功: processInstanceId={}", processInstanceId);
        } catch (Exception e) {
            log.error("挂起流程实例失败: processInstanceId={}", processInstanceId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "挂起流程实例失败: " + e.getMessage());
        }
    }

    /**
     * 激活流程实例
     *
     * @param processInstanceId 流程实例ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void activateProcessInstance(String processInstanceId) {
        try {
            runtimeService.activateProcessInstanceById(processInstanceId);
            log.info("流程实例激活成功: processInstanceId={}", processInstanceId);
        } catch (Exception e) {
            log.error("激活流程实例失败: processInstanceId={}", processInstanceId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "激活流程实例失败: " + e.getMessage());
        }
    }

    /**
     * 终止流程实例
     *
     * @param processInstanceId 流程实例ID
     * @param reason 终止原因
     */
    @Transactional(rollbackFor = Exception.class)
    public void terminateProcessInstance(String processInstanceId, String reason) {
        try {
            runtimeService.deleteProcessInstance(processInstanceId, reason);
            log.info("流程实例终止成功: processInstanceId={}, reason={}", processInstanceId, reason);
        } catch (Exception e) {
            log.error("终止流程实例失败: processInstanceId={}", processInstanceId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "终止流程实例失败: " + e.getMessage());
        }
    }

    /**
     * 转换为视图对象
     */
    private ProcessInstanceVO convertToVO(ProcessInstance pi) {
        ProcessStatus status;
        if (pi.isSuspended()) {
            status = ProcessStatus.SUSPENDED;
        } else if (pi.isEnded()) {
            status = ProcessStatus.COMPLETED;
        } else {
            status = ProcessStatus.RUNNING;
        }

        return ProcessInstanceVO.builder()
            .id(pi.getId())
            .processDefinitionId(pi.getProcessDefinitionId())
            .processDefinitionKey(pi.getProcessDefinitionKey())
            .processDefinitionName(pi.getProcessDefinitionName())
            .businessKey(pi.getBusinessKey())
            .name(pi.getName())
            .status(status)
            .startUserId(pi.getStartUserId())
            .startTime(pi.getStartTime() != null ?
                LocalDateTime.ofInstant(pi.getStartTime().toInstant(), ZoneId.systemDefault()) : null)
            .suspended(pi.isSuspended())
            .tenantId(pi.getTenantId())
            .build();
    }
}
