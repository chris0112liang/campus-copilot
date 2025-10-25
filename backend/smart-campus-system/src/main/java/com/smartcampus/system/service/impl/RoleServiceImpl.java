package com.smartcampus.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.system.entity.Role;
import com.smartcampus.system.entity.UserRole;
import com.smartcampus.system.mapper.RoleMapper;
import com.smartcampus.system.mapper.RoleMenuMapper;
import com.smartcampus.system.mapper.UserRoleMapper;
import com.smartcampus.system.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色服务实现类
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 角色管理业务逻辑实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleMenuMapper roleMenuMapper;

    @Override
    public Role getRoleByKey(String roleKey) {
        if (roleKey == null || roleKey.trim().isEmpty()) {
            return null;
        }

        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Role::getRoleKey, roleKey.toUpperCase());
        queryWrapper.eq(Role::getStatus, 1);

        Role role = roleMapper.selectOne(queryWrapper);
        
        if (role != null) {
            log.debug("找到角色：roleKey={}, roleName={}, id={}", 
                    roleKey, role.getRoleName(), role.getId());
        } else {
            log.warn("角色不存在：roleKey={}", roleKey);
        }

        return role;
    }

    @Override
    public boolean existsByRoleKey(String roleKey) {
        if (roleKey == null || roleKey.trim().isEmpty()) {
            return false;
        }

        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Role::getRoleKey, roleKey.toUpperCase());
        queryWrapper.eq(Role::getStatus, 1);

        Long count = roleMapper.selectCount(queryWrapper);
        return count != null && count > 0;
    }

    @Override
    public Page<Role> listRoles(Long current, Long size, String roleName, String roleKey, Integer status) {
        Page<Role> page = new Page<>(current, size);
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(roleName)) {
            wrapper.like(Role::getRoleName, roleName);
        }
        if (StringUtils.hasText(roleKey)) {
            wrapper.like(Role::getRoleKey, roleKey);
        }
        if (status != null) {
            wrapper.eq(Role::getStatus, status);
        }

        wrapper.orderByDesc(Role::getCreateTime);

        return roleMapper.selectPage(page, wrapper);
    }

    @Override
    public List<Role> listAllRoles() {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getStatus, 1);
        wrapper.orderByAsc(Role::getRoleName);
        return roleMapper.selectList(wrapper);
    }

    @Override
    public Role getRoleById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("角色ID不能为空或小于等于0");
        }
        return roleMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean createRole(Role role) {
        // 校验角色标识是否已存在
        if (existsByRoleKey(role.getRoleKey())) {
            throw new BusinessException(ErrorCode.ROLE_KEY_ALREADY_EXISTS);
        }

        // 设置默认状态为启用
        if (role.getStatus() == null) {
            role.setStatus(1);
        }

        return roleMapper.insert(role) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateRole(Role role) {
        if (role.getId() == null || role.getId() <= 0) {
            throw new IllegalArgumentException("角色ID不能为空或小于等于0");
        }

        // 检查角色是否存在
        Role existRole = roleMapper.selectById(role.getId());
        if (existRole == null) {
            throw new BusinessException(ErrorCode.ROLE_NOT_FOUND);
        }

        // 如果修改了角色标识，需要检查新标识是否已存在
        if (!existRole.getRoleKey().equals(role.getRoleKey())) {
            if (existsByRoleKey(role.getRoleKey())) {
                throw new BusinessException(ErrorCode.ROLE_KEY_ALREADY_EXISTS);
            }
        }

        return roleMapper.updateById(role) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteRole(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("角色ID不能为空或小于等于0");
        }

        // 检查角色是否存在
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ErrorCode.ROLE_NOT_FOUND);
        }

        // 检查是否有用户关联
        LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserRole::getRoleId, id);
        Long count = userRoleMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException(ErrorCode.ROLE_HAS_USERS);
        }

        // 删除角色菜单关联
        roleMenuMapper.deleteByRoleId(id);

        // 逻辑删除角色
        return roleMapper.deleteById(id) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchDeleteRoles(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("角色ID列表不能为空");
        }

        for (Long id : ids) {
            deleteRole(id);
        }

        return true;
    }

    @Override
    public List<String> getRoleKeysByUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不能为空或小于等于0");
        }

        // 1. 查询用户的所有角色关联
        LambdaQueryWrapper<UserRole> userRoleWrapper = new LambdaQueryWrapper<>();
        userRoleWrapper.eq(UserRole::getUserId, userId);
        List<UserRole> userRoles = userRoleMapper.selectList(userRoleWrapper);

        if (userRoles.isEmpty()) {
            return new ArrayList<>();
        }

        // 2. 提取角色ID列表
        List<Long> roleIds = userRoles.stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());

        // 3. 查询这些角色的详细信息
        LambdaQueryWrapper<Role> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.in(Role::getId, roleIds)
                .eq(Role::getStatus, 1) ; // 只查询启用状态的角色
                
        List<Role> roles = roleMapper.selectList(roleWrapper);

        // 4. 提取角色标识并去重
        return roles.stream()
                .map(Role::getRoleKey)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
    }
}

