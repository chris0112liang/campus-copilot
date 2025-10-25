package com.smartcampus.finance.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.finance.entity.FinanceAuditLog;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 财务审计日志服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface FinanceAuditLogService {

    /**
     * 记录审计日志
     *
     * @param operationType 操作类型
     * @param tableName 操作的表名
     * @param businessId 业务主键ID
     * @param studentId 学生ID（可选）
     * @param studentName 学生姓名（可选）
     * @param operationDesc 操作描述
     * @param beforeData 操作前数据（JSON）
     * @param afterData 操作后数据（JSON）
     * @param ipAddress IP地址
     */
    void logAudit(Integer operationType, String tableName, Long businessId,
                  Long studentId, String studentName, String operationDesc,
                  String beforeData, String afterData, String ipAddress);

    /**
     * 查询审计日志（分页）
     *
     * @param current 当前页
     * @param size 每页大小
     * @param operationType 操作类型（可选）
     * @param operatorId 操作人ID（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 分页结果
     */
    Page<FinanceAuditLog> getAuditLogPage(Integer current, Integer size, Integer operationType,
                                          Long operatorId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 查询审计日志详情
     *
     * @param logId 日志ID
     * @return 审计日志
     */
    FinanceAuditLog getAuditLogById(Long logId);

    /**
     * 查询指定业务的审计日志
     *
     * @param tableName 表名
     * @param businessId 业务ID
     * @return 审计日志列表
     */
    List<FinanceAuditLog> getAuditLogsByBusiness(String tableName, Long businessId);

    /**
     * 统计操作类型分布
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果 Map<操作类型, 数量>
     */
    Map<String, Long> getOperationTypeStatistics(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 生成审计日志哈希值（SHA-256）
     * 用于验证数据完整性
     *
     * @param log 审计日志
     * @return 哈希值
     */
    String generateLogHash(FinanceAuditLog log);

    /**
     * 验证审计日志完整性
     *
     * @param logId 日志ID
     * @return true-数据完整, false-数据被篡改
     */
    boolean verifyLogIntegrity(Long logId);

    /**
     * 导出审计日志
     *
     * @param operationType 操作类型（可选）
     * @param operatorId 操作人ID（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 审计日志列表
     */
    List<FinanceAuditLog> exportAuditLogs(Integer operationType, Long operatorId,
                                          LocalDateTime startTime, LocalDateTime endTime);
}
