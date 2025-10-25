package com.smartcampus.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.system.entity.RoleMenu;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.entity.UserRole;
import com.smartcampus.system.mapper.RoleMapper;
import com.smartcampus.system.mapper.RoleMenuMapper;
import com.smartcampus.system.mapper.UserGroupUserMapper;
import com.smartcampus.system.mapper.UserMapper;
import com.smartcampus.system.mapper.UserRoleMapper;
import com.smartcampus.system.service.PermissionCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 权限缓存服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 动态权限加载功能 - Redis缓存管理实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionCacheServiceImpl implements PermissionCacheService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final UserRoleMapper userRoleMapper;
    private final RoleMenuMapper roleMenuMapper;
    private final UserGroupUserMapper userGroupUserMapper;
    private final UserMapper userMapper;
    private final RoleMapper roleMapper;

    private static final String PERMISSION_CACHE_PREFIX = "user:permissions:";
    private static final String ROLE_CACHE_PREFIX = "role:permissions:";
    private static final long CACHE_EXPIRE_HOURS = 24;

    @Override
    public void refreshUserPermissions(Long userId) {
        String cacheKey = PERMISSION_CACHE_PREFIX + userId;
        redisTemplate.delete(cacheKey);
        log.info("刷新用户权限缓存: userId={}", userId);
    }

    @Override
    public void batchRefreshUserPermissions(List<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        }

        List<String> keys = userIds.stream()
                .map(userId -> PERMISSION_CACHE_PREFIX + userId)
                .collect(Collectors.toList());

        redisTemplate.delete(keys);
        log.info("批量刷新用户权限缓存: userCount={}", userIds.size());
    }

    @Override
    public void refreshRoleUsersPermissions(Long roleId) {
        // 查询该角色下的所有用户
        List<Long> userIds = userRoleMapper.selectList(
                        new LambdaQueryWrapper<UserRole>()
                                .eq(UserRole::getRoleId, roleId))
                .stream()
                .map(UserRole::getUserId)
                .distinct()
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(userIds)) {
            log.info("角色下没有用户，无需刷新缓存: roleId={}", roleId);
            return;
        }

        batchRefreshUserPermissions(userIds);

        // 清除角色权限缓存
        String roleCacheKey = ROLE_CACHE_PREFIX + roleId;
        redisTemplate.delete(roleCacheKey);

        log.info("刷新角色相关的所有用户权限缓存: roleId={}, userCount={}", roleId, userIds.size());
    }

    @Override
    public void refreshMenuUsersPermissions(Long menuId) {
        // 查询包含该菜单的所有角色
        List<Long> roleIds = roleMenuMapper.selectList(
                        new LambdaQueryWrapper<RoleMenu>()
                                .eq(RoleMenu::getMenuId, menuId))
                .stream()
                .map(RoleMenu::getRoleId)
                .distinct()
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(roleIds)) {
            log.info("菜单未分配给任何角色，无需刷新缓存: menuId={}", menuId);
            return;
        }

        // 刷新所有相关角色的用户权限
        for (Long roleId : roleIds) {
            refreshRoleUsersPermissions(roleId);
        }

        log.info("刷新菜单相关的所有用户权限缓存: menuId={}, roleCount={}", menuId, roleIds.size());
    }

    @Override
    public void refreshUserGroupPermissions(Long userGroupId) {
        // 查询用户组下的所有用户
        List<Long> userIds = userGroupUserMapper.selectList(
                        new LambdaQueryWrapper<com.smartcampus.system.entity.UserGroupUser>()
                                .eq(com.smartcampus.system.entity.UserGroupUser::getUserGroupId, userGroupId))
                .stream()
                .map(com.smartcampus.system.entity.UserGroupUser::getUserId)
                .distinct()
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(userIds)) {
            log.info("用户组下没有用户，无需刷新缓存: userGroupId={}", userGroupId);
            return;
        }

        batchRefreshUserPermissions(userIds);
        log.info("刷新用户组相关的所有用户权限缓存: userGroupId={}, userCount={}", userGroupId, userIds.size());
    }

    @Override
    public void refreshDepartmentUsersPermissions(Long departmentId) {
        if (departmentId == null) {
            log.warn("部门ID为null，跳过刷新部门用户权限缓存");
            return;
        }

        // 查询部门下的所有用户
        // 注意：这里假设User实体有departmentId字段，实际需要根据数据库设计调整
        // 如果user表中没有department_id字段，可能需要通过中间表关联查询
        List<User> departmentUsers = queryDepartmentUsers(departmentId);

        if (CollectionUtils.isEmpty(departmentUsers)) {
            log.info("部门下没有用户，无需刷新缓存: departmentId={}", departmentId);
            return;
        }

        // 批量刷新用户权限缓存
        List<Long> userIds = departmentUsers.stream()
                .map(User::getId)
                .distinct()
                .collect(Collectors.toList());

        batchRefreshUserPermissions(userIds);
        log.info("刷新部门相关的所有用户权限缓存: departmentId={}, userCount={}", departmentId, userIds.size());
    }
    
    /**
     * 查询部门下的所有用户
     * <p>
     * 实现说明：基于V104迁移脚本，sys_user表已添加department_id字段，
     * 可以直接通过MyBatis-Plus的Lambda查询获取部门下的所有用户。
     * </p>
     *
     * @param departmentId 部门ID
     * @return 用户列表（如果部门下无用户则返回空列表）
     */
    private List<User> queryDepartmentUsers(Long departmentId) {
        log.debug("查询部门下的用户: departmentId={}", departmentId);
        
        // 使用MyBatis-Plus Lambda查询（User实体已添加departmentId字段）
        return userMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .eq(User::getDepartmentId, departmentId)
                        .eq(User::getDeleted, 0)
        );
    }

    @Override
    public void refreshAllUsersPermissions() {
        Set<String> keys = redisTemplate.keys(PERMISSION_CACHE_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
            log.warn("清空所有用户权限缓存: cacheCount={}", keys.size());
        }

        // 清除所有角色权限缓存
        Set<String> roleKeys = redisTemplate.keys(ROLE_CACHE_PREFIX + "*");
        if (roleKeys != null && !roleKeys.isEmpty()) {
            redisTemplate.delete(roleKeys);
            log.warn("清空所有角色权限缓存: cacheCount={}", roleKeys.size());
        }
    }

    @Override
    public Set<String> getUserPermissions(Long userId) {
        String cacheKey = PERMISSION_CACHE_PREFIX + userId;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof Set<?>) {
            Set<?> raw = (Set<?>) cached;
            // 强类型转换，避免unchecked告警
            return raw.stream().map(String::valueOf).collect(Collectors.toSet());
        }
        return Set.of();
    }

    @Override
    public boolean hasCache(Long userId) {
        String cacheKey = PERMISSION_CACHE_PREFIX + userId;
        Boolean exists = redisTemplate.hasKey(cacheKey);
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public void clearAllCache() {
        refreshAllUsersPermissions();
        log.warn("清除所有权限缓存完成");
    }

    @Override
    public String getCacheStats() {
        Set<String> userKeys = redisTemplate.keys(PERMISSION_CACHE_PREFIX + "*");
        Set<String> roleKeys = redisTemplate.keys(ROLE_CACHE_PREFIX + "*");

        int userCacheCount = userKeys != null ? userKeys.size() : 0;
        int roleCacheCount = roleKeys != null ? roleKeys.size() : 0;
        long totalUsers = userRoleMapper.selectCount(new LambdaQueryWrapper<>());
        long totalRoles = roleMapper.selectCount(new LambdaQueryWrapper<>());

        return String.format("权限缓存统计: 用户缓存=%d/%d, 角色缓存=%d/%d",
                userCacheCount, totalUsers, roleCacheCount, totalRoles);
    }

    /**
     * 设置权限缓存
     * 由其他服务调用，用于缓存用户权限
     *
     * @param userId      用户ID
     * @param permissions 权限集合
     */
    public void setUserPermissionsCache(Long userId, Set<String> permissions) {
        String cacheKey = PERMISSION_CACHE_PREFIX + userId;
        redisTemplate.opsForValue().set(cacheKey, permissions, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        log.debug("设置用户权限缓存: userId={}, permissionCount={}", userId, permissions.size());
    }

    /**
     * 设置角色权限缓存
     *
     * @param roleId      角色ID
     * @param permissions 权限集合
     */
    public void setRolePermissionsCache(Long roleId, Set<String> permissions) {
        String cacheKey = ROLE_CACHE_PREFIX + roleId;
        redisTemplate.opsForValue().set(cacheKey, permissions, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        log.debug("设置角色权限缓存: roleId={}, permissionCount={}", roleId, permissions.size());
    }
}
