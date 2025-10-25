package com.smartcampus.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.system.entity.Role;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 角色数据访问层，基于MyBatis-Plus
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {
}
