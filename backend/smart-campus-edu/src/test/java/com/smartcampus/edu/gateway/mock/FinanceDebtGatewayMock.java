package com.smartcampus.edu.gateway.mock;

import com.smartcampus.edu.gateway.FinanceDebtGateway;

import java.math.BigDecimal;

/**
 * 测试专用 FinanceDebtGateway 实现，避免对 finance 模块的真实依赖。
 */
public class FinanceDebtGatewayMock implements FinanceDebtGateway {

    private boolean hasDebt;
    private BigDecimal totalUnpaid = BigDecimal.ZERO;
    private int overdueCount;

    public void setHasDebt(boolean hasDebt) {
        this.hasDebt = hasDebt;
    }

    public void setTotalUnpaid(BigDecimal totalUnpaid) {
        this.totalUnpaid = totalUnpaid;
    }

    public void setOverdueCount(int overdueCount) {
        this.overdueCount = overdueCount;
    }

    @Override
    public boolean hasUnpaidFees(Long studentId) {
        return hasDebt;
    }

    @Override
    public BigDecimal getTotalUnpaidAmount(Long studentId) {
        return totalUnpaid;
    }

    @Override
    public int getOverdueCount(Long studentId) {
        return overdueCount;
    }
}
