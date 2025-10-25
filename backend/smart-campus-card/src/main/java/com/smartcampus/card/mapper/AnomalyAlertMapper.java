package com.smartcampus.card.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.card.entity.AnomalyAlert;
import org.apache.ibatis.annotations.Mapper;

/**
 * 异常告警Mapper接口
 *
 * @author BaSui
 * @date 2025-10-15
 */
@Mapper
public interface AnomalyAlertMapper extends BaseMapper<AnomalyAlert> {
}
