package com.smartcampus.workflow.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.workflow.dto.ProcessInstanceStartRequest;
import com.smartcampus.workflow.service.ProcessInstanceService;
import com.smartcampus.workflow.vo.ProcessInstanceVO;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 流程实例管理控制器
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Tag(name = "流程实例管理", description = "流程实例的启动、查询、挂起、终止等操作")
@RestController
@RequestMapping("/workflow/process-instances")
@RequiredArgsConstructor
public class ProcessInstanceController {

    private final ProcessInstanceService processInstanceService;

    @Operation(summary = "启动流程实例")
    @PostMapping("/start")
    @PreAuthorize("hasAuthority('workflow:instance:start')")
    public ApiResult<ProcessInstanceVO> startProcessInstance(
        @Valid @RequestBody ProcessInstanceStartRequest request) {
        ProcessInstanceVO result = processInstanceService.startProcessInstance(request);
        return ApiResult.success(result);
    }

    @Operation(summary = "根据ID查询流程实例")
    @GetMapping("/{processInstanceId}")
    @PreAuthorize("hasAuthority('workflow:instance:query')")
    public ApiResult<ProcessInstanceVO> getProcessInstanceById(
        @Parameter(description = "流程实例ID") @PathVariable String processInstanceId) {
        ProcessInstanceVO result = processInstanceService.getProcessInstanceById(processInstanceId);
        return ApiResult.success(result);
    }

    @Operation(summary = "根据业务Key查询流程实例")
    @GetMapping("/business-key/{businessKey}")
    @PreAuthorize("hasAuthority('workflow:instance:query')")
    public ApiResult<ProcessInstanceVO> getProcessInstanceByBusinessKey(
        @Parameter(description = "业务Key") @PathVariable String businessKey) {
        ProcessInstanceVO result = processInstanceService.getProcessInstanceByBusinessKey(businessKey);
        return ApiResult.success(result);
    }

    @Operation(summary = "查询用户发起的流程实例列表")
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAuthority('workflow:instance:query')")
    public ApiResult<List<ProcessInstanceVO>> listProcessInstancesByUserId(
        @Parameter(description = "用户ID") @PathVariable Long userId) {
        List<ProcessInstanceVO> result = processInstanceService.listProcessInstancesByUserId(userId);
        return ApiResult.success(result);
    }

    @Operation(summary = "查询所有运行中的流程实例")
    @GetMapping("/active")
    @PreAuthorize("hasAuthority('workflow:instance:query')")
    public ApiResult<List<ProcessInstanceVO>> listActiveProcessInstances() {
        List<ProcessInstanceVO> result = processInstanceService.listActiveProcessInstances();
        return ApiResult.success(result);
    }

    @Operation(summary = "挂起流程实例")
    @PutMapping("/{processInstanceId}/suspend")
    @PreAuthorize("hasAuthority('workflow:instance:update')")
    public ApiResult<Void> suspendProcessInstance(
        @Parameter(description = "流程实例ID") @PathVariable String processInstanceId) {
        processInstanceService.suspendProcessInstance(processInstanceId);
        return ApiResult.success();
    }

    @Operation(summary = "激活流程实例")
    @PutMapping("/{processInstanceId}/activate")
    @PreAuthorize("hasAuthority('workflow:instance:update')")
    public ApiResult<Void> activateProcessInstance(
        @Parameter(description = "流程实例ID") @PathVariable String processInstanceId) {
        processInstanceService.activateProcessInstance(processInstanceId);
        return ApiResult.success();
    }

    @Operation(summary = "终止流程实例")
    @DeleteMapping("/{processInstanceId}")
    @PreAuthorize("hasAuthority('workflow:instance:delete')")
    public ApiResult<Void> terminateProcessInstance(
        @Parameter(description = "流程实例ID") @PathVariable String processInstanceId,
        @Parameter(description = "终止原因") @RequestParam(required = false) String reason) {
        processInstanceService.terminateProcessInstance(processInstanceId, reason);
        return ApiResult.success();
    }
}
