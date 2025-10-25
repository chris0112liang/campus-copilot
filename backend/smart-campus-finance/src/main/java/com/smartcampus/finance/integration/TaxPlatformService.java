package com.smartcampus.finance.integration;

import java.math.BigDecimal;

/**
 * 税务平台对接服务接口
 * 用于对接电子发票开具平台
 *
 * @author BaSui
 * @date 2025-10-23
 */
public interface TaxPlatformService {
    
    /**
     * 申请发票代码
     * 向税务局电子发票平台申请12位发票代码
     *
     * @return 12位发票代码
     */
    String applyInvoiceCode();
    
    /**
     * 生成发票PDF文件
     * 调用税务平台生成电子发票PDF，并上传到OSS
     *
     * @param invoiceNo 发票号码
     * @param invoiceCode 发票代码
     * @param title 发票抬头
     * @param taxNo 纳税人识别号
     * @param amount 发票金额
     * @param items 发票项目明细
     * @return PDF文件URL
     */
    String generateInvoicePdf(
        String invoiceNo,
        String invoiceCode,
        String title,
        String taxNo,
        BigDecimal amount,
        String items
    );
    
    /**
     * 作废发票
     * 通知税务平台作废指定发票
     *
     * @param invoiceCode 发票代码
     * @param invoiceNo 发票号码
     * @param reason 作废原因
     * @return 是否成功
     */
    boolean voidInvoice(String invoiceCode, String invoiceNo, String reason);
}
