package com.smartcampus.club.service.impl;

import com.smartcampus.club.entity.Certificate;
import com.smartcampus.club.service.PdfCertificateGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * PDF证书生成器Mock实现（开发测试环境）
 *
 * @author BaSui
 * @date 2025-10-23
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "certificate.pdf.mock-mode", havingValue = "true", matchIfMissing = true)
public class PdfCertificateGeneratorMock implements PdfCertificateGenerator {

    @Override
    public String generatePdf(Certificate certificate) {
        log.info("【Mock PDF】生成模拟证书PDF: certificateNo={}, studentId={}", 
                certificate.getCertificateNo(), certificate.getStudentId());
        
        // 模拟PDF生成路径
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        return "/certificates/" + dateStr + "/" + certificate.getCertificateNo() + ".pdf";
    }

    @Override
    public boolean isAvailable() {
        return true;  // Mock总是可用
    }
}
