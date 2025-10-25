package com.smartcampus.hr.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.hr.dto.SalaryAdjustmentDTO;
import com.smartcampus.hr.dto.SalaryDTO;
import com.smartcampus.hr.entity.Salary;
import com.smartcampus.hr.service.SalaryService;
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

import java.util.List;

/**
 * 薪资控制器
 *
 * @author BaSui
 * @date 2025-10-17
 */
@RestController
@RequestMapping("/api/hr/salaries")
@RequiredArgsConstructor
@Tag(name = "薪资管理", description = "工资条生成、发放、调薪审批")
public class SalaryController {

    private final SalaryService salaryService;

    @PostMapping("/generate")
    @Operation(summary = "生成工资条")
    public ApiResult<Long> generateSalary(@Valid @RequestBody SalaryDTO dto) {
        return ApiResult.success(salaryService.generateSalary(dto));
    }

    @PostMapping("/batch-generate")
    @Operation(summary = "批量生成工资条")
    public ApiResult<List<Long>> batchGenerateSalary(
            @RequestParam Integer year,
            @RequestParam Integer month) {
        return ApiResult.success(salaryService.batchGenerateSalary(year, month));
    }

    @PutMapping("/{id}/pay")
    @Operation(summary = "发放工资")
    public ApiResult<Void> paySalary(@PathVariable Long id) {
        salaryService.paySalary(id);
        return ApiResult.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询工资条详情")
    public ApiResult<Salary> getSalaryById(@PathVariable Long id) {
        return ApiResult.success(salaryService.getSalaryById(id));
    }

    @GetMapping("/employee/{id}")
    @Operation(summary = "查询员工工资历史")
    public ApiResult<List<Salary>> getEmployeeSalaryHistory(@PathVariable Long id) {
        return ApiResult.success(salaryService.getEmployeeSalaryHistory(id));
    }

    @PostMapping("/adjustments")
    @Operation(summary = "薪资调整申请")
    public ApiResult<Long> applyAdjustment(@Valid @RequestBody SalaryAdjustmentDTO dto) {
        return ApiResult.success(salaryService.applyAdjustment(dto));
    }

    @PutMapping("/adjustments/{id}/approve")
    @Operation(summary = "薪资调整审批")
    public ApiResult<Void> approveAdjustment(
            @PathVariable Long id,
            @RequestParam boolean approved,
            @RequestParam(required = false) String comments) {
        salaryService.approveAdjustment(id, approved, comments);
        return ApiResult.success();
    }

    @GetMapping("/statistics")
    @Operation(summary = "薪资统计", description = "统计指定年份/月份的薪资情况")
    public ApiResult<com.smartcampus.hr.vo.SalaryStatisticsVO> getStatistics(
            @RequestParam Integer year,
            @RequestParam(required = false) Integer month) {
        com.smartcampus.hr.vo.SalaryStatisticsVO statistics = salaryService.getStatistics(year, month);
        return ApiResult.success(statistics);
    }
}
