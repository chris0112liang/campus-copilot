package com.smartcampus.finance.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.finance.entity.Budget;

import java.math.BigDecimal;

/**
 * 预算管理服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface BudgetService {

    /**
     * 创建预算
     */
    Budget createBudget(Budget budget);

    /**
     * 更新预算执行情况
     */
    boolean updateBudgetExecution(Long budgetId, BigDecimal usedAmount);

    /**
     * 查询预算列表
     */
    Page<Budget> getBudgetPage(Integer current, Integer size, String fiscalYear, Integer budgetType);

    /**
     * 查询预算执行进度
     */
    BigDecimal getExecutionRate(Long budgetId);

    /**
     * 预算预警检查（使用率>80%）
     */
    boolean checkBudgetAlert(Long budgetId);
}
