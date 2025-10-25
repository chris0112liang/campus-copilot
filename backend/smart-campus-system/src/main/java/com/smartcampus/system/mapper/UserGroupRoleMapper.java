package com.smartcampus.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.system.entity.UserGroupRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户组-角色关联Mapper接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface UserGroupRoleMapper extends BaseMapper<UserGroupRole> {
}
