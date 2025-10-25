package com.smartcampus.system.service;

import com.smartcampus.system.entity.SystemConfigAudit;
import com.smartcampus.system.mapper.SystemConfigAuditMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 配置审计服务
 * 
 * <p>记录配置的所有变更操作，提供完整的审计追踪：
 * <ul>
 *   <li>记录配置的创建、更新、删除、回滚操作</li>
 *   <li>记录操作人、操作时间、操作IP、浏览器信息</li>
 *   <li>记录新旧值对比</li>
 *   <li>支持按配置ID、操作人、时间范围查询</li>
 * </ul>
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SystemConfigAuditService {

    private final SystemConfigAuditMapper auditMapper;

    /**
     * 记录审计日志
     *
     * @param configId      配置ID
     * @param operationType 操作类型：CREATE/UPDATE/DELETE/ROLLBACK
     * @param oldValue      旧值
     * @param newValue      新值
     * @param changeSummary 变更摘要
     * @param operatorId    操作人ID
     * @param operatorName  操作人姓名
     * @param ipAddress     操作IP
     * @param userAgent     浏览器信息
     */
    public void recordAudit(Long configId, String operationType,
                           String oldValue, String newValue,
                           String changeSummary, Long operatorId,
                           String operatorName, String ipAddress,
                           String userAgent) {
        SystemConfigAudit audit = new SystemConfigAudit();
        audit.setConfigId(configId);
        audit.setOperationType(operationType);
        audit.setOldValue(oldValue);
        audit.setNewValue(newValue);
        audit.setChangeSummary(changeSummary);
        audit.setOperatorId(operatorId);
        audit.setOperatorName(operatorName);
        audit.setIpAddress(ipAddress);
        audit.setUserAgent(userAgent);
        audit.setOperateTime(LocalDateTime.now());

        auditMapper.insert(audit);

        log.info("配置审计记录已创建: configId={}, operation={}, operator={}", 
                configId, operationType, operatorName);
    }

    /**
     * 查询配置的审计记录（按时间降序）
     *
     * @param configId 配置ID
     * @return 审计记录列表
     */
    public List<SystemConfigAudit> getAuditsByConfigId(Long configId) {
        return auditMapper.selectByConfigId(configId);
    }

    /**
     * 查询操作人的审计记录（按时间降序）
     *
     * @param operatorId 操作人ID
     * @return 审计记录列表
     */
    public List<SystemConfigAudit> getAuditsByOperator(Long operatorId) {
        return auditMapper.selectByOperator(operatorId);
    }

    /**
     * 查询时间范围内的审计记录
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 审计记录列表
     */
    public List<SystemConfigAudit> getAuditsByTimeRange(LocalDateTime startTime, 
                                                        LocalDateTime endTime) {
        return auditMapper.selectByTimeRange(startTime, endTime);
    }
}
