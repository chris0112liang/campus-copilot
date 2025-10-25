package com.smartcampus.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.system.entity.User;

import java.util.List;

/**
 * 用户服务接口
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 提供用户管理相关业务逻辑，包括用户的增删改查、密码修改等功能
 */
public interface UserService {

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID，不能为 null
     * @return 用户信息，不存在返回 null
     */
    User getUserById(Long id);

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名，不能为空
     * @return 用户信息，不存在返回 null
     */
    User getUserByUsername(String username);

    /**
     * 分页查询用户列表
     *
     * @param current 当前页码，从 1 开始
     * @param size 每页条数
     * @param username 用户名（模糊查询，可为空）
     * @param realName 真实姓名（模糊查询，可为空）
     * @param status 状态（精确查询，可为空）
     * @return 分页结果
     */
    Page<User> listUsers(Long current, Long size, String username, String realName, Integer status);
    /**
     * 搜索学生（支持学号+姓名模糊查询，按角色筛选）
     *
     * @param current 当前页码，从 1 开始
     * @param size 每页条数
     * @param keyword 关键词（学号或姓名模糊查询，可为空）
     * @param roleKey 角色标识（如 "ROLE_STUDENT"，可为空表示所有角色）
     * @return 分页结果
     * @author BaSui
     * @date 2025-10-11
     */
    Page<User> searchStudents(Long current, Long size, String keyword, String roleKey);


    /**
     * 创建用户
     *
     * @param user 用户信息（密码将自动加密）
     * @return 创建成功返回 true
     * @throws com.smartcampus.common.core.exception.BusinessException 用户名已存在时抛出
     */
    Boolean createUser(User user);

    /**
     * 更新用户
     *
     * @param user 用户信息
     * @return 更新成功返回 true
     * @throws com.smartcampus.common.core.exception.BusinessException 用户不存在时抛出
     */
    Boolean updateUser(User user);

    /**
     * 删除用户（逻辑删除）
     *
     * @param id 用户ID
     * @return 删除成功返回 true
     * @throws com.smartcampus.common.core.exception.BusinessException 用户不存在时抛出
     */
    Boolean deleteUser(Long id);

    /**
     * 修改密码
     *
     * @param userId 用户ID
     * @param oldPassword 原密码
     * @param newPassword 新密码
     * @return 修改成功返回 true
     * @throws com.smartcampus.common.core.exception.BusinessException 原密码错误时抛出
     * @deprecated 已迁移到 auth 模块的 PasswordManagementService，请使用 auth 模块的统一密码管理接口
     */
    @Deprecated
    Boolean changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 获取用户权限列表
     *
     * @param userId 用户ID
     * @return 用户权限标识列表（如 ["system:user:query", "system:role:create"]）
     */
    java.util.List<String> getUserPermissions(Long userId);

    /**
     * 获取用户角色列表
     *
     * @param userId 用户ID
     * @return 用户角色标识列表（如 ["ROLE_ADMIN", "ROLE_USER"]）
     */
    java.util.List<String> getUserRoles(Long userId);

    /**
     * 更新用户头像
     *
     * @param userId 用户ID
     * @param avatarUrl 头像URL（传null表示清空头像）
     * @return 更新成功返回 true
     * @throws com.smartcampus.common.core.exception.BusinessException 用户不存在时抛出
     * @author BaSui
     * @date 2025-10-10
     */
    Boolean updateAvatar(Long userId, String avatarUrl);
    List<User> getUsersByMajorAndGrade(Long majorId, Integer grade);
}
