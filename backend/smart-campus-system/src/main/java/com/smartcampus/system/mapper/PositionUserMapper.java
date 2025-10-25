package com.smartcampus.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.system.entity.PositionUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 岗位-用户关联Mapper接口
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Mapper
public interface PositionUserMapper extends BaseMapper<PositionUser> {
}
