package com.smartcampus.workflow.service;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.workflow.dto.ProcessDefinitionDeployRequest;
import com.smartcampus.workflow.vo.ProcessDefinitionVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.ProcessDefinition;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 流程定义服务实现
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessDefinitionService {

    private final RepositoryService repositoryService;

    /**
     * 部署流程定义
     *
     * @param request 部署请求
     * @return 流程定义视图对象
     */
    @Transactional(rollbackFor = Exception.class)
    public ProcessDefinitionVO deployProcessDefinition(ProcessDefinitionDeployRequest request) {
        if (!StringUtils.hasText(request.getBpmnXml())) {
            throw new IllegalArgumentException("BPMN内容不能为空");
        }

        try {
            // 创建部署构建器
            var deploymentBuilder = repositoryService.createDeployment()
                .name(request.getName())
                .addString(request.getKey() + ".bpmn20.xml", request.getBpmnXml());

            // 设置分类
            if (StringUtils.hasText(request.getCategory())) {
                deploymentBuilder.category(request.getCategory());
            }

            // 设置租户ID
            if (request.getTenantId() != null) {
                deploymentBuilder.tenantId(String.valueOf(request.getTenantId()));
            }

            // 执行部署
            Deployment deployment = deploymentBuilder.deploy();
            log.info("流程定义部署成功: deploymentId={}, name={}", deployment.getId(), request.getName());

            // 查询部署的流程定义
            ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
                .deploymentId(deployment.getId())
                .singleResult();

            return convertToVO(processDefinition);
        } catch (Exception e) {
            log.error("部署流程定义失败: key={}", request.getKey(), e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "部署流程定义失败: " + e.getMessage());
        }
    }

    /**
     * 根据Key查询流程定义（最新版本）
     *
     * @param processDefinitionKey 流程定义Key
     * @return 流程定义视图对象
     */
    public ProcessDefinitionVO getProcessDefinitionByKey(String processDefinitionKey) {
        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
            .processDefinitionKey(processDefinitionKey)
            .latestVersion()
            .singleResult();

        if (processDefinition == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "流程定义不存在: " + processDefinitionKey);
        }

        return convertToVO(processDefinition);
    }

    /**
     * 根据ID查询流程定义
     *
     * @param processDefinitionId 流程定义ID
     * @return 流程定义视图对象
     */
    public ProcessDefinitionVO getProcessDefinitionById(String processDefinitionId) {
        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
            .processDefinitionId(processDefinitionId)
            .singleResult();

        if (processDefinition == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "流程定义不存在: " + processDefinitionId);
        }

        return convertToVO(processDefinition);
    }

    /**
     * 查询所有流程定义（最新版本）
     *
     * @return 流程定义列表
     */
    public List<ProcessDefinitionVO> listProcessDefinitions() {
        List<ProcessDefinition> processDefinitions = repositoryService.createProcessDefinitionQuery()
            .latestVersion()
            .orderByProcessDefinitionKey()
            .asc()
            .list();

        return processDefinitions.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    /**
     * 根据分类查询流程定义
     *
     * @param category 流程分类
     * @return 流程定义列表
     */
    public List<ProcessDefinitionVO> listProcessDefinitionsByCategory(String category) {
        List<ProcessDefinition> processDefinitions = repositoryService.createProcessDefinitionQuery()
            .processDefinitionCategory(category)
            .latestVersion()
            .orderByProcessDefinitionKey()
            .asc()
            .list();

        return processDefinitions.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    /**
     * 删除流程定义（级联删除）
     *
     * @param deploymentId 部署ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteProcessDefinition(String deploymentId) {
        try {
            // cascade=true: 级联删除流程实例、任务、历史数据
            repositoryService.deleteDeployment(deploymentId, true);
            log.info("流程定义删除成功: deploymentId={}", deploymentId);
        } catch (Exception e) {
            log.error("删除流程定义失败: deploymentId={}", deploymentId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "删除流程定义失败: " + e.getMessage());
        }
    }

    /**
     * 挂起流程定义
     *
     * @param processDefinitionId 流程定义ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void suspendProcessDefinition(String processDefinitionId) {
        try {
            repositoryService.suspendProcessDefinitionById(processDefinitionId);
            log.info("流程定义挂起成功: processDefinitionId={}", processDefinitionId);
        } catch (Exception e) {
            log.error("挂起流程定义失败: processDefinitionId={}", processDefinitionId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "挂起流程定义失败: " + e.getMessage());
        }
    }

    /**
     * 激活流程定义
     *
     * @param processDefinitionId 流程定义ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void activateProcessDefinition(String processDefinitionId) {
        try {
            repositoryService.activateProcessDefinitionById(processDefinitionId);
            log.info("流程定义激活成功: processDefinitionId={}", processDefinitionId);
        } catch (Exception e) {
            log.error("激活流程定义失败: processDefinitionId={}", processDefinitionId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "激活流程定义失败: " + e.getMessage());
        }
    }

    /**
     * 转换为视图对象
     */
    private ProcessDefinitionVO convertToVO(ProcessDefinition pd) {
        return ProcessDefinitionVO.builder()
            .id(pd.getId())
            .key(pd.getKey())
            .name(pd.getName())
            .description(pd.getDescription())
            .category(pd.getCategory())
            .version(pd.getVersion())
            .deploymentId(pd.getDeploymentId())
            .suspended(pd.isSuspended())
            .tenantId(pd.getTenantId())
            .deploymentTime(LocalDateTime.now()) // Flowable没有直接提供部署时间，这里简化处理
            .build();
    }
}
