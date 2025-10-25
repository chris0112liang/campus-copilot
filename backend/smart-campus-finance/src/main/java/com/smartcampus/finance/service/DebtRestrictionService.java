package com.smartcampus.finance.service;

import com.smartcampus.finance.entity.StudentFee;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 欠费限制服务接口
 * 用于限制欠费学生的选课、考试、毕业等操作
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface DebtRestrictionService {

    /**
     * 检查学生是否有未缴费用
     *
     * @param studentId 学生ID
     * @return true-有欠费, false-无欠费
     */
    boolean hasUnpaidFees(Long studentId);

    /**
     * 检查学生是否可以选课
     * 规则：超期未缴费的学生不能选课
     *
     * @param studentId 学生ID
     * @return true-可以选课, false-不能选课
     */
    boolean canSelectCourse(Long studentId);

    /**
     * 验证选课权限（有欠费时抛出异常）
     *
     * @param studentId 学生ID
     * @throws com.smartcampus.common.core.exception.BusinessException 有欠费时抛出
     */
    void validateCourseSelectionPermission(Long studentId);

    /**
     * 检查学生是否可以参加考试
     * 规则：超期60天以上的严重欠费不能参加考试
     *
     * @param studentId 学生ID
     * @return true-可以考试, false-不能考试
     */
    boolean canTakeExam(Long studentId);

    /**
     * 检查学生是否可以毕业
     * 规则：必须无任何欠费才能毕业
     *
     * @param studentId 学生ID
     * @return true-可以毕业, false-不能毕业
     */
    boolean canGraduate(Long studentId);

    /**
     * 获取学生欠费总额
     *
     * @param studentId 学生ID
     * @return 欠费总额
     */
    BigDecimal getTotalUnpaidAmount(Long studentId);

    /**
     * 获取学生欠费明细
     *
     * @param studentId 学生ID
     * @return 欠费账单列表
     */
    List<StudentFee> getUnpaidFeeDetails(Long studentId);

    /**
     * 获取超期未缴费的账单
     *
     * @param studentId 学生ID
     * @return 超期账单列表
     */
    List<StudentFee> getOverdueFees(Long studentId);

    /**
     * 批量检查学生欠费状态
     *
     * @param studentIds 学生ID列表
     * @return Map<学生ID, 是否有欠费>
     */
    Map<Long, Boolean> batchCheckDebtStatus(List<Long> studentIds);
}
