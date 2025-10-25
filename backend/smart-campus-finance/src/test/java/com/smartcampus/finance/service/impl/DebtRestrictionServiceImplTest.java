package com.smartcampus.finance.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.finance.BaseTest;
import com.smartcampus.finance.entity.StudentFee;
import com.smartcampus.finance.mapper.StudentFeeMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 欠费限制服务测试类
 * TDD开发 - 测试优先
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("欠费限制服务测试")
class DebtRestrictionServiceImplTest extends BaseTest {

    @InjectMocks
    private DebtRestrictionServiceImpl debtRestrictionService;

    @Mock
    private StudentFeeMapper studentFeeMapper;

    @Test
    @DisplayName("检查学生是否有欠费-无欠费")
    void testCheckStudentDebt_NoDebt() {
        // Given
        Long studentId = 1001L;
        StudentFee fee = new StudentFee();
        fee.setStudentId(studentId);
        fee.setPaymentStatus(2); // 已缴清
        fee.setUnpaidAmount(BigDecimal.ZERO);
        
        when(studentFeeMapper.selectList(any())).thenReturn(Arrays.asList(fee));

        // When
        boolean hasDebt = debtRestrictionService.hasUnpaidFees(studentId);

        // Then
        assertThat(hasDebt).isFalse();
    }

    @Test
    @DisplayName("检查学生是否有欠费-有欠费")
    void testCheckStudentDebt_HasDebt() {
        // Given
        Long studentId = 1002L;
        StudentFee fee = new StudentFee();
        fee.setStudentId(studentId);
        fee.setPaymentStatus(0); // 未缴费
        fee.setUnpaidAmount(new BigDecimal("5000.00"));
        
        when(studentFeeMapper.selectList(any())).thenReturn(Arrays.asList(fee));

        // When
        boolean hasDebt = debtRestrictionService.hasUnpaidFees(studentId);

        // Then
        assertThat(hasDebt).isTrue();
    }

    @Test
    @DisplayName("检查学生是否可以选课-无欠费-允许选课")
    void testCheckCourseSelectionPermission_NoDebt_Allowed() {
        // Given
        Long studentId = 1001L;
        StudentFee fee = new StudentFee();
        fee.setPaymentStatus(2);
        fee.setUnpaidAmount(BigDecimal.ZERO);
        
        when(studentFeeMapper.selectList(any())).thenReturn(Arrays.asList(fee));

        // When
        boolean canSelect = debtRestrictionService.canSelectCourse(studentId);

        // Then
        assertThat(canSelect).isTrue();
    }

    @Test
    @DisplayName("检查学生是否可以选课-有欠费-禁止选课")
    void testCheckCourseSelectionPermission_HasDebt_Denied() {
        // Given
        Long studentId = 1002L;
        StudentFee fee = new StudentFee();
        fee.setPaymentStatus(0);
        fee.setUnpaidAmount(new BigDecimal("5000.00"));
        fee.setDueDate(LocalDate.now().minusDays(30)); // 已超过缴费截止日期
        
        when(studentFeeMapper.selectList(any())).thenReturn(Arrays.asList(fee));

        // When
        boolean canSelect = debtRestrictionService.canSelectCourse(studentId);

        // Then
        assertThat(canSelect).isFalse();
    }

    @Test
    @DisplayName("检查学生是否可以选课-欠费但未超期-允许选课")
    void testCheckCourseSelectionPermission_HasDebtButNotOverdue_Allowed() {
        // Given
        Long studentId = 1003L;
        StudentFee fee = new StudentFee();
        fee.setPaymentStatus(1); // 部分缴费
        fee.setUnpaidAmount(new BigDecimal("2000.00"));
        fee.setDueDate(LocalDate.now().plusDays(30)); // 还未超过缴费截止日期
        
        when(studentFeeMapper.selectList(any())).thenReturn(Arrays.asList(fee));

        // When
        boolean canSelect = debtRestrictionService.canSelectCourse(studentId);

        // Then
        assertThat(canSelect).isTrue(); // 未超期允许选课
    }

