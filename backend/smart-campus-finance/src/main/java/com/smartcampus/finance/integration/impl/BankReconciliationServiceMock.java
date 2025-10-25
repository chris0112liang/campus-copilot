package com.smartcampus.finance.integration.impl;

import com.smartcampus.finance.integration.BankReconciliationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 银行对账服务Mock实现（测试和开发环境使用）
 * 
 * @author BaSui
 * @date 2025-10-23
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "finance.reconciliation.mock-mode", havingValue = "true", matchIfMissing = true)
public class BankReconciliationServiceMock implements BankReconciliationService {

    @Override
    public BigDecimal getBankAmount(LocalDate reconciliationDate, Integer reconciliationType) {
        log.warn("⚠️  使用Mock模式 - 开发环境");
        
        // Mock模式：返回与系统金额略有差异的值（用于测试差异处理）
        // 实际生产环境需要对接真实银行API
        
        // 这里返回null，让Service层使用systemAmount作为bankAmount（模拟完全匹配）
        return null;
    }
}
