package com.smartcampus.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.finance.entity.FinanceAuditLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 财务审计日志Mapper
 * 注意：此Mapper只提供insert和select操作，不提供update和delete
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface FinanceAuditLogMapper extends BaseMapper<FinanceAuditLog> {
}
