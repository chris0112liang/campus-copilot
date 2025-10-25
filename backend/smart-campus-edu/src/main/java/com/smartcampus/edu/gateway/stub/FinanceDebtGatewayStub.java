package com.smartcampus.edu.gateway.stub;

import com.smartcampus.edu.gateway.FinanceDebtGateway;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Finance 模块缺失时的默认网关实现，确保教务模块可独立运行。
 */
@Component
@ConditionalOnMissingBean(FinanceDebtGateway.class)
public class FinanceDebtGatewayStub implements FinanceDebtGateway {

    @Override
    public boolean hasUnpaidFees(Long studentId) {
        return false;
    }

    @Override
    public BigDecimal getTotalUnpaidAmount(Long studentId) {
        return BigDecimal.ZERO;
    }

    @Override
    public int getOverdueCount(Long studentId) {
        return 0;
    }
}
