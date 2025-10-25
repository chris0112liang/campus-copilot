package com.smartcampus.club.service.impl;

import com.smartcampus.club.entity.ClubBudget;
import com.smartcampus.club.entity.ClubExpense;
import com.smartcampus.club.enums.ExpenseStatus;
import com.smartcampus.club.mapper.ClubBudgetMapper;
import com.smartcampus.club.mapper.ClubExpenseMapper;
import com.smartcampus.club.service.ClubFinanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.List;

/**
 * 社团经费服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团经费管理服务实现（TDD开发）
 */
@Service
@RequiredArgsConstructor
public class ClubFinanceServiceImpl implements ClubFinanceService {

    private final ClubBudgetMapper budgetMapper;
    private final ClubExpenseMapper expenseMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createBudget(ClubBudget budget) {
        // 参数校验
        validateBudgetForCreate(budget);

        // 检查是否重复创建
        ClubBudget existingBudget = budgetMapper.selectByClubIdAndYear(budget.getClubId(), budget.getYear());
        if (existingBudget != null) {
            throw new IllegalArgumentException("该年度预算已存在，无法重复创建");
        }

        // 初始化预算数据
        budget.setUsedBudget(BigDecimal.ZERO);
        budget.setRemainingBudget(budget.getTotalBudget());
        budget.setStatus(0); // 待审批

        return budgetMapper.insert(budget) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approveBudget(Long budgetId, boolean approved, String rejectReason) {
        ClubBudget budget = budgetMapper.selectById(budgetId);
        if (budget == null) {
            throw new IllegalArgumentException("预算不存在: " + budgetId);
        }

        if (approved) {
            // 审批通过
            budget.setStatus(1); // 已批准
            budget.setRejectReason(null);
        } else {
            // 审批不通过
            budget.setStatus(2); // 已拒绝
            budget.setRejectReason(rejectReason);
        }

        return budgetMapper.updateById(budget) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean applyExpense(ClubExpense expense) {
        // 参数校验
        validateExpenseForApply(expense);

        // 获取当前年度预算
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        ClubBudget budget = budgetMapper.selectByClubIdAndYear(expense.getClubId(), currentYear);

        if (budget == null) {
            throw new IllegalArgumentException("该社团尚未创建本年度预算");
        }

        if (budget.getStatus() != 1) {
            throw new IllegalArgumentException("预算未批准，无法提交报销申请");
        }

        // 检查是否超出预算
        if (budget.getRemainingBudget().compareTo(expense.getAmount()) < 0) {
            throw new IllegalArgumentException("报销金额超出剩余预算");
        }

        // 设置申请时间和状态
        expense.setApplyTime(LocalDateTime.now());
        expense.setStatus(ExpenseStatus.PENDING.getCode());

        return expenseMapper.insert(expense) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approveExpense(Long expenseId, boolean approved, String rejectReason) {
        ClubExpense expense = expenseMapper.selectById(expenseId);
        if (expense == null) {
            throw new IllegalArgumentException("报销记录不存在: " + expenseId);
        }

        expense.setApprovalTime(LocalDateTime.now());

        if (approved) {
            // 审批通过，更新预算
            int currentYear = Calendar.getInstance().get(Calendar.YEAR);
            ClubBudget budget = budgetMapper.selectByClubIdAndYear(expense.getClubId(), currentYear);

            if (budget != null) {
                budget.setUsedBudget(budget.getUsedBudget().add(expense.getAmount()));
                budget.setRemainingBudget(budget.getRemainingBudget().subtract(expense.getAmount()));
                budgetMapper.updateById(budget);
            }

            expense.setStatus(ExpenseStatus.APPROVED.getCode());
        } else {
            // 审批不通过
            expense.setStatus(ExpenseStatus.REJECTED.getCode());
            expense.setRejectReason(rejectReason);
        }

        return expenseMapper.updateById(expense) > 0;
    }

    @Override
    public ClubBudget getFinanceStatistics(Long clubId, Integer year) {
        return budgetMapper.selectByClubIdAndYear(clubId, year);
    }

    @Override
    public double getBudgetExecutionRate(Long clubId, Integer year) {
        ClubBudget budget = budgetMapper.selectByClubIdAndYear(clubId, year);
        if (budget == null || budget.getTotalBudget().compareTo(BigDecimal.ZERO) == 0) {
            return 0.0;
        }

        return budget.getUsedBudget().divide(budget.getTotalBudget(), 2, RoundingMode.HALF_UP).doubleValue();
    }

    @Override
    public List<ClubExpense> listExpenses(Long clubId) {
        return expenseMapper.selectByClubId(clubId);
    }

    /**
     * 校验预算创建参数
     *
     * @param budget 预算信息
     */
    private void validateBudgetForCreate(ClubBudget budget) {
        if (budget.getTotalBudget() == null || budget.getTotalBudget().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("总预算必须大于0");
        }
    }

    /**
     * 校验报销申请参数
     *
     * @param expense 报销信息
     */
    private void validateExpenseForApply(ClubExpense expense) {
        if (expense.getAmount() == null || expense.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("报销金额必须大于0");
        }
    }
}
