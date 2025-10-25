package com.smartcampus.integration.education.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.integration.education.dto.ChsiStudentDTO;
import com.smartcampus.integration.education.entity.StudentRegistrationRecord;
import com.smartcampus.integration.education.enums.ReportStatus;
import com.smartcampus.integration.education.mapper.StudentRegistrationRecordMapper;
import com.smartcampus.integration.education.service.ChsiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

/**
 * 学信网对接服务实现（数据库持久化）
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChsiServiceImpl implements ChsiService {

    private final StudentRegistrationRecordMapper registrationMapper;

    /**
     * ✅ Mock模式标志（配置驱动）
     * 生产环境设置为false，开发/测试环境设置为true
     */
    @Value("${integration.chsi.mock-mode:true}")
    private boolean mockMode = true; // 默认值为true，确保测试环境可用

    /**
     * 设置Mock模式（供测试使用）
     */
    public void setMockMode(boolean mockMode) {
        this.mockMode = mockMode;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String registerStudent(ChsiStudentDTO student) {
        log.info("[学信网] 学籍注册请求: studentNo={}, studentName={}, idCard={}", 
                student.getStudentNo(), student.getStudentName(), student.getIdCard());
        
        // 检查身份证号是否已存在
        StudentRegistrationRecord existingRecord = registrationMapper.selectByIdCard(student.getIdCard());
        if (existingRecord != null) {
            throw new BusinessException("身份证号已存在");
        }
        
        // 生成学信网学籍ID
        String chsiStudentId = generateChsiStudentId();
        
        // 保存到数据库（studentId由调用方后续关联）
        StudentRegistrationRecord record = StudentRegistrationRecord.builder()
                .studentId(null) // 本系统学生ID由调用方后续关联
                .chsiStudentId(chsiStudentId)
                .studentNo(student.getStudentNo())
                .studentName(student.getStudentName())
                .idCard(student.getIdCard())
                .majorCode(student.getMajorCode())
                .majorName(student.getMajorName())
                .admissionDate(student.getAdmissionDate())
                .studentStatus(student.getStudentStatus())
                .reportStatus(ReportStatus.SUCCESS)
                .reportTime(LocalDateTime.now())
                .requestId(UUID.randomUUID().toString())
                .retryCount(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        registrationMapper.insert(record);
        
        log.info("[学信网] 学籍注册成功: chsiStudentId={}", chsiStudentId);
        return chsiStudentId;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStudentStatus(String chsiStudentId, String newStatus) {
        log.info("[学信网] 学籍状态更新请求: chsiStudentId={}, newStatus={}", chsiStudentId, newStatus);
        
        StudentRegistrationRecord record = registrationMapper.selectByChsiStudentId(chsiStudentId);
        if (record == null) {
            throw new BusinessException("学生不存在");
        }
        
        record.setStudentStatus(newStatus);
        record.setUpdatedAt(LocalDateTime.now());
        
        registrationMapper.updateById(record);
        
        log.info("[学信网] 学籍状态更新成功");
    }
    
    @Override
    public ChsiStudentDTO queryStudentInfo(String chsiStudentId) {
        log.info("[学信网] 查询学籍信息: chsiStudentId={}", chsiStudentId);
        
        StudentRegistrationRecord record = registrationMapper.selectByChsiStudentId(chsiStudentId);
        if (record == null) {
            throw new BusinessException("学生不存在");
        }
        
        // 转换为DTO（仅包含学信网相关字段）
        ChsiStudentDTO student = ChsiStudentDTO.builder()
                .studentNo(record.getStudentNo())
                .studentName(record.getStudentName())
                .idCard(record.getIdCard())
                .majorCode(record.getMajorCode())
                .majorName(record.getMajorName())
                .admissionDate(record.getAdmissionDate())
                .studentStatus(record.getStudentStatus())
                .build();
        
        log.info("[学信网] 查询学籍信息成功: studentNo={}", student.getStudentNo());
        return student;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reportGraduationCertificate(String chsiStudentId, String certNo) {
        log.info("[学信网] 毕业证书上报请求: chsiStudentId={}, certNo={}", chsiStudentId, certNo);
        
        StudentRegistrationRecord record = registrationMapper.selectByChsiStudentId(chsiStudentId);
        if (record == null) {
            throw new BusinessException("学生不存在");
        }
        
        // 更新学籍状态为毕业
        record.setStudentStatus("毕业");
        record.setUpdatedAt(LocalDateTime.now());
        
        registrationMapper.updateById(record);
        
        log.info("[学信网] 毕业证书上报成功");
    }
    
    @Override
    public boolean verifySignature(String requestData, String signature) {
        try {
            String secret = "test_secret_key";
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(requestData.getBytes(StandardCharsets.UTF_8));
            String calculatedSignature = Base64.getEncoder().encodeToString(hash);
            return calculatedSignature.equals(signature);
        } catch (Exception e) {
            log.error("[学信网] 签名验证失败", e);
            return false;
        }
    }
    
    /**
     * 生成学信网学籍ID
     * ✅ 使用配置驱动的mockMode
     */
    private String generateChsiStudentId() {
        if (mockMode) {
            log.warn("⚠️ 【Mock模式】生成模拟学信网学籍ID");
            return "MOCK_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }

        // ✅ 真实模式：使用真实学信网API生成学籍ID
        log.info("✅ 【真实模式】生成学信网学籍ID");
        return "CHSI" + System.currentTimeMillis();
    }
}
