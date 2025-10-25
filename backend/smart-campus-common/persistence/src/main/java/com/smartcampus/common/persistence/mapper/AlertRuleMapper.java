package com.smartcampus.common.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.common.model.entity.monitor.AlertRule;
import org.apache.ibatis.annotations.Mapper;

/**
 * 告警规则Mapper接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface AlertRuleMapper extends BaseMapper<AlertRule> {
}
