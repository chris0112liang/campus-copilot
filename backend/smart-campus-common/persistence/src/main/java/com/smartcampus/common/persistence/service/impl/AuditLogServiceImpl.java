package com.smartcampus.common.persistence.service.impl;

import com.smartcampus.common.model.entity.monitor.AuditLog;
import com.smartcampus.common.persistence.mapper.AuditLogMapper;
import com.smartcampus.common.persistence.service.AuditLogService;
import com.smartcampus.common.util.security.AuditSignatureUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 审计日志服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 提供审计日志的保存、验证等功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogMapper auditLogMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(AuditLog auditLog) {
        try {
            // 设置创建时间
            if (auditLog.getCreateTime() == null) {
                auditLog.setCreateTime(LocalDateTime.now());
            }

            // 生成数字签名
            String signature = AuditSignatureUtil.generateSignature(auditLog);
            auditLog.setSignature(signature);

            // 保存到数据库
            auditLogMapper.insert(auditLog);

            log.info("保存审计日志成功: traceId={}, module={}, operationType={}",
                    auditLog.getTraceId(), auditLog.getModule(), auditLog.getOperationType());
        } catch (Exception e) {
            log.error("保存审计日志失败: {}", auditLog, e);
            throw e;
        }
    }

    @Override
    @Async("auditLogExecutor")
    @Transactional(rollbackFor = Exception.class)
    public void saveAsync(AuditLog auditLog) {
        try {
            save(auditLog);
        } catch (Exception e) {
            log.error("异步保存审计日志失败: {}", auditLog, e);
        }
    }

    @Override
    public boolean verifySignature(AuditLog auditLog) {
        if (auditLog == null || auditLog.getSignature() == null) {
            return false;
        }

        try {
            return AuditSignatureUtil.verifySignature(auditLog);
        } catch (Exception e) {
            log.error("验证审计日志签名失败: {}", auditLog, e);
            return false;
        }
    }

    @Override
    public List<AuditLog> batchVerify(List<AuditLog> logs) {
        List<AuditLog> invalidLogs = new ArrayList<>();

        for (AuditLog auditLog : logs) {
            if (!verifySignature(auditLog)) {
                invalidLogs.add(auditLog);
                log.warn("发现被篡改的审计日志: id={}, traceId={}, module={}",
                        auditLog.getId(), auditLog.getTraceId(), auditLog.getModule());
            }
        }

        return invalidLogs;
    }

    @Override
    public List<AuditLog> findByTraceId(String traceId) {
        return auditLogMapper.findByTraceId(traceId);
    }

    @Override
    public List<AuditLog> findByEntity(String entityType, Long entityId) {
        return auditLogMapper.findByEntity(entityType, entityId);
    }

    @Override
    public List<AuditLog> findByOperatorId(Long operatorId) {
        return auditLogMapper.findByOperatorId(operatorId);
    }

    @Override
    public List<AuditLog> findByModule(String module) {
        return auditLogMapper.findByModule(module);
    }
}
