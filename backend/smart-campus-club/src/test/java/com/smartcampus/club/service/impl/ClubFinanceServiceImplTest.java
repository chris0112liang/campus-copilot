package com.smartcampus.club.service.impl;

import com.smartcampus.club.entity.ClubBudget;
import com.smartcampus.club.entity.ClubExpense;
import com.smartcampus.club.enums.ExpenseStatus;
import com.smartcampus.club.mapper.ClubBudgetMapper;
import com.smartcampus.club.mapper.ClubExpenseMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

/**
 * 社团经费服务测试类 - TDD测试驱动开发
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团经费管理测试用例（先写测试，再写实现）
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("社团经费服务测试 - TDD")
class ClubFinanceServiceImplTest  {

    @Mock
    private ClubBudgetMapper budgetMapper;

    @Mock
    private ClubExpenseMapper expenseMapper;

    @InjectMocks
    private ClubFinanceServiceImpl financeService;

    private ClubBudget budget;
    private ClubExpense expense;

    @BeforeEach
    public void setUp() {
        budget = new ClubBudget();
        budget.setId(1L);
        budget.setClubId(1L);
        budget.setYear(2025);
        budget.setTotalBudget(new BigDecimal("10000.00"));
        budget.setUsedBudget(new BigDecimal("3000.00"));
        budget.setRemainingBudget(new BigDecimal("7000.00"));
        budget.setBudgetDescription("2025年度预算");
        budget.setStatus(0); // 待审批

        expense = new ClubExpense();
        expense.setId(1L);
        expense.setClubId(1L);
        expense.setActivityId(1L);
        expense.setExpenseType("活动经费");
        expense.setAmount(new BigDecimal("500.00"));
        expense.setDescription("活动物料采购");
        expense.setInvoiceUrls("http://example.com/invoice1.jpg");
        expense.setApplicantId(1001L);
        expense.setApplicantName("张三");
        expense.setStatus(ExpenseStatus.PENDING.getCode());
        expense.setApplyTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("创建年度预算 - 成功")
    void createBudget_Success() {
        // Given
        given(budgetMapper.selectByClubIdAndYear(1L, 2025)).willReturn(null);
        given(budgetMapper.insert(any(ClubBudget.class))).willReturn(1);

        // When
        boolean result = financeService.createBudget(budget);

        // Then
        assertThat(result).isTrue();
        assertThat(budget.getStatus()).isEqualTo(0); // 待审批
        assertThat(budget.getUsedBudget()).isEqualTo(BigDecimal.ZERO);
        assertThat(budget.getRemainingBudget()).isEqualTo(budget.getTotalBudget());
        verify(budgetMapper).insert(budget);
    }

    @Test
    @DisplayName("创建年度预算 - 重复年度")
    void createBudget_DuplicateYear() {
        // Given
        ClubBudget existingBudget = new ClubBudget();
        existingBudget.setYear(2025);
        given(budgetMapper.selectByClubIdAndYear(1L, 2025)).willReturn(existingBudget);

        // When & Then
        assertThatThrownBy(() -> financeService.createBudget(budget))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("该年度预算已存在");
    }

    @Test
    @DisplayName("创建年度预算 - 总预算为负数")
    void createBudget_NegativeBudget() {
        // Given
        budget.setTotalBudget(new BigDecimal("-1000.00"));

        // When & Then
        assertThatThrownBy(() -> financeService.createBudget(budget))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("总预算必须大于0");
    }

    @Test
    @DisplayName("审批预算 - 通过")
    void approveBudget_Approved() {
        // Given
        budget.setStatus(0); // 待审批
        given(budgetMapper.selectById(1L)).willReturn(budget);
        given(budgetMapper.updateById(any(ClubBudget.class))).willReturn(1);

        // When
        boolean result = financeService.approveBudget(1L, true, null);

        // Then
        assertThat(result).isTrue();
        assertThat(budget.getStatus()).isEqualTo(1); // 已批准
        assertThat(budget.getRejectReason()).isNull();
        verify(budgetMapper).updateById(budget);
    }

    @Test
    @DisplayName("审批预算 - 拒绝")
    void approveBudget_Rejected() {
        // Given
        budget.setStatus(0); // 待审批
        given(budgetMapper.selectById(1L)).willReturn(budget);
        given(budgetMapper.updateById(any(ClubBudget.class))).willReturn(1);

        // When
        boolean result = financeService.approveBudget(1L, false, "预算金额过高");

        // Then
        assertThat(result).isTrue();
        assertThat(budget.getStatus()).isEqualTo(2); // 已拒绝
        assertThat(budget.getRejectReason()).isEqualTo("预算金额过高");
        verify(budgetMapper).updateById(budget);
    }

    @Test
    @DisplayName("审批预算 - 预算不存在")
    void approveBudget_NotFound() {
        // Given
        given(budgetMapper.selectById(1L)).willReturn(null);

        // When & Then
        assertThatThrownBy(() -> financeService.approveBudget(1L, true, null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("预算不存在");
    }

    @Test
    @DisplayName("提交报销申请 - 成功")
    void applyExpense_Success() {
        // Given
        budget.setStatus(1); // 已批准
        budget.setRemainingBudget(new BigDecimal("7000.00"));
        given(budgetMapper.selectByClubIdAndYear(1L, 2025)).willReturn(budget);
        given(expenseMapper.insert(any(ClubExpense.class))).willReturn(1);

        // When
        boolean result = financeService.applyExpense(expense);

        // Then
        assertThat(result).isTrue();
        assertThat(expense.getStatus()).isEqualTo(ExpenseStatus.PENDING.getCode());
        assertThat(expense.getApplyTime()).isNotNull();
        verify(expenseMapper).insert(expense);
    }

    @Test
    @DisplayName("提交报销申请 - 超出预算")
    void applyExpense_ExceedsBudget() {
        // Given
        budget.setStatus(1);
        budget.setRemainingBudget(new BigDecimal("100.00"));
        expense.setAmount(new BigDecimal("500.00")); // 超出剩余预算
        given(budgetMapper.selectByClubIdAndYear(1L, 2025)).willReturn(budget);

        // When & Then
        assertThatThrownBy(() -> financeService.applyExpense(expense))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("报销金额超出剩余预算");
    }

    @Test
    @DisplayName("提交报销申请 - 预算未批准")
    void applyExpense_BudgetNotApproved() {
        // Given
        budget.setStatus(0); // 待审批
        given(budgetMapper.selectByClubIdAndYear(1L, 2025)).willReturn(budget);

        // When & Then
        assertThatThrownBy(() -> financeService.applyExpense(expense))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("预算未批准");
    }

    @Test
    @DisplayName("审批报销 - 通过")
    void approveExpense_Approved() {
        // Given
        expense.setStatus(ExpenseStatus.PENDING.getCode());
        budget.setStatus(1);
        budget.setUsedBudget(new BigDecimal("3000.00"));
        budget.setRemainingBudget(new BigDecimal("7000.00"));

        given(expenseMapper.selectById(1L)).willReturn(expense);
        given(budgetMapper.selectByClubIdAndYear(1L, 2025)).willReturn(budget);
        given(expenseMapper.updateById(any(ClubExpense.class))).willReturn(1);
        given(budgetMapper.updateById(any(ClubBudget.class))).willReturn(1);

        // When
        boolean result = financeService.approveExpense(1L, true, null);

        // Then
        assertThat(result).isTrue();
        assertThat(expense.getStatus()).isEqualTo(ExpenseStatus.APPROVED.getCode());
        assertThat(expense.getApprovalTime()).isNotNull();
        assertThat(budget.getUsedBudget()).isEqualByComparingTo(new BigDecimal("3500.00"));
        assertThat(budget.getRemainingBudget()).isEqualByComparingTo(new BigDecimal("6500.00"));
        verify(expenseMapper).updateById(expense);
        verify(budgetMapper).updateById(budget);
    }

    @Test
    @DisplayName("审批报销 - 拒绝")
    void approveExpense_Rejected() {
        // Given
        expense.setStatus(ExpenseStatus.PENDING.getCode());
        given(expenseMapper.selectById(1L)).willReturn(expense);
        given(expenseMapper.updateById(any(ClubExpense.class))).willReturn(1);

        // When
        boolean result = financeService.approveExpense(1L, false, "发票不清晰");

        // Then
        assertThat(result).isTrue();
        assertThat(expense.getStatus()).isEqualTo(ExpenseStatus.REJECTED.getCode());
        assertThat(expense.getRejectReason()).isEqualTo("发票不清晰");
        assertThat(expense.getApprovalTime()).isNotNull();
        verify(expenseMapper).updateById(expense);
    }

    @Test
    @DisplayName("查询社团经费统计")
    void getFinanceStatistics_Success() {
        // Given
        given(budgetMapper.selectByClubIdAndYear(1L, 2025)).willReturn(budget);

        // When
        ClubBudget result = financeService.getFinanceStatistics(1L, 2025);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalBudget()).isEqualByComparingTo(new BigDecimal("10000.00"));
        assertThat(result.getUsedBudget()).isEqualByComparingTo(new BigDecimal("3000.00"));
        assertThat(result.getRemainingBudget()).isEqualByComparingTo(new BigDecimal("7000.00"));
    }

    @Test
    @DisplayName("查询预算执行率")
    void getBudgetExecutionRate_Success() {
        // Given
        given(budgetMapper.selectByClubIdAndYear(1L, 2025)).willReturn(budget);

        // When
        double rate = financeService.getBudgetExecutionRate(1L, 2025);

        // Then
        assertThat(rate).isEqualTo(0.3); // 3000/10000 = 0.3
    }

    @Test
    @DisplayName("查询社团报销记录")
    void listExpenses_Success() {
        // Given
        given(expenseMapper.selectByClubId(1L)).willReturn(Arrays.asList(expense));

        // When
        List<ClubExpense> result = financeService.listExpenses(1L);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getClubId()).isEqualTo(1L);
    }
}
