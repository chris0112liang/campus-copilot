package com.smartcampus.feedback.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.feedback.service.FeedbackWorkflowService;
import com.smartcampus.feedback.vo.FeedbackWorkflowLogVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;

/**
 * 工单流转Controller
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Tag(name = "工单流转管理")
@RestController
@RequestMapping("/api/feedback/workflow")
@RequiredArgsConstructor
public class FeedbackWorkflowController {

    private final FeedbackWorkflowService feedbackWorkflowService;

    @Operation(summary = "查询工单流转日志（管理员）")
    @GetMapping("/logs")
    @PreAuthorize("hasAuthority('feedback:workflow:query')")
    public ApiResult<List<FeedbackWorkflowLogVO>> getLogs(
            @Parameter(description = "反馈类型") @RequestParam String feedbackType,
            @Parameter(description = "反馈ID") @RequestParam Long feedbackId) {
        List<FeedbackWorkflowLogVO> logs = feedbackWorkflowService.getLogs(feedbackType, feedbackId);
        return ApiResult.success(logs);
    }

    @Operation(summary = "工单转办（管理员）")
    @PostMapping("/transfer")
    @PreAuthorize("hasAuthority('feedback:workflow:transfer')")
    public ApiResult<Void> transfer(
            @Parameter(description = "反馈类型") @RequestParam String feedbackType,
            @Parameter(description = "反馈ID") @RequestParam Long feedbackId,
            @Parameter(description = "原部门ID") @RequestParam Long fromDeptId,
            @Parameter(description = "目标部门ID") @RequestParam Long toDeptId,
            @Parameter(description = "目标用户ID") @RequestParam Long toUserId,
            @Parameter(description = "操作人ID") @RequestParam Long operatorId,
            @Parameter(description = "转办原因") @RequestParam String remark) {
        feedbackWorkflowService.transfer(feedbackType, feedbackId, 
                fromDeptId, toDeptId, toUserId, operatorId, remark);
        return ApiResult.success();
    }

    @Operation(summary = "获取部门工单统计（管理员）")
    @GetMapping("/dept-statistics/{deptId}")
    @PreAuthorize("hasAuthority('feedback:workflow:stats')")
    public ApiResult<Map<String, Object>> getDeptStatistics(
            @Parameter(description = "部门ID") @PathVariable Long deptId) {
        Map<String, Object> stats = feedbackWorkflowService.getDeptStatistics(deptId);
        return ApiResult.success(stats);
    }

    @Operation(summary = "SLA超时预警列表（管理员）")
    @GetMapping("/sla-alerts")
    @PreAuthorize("hasAuthority('feedback:workflow:stats')")
    public ApiResult<List<Map<String, Object>>> getSlaAlerts(
            @Parameter(description = "超时小时数") @RequestParam(defaultValue = "48") Integer hours) {
        List<Map<String, Object>> alerts = feedbackWorkflowService.getSlaAlerts(hours);
        return ApiResult.success(alerts);
    }
}
