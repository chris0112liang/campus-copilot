package com.smartcampus.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.system.entity.UserRole;
import com.smartcampus.system.mapper.UserRoleMapper;
import com.smartcampus.system.service.PermissionDelegationService;
import com.smartcampus.system.service.UserRoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户角色关联服务实现类
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用户角色关联业务逻辑实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserRoleServiceImpl implements UserRoleService {

    private final UserRoleMapper userRoleMapper;
    
    /**
     * 权限委派服务（懒加载，避免循环依赖）
     * 用于获取用户通过委派获得的角色（权限继承功能）
     */
    @Autowired(required = false)
    @Lazy
    private PermissionDelegationService permissionDelegationService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignRole(Long userId, Long roleId) {
        if (userId == null || roleId == null) {
            log.warn("用户ID或角色ID为空");
            return false;
        }

        // 检查是否已存在该关联
        if (hasRole(userId, roleId)) {
            log.debug("用户已拥有该角色：userId={}, roleId={}", userId, roleId);
            return true;
        }

        // 创建关联记录
        UserRole userRole = new UserRole();
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        userRole.setCreateTime(LocalDateTime.now());

        int rows = userRoleMapper.insert(userRole);
        
        if (rows > 0) {
            log.info("角色分配成功：userId={}, roleId={}", userId, roleId);
            return true;
        } else {
            log.error("角色分配失败：userId={}, roleId={}", userId, roleId);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int assignRoles(Long userId, List<Long> roleIds) {
        if (userId == null || roleIds == null || roleIds.isEmpty()) {
            return 0;
        }

        int successCount = 0;
        for (Long roleId : roleIds) {
            if (assignRole(userId, roleId)) {
                successCount++;
            }
        }

        log.info("批量角色分配完成：userId={}, 成功={}/{}", 
                userId, successCount, roleIds.size());
        return successCount;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean revokeRole(Long userId, Long roleId) {
        if (userId == null || roleId == null) {
            return false;
        }

        LambdaQueryWrapper<UserRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserRole::getUserId, userId);
        queryWrapper.eq(UserRole::getRoleId, roleId);

        int rows = userRoleMapper.delete(queryWrapper);
        
        if (rows > 0) {
            log.info("角色取消成功：userId={}, roleId={}", userId, roleId);
            return true;
        }

        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int revokeAllRoles(Long userId) {
        if (userId == null) {
            return 0;
        }

        LambdaQueryWrapper<UserRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserRole::getUserId, userId);

        int rows = userRoleMapper.delete(queryWrapper);
        
        log.info("用户所有角色已取消：userId={}, 数量={}", userId, rows);
        return rows;
    }

    @Override
    public List<Long> getUserRoleIds(Long userId) {
        if (userId == null) {
            return new ArrayList<>();
        }

        // 1. 获取用户自己的角色
        LambdaQueryWrapper<UserRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserRole::getUserId, userId);

        List<UserRole> userRoles = userRoleMapper.selectList(queryWrapper);
        List<Long> ownRoleIds = userRoles.stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());

        // 2. 获取通过权限委派获得的角色（权限继承）⭐ 新增功能
        if (permissionDelegationService != null) {
            try {
                List<Long> delegatedRoleIds = permissionDelegationService.getDelegatedRoleIds(userId);
                
                // 3. 合并并去重
                Set<Long> allRoleIds = new HashSet<>(ownRoleIds);
                allRoleIds.addAll(delegatedRoleIds);
                
                log.debug("用户 {} 的角色：自有 {} 个，委派 {} 个，总计 {} 个", 
                         userId, ownRoleIds.size(), delegatedRoleIds.size(), allRoleIds.size());
                
                return new ArrayList<>(allRoleIds);
            } catch (Exception e) {
                // 如果获取委派角色失败，只返回用户自己的角色
                log.warn("获取用户 {} 的委派角色失败: {}", userId, e.getMessage());
            }
        }

        return ownRoleIds;
    }

    @Override
    public boolean hasRole(Long userId, Long roleId) {
        if (userId == null || roleId == null) {
            return false;
        }

        LambdaQueryWrapper<UserRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserRole::getUserId, userId);
        queryWrapper.eq(UserRole::getRoleId, roleId);

        Long count = userRoleMapper.selectCount(queryWrapper);
        return count != null && count > 0;
    }
}
