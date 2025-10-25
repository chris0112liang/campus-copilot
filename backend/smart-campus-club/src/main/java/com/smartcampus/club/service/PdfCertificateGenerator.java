package com.smartcampus.club.service;

import com.smartcampus.club.entity.Certificate;

/**
 * PDF证书生成器接口
 *
 * @author BaSui
 * @date 2025-10-23
 */
public interface PdfCertificateGenerator {
    
    /**
     * 生成证书PDF文件
     *
     * @param certificate 证书信息
     * @return PDF文件路径
     */
    String generatePdf(Certificate certificate);
    
    /**
     * 检查PDF生成服务是否可用
     *
     * @return 是否可用
     */
    boolean isAvailable();
}
