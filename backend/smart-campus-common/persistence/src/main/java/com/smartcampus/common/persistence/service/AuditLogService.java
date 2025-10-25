package com.smartcampus.common.persistence.service;

import com.smartcampus.common.model.entity.monitor.AuditLog;

import java.util.List;

/**
 * 审计日志服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface AuditLogService {

    /**
     * 保存审计日志（自动生成签名）
     *
     * @param log 审计日志
     */
    void save(AuditLog log);

    /**
     * 异步保存审计日志
     *
     * @param log 审计日志
     */
    void saveAsync(AuditLog log);

    /**
     * 验证审计日志签名
     *
     * @param log 审计日志
     * @return 签名是否有效
     */
    boolean verifySignature(AuditLog log);

    /**
     * 批量验证审计日志
     *
     * @param logs 审计日志列表
     * @return 无效的审计日志列表
     */
    List<AuditLog> batchVerify(List<AuditLog> logs);

    /**
     * 根据TraceId查询审计日志
     *
     * @param traceId 链路追踪ID
     * @return 审计日志列表
     */
    List<AuditLog> findByTraceId(String traceId);

    /**
     * 根据实体类型和实体ID查询审计日志
     *
     * @param entityType 实体类型
     * @param entityId   实体ID
     * @return 审计日志列表
     */
    List<AuditLog> findByEntity(String entityType, Long entityId);

    /**
     * 根据操作人ID查询审计日志
     *
     * @param operatorId 操作人ID
     * @return 审计日志列表
     */
    List<AuditLog> findByOperatorId(Long operatorId);

    /**
     * 根据模块名称查询审计日志
     *
     * @param module 模块名称
     * @return 审计日志列表
     */
    List<AuditLog> findByModule(String module);
}
