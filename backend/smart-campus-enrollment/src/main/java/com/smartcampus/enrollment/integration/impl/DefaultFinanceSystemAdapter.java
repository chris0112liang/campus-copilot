package com.smartcampus.enrollment.integration.impl;

import com.smartcampus.enrollment.integration.FinanceSystemAdapter;
import com.smartcampus.finance.service.StudentFeeService;
import com.smartcampus.finance.vo.StudentFeeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 财务系统适配器默认实现（真实实现）
 * <p>
 * 调用finance模块的真实Service，查询学生缴费账单信息。
 * 可以通过实现FinanceSystemAdapter接口并注册为Bean来替换此默认实现。
 * </p>
 *
 * @author BaSui
 * @date 2025-10-20
 * @description TDD开发 - 财务系统适配器真实实现
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "enrollment.integration.finance.use-real", havingValue = "false", matchIfMissing = true)
public class DefaultFinanceSystemAdapter implements FinanceSystemAdapter {

    private final StudentFeeService studentFeeService;

    @Override
    public DebtCheckResult checkDebt(Long studentId) {
        log.info("✅ 【真实实现】检查学生欠费情况: studentId={}", studentId);

        try {
            // 1. 查询学生所有缴费账单
            List<StudentFeeVO> feeList = studentFeeService.listByStudentId(studentId);

            if (feeList == null || feeList.isEmpty()) {
                log.info("学生无缴费账单: studentId=", studentId);
                return DebtCheckResult.noDebt();
            }

            // 2. 统计欠费金额（paymentStatus: 0-未缴费, 1-部分缴费, 2-已缴清）
            BigDecimal totalDebt = BigDecimal.ZERO;
            int unpaidCount = 0;

            for (StudentFeeVO fee : feeList) {
                Integer paymentStatus = fee.getPaymentStatus();
                if (paymentStatus == null || paymentStatus == 2) {
                    // 已缴清，跳过
                    continue;
                }

                // 未缴费或部分缴费
                BigDecimal totalAmount = fee.getTotalAmount();
                BigDecimal paidAmount = fee.getPaidAmount() != null ? fee.getPaidAmount() : BigDecimal.ZERO;
                BigDecimal unpaidAmount = totalAmount.subtract(paidAmount);

                if (unpaidAmount.compareTo(BigDecimal.ZERO) > 0) {
                    totalDebt = totalDebt.add(unpaidAmount);
                    unpaidCount++;
                }
            }

            // 3. 构建结果
            boolean hasDebt = totalDebt.compareTo(BigDecimal.ZERO) > 0;
            DebtCheckResult result;

            if (hasDebt) {
                String details = String.format("共%d笔未缴清账单，欠费总额%.2f元", unpaidCount, totalDebt.doubleValue());
                result = DebtCheckResult.hasDebt(totalDebt.doubleValue(), details);
                log.warn("❌ 学生存在欠费: studentId={}, totalDebt={}, unpaidCount={}",
                        studentId, totalDebt, unpaidCount);
            } else {
                result = DebtCheckResult.noDebt();
                log.info("✅ 学生无欠费: studentId={}", studentId);
            }

            return result;

        } catch (Exception e) {
            log.error("检查学生欠费失败: studentId={}", studentId, e);
            // 异常情况下，为了安全起见，返回有欠费（阻止毕业）
            return DebtCheckResult.hasDebt(0.0, "系统异常，无法查询欠费信息");
        }
    }
}
