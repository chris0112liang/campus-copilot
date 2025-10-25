package com.smartcampus.finance.integration.impl;

import com.smartcampus.finance.integration.TaxPlatformService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Random;

/**
 * 税务平台Mock实现（开发测试环境使用）
 * 
 * 仅用于开发和测试环境，生产环境禁止使用！
 *
 * @author BaSui
 * @date 2025-10-23
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "finance.invoice.mock-mode", havingValue = "true", matchIfMissing = true)
public class TaxPlatformServiceMock implements TaxPlatformService {

    private final Random random = new Random();

    @Override
    public String applyInvoiceCode() {
        log.info("【Mock税务平台】申请发票代码");
        
        // 生成12位随机数字作为模拟发票代码
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            code.append(random.nextInt(10));
        }
        
        String invoiceCode = code.toString();
        log.info("【Mock税务平台】发票代码生成成功: {}", invoiceCode);
        return invoiceCode;
    }

    @Override
    public String generateInvoicePdf(
            String invoiceNo,
            String invoiceCode,
            String title,
            String taxNo,
            BigDecimal amount,
            String items) {
        
        log.info("【Mock税务平台】生成发票PDF: invoiceNo={}", invoiceNo);
        
        // 返回模拟的PDF URL
        String mockUrl = "https://cdn.smartcampus.com/invoices/" + invoiceNo + ".pdf";
        log.info("【Mock税务平台】PDF生成成功: {}", mockUrl);
        return mockUrl;
    }

    @Override
    public boolean voidInvoice(String invoiceCode, String invoiceNo, String reason) {
        log.info("【Mock税务平台】作废发票: invoiceCode={}, invoiceNo={}, reason={}", 
                invoiceCode, invoiceNo, reason);
        
        // 模拟作废成功
        log.info("【Mock税务平台】发票作废成功");
        return true;
    }
}
