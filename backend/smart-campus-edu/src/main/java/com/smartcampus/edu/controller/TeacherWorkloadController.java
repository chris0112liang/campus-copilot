package com.smartcampus.edu.controller;

import com.smartcampus.common.model.dto.response.ApiResult;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.edu.service.TeacherWorkloadService;
import com.smartcampus.edu.vo.TeacherSalaryVO;
import com.smartcampus.edu.vo.TeacherWorkloadVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * 教师工作量统计Controller
 *
 * @author BaSui
 * @date 2025-10-09
 * @updated 2025-10-18 (TDD新增：工资计算、月度报表、Excel导出)
 * @description 教师工作量统计接口，包括工作量计算、历史查询、排名统计、工资计算、Excel导出等功能
 */
@Tag(name = "教师工作量统计", description = "教师工作量统计相关接口")
@RestController
@RequestMapping("/api/teachers/workload")
@RequiredArgsConstructor
public class TeacherWorkloadController {

    private final TeacherWorkloadService workloadService;

    @Operation(summary = "统计教师工作量", description = "根据教师ID和学期统计工作量")
    @RequirePermission("edu:workload:calculate")
    @GetMapping("/calculate")
    public ApiResult<TeacherWorkloadVO> calculateWorkload(
            @Parameter(description = "教师ID", required = true) @RequestParam Long teacherId,
            @Parameter(description = "学期", required = true, example = "2025-1") @RequestParam String semester) {
        TeacherWorkloadVO workload = workloadService.calculateWorkload(teacherId, semester);
        return ApiResult.success(workload);
    }

    @Operation(summary = "查询教师工作量历史", description = "查询教师的历史工作量记录")
    @RequirePermission("edu:workload:query")
    @GetMapping("/history/{teacherId}")
    public ApiResult<List<TeacherWorkloadVO>> getWorkloadHistory(
            @Parameter(description = "教师ID", required = true) @PathVariable Long teacherId) {
        List<TeacherWorkloadVO> history = workloadService.getWorkloadHistory(teacherId);
        return ApiResult.success(history);
    }

    @Operation(summary = "查询学期工作量排名", description = "查询学期工作量排名前N位的教师")
    @RequirePermission("edu:workload:query")
    @GetMapping("/ranking")
    public ApiResult<List<TeacherWorkloadVO>> getWorkloadRanking(
            @Parameter(description = "学期", required = true, example = "2025-1") @RequestParam String semester,
            @Parameter(description = "排名前N位", example = "10") @RequestParam(defaultValue = "10") Integer topN) {
        List<TeacherWorkloadVO> ranking = workloadService.getWorkloadRanking(semester, topN);
        return ApiResult.success(ranking);
    }

    @Operation(summary = "批量统计学期工作量", description = "统计所有教师在指定学期的工作量")
    @RequirePermission("edu:workload:calculate")
    @PostMapping("/batch-calculate")
    public ApiResult<Void> batchCalculateWorkload(
            @Parameter(description = "学期", required = true, example = "2025-1") @RequestParam String semester) {
        boolean success = workloadService.batchCalculateWorkload(semester);
        return success ? ApiResult.success() : ApiResult.error("批量统计工作量失败");
    }

    // ========== TDD新增API (2025-10-18) ==========

    @Operation(summary = "计算教师工资", description = "根据教师ID和月份计算工资（基础工资+课时费+绩效）")
    @RequirePermission("edu:workload:salary")
    @GetMapping("/salary")
    public ApiResult<TeacherSalaryVO> calculateSalary(
            @Parameter(description = "教师ID", required = true) @RequestParam Long teacherId,
            @Parameter(description = "月份", required = true, example = "2025-01") @RequestParam String month) {
        TeacherSalaryVO salary = workloadService.calculateSalary(teacherId, month);
        return ApiResult.success(salary);
    }

    @Operation(summary = "获取月度报表", description = "查询指定月份的工作量报表（所有教师）")
    @RequirePermission("edu:workload:report")
    @GetMapping("/monthly-report")
    public ApiResult<List<TeacherWorkloadVO>> getMonthlyReport(
            @Parameter(description = "月份", required = true, example = "2025-01") @RequestParam String month) {
        List<TeacherWorkloadVO> report = workloadService.getMonthlyReport(month);
        return ApiResult.success(report);
    }

    @Operation(summary = "导出工作量报表", description = "导出指定学期的工作量报表（Excel格式）")
    @RequirePermission("edu:workload:export")
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportWorkloadReport(
            @Parameter(description = "学期", required = true, example = "2025-1") @RequestParam String semester) {
        byte[] excelData = workloadService.exportWorkloadReport(semester);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", 
                "workload_report_" + semester + ".csv");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(excelData);
    }
}
