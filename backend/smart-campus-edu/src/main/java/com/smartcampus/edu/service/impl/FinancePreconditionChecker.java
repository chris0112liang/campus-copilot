package com.smartcampus.edu.service.impl;

import com.smartcampus.edu.enums.StatusTransitionRule;
import com.smartcampus.edu.gateway.FinanceDebtGateway;
import com.smartcampus.edu.service.PreconditionChecker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 财务前置条件检查器
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 检查学生是否有欠费（退学、毕业需要）
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnBean(FinanceDebtGateway.class)
public class FinancePreconditionChecker implements PreconditionChecker {

    private final FinanceDebtGateway financeDebtGateway;

    @Override
    public String check(Long studentId, StatusTransitionRule rule) {
        if (!supports(rule)) {
            return null;  // 不需要检查
        }

        log.info("检查财务前置条件，学生ID: {}", studentId);

        boolean hasDebt = financeDebtGateway.hasUnpaidFees(studentId);

        if (!hasDebt) {
            log.info("财务前置条件检查通过，学生ID: {}", studentId);
            return null;
        }

        BigDecimal totalUnpaid = safeAmount(financeDebtGateway.getTotalUnpaidAmount(studentId));
        int overdueCount = financeDebtGateway.getOverdueCount(studentId);

        StringBuilder message = new StringBuilder("存在欠费，请先结清费用后再办理");
        if (totalUnpaid.compareTo(BigDecimal.ZERO) > 0) {
            message.append("，欠费总额：")
                    .append(totalUnpaid.setScale(2, RoundingMode.HALF_UP).toPlainString())
                    .append("元");
        }
        if (overdueCount > 0) {
            message.append("，其中逾期账单数量：")
                    .append(overdueCount)
                    .append("笔");
        }

        log.warn("学生存在欠费，studentId={}, total={}, overdue={}", studentId, totalUnpaid, overdueCount);
        return message.toString();
    }

    @Override
    public boolean supports(StatusTransitionRule rule) {
        // 退学和毕业需要财务清算
        return rule == StatusTransitionRule.ENROLL_TO_DROP
                || rule == StatusTransitionRule.LEAVE_TO_DROP
                || rule == StatusTransitionRule.ENROLL_TO_GRADUATE;
    }

    private BigDecimal safeAmount(BigDecimal amount) {
        return amount != null ? amount : BigDecimal.ZERO;
    }

}
