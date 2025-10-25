package com.smartcampus.enrollment.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.enrollment.service.CheckinProcessService;
import com.smartcampus.enrollment.vo.CheckinProcessVO;
import com.smartcampus.enrollment.vo.CheckinStatisticsVO;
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

/**
 * 报到流程管理Controller
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Tag(name = "报到流程管理", description = "查询报到流程、部门签到、报到统计")
@RestController
@RequestMapping("/api/enrollment/checkin")
@RequiredArgsConstructor
public class CheckinProcessController {

    private final CheckinProcessService checkinProcessService;

    @Operation(summary = "查询报到流程", description = "查询学生的报到流程和进度（7个步骤）")
    @GetMapping("/process/{studentId}")
    @PreAuthorize("hasAuthority('enrollment:checkin:query')")
    public ApiResult<CheckinProcessVO> getCheckinProcess(
            @Parameter(description = "学生ID") @PathVariable Long studentId) {
        CheckinProcessVO process = checkinProcessService.getCheckinProcess(studentId);
        return ApiResult.success(process);
    }

    @Operation(summary = "部门签到", description = "部门工作人员为学生签到")
    @PostMapping("/sign/{dept}")
    @PreAuthorize("hasAuthority('enrollment:checkin:sign')")
    public ApiResult<Void> signByDepartment(
            @Parameter(description = "部门代码") @PathVariable("dept") String deptCode,
            @Parameter(description = "学生ID") @RequestParam Long studentId,
            @Parameter(description = "操作员ID") @RequestParam Long operatorId,
            @Parameter(description = "操作员姓名") @RequestParam String operatorName) {
        checkinProcessService.signByDepartment(studentId, deptCode, operatorId, operatorName);
        return ApiResult.success();
    }

    @Operation(summary = "获取报到统计", description = "获取报到统计数据（报到率、各部门完成率、每日趋势）")
    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('enrollment:checkin:statistics')")
    public ApiResult<CheckinStatisticsVO> getStatistics(
            @Parameter(description = "报到年份（可选）") @RequestParam(required = false) Integer year) {
        CheckinStatisticsVO statistics = checkinProcessService.getStatistics(year);
        return ApiResult.success(statistics);
    }

    @Operation(summary = "初始化报到流程", description = "为学生初始化报到流程")
    @PostMapping("/init")
    @PreAuthorize("hasAuthority('enrollment:checkin:init')")
    public ApiResult<Long> initCheckinProcess(
            @Parameter(description = "学生ID") @RequestParam Long studentId,
            @Parameter(description = "报到年份") @RequestParam Integer checkinYear) {
        Long processId = checkinProcessService.initCheckinProcess(studentId, checkinYear);
        return ApiResult.success(processId);
    }

    @Operation(summary = "跳过步骤", description = "特殊情况下跳过某个报到步骤")
    @PostMapping("/skip")
    @PreAuthorize("hasAuthority('enrollment:checkin:skip')")
    public ApiResult<Void> skipStep(
            @Parameter(description = "学生ID") @RequestParam Long studentId,
            @Parameter(description = "部门代码") @RequestParam String deptCode,
            @Parameter(description = "跳过原因") @RequestParam String reason) {
        checkinProcessService.skipStep(studentId, deptCode, reason);
        return ApiResult.success();
    }
}
