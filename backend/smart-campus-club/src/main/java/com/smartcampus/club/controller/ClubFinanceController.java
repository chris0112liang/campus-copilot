package com.smartcampus.club.controller;

import com.smartcampus.club.dto.BudgetApprovalDTO;
import com.smartcampus.club.dto.BudgetCreateDTO;
import com.smartcampus.club.dto.ExpenseApplyDTO;
import com.smartcampus.club.entity.ClubBudget;
import com.smartcampus.club.entity.ClubExpense;
import com.smartcampus.club.service.ClubFinanceService;
import com.smartcampus.common.model.dto.response.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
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
 * 社团经费管理控制器
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团经费管理API（预算管理/报销管理）
 */
@RestController
@RequestMapping("/api/club-finance")
@RequiredArgsConstructor
@Tag(name = "社团经费管理", description = "社团预算、报销等相关接口")
public class ClubFinanceController {

    private final ClubFinanceService financeService;

    @PostMapping("/budget")
    @PreAuthorize("hasAuthority('finance:budget:create')")
    @Operation(summary = "创建年度预算", description = "社团创建年度预算")
    public ApiResult<Boolean> createBudget(@Valid @RequestBody BudgetCreateDTO dto) {
        ClubBudget budget = new ClubBudget();
        BeanUtils.copyProperties(dto, budget);
        boolean result = financeService.createBudget(budget);
        return ApiResult.success(result);
    }

    @PutMapping("/budget/{id}/approve")
    @PreAuthorize("hasAuthority('finance:budget:approve')")
    @Operation(summary = "审批预算", description = "管理员审批社团预算")
    public ApiResult<Boolean> approveBudget(
            @Parameter(description = "预算ID") @PathVariable Long id,
            @Valid @RequestBody BudgetApprovalDTO dto) {
        boolean result = financeService.approveBudget(id, dto.getApproved(), dto.getRejectReason());
        return ApiResult.success(result);
    }

    @PostMapping("/expense")
    @PreAuthorize("hasAuthority('finance:expense:create')")
    @Operation(summary = "提交报销申请", description = "社团提交报销申请")
    public ApiResult<Boolean> applyExpense(@Valid @RequestBody ExpenseApplyDTO dto) {
        ClubExpense expense = new ClubExpense();
        BeanUtils.copyProperties(dto, expense);
        boolean result = financeService.applyExpense(expense);
        return ApiResult.success(result);
    }

    @PutMapping("/expense/{id}/approve")
    @PreAuthorize("hasAuthority('finance:expense:approve')")
    @Operation(summary = "审批报销", description = "管理员审批报销申请")
    public ApiResult<Boolean> approveExpense(
            @Parameter(description = "报销ID") @PathVariable Long id,
            @Valid @RequestBody BudgetApprovalDTO dto) {
        boolean result = financeService.approveExpense(id, dto.getApproved(), dto.getRejectReason());
        return ApiResult.success(result);
    }

    @GetMapping("/statistics/{clubId}")
    @PreAuthorize("hasAuthority('finance:query')")
    @Operation(summary = "查询经费统计", description = "查询社团经费使用统计")
    public ApiResult<ClubBudget> getFinanceStatistics(
            @Parameter(description = "社团ID") @PathVariable Long clubId,
            @Parameter(description = "年度") @RequestParam Integer year) {
        ClubBudget result = financeService.getFinanceStatistics(clubId, year);
        return ApiResult.success(result);
    }

    @GetMapping("/expenses")
    @PreAuthorize("hasAuthority('finance:query')")
    @Operation(summary = "查询报销记录", description = "查询社团的报销记录列表")
    public ApiResult<List<ClubExpense>> listExpenses(
            @Parameter(description = "社团ID") @RequestParam Long clubId) {
        List<ClubExpense> result = financeService.listExpenses(clubId);
        return ApiResult.success(result);
    }
}
