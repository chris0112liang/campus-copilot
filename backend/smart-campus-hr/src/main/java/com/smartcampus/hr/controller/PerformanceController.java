package com.smartcampus.hr.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.hr.dto.PerformanceEvaluationDTO;
import com.smartcampus.hr.dto.PerformanceKPIDTO;
import com.smartcampus.hr.entity.PerformanceEvaluation;
import com.smartcampus.hr.entity.PerformanceKPI;
import com.smartcampus.hr.service.PerformanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 绩效考核控制器
 *
 * @author BaSui
 * @date 2025-10-17
 */
@RestController
@RequestMapping("/api/hr/performance")
@RequiredArgsConstructor
@Tag(name = "绩效考核管理", description = "KPI设置、自评他评、考核统计")
public class PerformanceController {

    private final PerformanceService performanceService;

    @PostMapping("/kpis")
    @Operation(summary = "创建KPI")
    public ApiResult<Long> createKPI(@Valid @RequestBody PerformanceKPIDTO dto) {
        return ApiResult.success(performanceService.createKPI(dto));
    }

    @GetMapping("/kpis")
    @Operation(summary = "查询KPI列表")
    public ApiResult<List<PerformanceKPI>> listKPIs(@RequestParam(required = false) Integer evaluationCycle) {
        return ApiResult.success(performanceService.listKPIs(evaluationCycle));
    }

    @PostMapping("/evaluations")
    @Operation(summary = "创建考核")
    public ApiResult<Long> createEvaluation(@Valid @RequestBody PerformanceEvaluationDTO dto) {
        return ApiResult.success(performanceService.createEvaluation(dto));
    }

    @PutMapping("/evaluations/{id}/self-score")
    @Operation(summary = "员工自评")
    public ApiResult<Void> selfEvaluate(
            @PathVariable Long id,
            @RequestParam BigDecimal selfScore) {
        performanceService.selfEvaluate(id, selfScore);
        return ApiResult.success();
    }

    @PutMapping("/evaluations/{id}/supervisor-score")
    @Operation(summary = "上级评分")
    public ApiResult<Void> supervisorEvaluate(
            @PathVariable Long id,
            @RequestParam BigDecimal supervisorScore,
            @RequestParam(required = false) String comments) {
        performanceService.supervisorEvaluate(id, supervisorScore, comments);
        return ApiResult.success();
    }

    @GetMapping("/evaluations/employee/{id}")
    @Operation(summary = "查询员工考核历史")
    public ApiResult<List<PerformanceEvaluation>> getEmployeeEvaluationHistory(@PathVariable Long id) {
        return ApiResult.success(performanceService.getEmployeeEvaluationHistory(id));
    }

    @GetMapping("/evaluations/statistics")
    @Operation(summary = "查询部门绩效统计")
    public ApiResult<List<Map<String, Object>>> getDepartmentStatistics(
            @RequestParam Integer year,
            @RequestParam Integer period) {
        return ApiResult.success(performanceService.getDepartmentStatistics(year, period));
    }

    @GetMapping("/evaluations/ranking")
    @Operation(summary = "查询员工排名")
    public ApiResult<List<Map<String, Object>>> getEmployeeRanking(
            @RequestParam Integer year,
            @RequestParam Integer period) {
        return ApiResult.success(performanceService.getEmployeeRanking(year, period));
    }

    @PostMapping("/evaluations/{id}/appeal")
    @Operation(summary = "考核申诉")
    public ApiResult<Void> submitAppeal(
            @PathVariable Long id,
            @RequestParam String appealReason) {
        performanceService.submitAppeal(id, appealReason);
        return ApiResult.success();
    }
}
