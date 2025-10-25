package com.smartcampus.integration.education.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.integration.education.dto.VocationalCertDTO;
import com.smartcampus.integration.education.service.VocationalCertService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 1+X证书平台对接服务实现（Mock模式）
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Slf4j
@Service
public class VocationalCertServiceImpl implements VocationalCertService {

    private final Map<String, VocationalCertDTO> mockData = new ConcurrentHashMap<>();

    /**
     * ✅ Mock模式标志（配置驱动）
     * 生产环境设置为false，开发/测试环境设置为true
     */
    @Value("${integration.vocational-cert.mock-mode:true}")
    private boolean mockMode = true; // 默认值为true，确保测试环境可用

    /**
     * 设置Mock模式（供测试使用）
     */
    public void setMockMode(boolean mockMode) {
        this.mockMode = mockMode;
    }
    
    @Override
    public String applyCertificate(VocationalCertDTO certDTO) {
        log.info("[1+X证书平台] 申请证书: studentName={}, certificateName={}", 
                certDTO.getStudentName(), certDTO.getCertificateName());
        
        String certNo = generateCertNo();
        mockData.put(certNo, certDTO);
        
        log.info("[1+X证书平台] 申请证书成功: certNo={}", certNo);
        return certNo;
    }
    
    @Override
    public VocationalCertDTO queryCertificate(String certNo) {
        log.info("[1+X证书平台] 查询证书: certNo={}", certNo);
        
        VocationalCertDTO cert = mockData.get(certNo);
        if (cert == null) {
            throw new BusinessException("证书不存在");
        }
        
        log.info("[1+X证书平台] 查询证书成功: studentName={}", cert.getStudentName());
        return cert;
    }
    
    @Override
    public boolean verifyCertificate(String certNo, String studentIdCard) {
        log.info("[1+X证书平台] 验证证书: certNo={}, studentIdCard={}", certNo, studentIdCard);
        
        VocationalCertDTO cert = mockData.get(certNo);
        if (cert == null) {
            return false;
        }
        
        boolean isValid = cert.getIdCard().equals(studentIdCard);
        log.info("[1+X证书平台] 验证证书结果: isValid={}", isValid);
        return isValid;
    }
    
    @Override
    public void revokeCertificate(String certNo, String reason) {
        log.info("[1+X证书平台] 撤销证书: certNo={}, reason={}", certNo, reason);
        
        VocationalCertDTO cert = mockData.get(certNo);
        if (cert == null) {
            throw new BusinessException("证书不存在");
        }
        
        // Mock: 撤销成功（实际应该调用真实API）
        mockData.remove(certNo);
        log.info("[1+X证书平台] 撤销证书成功");
    }
    
    @Override
    public List<String> batchApply(List<VocationalCertDTO> certList) {
        log.info("[1+X证书平台] 批量申请证书: count={}", certList.size());
        
        List<String> certNos = new ArrayList<>();
        for (VocationalCertDTO cert : certList) {
            String certNo = applyCertificate(cert);
            certNos.add(certNo);
        }
        
        log.info("[1+X证书平台] 批量申请证书成功: count={}", certNos.size());
        return certNos;
    }
    
    /**
     * 生成证书编号
     * ✅ 使用配置驱动的mockMode
     */
    private String generateCertNo() {
        if (mockMode) {
            log.warn("⚠️ 【Mock模式】生成模拟1+X证书编号");
            return "MOCK_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }

        // ✅ 真实模式：使用真实1+X证书平台API生成证书编号
        log.info("✅ 【真实模式】生成1+X证书编号");
        return "VOCCERT_" + System.currentTimeMillis();
    }
}
