package com.smartcampus.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.system.entity.Role;

import java.util.List;

/**
 * 角色服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 角色管理业务逻辑接口
 */
public interface RoleService {

    /**
     * 根据角色标识查询角色
     *
     * @param roleKey 角色标识（如：ADMIN、TEACHER、STUDENT）
     * @return 角色实体，如果不存在返回null
     */
    Role getRoleByKey(String roleKey);

    /**
     * 检查角色是否存在
     *
     * @param roleKey 角色标识
     * @return true-存在，false-不存在
     */
    boolean existsByRoleKey(String roleKey);

    /**
     * 分页查询角色列表
     *
     * @param current 当前页码
     * @param size 每页条数
     * @param roleName 角色名称（模糊查询，可为空）
     * @param roleKey 角色标识（模糊查询，可为空）
     * @param status 状态（可为空）
     * @return 分页结果
     */
    Page<Role> listRoles(Long current, Long size, String roleName, String roleKey, Integer status);

    /**
     * 查询所有角色列表（用于下拉选择）
     *
     * @return 角色列表
     */
    List<Role> listAllRoles();

    /**
     * 根据ID查询角色详情
     *
     * @param id 角色ID
     * @return 角色信息
     */
    Role getRoleById(Long id);

    /**
     * 创建角色
     *
     * @param role 角色信息
     * @return 创建成功返回 true
     */
    Boolean createRole(Role role);

    /**
     * 更新角色
     *
     * @param role 角色信息
     * @return 更新成功返回 true
     */
    Boolean updateRole(Role role);

    /**
     * 删除角色
     *
     * @param id 角色ID
     * @return 删除成功返回 true
     * @throws com.smartcampus.common.core.exception.BusinessException 有用户关联时抛出
     */
    Boolean deleteRole(Long id);

    /**
     * 批量删除角色
     *
     * @param ids 角色ID列表
     * @return 删除成功返回 true
     */
    Boolean batchDeleteRoles(List<Long> ids);

    /**
     * 根据用户ID获取用户角色标识列表
     *
     * @param userId 用户ID
     * @return 角色标识列表（如 ["ROLE_ADMIN", "ROLE_USER"]）
     */
    List<String> getRoleKeysByUserId(Long userId);
}
