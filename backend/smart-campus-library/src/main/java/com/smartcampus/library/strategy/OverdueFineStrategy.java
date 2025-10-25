package com.smartcampus.library.strategy;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 逾期罚款计算策略
 *
 * @author BaSui
 * @date 2025-01-03
 */
@Component
public class OverdueFineStrategy implements FineCalculationStrategy {
    
    @Override
    public BigDecimal calculate(int days, BigDecimal baseRate) {
        // 逾期罚款 = 逾期天数 * 日罚款率
        return baseRate.multiply(BigDecimal.valueOf(days));
    }
    
    @Override
    public String getType() {
        return "OVERDUE";
    }
}
