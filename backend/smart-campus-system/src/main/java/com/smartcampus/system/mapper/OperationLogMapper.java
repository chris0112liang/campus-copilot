package com.smartcampus.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.common.model.entity.monitor.OperationLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供操作日志的数据库操作方法
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
}
