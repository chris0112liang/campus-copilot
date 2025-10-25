package com.smartcampus.workflow.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.workflow.service.ProcessHistoryService;
import com.smartcampus.workflow.vo.ActivityHistoryVO;
import com.smartcampus.workflow.vo.ProcessHistoryVO;
import com.smartcampus.workflow.vo.ProcessVariableAuditVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 流程历史控制器
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Tag(name = "流程历史", description = "流程历史查询和审计")
@RestController
@RequestMapping("/workflow/history")
@RequiredArgsConstructor
public class ProcessHistoryController {

    private final ProcessHistoryService processHistoryService;

    @Operation(summary = "获取流程历史详情")
    @GetMapping("/process/{processInstanceId}")
    @PreAuthorize("hasAuthority('workflow:history:query')")
    public ApiResult<ProcessHistoryVO> getProcessHistory(
        @Parameter(description = "流程实例ID") @PathVariable String processInstanceId) {
        ProcessHistoryVO result = processHistoryService.getProcessHistory(processInstanceId);
        return ApiResult.success(result);
    }

    @Operation(summary = "查询用户的历史流程实例")
    @GetMapping("/process/user/{userId}")
    @PreAuthorize("hasAuthority('workflow:history:query')")
    public ApiResult<List<ProcessHistoryVO>> listUserHistoricProcesses(
        @Parameter(description = "用户ID") @PathVariable Long userId) {
        List<ProcessHistoryVO> result = processHistoryService.listUserHistoricProcesses(userId);
        return ApiResult.success(result);
    }

    @Operation(summary = "查询流程定义的历史实例")
    @GetMapping("/process/definition/{processDefinitionKey}")
    @PreAuthorize("hasAuthority('workflow:history:query')")
    public ApiResult<List<ProcessHistoryVO>> listProcessDefinitionHistory(
        @Parameter(description = "流程定义Key") @PathVariable String processDefinitionKey) {
        List<ProcessHistoryVO> result = processHistoryService.listProcessDefinitionHistory(processDefinitionKey);
        return ApiResult.success(result);
    }

    @Operation(summary = "查询用户的历史任务")
    @GetMapping("/task/user/{userId}")
    @PreAuthorize("hasAuthority('workflow:history:query')")
    public ApiResult<List<ActivityHistoryVO>> listUserHistoricTasks(
        @Parameter(description = "用户ID") @PathVariable Long userId) {
        List<ActivityHistoryVO> result = processHistoryService.listUserHistoricTasks(userId);
        return ApiResult.success(result);
    }

    @Operation(summary = "查询流程变量审计记录")
    @GetMapping("/variables")
    @PreAuthorize("hasAuthority('workflow:history:query')")
    public ApiResult<List<ProcessVariableAuditVO>> listVariableAudits(
        @Parameter(description = "流程实例ID") @RequestParam(required = false) String processInstanceId,
        @Parameter(description = "任务ID") @RequestParam(required = false) String taskId,
        @Parameter(description = "变量名称") @RequestParam(required = false) String variableName) {
        List<ProcessVariableAuditVO> result = processHistoryService
            .listVariableAudits(processInstanceId, taskId, variableName);
        return ApiResult.success(result);
    }
}
