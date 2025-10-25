package com.smartcampus.finance.integration;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 银行对账服务接口
 * 
 * @author BaSui
 * @date 2025-10-23
 */
public interface BankReconciliationService {

    /**
     * 获取银行流水总金额
     * 
     * @param reconciliationDate 对账日期
     * @param reconciliationType 对账类型（1-银行流水，2-第三方支付）
     * @return 银行流水总金额
     */
    BigDecimal getBankAmount(LocalDate reconciliationDate, Integer reconciliationType);
}
