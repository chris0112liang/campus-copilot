package com.smartcampus.common.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.common.model.entity.monitor.AuditLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 审计日志Mapper接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface AuditLogMapper extends BaseMapper<AuditLog> {

    /**
     * 根据TraceId查询审计日志
     *
     * @param traceId 链路追踪ID
     * @return 审计日志列表
     */
    List<AuditLog> findByTraceId(@Param("traceId") String traceId);

    /**
     * 根据实体类型和实体ID查询审计日志
     *
     * @param entityType 实体类型
     * @param entityId   实体ID
     * @return 审计日志列表
     */
    List<AuditLog> findByEntity(@Param("entityType") String entityType,
                                 @Param("entityId") Long entityId);

    /**
     * 根据操作人ID查询审计日志
     *
     * @param operatorId 操作人ID
     * @return 审计日志列表
     */
    List<AuditLog> findByOperatorId(@Param("operatorId") Long operatorId);

    /**
     * 根据模块名称查询审计日志
     *
     * @param module 模块名称
     * @return 审计日志列表
     */
    List<AuditLog> findByModule(@Param("module") String module);
}
