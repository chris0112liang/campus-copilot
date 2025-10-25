package com.smartcampus.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.finance.entity.StudentFee;
import com.smartcampus.finance.mapper.StudentFeeMapper;
import com.smartcampus.finance.service.DebtRestrictionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 欠费限制服务实现类
 * TDD开发 - 实现使测试通过
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DebtRestrictionServiceImpl implements DebtRestrictionService {

    private final StudentFeeMapper studentFeeMapper;

    /**
     * 欠费严重程度阈值（天数）
     */
    private static final long SERIOUS_OVERDUE_DAYS = 60;

    @Override
    public boolean hasUnpaidFees(Long studentId) {
        List<StudentFee> fees = studentFeeMapper.selectList(
                new LambdaQueryWrapper<StudentFee>()
                        .eq(StudentFee::getStudentId, studentId)
                        .lt(StudentFee::getPaymentStatus, 2) // 未缴清
        );
        
        return !fees.isEmpty() && fees.stream()
                .anyMatch(f -> f.getUnpaidAmount() != null 
                        && f.getUnpaidAmount().compareTo(BigDecimal.ZERO) > 0);
    }

    @Override
    public boolean canSelectCourse(Long studentId) {
        List<StudentFee> overdueFees = getOverdueFees(studentId);
        
        // 如果有超期未缴费的账单，不能选课
        return overdueFees.isEmpty();
    }

    @Override
    public void validateCourseSelectionPermission(Long studentId) {
        if (!canSelectCourse(studentId)) {
            List<StudentFee> overdueFees = getOverdueFees(studentId);
            BigDecimal totalUnpaid = overdueFees.stream()
                    .map(StudentFee::getUnpaidAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            String message = String.format(
                    "您有欠费未缴纳，无法进行选课操作。欠费总额：%.2f元，请尽快缴纳学费。",
                    totalUnpaid
            );
            
            log.warn("学生 {} 尝试选课但有欠费，欠费总额: {}", studentId, totalUnpaid);
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, message);
        }
    }

    @Override
    public boolean canTakeExam(Long studentId) {
        List<StudentFee> overdueFees = getOverdueFees(studentId);
        
        // 检查是否有严重超期的欠费（超过60天）
        boolean hasSeriousOverdue = overdueFees.stream()
                .anyMatch(fee -> {
                    if (fee.getDueDate() == null) {
                        return false;
                    }
                    long overdueDays = ChronoUnit.DAYS.between(fee.getDueDate(), LocalDate.now());
                    return overdueDays > SERIOUS_OVERDUE_DAYS;
                });
        
        return !hasSeriousOverdue;
    }

    @Override
    public boolean canGraduate(Long studentId) {
        // 毕业要求：必须无任何欠费
        return !hasUnpaidFees(studentId);
    }

    @Override
    public BigDecimal getTotalUnpaidAmount(Long studentId) {
        List<StudentFee> fees = studentFeeMapper.selectList(
                new LambdaQueryWrapper<StudentFee>()
                        .eq(StudentFee::getStudentId, studentId)
        );
        
        return fees.stream()
                .map(fee -> fee.getUnpaidAmount() != null ? fee.getUnpaidAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public List<StudentFee> getUnpaidFeeDetails(Long studentId) {
        return studentFeeMapper.selectList(
                new LambdaQueryWrapper<StudentFee>()
                        .eq(StudentFee::getStudentId, studentId)
                        .lt(StudentFee::getPaymentStatus, 2) // 未缴清
                        .orderByDesc(StudentFee::getDueDate)
        );
    }

    @Override
    public List<StudentFee> getOverdueFees(Long studentId) {
        List<StudentFee> unpaidFees = getUnpaidFeeDetails(studentId);
        LocalDate today = LocalDate.now();
        
        return unpaidFees.stream()
                .filter(fee -> fee.getDueDate() != null && fee.getDueDate().isBefore(today))
                .collect(Collectors.toList());
    }

    @Override
    public Map<Long, Boolean> batchCheckDebtStatus(List<Long> studentIds) {
        Map<Long, Boolean> debtStatusMap = new HashMap<>();
        
        for (Long studentId : studentIds) {
            boolean hasDebt = hasUnpaidFees(studentId);
            debtStatusMap.put(studentId, hasDebt);
        }
        
        return debtStatusMap;
    }
}
