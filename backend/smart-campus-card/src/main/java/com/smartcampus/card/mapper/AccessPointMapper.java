package com.smartcampus.card.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.card.entity.AccessPoint;
import org.apache.ibatis.annotations.Mapper;

/**
 * 门禁点Mapper接口
 *
 * @author BaSui
 * @date 2025-10-14
 * @description 门禁点数据访问层接口
 */
@Mapper
public interface AccessPointMapper extends BaseMapper<AccessPoint> {
    // MyBatis-Plus provides basic CRUD operations
    // Add custom query methods here if needed
}
