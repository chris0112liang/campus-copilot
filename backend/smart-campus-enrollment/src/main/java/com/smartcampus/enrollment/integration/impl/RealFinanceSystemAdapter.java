package com.smartcampus.enrollment.integration.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.enrollment.integration.FinanceSystemAdapter;
import com.smartcampus.finance.entity.StudentFee;
import com.smartcampus.finance.mapper.StudentFeeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 财务系统适配器真实实现
 * <p>
 * 集成smart-campus-finance模块，检查学生真实欠费情况。
 * 通过配置 enrollment.integration.finance.use-real=true 启用。
 * </p>
 *
 * @author BaSui
 * @date 2025-10-23
 * @description TDD开发 - 财务系统适配器真实实现
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "enrollment.integration.finance.use-real", havingValue = "true")
public class RealFinanceSystemAdapter implements FinanceSystemAdapter {

    private final StudentFeeMapper studentFeeMapper;

    @Override
    public DebtCheckResult checkDebt(Long studentId) {
        log.info("【真实实现】检查学生欠费情况: studentId={}", studentId);

        try {
            // 1. 查询学生所有未缴清的账单
            List<StudentFee> unpaidFees = studentFeeMapper.selectList(
                    new LambdaQueryWrapper<StudentFee>()
                            .eq(StudentFee::getStudentId, studentId)
                            .ne(StudentFee::getPaymentStatus, 2) // 2-已缴清
                            .eq(StudentFee::getDeleted, 0)
            );

            if (unpaidFees == null || unpaidFees.isEmpty()) {
                log.info("未查到欠费记录: studentId={}", studentId);
                return DebtCheckResult.noDebt();
            }

            // 2. 计算总欠费金额
            BigDecimal totalDebt = unpaidFees.stream()
                    .map(fee -> fee.getUnpaidAmount() != null ? fee.getUnpaidAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (totalDebt.compareTo(BigDecimal.ZERO) <= 0) {
                log.info("欠费金额为0: studentId={}", studentId);
                return DebtCheckResult.noDebt();
            }

            // 3. 构建欠费详情
            String debtDetails = unpaidFees.stream()
                    .map(fee -> String.format("%s学年第%d学期：欠费%.2f元（账单号：%s）",
                            fee.getAcademicYear(),
                            fee.getSemester(),
                            fee.getUnpaidAmount(),
                            fee.getBillNo()))
                    .collect(Collectors.joining("；"));

            log.info("存在欠费: studentId={}, totalDebt={}, details={}", 
                    studentId, totalDebt, debtDetails);

            DebtCheckResult result = DebtCheckResult.hasDebt(totalDebt.doubleValue(), debtDetails);
            return result;

        } catch (Exception e) {
            log.error("检查欠费异常: studentId={}", studentId, e);
            // 发生异常时，为安全起见，返回无欠费（避免阻塞学生流程）
            return DebtCheckResult.noDebt();
        }
    }
}
