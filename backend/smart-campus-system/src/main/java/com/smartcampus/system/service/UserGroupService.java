package com.smartcampus.system.service;

import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.system.dto.UserGroupDTO;
import com.smartcampus.system.vo.UserGroupVO;

import java.util.List;

/**
 * 用户组服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 用户组管理功能 - 批量授权的核心功能
 */
public interface UserGroupService {

    // ========== 基本CRUD操作 ==========

    /**
     * 创建用户组
     *
     * @param dto 用户组数据
     * @return 用户组ID
     */
    Long createUserGroup(UserGroupDTO dto);

    /**
     * 更新用户组
     *
     * @param dto 用户组数据
     */
    void updateUserGroup(UserGroupDTO dto);

    /**
     * 删除用户组（逻辑删除）
     *
     * @param id 用户组ID
     */
    void deleteUserGroup(Long id);

    /**
     * 查询用户组详情
     *
     * @param id 用户组ID
     * @return 用户组详情
     */
    UserGroupVO getUserGroup(Long id);

    /**
     * 分页查询用户组列表
     *
     * @param page         页码
     * @param size         每页大小
     * @param groupName    用户组名称（模糊搜索）
     * @param groupType    用户组类型
     * @param departmentId 部门ID
     * @param status       状态
     * @return 分页结果
     */
    PageResult<UserGroupVO> getUserGroupPage(Integer page, Integer size,
                                             String groupName, String groupType,
                                             Long departmentId, Integer status);

    // ========== 用户组-用户关联管理 ==========

    /**
     * 添加用户到用户组（单个）
     *
     * @param userGroupId 用户组ID
     * @param userId      用户ID
     */
    void addUserToGroup(Long userGroupId, Long userId);

    /**
     * 批量添加用户到用户组
     *
     * @param userGroupId 用户组ID
     * @param userIds     用户ID列表
     */
    void batchAddUsersToGroup(Long userGroupId, List<Long> userIds);

    /**
     * 从用户组移除用户
     *
     * @param userGroupId 用户组ID
     * @param userId      用户ID
     */
    void removeUserFromGroup(Long userGroupId, Long userId);

    /**
     * 清空用户组的所有用户
     *
     * @param userGroupId 用户组ID
     */
    void clearGroupUsers(Long userGroupId);

    /**
     * 查询用户组的用户ID列表
     *
     * @param userGroupId 用户组ID
     * @return 用户ID列表
     */
    List<Long> getGroupUserIds(Long userGroupId);

    /**
     * 查询用户所属的用户组列表
     *
     * @param userId 用户ID
     * @return 用户组列表
     */
    List<UserGroupVO> getUserGroups(Long userId);

    // ========== 用户组-角色关联管理 ==========

    /**
     * 分配角色到用户组（批量）
     * 注意：组内所有用户将自动获得这些角色
     *
     * @param userGroupId 用户组ID
     * @param roleIds     角色ID列表
     */
    void assignRolesToGroup(Long userGroupId, List<Long> roleIds);

    /**
     * 从用户组移除角色
     *
     * @param userGroupId 用户组ID
     * @param roleId      角色ID
     */
    void removeRoleFromGroup(Long userGroupId, Long roleId);

    /**
     * 清空用户组的所有角色
     *
     * @param userGroupId 用户组ID
     */
    void clearGroupRoles(Long userGroupId);

    /**
     * 查询用户组的角色ID列表
     *
     * @param userGroupId 用户组ID
     * @return 角色ID列表
     */
    List<Long> getGroupRoleIds(Long userGroupId);

    // ========== 自动授权功能 ==========

    /**
     * 同步用户组角色到用户（自动授权）
     * 将用户组的所有角色分配给组内所有用户
     *
     * @param userGroupId 用户组ID
     */
    void syncGroupRolesToUsers(Long userGroupId);

    /**
     * 移除用户的用户组角色（自动取消授权）
     * 当用户离开用户组时，移除其从该组获得的角色
     *
     * @param userGroupId 用户组ID
     * @param userId      用户ID
     */
    void removeGroupRolesFromUser(Long userGroupId, Long userId);

    // ========== 启用/禁用操作 ==========

    /**
     * 启用用户组
     *
     * @param id 用户组ID
     */
    void enableUserGroup(Long id);

    /**
     * 禁用用户组
     *
     * @param id 用户组ID
     */
    void disableUserGroup(Long id);

    // ========== 统计查询 ==========

    /**
     * 查询用户组的用户数量
     *
     * @param userGroupId 用户组ID
     * @return 用户数量
     */
    Long countGroupUsers(Long userGroupId);

    /**
     * 查询用户组的角色数量
     *
     * @param userGroupId 用户组ID
     * @return 角色数量
     */
    Long countGroupRoles(Long userGroupId);

    /**
     * 查询所有启用的用户组（下拉框用）
     *
     * @return 用户组列表
     */
    List<UserGroupVO> getAllEnabledUserGroups();
}
