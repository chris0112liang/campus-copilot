package com.smartcampus.workflow.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.workflow.service.ProcessMonitorService;
import com.smartcampus.workflow.vo.ProcessStatisticsVO;
import com.smartcampus.workflow.vo.TaskStatisticsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Date;
import java.util.List;

/**
 * 流程监控控制器
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Tag(name = "流程监控", description = "流程和任务的统计监控")
@RestController
@RequestMapping("/workflow/monitor")
@RequiredArgsConstructor
public class ProcessMonitorController {

    private final ProcessMonitorService processMonitorService;

    @Operation(summary = "获取流程统计信息")
    @GetMapping("/process/statistics/{processDefinitionKey}")
    @PreAuthorize("hasAuthority('workflow:monitor:query')")
    public ApiResult<ProcessStatisticsVO> getProcessStatistics(
        @Parameter(description = "流程定义Key") @PathVariable String processDefinitionKey) {
        ProcessStatisticsVO result = processMonitorService.getProcessStatistics(processDefinitionKey);
        return ApiResult.success(result);
    }

    @Operation(summary = "获取所有流程统计列表")
    @GetMapping("/process/statistics")
    @PreAuthorize("hasAuthority('workflow:monitor:query')")
    public ApiResult<List<ProcessStatisticsVO>> listAllProcessStatistics() {
        List<ProcessStatisticsVO> result = processMonitorService.listAllProcessStatistics();
        return ApiResult.success(result);
    }

    @Operation(summary = "获取用户任务统计信息")
    @GetMapping("/task/statistics/user/{userId}")
    @PreAuthorize("hasAuthority('workflow:monitor:query')")
    public ApiResult<TaskStatisticsVO> getTaskStatisticsByUserId(
        @Parameter(description = "用户ID") @PathVariable Long userId) {
        TaskStatisticsVO result = processMonitorService.getTaskStatisticsByUserId(userId);
        return ApiResult.success(result);
    }

    @Operation(summary = "获取超时任务数量")
    @GetMapping("/task/overdue-count")
    @PreAuthorize("hasAuthority('workflow:monitor:query')")
    public ApiResult<Long> getOverdueTaskCount(
        @Parameter(description = "用户ID（可选）") @RequestParam(required = false) Long userId) {
        Long count = processMonitorService.getOverdueTaskCount(userId);
        return ApiResult.success(count);
    }

    @Operation(summary = "获取流程平均耗时")
    @GetMapping("/process/average-duration/{processDefinitionKey}")
    @PreAuthorize("hasAuthority('workflow:monitor:query')")
    public ApiResult<Long> getAverageProcessDuration(
        @Parameter(description = "流程定义Key") @PathVariable String processDefinitionKey,
        @Parameter(description = "开始日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
        @Parameter(description = "结束日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        Long duration = processMonitorService.getAverageProcessDuration(processDefinitionKey, startDate, endDate);
        return ApiResult.success(duration);
    }

    @Operation(summary = "获取流程通过率")
    @GetMapping("/process/approval-rate/{processDefinitionKey}")
    @PreAuthorize("hasAuthority('workflow:monitor:query')")
    public ApiResult<Double> getProcessApprovalRate(
        @Parameter(description = "流程定义Key") @PathVariable String processDefinitionKey,
        @Parameter(description = "开始日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
        @Parameter(description = "结束日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        Double rate = processMonitorService.getProcessApprovalRate(processDefinitionKey, startDate, endDate);
        return ApiResult.success(rate);
    }
}
