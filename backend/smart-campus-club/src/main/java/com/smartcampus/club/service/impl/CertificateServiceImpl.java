package com.smartcampus.club.service.impl;

import com.smartcampus.club.dto.CertificateDTO;
import com.smartcampus.club.entity.Certificate;
import com.smartcampus.club.mapper.CertificateMapper;
import com.smartcampus.club.service.CertificateService;
import com.smartcampus.club.service.PdfCertificateGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 证书生成服务实现类
 *
 * @author BaSui
 * @date 2025-10-20
 * @description 第二课堂证书生成服务实现（TDD开发）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CertificateServiceImpl implements CertificateService {

    private final CertificateMapper certificateMapper;
    private final PdfCertificateGenerator pdfGenerator;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CertificateDTO generateSecondClassCertificate(Long studentId, Integer totalCredit, Integer requiredCredit) {
        log.info("开始生成第二课堂证书，学生ID: {}, 总学分: {}, 要求学分: {}", 
                 studentId, totalCredit, requiredCredit);

        // 校验参数
        if (studentId == null || studentId <= 0) {
            throw new IllegalArgumentException("学生ID不能为空");
        }
        if (totalCredit == null || totalCredit < 0) {
            throw new IllegalArgumentException("总学分不能为空或负数");
        }
        if (requiredCredit == null || requiredCredit <= 0) {
            throw new IllegalArgumentException("要求学分不能为空或非正数");
        }

        // 检查学分是否达标
        if (totalCredit < requiredCredit) {
            throw new IllegalArgumentException(
                String.format("学分不足，无法生成证书。当前学分: %d, 要求学分: %d", totalCredit, requiredCredit)
            );
        }

        // 检查是否已经生成过证书
        Certificate existingCert = certificateMapper.selectByStudentIdAndType(studentId, 1);
        if (existingCert != null && existingCert.getStatus() == 1) {
            throw new IllegalArgumentException("该学生已经生成过证书，证书编号: " + existingCert.getCertificateNo());
        }

        // 生成证书编号（格式：CERT-YYYYMMDD-UUID前8位）
        String certificateNo = generateCertificateNo();

        // 创建证书记录（先创建，后生成PDF）
        Certificate certificate = new Certificate();
        certificate.setCertificateNo(certificateNo);
        certificate.setCertificateType(1); // 1-第二课堂证书
        certificate.setStudentId(studentId);
        certificate.setTotalCredit(totalCredit);
        certificate.setRequiredCredit(requiredCredit);
        certificate.setGenerateTime(LocalDateTime.now());
        certificate.setStatus(1); // 1-已生成

        // ✅ 调用真实PDF生成服务（配置驱动，自动选择Real或Mock）
        String pdfFilePath = pdfGenerator.generatePdf(certificate);
        certificate.setPdfFilePath(pdfFilePath);

        // 保存证书记录
        certificateMapper.insert(certificate);

        log.info("证书生成成功，证书编号: {}, PDF路径: {}", certificateNo, pdfFilePath);

        // 构建返回DTO
        return CertificateDTO.builder()
            .certificateNo(certificateNo)
            .studentId(studentId)
            .totalCredit(totalCredit)
            .requiredCredit(requiredCredit)
            .generateTime(certificate.getGenerateTime())
            .pdfFilePath(pdfFilePath)
            .status(1)
            .build();
    }

    @Override
    public String getCertificatePdfPath(String certificateNo) {
        if (certificateNo == null || certificateNo.isEmpty()) {
            throw new IllegalArgumentException("证书编号不能为空");
        }

        Certificate certificate = certificateMapper.selectByCertificateNo(certificateNo);
        if (certificate == null) {
            throw new IllegalArgumentException("证书不存在: " + certificateNo);
        }

        return certificate.getPdfFilePath();
    }

    @Override
    public boolean verifyCertificate(String certificateNo) {
        if (certificateNo == null || certificateNo.isEmpty()) {
            return false;
        }

        Certificate certificate = certificateMapper.selectByCertificateNo(certificateNo);
        return certificate != null && certificate.getStatus() == 1;
    }

    /**
     * 生成证书编号
     * 格式：CERT-YYYYMMDD-UUID前8位
     *
     * @return 证书编号
     */
    private String generateCertificateNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return "CERT-" + dateStr + "-" + uuid;
    }

}
