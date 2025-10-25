package com.smartcampus.common.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.common.model.entity.monitor.AlertLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 告警日志Mapper接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface AlertLogMapper extends BaseMapper<AlertLog> {
}
