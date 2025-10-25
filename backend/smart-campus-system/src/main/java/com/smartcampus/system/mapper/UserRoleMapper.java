package com.smartcampus.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.system.entity.UserRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户角色关联Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用户角色关联数据访问层，基于MyBatis-Plus
 */
@Mapper
public interface UserRoleMapper extends BaseMapper<UserRole> {
}
