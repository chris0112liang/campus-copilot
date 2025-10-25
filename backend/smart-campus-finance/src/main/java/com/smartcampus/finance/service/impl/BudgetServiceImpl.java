package com.smartcampus.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.finance.entity.Budget;
import com.smartcampus.finance.mapper.BudgetMapper;
import com.smartcampus.finance.service.BudgetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 预算管理服务实现
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final BudgetMapper budgetMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Budget createBudget(Budget budget) {
        budget.setUsedAmount(BigDecimal.ZERO);
        budget.setRemainAmount(budget.getBudgetAmount());
        budget.setExecutionRate(BigDecimal.ZERO);
        budgetMapper.insert(budget);
        return budget;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateBudgetExecution(Long budgetId, BigDecimal usedAmount) {
        Budget budget = budgetMapper.selectById(budgetId);
        if (budget == null) return false;

        BigDecimal newUsed = budget.getUsedAmount().add(usedAmount);
        BigDecimal remain = budget.getBudgetAmount().subtract(newUsed);
        BigDecimal rate = newUsed.divide(budget.getBudgetAmount(), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));

        budget.setUsedAmount(newUsed);
        budget.setRemainAmount(remain);
        budget.setExecutionRate(rate);
        
        return budgetMapper.updateById(budget) > 0;
    }

    @Override
    public Page<Budget> getBudgetPage(Integer current, Integer size, String fiscalYear, Integer budgetType) {
        Page<Budget> page = new Page<>(current, size);
        LambdaQueryWrapper<Budget> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(fiscalYear != null, Budget::getFiscalYear, fiscalYear)
                .eq(budgetType != null, Budget::getBudgetType, budgetType);
        return budgetMapper.selectPage(page, wrapper);
    }

    @Override
    public BigDecimal getExecutionRate(Long budgetId) {
        Budget budget = budgetMapper.selectById(budgetId);
        return budget != null ? budget.getExecutionRate() : BigDecimal.ZERO;
    }

    @Override
    public boolean checkBudgetAlert(Long budgetId) {
        BigDecimal rate = getExecutionRate(budgetId);
        return rate.compareTo(BigDecimal.valueOf(80)) > 0;
    }
}
