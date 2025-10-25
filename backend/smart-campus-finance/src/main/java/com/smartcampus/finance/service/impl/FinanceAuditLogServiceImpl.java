package com.smartcampus.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.finance.entity.FinanceAuditLog;
import com.smartcampus.finance.enums.AuditOperationType;
import com.smartcampus.finance.mapper.FinanceAuditLogMapper;
import com.smartcampus.finance.service.FinanceAuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 财务审计日志服务实现类
 * TDD开发 - 实现使测试通过
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FinanceAuditLogServiceImpl implements FinanceAuditLogService {

    private final FinanceAuditLogMapper auditLogMapper;

    @Override
    public void logAudit(Integer operationType, String tableName, Long businessId,
                         Long studentId, String studentName, String operationDesc,
                         String beforeData, String afterData, String ipAddress) {
        log.info("记录审计日志: 操作类型={}, 表名={}, 业务ID={}", operationType, tableName, businessId);

        FinanceAuditLog auditLog = new FinanceAuditLog();
        auditLog.setOperationType(operationType);
        auditLog.setTableName(tableName);
        auditLog.setBusinessId(businessId);
        auditLog.setStudentId(studentId);
        auditLog.setStudentName(studentName);
        auditLog.setOperationDesc(operationDesc);
        auditLog.setBeforeData(beforeData);
        auditLog.setAfterData(afterData);
        auditLog.setIpAddress(ipAddress);
        auditLog.setOperationTime(LocalDateTime.now());

        // 生成数据哈希值，确保数据完整性
        String dataHash = generateLogHash(auditLog);
        auditLog.setDataHash(dataHash);

        auditLogMapper.insert(auditLog);
        
        log.info("审计日志记录成功: ID={}, Hash={}", auditLog.getId(), dataHash);
    }

    @Override
    public Page<FinanceAuditLog> getAuditLogPage(Integer current, Integer size, Integer operationType,
                                                  Long operatorId, LocalDateTime startTime, LocalDateTime endTime) {
        Page<FinanceAuditLog> page = new Page<>(current, size);
        
        LambdaQueryWrapper<FinanceAuditLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(operationType != null, FinanceAuditLog::getOperationType, operationType)
                .eq(operatorId != null, FinanceAuditLog::getOperatorId, operatorId)
                .ge(startTime != null, FinanceAuditLog::getOperationTime, startTime)
                .le(endTime != null, FinanceAuditLog::getOperationTime, endTime)
                .orderByDesc(FinanceAuditLog::getOperationTime);
        
        return auditLogMapper.selectPage(page, wrapper);
    }

    @Override
    public FinanceAuditLog getAuditLogById(Long logId) {
        return auditLogMapper.selectById(logId);
    }

    @Override
    public List<FinanceAuditLog> getAuditLogsByBusiness(String tableName, Long businessId) {
        return auditLogMapper.selectList(
                new LambdaQueryWrapper<FinanceAuditLog>()
                        .eq(FinanceAuditLog::getTableName, tableName)
                        .eq(FinanceAuditLog::getBusinessId, businessId)
                        .orderByAsc(FinanceAuditLog::getOperationTime)
        );
    }

    @Override
    public Map<String, Long> getOperationTypeStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        Map<String, Long> statistics = new HashMap<>();
        
        for (AuditOperationType type : AuditOperationType.values()) {
            Long count = auditLogMapper.selectCount(
                    new LambdaQueryWrapper<FinanceAuditLog>()
                            .eq(FinanceAuditLog::getOperationType, type.getCode())
                            .ge(startTime != null, FinanceAuditLog::getOperationTime, startTime)
                            .le(endTime != null, FinanceAuditLog::getOperationTime, endTime)
            );
            statistics.put(type.getName(), count);
        }
        
        return statistics;
    }

    @Override
    public String generateLogHash(FinanceAuditLog auditLog) {
        try {
            // 将审计日志的关键字段拼接成字符串
            StringBuilder data = new StringBuilder();
            data.append(auditLog.getOperationType()).append("|")
                    .append(auditLog.getTableName()).append("|")
                    .append(auditLog.getBusinessId() != null ? auditLog.getBusinessId() : "").append("|")
                    .append(auditLog.getOperationDesc() != null ? auditLog.getOperationDesc() : "").append("|")
                    .append(auditLog.getBeforeData() != null ? auditLog.getBeforeData() : "").append("|")
                    .append(auditLog.getAfterData() != null ? auditLog.getAfterData() : "");

            // 使用SHA-256算法生成哈希值
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.toString().getBytes(StandardCharsets.UTF_8));
            
            // 将字节数组转换为十六进制字符串
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            log.error("生成哈希值失败", e);
            throw new RuntimeException("生成哈希值失败", e);
        }
    }

    @Override
    public boolean verifyLogIntegrity(Long logId) {
        FinanceAuditLog auditLog = auditLogMapper.selectById(logId);
        if (auditLog == null) {
            log.warn("审计日志不存在: ID={}", logId);
            return false;
        }

        // 重新计算哈希值
        String storedHash = auditLog.getDataHash();
        auditLog.setDataHash(null); // 清空dataHash字段，重新计算
        String calculatedHash = generateLogHash(auditLog);

        boolean isValid = calculatedHash.equals(storedHash);
        
        if (!isValid) {
            log.error("审计日志完整性校验失败: ID={}, 存储Hash={}, 计算Hash={}", 
                    logId, storedHash, calculatedHash);
        }
        
        return isValid;
    }

    @Override
    public List<FinanceAuditLog> exportAuditLogs(Integer operationType, Long operatorId,
                                                  LocalDateTime startTime, LocalDateTime endTime) {
        LambdaQueryWrapper<FinanceAuditLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(operationType != null, FinanceAuditLog::getOperationType, operationType)
                .eq(operatorId != null, FinanceAuditLog::getOperatorId, operatorId)
                .ge(startTime != null, FinanceAuditLog::getOperationTime, startTime)
                .le(endTime != null, FinanceAuditLog::getOperationTime, endTime)
                .orderByDesc(FinanceAuditLog::getOperationTime);
        
        return auditLogMapper.selectList(wrapper);
    }

    /**
     * 将字节数组转换为十六进制字符串
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