    @Test
    @DisplayName("验证选课权限-无欠费-成功")
    void testValidateCourseSelectionPermission_NoDebt_Success() {
        // Given
        Long studentId = 1001L;
        StudentFee fee = new StudentFee();
        fee.setPaymentStatus(2);
        fee.setUnpaidAmount(BigDecimal.ZERO);
        
        when(studentFeeMapper.selectList(any())).thenReturn(Arrays.asList(fee));

        // When & Then: 不应抛出异常
        debtRestrictionService.validateCourseSelectionPermission(studentId);
    }

    @Test
    @DisplayName("验证选课权限-有欠费-抛出异常")
    void testValidateCourseSelectionPermission_HasDebt_ThrowException() {
        // Given
        Long studentId = 1002L;
        StudentFee fee = new StudentFee();
        fee.setStudentId(studentId);
        fee.setStudentName("张三");
        fee.setPaymentStatus(0);
        fee.setUnpaidAmount(new BigDecimal("5000.00"));
        fee.setDueDate(LocalDate.now().minusDays(30));
        
        when(studentFeeMapper.selectList(any())).thenReturn(Arrays.asList(fee));

        // When & Then
        assertThatThrownBy(() -> debtRestrictionService.validateCourseSelectionPermission(studentId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("您有欠费未缴纳，无法进行选课操作");
    }

    @Test
    @DisplayName("获取学生欠费总额")
    void testGetTotalUnpaidAmount() {
        // Given
        Long studentId = 1004L;
        StudentFee fee1 = new StudentFee();
        fee1.setUnpaidAmount(new BigDecimal("3000.00"));
        
        StudentFee fee2 = new StudentFee();
        fee2.setUnpaidAmount(new BigDecimal("2000.00"));
        
        when(studentFeeMapper.selectList(any())).thenReturn(Arrays.asList(fee1, fee2));

        // When
        BigDecimal totalUnpaid = debtRestrictionService.getTotalUnpaidAmount(studentId);

        // Then
        assertThat(totalUnpaid).isEqualByComparingTo(new BigDecimal("5000.00"));
    }

    @Test
    @DisplayName("获取学生欠费明细")
    void testGetUnpaidFeeDetails() {
        // Given
        Long studentId = 1005L;
        StudentFee fee1 = new StudentFee();
        fee1.setPaymentStatus(0);
        fee1.setUnpaidAmount(new BigDecimal("3000.00"));
        
        StudentFee fee2 = new StudentFee();
        fee2.setPaymentStatus(1);
        fee2.setUnpaidAmount(new BigDecimal("2000.00"));
        
        // Mock只返回未缴清的记录（paymentStatus < 2）
        when(studentFeeMapper.selectList(any())).thenReturn(Arrays.asList(fee1, fee2));

        // When
        List<StudentFee> unpaidFees = debtRestrictionService.getUnpaidFeeDetails(studentId);

        // Then
        assertThat(unpaidFees).hasSize(2); // 只返回未缴清的
        assertThat(unpaidFees).allMatch(f -> f.getPaymentStatus() < 2);
    }

    @Test
    @DisplayName("获取超期未缴费的账单")
    void testGetOverdueFees() {
        // Given
        Long studentId = 1006L;
        StudentFee fee1 = new StudentFee();
        fee1.setPaymentStatus(0);
        fee1.setUnpaidAmount(new BigDecimal("3000.00"));
        fee1.setDueDate(LocalDate.now().minusDays(10)); // 超期
        
        StudentFee fee2 = new StudentFee();
        fee2.setPaymentStatus(1);
        fee2.setUnpaidAmount(new BigDecimal("2000.00"));
        fee2.setDueDate(LocalDate.now().plusDays(10)); // 未超期
        
        when(studentFeeMapper.selectList(any())).thenReturn(Arrays.asList(fee1, fee2));

        // When
        List<StudentFee> overdueFees = debtRestrictionService.getOverdueFees(studentId);

        // Then
        assertThat(overdueFees).hasSize(1);
        assertThat(overdueFees.get(0).getDueDate()).isBefore(LocalDate.now());
    }

    @Test
    @DisplayName("检查学生是否可以参加考试-无欠费-允许")
    void testCheckExamPermission_NoDebt_Allowed() {
        // Given
        Long studentId = 1007L;
        StudentFee fee = new StudentFee();
        fee.setPaymentStatus(2);
        fee.setUnpaidAmount(BigDecimal.ZERO);
        
        when(studentFeeMapper.selectList(any())).thenReturn(Arrays.asList(fee));

        // When
        boolean canExam = debtRestrictionService.canTakeExam(studentId);

        // Then
        assertThat(canExam).isTrue();
    }

    @Test
    @DisplayName("检查学生是否可以参加考试-有严重欠费-禁止")
    void testCheckExamPermission_SeriousDebt_Denied() {
        // Given
        Long studentId = 1008L;
        StudentFee fee = new StudentFee();
        fee.setPaymentStatus(0);
        fee.setUnpaidAmount(new BigDecimal("10000.00")); // 严重欠费
        fee.setDueDate(LocalDate.now().minusDays(61)); // 超期61天（>60天阈值）
        
        when(studentFeeMapper.selectList(any())).thenReturn(Arrays.asList(fee));

        // When
        boolean canExam = debtRestrictionService.canTakeExam(studentId);

        // Then
        assertThat(canExam).isFalse();
    }

    @Test
    @DisplayName("检查学生是否可以毕业-无欠费-允许")
    void testCheckGraduationPermission_NoDebt_Allowed() {
        // Given
        Long studentId = 1009L;
        StudentFee fee = new StudentFee();
        fee.setPaymentStatus(2);
        fee.setUnpaidAmount(BigDecimal.ZERO);
        
        when(studentFeeMapper.selectList(any())).thenReturn(Arrays.asList(fee));

        // When
        boolean canGraduate = debtRestrictionService.canGraduate(studentId);

        // Then
        assertThat(canGraduate).isTrue();
    }

    @Test
    @DisplayName("检查学生是否可以毕业-有任何欠费-禁止")
    void testCheckGraduationPermission_AnyDebt_Denied() {
        // Given
        Long studentId = 1010L;
        StudentFee fee = new StudentFee();
        fee.setPaymentStatus(1);
        fee.setUnpaidAmount(new BigDecimal("100.00")); // 即使只有100元欠费
        
        when(studentFeeMapper.selectList(any())).thenReturn(Arrays.asList(fee));

        // When
        boolean canGraduate = debtRestrictionService.canGraduate(studentId);

        // Then
        assertThat(canGraduate).isFalse(); // 毕业要求必须无任何欠费
    }

    @Test
    @DisplayName("批量检查学生欠费状态")
    void testBatchCheckDebtStatus() {
        // Given
        List<Long> studentIds = Arrays.asList(1001L, 1002L, 1003L);
        
        StudentFee fee1 = new StudentFee();
        fee1.setStudentId(1001L);
        fee1.setPaymentStatus(2);
        fee1.setUnpaidAmount(BigDecimal.ZERO);
        
        StudentFee fee2 = new StudentFee();
        fee2.setStudentId(1002L);
        fee2.setPaymentStatus(0);
        fee2.setUnpaidAmount(new BigDecimal("5000.00"));
        
        StudentFee fee3 = new StudentFee();
        fee3.setStudentId(1003L);
        fee3.setPaymentStatus(1);
        fee3.setUnpaidAmount(new BigDecimal("2000.00"));
        
        // Mock需要根据不同的studentId返回不同的结果
        when(studentFeeMapper.selectList(any()))
            .thenReturn(Arrays.asList())           // 第1次调用：studentId=1001，返回空（已缴清，过滤掉）
            .thenReturn(Arrays.asList(fee2))      // 第2次调用：studentId=1002，返回fee2
            .thenReturn(Arrays.asList(fee3));     // 第3次调用：studentId=1003，返回fee3

        // When
        var debtStatusMap = debtRestrictionService.batchCheckDebtStatus(studentIds);

        // Then
        assertThat(debtStatusMap).hasSize(3);
        assertThat(debtStatusMap.get(1001L)).isFalse(); // 无欠费
        assertThat(debtStatusMap.get(1002L)).isTrue();  // 有欠费
        assertThat(debtStatusMap.get(1003L)).isTrue();  // 有欠费
    }
}
