package com.smartcampus.edu.gateway;

import java.math.BigDecimal;

/**
 * 财务欠费网关接口
 * <p>
 * 由 finance 模块或其它实现提供，教务模块仅依赖抽象能力。
 */
public interface FinanceDebtGateway {

    /**
     * 判断学生是否存在未结清的费用。
     *
     * @param studentId 学生ID
     * @return true-存在欠费 false-无欠费
     */
    boolean hasUnpaidFees(Long studentId);

    /**
     * 获取学生欠费总金额。
     *
     * @param studentId 学生ID
     * @return 欠费总额（不存在欠费时返回0）
     */
    BigDecimal getTotalUnpaidAmount(Long studentId);

    /**
     * 获取逾期未缴费账单的数量。
     *
     * @param studentId 学生ID
     * @return 逾期账单数量
     */
    int getOverdueCount(Long studentId);
}
