package com.smartcampus.club.service;

import com.smartcampus.club.entity.ClubBudget;
import com.smartcampus.club.entity.ClubExpense;

import java.util.List;

/**
 * 社团经费服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团经费管理服务（预算管理/报销管理）
 */
public interface ClubFinanceService {

    /**
     * 创建年度预算
     *
     * @param budget 预算信息
     * @return 是否成功
     */
    boolean createBudget(ClubBudget budget);

    /**
     * 审批预算
     *
     * @param budgetId     预算ID
     * @param approved     是否通过
     * @param rejectReason 拒绝原因（不通过时必填）
     * @return 是否成功
     */
    boolean approveBudget(Long budgetId, boolean approved, String rejectReason);

    /**
     * 提交报销申请
     *
     * @param expense 报销信息
     * @return 是否成功
     */
    boolean applyExpense(ClubExpense expense);

    /**
     * 审批报销
     *
     * @param expenseId    报销ID
     * @param approved     是否通过
     * @param rejectReason 拒绝原因（不通过时必填）
     * @return 是否成功
     */
    boolean approveExpense(Long expenseId, boolean approved, String rejectReason);

    /**
     * 查询社团经费统计
     *
     * @param clubId 社团ID
     * @param year   年度
     * @return 预算信息
     */
    ClubBudget getFinanceStatistics(Long clubId, Integer year);

    /**
     * 查询预算执行率
     *
     * @param clubId 社团ID
     * @param year   年度
     * @return 执行率（0-1之间）
     */
    double getBudgetExecutionRate(Long clubId, Integer year);

    /**
     * 查询社团报销记录
     *
     * @param clubId 社团ID
     * @return 报销记录列表
     */
    List<ClubExpense> listExpenses(Long clubId);
}
