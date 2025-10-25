package com.smartcampus.library.strategy;

import java.math.BigDecimal;

/**
 * 罚款计算策略接口
 *
 * @author BaSui
 * @date 2025-01-03
 */
public interface FineCalculationStrategy {
    
    /**
     * 计算罚款金额
     *
     * @param days 天数
     * @param baseRate 基础费率
     * @return 罚款金额
     */
    BigDecimal calculate(int days, BigDecimal baseRate);
    
    /**
     * 获取策略类型
     */
    String getType();
}
