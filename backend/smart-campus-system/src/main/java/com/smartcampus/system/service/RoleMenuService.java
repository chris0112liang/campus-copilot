package com.smartcampus.system.service;

import java.util.List;

/**
 * 角色菜单关联服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供角色菜单关联管理功能
 */
public interface RoleMenuService {

    /**
     * 为角色分配菜单权限
     *
     * @param roleId 角色ID
     * @param menuIds 菜单ID列表
     * @return 分配成功返回 true
     */
    Boolean assignMenusToRole(Long roleId, List<Long> menuIds);

    /**
     * 根据角色ID查询菜单ID列表
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Long> listMenuIdsByRoleId(Long roleId);

    /**
     * 删除角色的所有菜单权限
     *
     * @param roleId 角色ID
     * @return 删除成功返回 true
     */
    Boolean deleteByRoleId(Long roleId);
}
