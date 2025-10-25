package com.smartcampus.system.service;

import java.util.List;
import java.util.Set;

/**
 * 权限缓存服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 动态权限加载功能 - 基于Redis缓存的权限管理
 */
public interface PermissionCacheService {

    /**
     * 刷新用户权限缓存
     * 清除用户的权限缓存，下次访问时重新加载
     *
     * @param userId 用户ID
     */
    void refreshUserPermissions(Long userId);

    /**
     * 批量刷新用户权限缓存
     *
     * @param userIds 用户ID列表
     */
    void batchRefreshUserPermissions(List<Long> userIds);

    /**
     * 刷新角色相关的所有用户权限缓存
     * 当角色权限变更时调用
     *
     * @param roleId 角色ID
     */
    void refreshRoleUsersPermissions(Long roleId);

    /**
     * 刷新菜单相关的所有用户权限缓存
     * 当菜单权限变更时调用
     *
     * @param menuId 菜单ID
     */
    void refreshMenuUsersPermissions(Long menuId);

    /**
     * 刷新用户组相关的所有用户权限缓存
     * 当用户组权限变更时调用
     *
     * @param userGroupId 用户组ID
     */
    void refreshUserGroupPermissions(Long userGroupId);

    /**
     * 刷新部门相关的所有用户权限缓存
     * 当部门权限变更时调用（如果实现了部门级权限）
     *
     * @param departmentId 部门ID
     */
    void refreshDepartmentUsersPermissions(Long departmentId);

    /**
     * 刷新所有用户权限缓存
     * 慎用：清空所有用户的权限缓存
     */
    void refreshAllUsersPermissions();

    /**
     * 获取用户权限缓存
     * 用于调试和监控
     *
     * @param userId 用户ID
     * @return 权限列表
     */
    Set<String> getUserPermissions(Long userId);

    /**
     * 检查缓存是否存在
     *
     * @param userId 用户ID
     * @return 是否存在
     */
    boolean hasCache(Long userId);

    /**
     * 清除所有权限缓存
     * 系统维护时使用
     */
    void clearAllCache();

    /**
     * 获取缓存统计信息
     * 返回当前缓存的用户数量等信息
     *
     * @return 统计信息
     */
    String getCacheStats();
}
