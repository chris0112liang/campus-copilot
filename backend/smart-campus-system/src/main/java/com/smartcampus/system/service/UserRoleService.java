package com.smartcampus.system.service;

import java.util.List;

/**
 * 用户角色关联服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用户角色关联业务逻辑接口
 */
public interface UserRoleService {

    /**
     * 为用户分配角色
     *
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 是否分配成功
     */
    boolean assignRole(Long userId, Long roleId);

    /**
     * 为用户分配多个角色
     *
     * @param userId  用户ID
     * @param roleIds 角色ID列表
     * @return 成功分配的数量
     */
    int assignRoles(Long userId, List<Long> roleIds);

    /**
     * 取消用户的角色
     *
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 是否取消成功
     */
    boolean revokeRole(Long userId, Long roleId);

    /**
     * 取消用户的所有角色
     *
     * @param userId 用户ID
     * @return 取消的数量
     */
    int revokeAllRoles(Long userId);

    /**
     * 查询用户的所有角色ID
     *
     * @param userId 用户ID
     * @return 角色ID列表
     */
    List<Long> getUserRoleIds(Long userId);

    /**
     * 检查用户是否拥有指定角色
     *
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return true-拥有，false-没有
     */
    boolean hasRole(Long userId, Long roleId);
}
