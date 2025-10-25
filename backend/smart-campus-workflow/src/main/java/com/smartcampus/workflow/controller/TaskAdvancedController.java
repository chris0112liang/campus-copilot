package com.smartcampus.workflow.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.workflow.dto.AddSignRequest;
import com.smartcampus.workflow.dto.CountersignRequest;
import com.smartcampus.workflow.service.TaskAdvancedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 高级任务管理控制器（加签、会签等）
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Tag(name = "高级任务管理", description = "加签、会签等高级审批操作")
@RestController
@RequestMapping("/workflow/tasks/advanced")
@RequiredArgsConstructor
public class TaskAdvancedController {

    private final TaskAdvancedService taskAdvancedService;

    @Operation(summary = "加签")
    @PostMapping("/add-sign")
    @PreAuthorize("hasAuthority('workflow:task:add-sign')")
    public ApiResult<Void> addSign(@Valid @RequestBody AddSignRequest request) {
        taskAdvancedService.addSign(request);
        return ApiResult.success();
    }

    @Operation(summary = "会签")
    @PostMapping("/countersign")
    @PreAuthorize("hasAuthority('workflow:task:countersign')")
    public ApiResult<Void> countersign(@Valid @RequestBody CountersignRequest request) {
        taskAdvancedService.countersign(request);
        return ApiResult.success();
    }

    @Operation(summary = "完成会签任务")
    @PostMapping("/countersign/{taskId}/complete")
    @PreAuthorize("hasAuthority('workflow:task:complete')")
    public ApiResult<Void> completeCountersignTask(
        @Parameter(description = "任务ID") @PathVariable String taskId,
        @Parameter(description = "用户ID") @RequestParam Long userId,
        @Parameter(description = "是否同意") @RequestParam Boolean approved) {
        taskAdvancedService.completeCountersignTask(taskId, userId, approved);
        return ApiResult.success();
    }
}
