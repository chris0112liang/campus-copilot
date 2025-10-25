package com.smartcampus.workflow.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.workflow.dto.TaskCompleteRequest;
import com.smartcampus.workflow.dto.TaskBatchCompleteRequest;
import com.smartcampus.workflow.service.TaskService;
import com.smartcampus.workflow.vo.TaskVO;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 任务管理控制器
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Tag(name = "任务管理", description = "任务的查询、认领、完成、委派、转办等操作")
@RestController
@RequestMapping("/workflow/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @Operation(summary = "查询用户的待办任务列表")
    @GetMapping("/pending/user/{userId}")
    @PreAuthorize("hasAuthority('workflow:task:query')")
    public ApiResult<List<TaskVO>> listPendingTasksByUserId(
        @Parameter(description = "用户ID") @PathVariable Long userId) {
        List<TaskVO> result = taskService.listPendingTasksByUserId(userId);
        return ApiResult.success(result);
    }

    @Operation(summary = "查询用户的候选任务列表")
    @GetMapping("/candidate/user/{userId}")
    @PreAuthorize("hasAuthority('workflow:task:query')")
    public ApiResult<List<TaskVO>> listCandidateTasksByUserId(
        @Parameter(description = "用户ID") @PathVariable Long userId) {
        List<TaskVO> result = taskService.listCandidateTasksByUserId(userId);
        return ApiResult.success(result);
    }

    @Operation(summary = "查询用户的已办任务列表")
    @GetMapping("/completed/user/{userId}")
    @PreAuthorize("hasAuthority('workflow:task:query')")
    public ApiResult<List<TaskVO>> listCompletedTasksByUserId(
        @Parameter(description = "用户ID") @PathVariable Long userId) {
        List<TaskVO> result = taskService.listCompletedTasksByUserId(userId);
        return ApiResult.success(result);
    }

    @Operation(summary = "查询用户组的候选任务列表")
    @GetMapping("/candidate/group/{groupId}")
    @PreAuthorize("hasAuthority('workflow:task:query')")
    public ApiResult<List<TaskVO>> listCandidateTasksByGroupId(
        @Parameter(description = "用户组ID") @PathVariable String groupId) {
        List<TaskVO> result = taskService.listCandidateTasksByGroupId(groupId);
        return ApiResult.success(result);
    }

    @Operation(summary = "根据ID查询任务")
    @GetMapping("/{taskId}")
    @PreAuthorize("hasAuthority('workflow:task:query')")
    public ApiResult<TaskVO> getTaskById(
        @Parameter(description = "任务ID") @PathVariable String taskId) {
        TaskVO result = taskService.getTaskById(taskId);
        return ApiResult.success(result);
    }

    @Operation(summary = "认领任务")
    @PutMapping("/{taskId}/claim")
    @PreAuthorize("hasAuthority('workflow:task:claim')")
    public ApiResult<Void> claimTask(
        @Parameter(description = "任务ID") @PathVariable String taskId,
        @Parameter(description = "用户ID") @RequestParam Long userId) {
        taskService.claimTask(taskId, userId);
        return ApiResult.success();
    }

    @Operation(summary = "取消认领任务")
    @PutMapping("/{taskId}/unclaim")
    @PreAuthorize("hasAuthority('workflow:task:claim')")
    public ApiResult<Void> unclaimTask(
        @Parameter(description = "任务ID") @PathVariable String taskId) {
        taskService.unclaimTask(taskId);
        return ApiResult.success();
    }

    @Operation(summary = "完成任务")
    @PostMapping("/complete")
    @PreAuthorize("hasAuthority('workflow:task:complete')")
    public ApiResult<Void> completeTask(@Valid @RequestBody TaskCompleteRequest request) {
        taskService.completeTask(request);
        return ApiResult.success();
    }

    @Operation(summary = "批量完成任务")
    @PostMapping("/batch/complete")
    @PreAuthorize("hasAuthority('workflow:task:complete')")
    public ApiResult<Void> batchCompleteTask(@Valid @RequestBody TaskBatchCompleteRequest request) {
        taskService.batchCompleteTasks(request);
        return ApiResult.success();
    }

    @Operation(summary = "委派任务")
    @PutMapping("/{taskId}/delegate")
    @PreAuthorize("hasAuthority('workflow:task:delegate')")
    public ApiResult<Void> delegateTask(
        @Parameter(description = "任务ID") @PathVariable String taskId,
        @Parameter(description = "被委派人ID") @RequestParam Long userId) {
        taskService.delegateTask(taskId, userId);
        return ApiResult.success();
    }

    @Operation(summary = "转办任务")
    @PutMapping("/{taskId}/transfer")
    @PreAuthorize("hasAuthority('workflow:task:transfer')")
    public ApiResult<Void> transferTask(
        @Parameter(description = "任务ID") @PathVariable String taskId,
        @Parameter(description = "被转办人ID") @RequestParam Long userId) {
        taskService.transferTask(taskId, userId);
        return ApiResult.success();
    }
}
