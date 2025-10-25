package com.smartcampus.workflow.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.workflow.dto.ProcessDefinitionDeployRequest;
import com.smartcampus.workflow.service.ProcessDefinitionService;
import com.smartcampus.workflow.vo.ProcessDefinitionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 流程定义管理控制器
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Tag(name = "流程定义管理", description = "流程定义的部署、查询、删除等操作")
@RestController
@RequestMapping("/workflow/process-definitions")
@RequiredArgsConstructor
public class ProcessDefinitionController {

    private final ProcessDefinitionService processDefinitionService;

    @Operation(summary = "部署流程定义")
    @PostMapping("/deploy")
    @PreAuthorize("hasAuthority('workflow:definition:deploy')")
    public ApiResult<ProcessDefinitionVO> deployProcessDefinition(
        @Valid @RequestBody ProcessDefinitionDeployRequest request) {
        ProcessDefinitionVO result = processDefinitionService.deployProcessDefinition(request);
        return ApiResult.success(result);
    }

    @Operation(summary = "根据Key查询流程定义（最新版本）")
    @GetMapping("/key/{key}")
    @PreAuthorize("hasAuthority('workflow:definition:query')")
    public ApiResult<ProcessDefinitionVO> getProcessDefinitionByKey(
        @Parameter(description = "流程定义Key") @PathVariable String key) {
        ProcessDefinitionVO result = processDefinitionService.getProcessDefinitionByKey(key);
        return ApiResult.success(result);
    }

    @Operation(summary = "根据ID查询流程定义")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('workflow:definition:query')")
    public ApiResult<ProcessDefinitionVO> getProcessDefinitionById(
        @Parameter(description = "流程定义ID") @PathVariable String id) {
        ProcessDefinitionVO result = processDefinitionService.getProcessDefinitionById(id);
        return ApiResult.success(result);
    }

    @Operation(summary = "查询所有流程定义（最新版本）")
    @GetMapping
    @PreAuthorize("hasAuthority('workflow:definition:query')")
    public ApiResult<List<ProcessDefinitionVO>> listProcessDefinitions() {
        List<ProcessDefinitionVO> result = processDefinitionService.listProcessDefinitions();
        return ApiResult.success(result);
    }

    @Operation(summary = "根据分类查询流程定义")
    @GetMapping("/category/{category}")
    @PreAuthorize("hasAuthority('workflow:definition:query')")
    public ApiResult<List<ProcessDefinitionVO>> listProcessDefinitionsByCategory(
        @Parameter(description = "流程分类") @PathVariable String category) {
        List<ProcessDefinitionVO> result = processDefinitionService.listProcessDefinitionsByCategory(category);
        return ApiResult.success(result);
    }

    @Operation(summary = "删除流程定义")
    @DeleteMapping("/{deploymentId}")
    @PreAuthorize("hasAuthority('workflow:definition:delete')")
    public ApiResult<Void> deleteProcessDefinition(
        @Parameter(description = "部署ID") @PathVariable String deploymentId) {
        processDefinitionService.deleteProcessDefinition(deploymentId);
        return ApiResult.success();
    }

    @Operation(summary = "挂起流程定义")
    @PutMapping("/{processDefinitionId}/suspend")
    @PreAuthorize("hasAuthority('workflow:definition:update')")
    public ApiResult<Void> suspendProcessDefinition(
        @Parameter(description = "流程定义ID") @PathVariable String processDefinitionId) {
        processDefinitionService.suspendProcessDefinition(processDefinitionId);
        return ApiResult.success();
    }

    @Operation(summary = "激活流程定义")
    @PutMapping("/{processDefinitionId}/activate")
    @PreAuthorize("hasAuthority('workflow:definition:update')")
    public ApiResult<Void> activateProcessDefinition(
        @Parameter(description = "流程定义ID") @PathVariable String processDefinitionId) {
        processDefinitionService.activateProcessDefinition(processDefinitionId);
        return ApiResult.success();
    }
}
