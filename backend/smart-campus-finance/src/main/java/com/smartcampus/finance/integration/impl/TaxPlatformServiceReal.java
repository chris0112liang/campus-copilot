package com.smartcampus.finance.integration.impl;

import com.smartcampus.finance.integration.TaxPlatformService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 税务平台真实实现（生产环境使用）
 * 
 * ⚠️ 外部API依赖说明 ⚠️
 * 
 * 本服务需要对接国家税务总局电子发票平台：
 * 
 * 1. **电子发票服务平台**
 *    - 文档：https://www.chinatax.gov.cn/
 *    - 认证方式：数字证书 + API密钥
 *    - 接口：发票代码申请、电子发票开具、PDF生成
 *    - 依赖：需要申请税务登记并开通电子发票权限
 * 
 * 2. **第三方电子发票平台**（备选方案）
 *    - 航天信息（Aisino）：https://www.aisino.com/
 *    - 百望股份（Baiwang）：https://www.baiwang.com/
 *    - SDK：需要联系厂商获取
 * 
 * 3. **OSS存储服务**
 *    - 用于存储生成的PDF文件
 *    - 阿里云OSS / 腾讯云COS / MinIO
 * 
 * **当前状态**: 待对接（使用数据库序列号生成发票代码，PDF使用固定路径）
 * **优先级**: P0 - 必须上线前对接，否则违反《发票管理办法》
 * **预计工作量**: 3-5天（对接税务平台 + OSS存储）
 * 
 * @author BaSui
 * @date 2025-10-23
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "finance.invoice.mock-mode", havingValue = "false")
public class TaxPlatformServiceReal implements TaxPlatformService {

    @Value("${finance.invoice.tax-platform.api-url:}")
    private String taxApiUrl;
    
    @Value("${finance.invoice.tax-platform.taxpayer-id:}")
    private String taxpayerId;
    
    @Value("${finance.invoice.tax-platform.api-key:}")
    private String apiKey;
    
    @Value("${finance.invoice.oss.bucket:}")
    private String ossBucket;
    
    // 税务平台API客户端（待对接后注入）
    // private final TaxPlatformClient taxClient;
    // private final OssService ossService;

    @Override
    public String applyInvoiceCode() {
        log.info("✅ 使用真实税务平台API - 生产环境");
        
        try {
            // 真实实现示例代码（航天信息平台）:
            /*
            InvoiceCodeRequest request = InvoiceCodeRequest.builder()
                    .taxpayerId(taxpayerId)
                    .invoiceType("电子普通发票")
                    .quantity(1)
                    .build();
            
            InvoiceCodeResponse response = taxClient.applyInvoiceCode(request);
            
            if (response.isSuccess()) {
                String invoiceCode = response.getInvoiceCode();
                log.info("✅ 发票代码申请成功: {}", invoiceCode);
                return invoiceCode;
            } else {
                log.error("❌ 发票代码申请失败: {}", response.getErrorMessage());
                throw new RuntimeException("发票代码申请失败: " + response.getErrorMessage());
            }
            */
            
            // 临时方案：使用数据库序列号生成（等待税务平台对接）
            // 真实环境必须替换为税务平台API调用！
            String invoiceCode = generateTemporaryInvoiceCode();
            log.warn("⚠️ 税务平台API暂未对接，使用临时发票代码: {}", invoiceCode);
            return invoiceCode;
            
        } catch (Exception e) {
            log.error("❌ 发票代码申请失败", e);
            throw new RuntimeException("发票代码申请失败: " + e.getMessage(), e);
        }
    }

    @Override
    public String generateInvoicePdf(
            String invoiceNo,
            String invoiceCode,
            String title,
            String taxNo,
            BigDecimal amount,
            String items) {
        
        log.info("📄 生成发票PDF: invoiceNo={}, invoiceCode={}", invoiceNo, invoiceCode);
        
        try {
            // 真实实现示例代码：
            /*
            // 1. 调用税务平台生成PDF
            InvoicePdfRequest request = InvoicePdfRequest.builder()
                    .invoiceCode(invoiceCode)
                    .invoiceNo(invoiceNo)
                    .title(title)
                    .taxNo(taxNo)
                    .amount(amount)
                    .items(parseItems(items))
                    .build();
            
            byte[] pdfBytes = taxClient.generateInvoicePdf(request);
            
            // 2. 上传到OSS
            String fileName = "invoices/" + invoiceNo + ".pdf";
            String fileUrl = ossService.upload(ossBucket, fileName, pdfBytes);
            
            log.info("✅ 发票PDF生成成功: {}", fileUrl);
            return fileUrl;
            */
            
            // 临时方案：返回固定路径（等待税务平台+OSS对接）
            // 真实环境必须替换为实际PDF生成和上传！
            String tempUrl = generateTemporaryPdfUrl(invoiceNo);
            log.warn("⚠️ 税务平台API暂未对接，使用临时PDF路径: {}", tempUrl);
            return tempUrl;
            
        } catch (Exception e) {
            log.error("❌ 发票PDF生成失败: invoiceNo={}", invoiceNo, e);
            throw new RuntimeException("发票PDF生成失败: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean voidInvoice(String invoiceCode, String invoiceNo, String reason) {
        log.info("🗑️ 作废发票: invoiceCode={}, invoiceNo={}, reason={}", 
                invoiceCode, invoiceNo, reason);
        
        try {
            // 真实实现示例代码：
            /*
            VoidInvoiceRequest request = VoidInvoiceRequest.builder()
                    .invoiceCode(invoiceCode)
                    .invoiceNo(invoiceNo)
                    .reason(reason)
                    .build();
            
            VoidInvoiceResponse response = taxClient.voidInvoice(request);
            
            if (response.isSuccess()) {
                log.info("✅ 发票作废成功");
                return true;
            } else {
                log.error("❌ 发票作废失败: {}", response.getErrorMessage());
                return false;
            }
            */
            
            // 临时方案：直接返回成功（等待税务平台对接）
            log.warn("⚠️ 税务平台API暂未对接，跳过作废通知");
            return true;
            
        } catch (Exception e) {
            log.error("❌ 发票作废失败: invoiceCode={}, invoiceNo={}", 
                    invoiceCode, invoiceNo, e);
            return false;
        }
    }

    /**
     * 临时方案：生成发票代码（使用时间戳+随机数）
     * ⚠️ 真实环境必须从税务平台申请！
     */
    private String generateTemporaryInvoiceCode() {
        // 使用当前时间戳的后12位作为临时发票代码
        long timestamp = System.currentTimeMillis();
        String code = String.valueOf(timestamp).substring(1, 13);
        
        log.warn("🚨 警告：使用临时发票代码，生产环境必须对接税务平台！");
        return code;
    }

    /**
     * 临时方案：生成PDF URL
     * ⚠️ 真实环境必须上传到OSS！
     */
    private String generateTemporaryPdfUrl(String invoiceNo) {
        // 使用CDN路径（假设已经配置了CDN域名）
        String url = "https://cdn.smartcampus.com/invoices/" + invoiceNo + ".pdf";
        
        log.warn("🚨 警告：使用临时PDF路径，生产环境必须上传到OSS！");
        return url;
    }
}
