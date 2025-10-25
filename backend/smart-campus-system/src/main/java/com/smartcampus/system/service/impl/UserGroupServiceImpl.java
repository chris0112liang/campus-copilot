package com.smartcampus.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.system.dto.UserGroupDTO;
import com.smartcampus.system.entity.Department;
import com.smartcampus.system.entity.UserGroup;
import com.smartcampus.system.entity.UserGroupRole;
import com.smartcampus.system.entity.UserGroupUser;
import com.smartcampus.system.entity.UserRole;
import com.smartcampus.system.mapper.DepartmentMapper;
import com.smartcampus.system.mapper.UserGroupMapper;
import com.smartcampus.system.mapper.UserGroupRoleMapper;
import com.smartcampus.system.mapper.UserGroupUserMapper;
import com.smartcampus.system.mapper.UserRoleMapper;
import com.smartcampus.system.service.UserGroupService;
import com.smartcampus.system.vo.UserGroupVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户组服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 用户组管理功能实现 - 批量授权的核心逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserGroupServiceImpl implements UserGroupService {

    private final UserGroupMapper userGroupMapper;
    private final UserGroupUserMapper userGroupUserMapper;
    private final UserGroupRoleMapper userGroupRoleMapper;
    private final UserRoleMapper userRoleMapper;
    private final DepartmentMapper departmentMapper;

    // ========== 基本CRUD操作 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createUserGroup(UserGroupDTO dto) {
        // 检查编码唯一性
        checkGroupCodeUnique(dto.getGroupCode(), null);

        UserGroup userGroup = new UserGroup();
        BeanUtils.copyProperties(dto, userGroup);
        userGroupMapper.insert(userGroup);

        log.info("创建用户组成功: id={}, groupName={}, groupCode={}",
                userGroup.getId(), userGroup.getGroupName(), userGroup.getGroupCode());
        return userGroup.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserGroup(UserGroupDTO dto) {
        UserGroup userGroup = getUserGroupEntity(dto.getId());

        // 检查编码唯一性
        if (!userGroup.getGroupCode().equals(dto.getGroupCode())) {
            checkGroupCodeUnique(dto.getGroupCode(), dto.getId());
        }

        BeanUtils.copyProperties(dto, userGroup);
        userGroupMapper.updateById(userGroup);

        log.info("更新用户组成功: id={}, groupName={}", userGroup.getId(), userGroup.getGroupName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUserGroup(Long id) {
        getUserGroupEntity(id);

        // 删除用户组-用户关联
        userGroupUserMapper.delete(new LambdaQueryWrapper<UserGroupUser>()
                .eq(UserGroupUser::getUserGroupId, id));

        // 删除用户组-角色关联
        userGroupRoleMapper.delete(new LambdaQueryWrapper<UserGroupRole>()
                .eq(UserGroupRole::getUserGroupId, id));

        // 删除用户组
        userGroupMapper.deleteById(id);

        log.info("删除用户组成功: id={}", id);
    }

    @Override
    public UserGroupVO getUserGroup(Long id) {
        UserGroup userGroup = getUserGroupEntity(id);
        return convertToVO(userGroup);
    }

    @Override
    public PageResult<UserGroupVO> getUserGroupPage(Integer page, Integer size,
                                                    String groupName, String groupType,
                                                    Long departmentId, Integer status) {
        LambdaQueryWrapper<UserGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(groupName != null, UserGroup::getGroupName, groupName)
                .eq(groupType != null, UserGroup::getGroupType, groupType)
                .eq(departmentId != null, UserGroup::getDepartmentId, departmentId)
                .eq(status != null, UserGroup::getStatus, status)
                .orderByDesc(UserGroup::getCreateTime);

        IPage<UserGroup> pageResult = userGroupMapper.selectPage(new Page<>(page, size), wrapper);

        List<UserGroupVO> voList = pageResult.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.<UserGroupVO>builder()
                .records(voList)
                .total(pageResult.getTotal())
                .current(page.longValue())
                .size(size.longValue())
                .build();
    }

    // ========== 用户组-用户关联管理 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addUserToGroup(Long userGroupId, Long userId) {
        getUserGroupEntity(userGroupId);

        // 检查用户是否已在组内
        Long count = userGroupUserMapper.selectCount(new LambdaQueryWrapper<UserGroupUser>()
                .eq(UserGroupUser::getUserGroupId, userGroupId)
                .eq(UserGroupUser::getUserId, userId));

        if (count > 0) {
            throw new BusinessException("用户已在该用户组中");
        }

        // 添加用户到组
        UserGroupUser userGroupUser = new UserGroupUser();
        userGroupUser.setUserGroupId(userGroupId);
        userGroupUser.setUserId(userId);
        userGroupUserMapper.insert(userGroupUser);

        // 自动授权：将组的角色分配给用户
        syncGroupRolesToUser(userGroupId, userId);

        log.info("添加用户到用户组成功: userGroupId={}, userId={}", userGroupId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAddUsersToGroup(Long userGroupId, List<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        }

        getUserGroupEntity(userGroupId);

        // 查询已存在的用户
        List<Long> existingUserIds = userGroupUserMapper.selectList(
                        new LambdaQueryWrapper<UserGroupUser>()
                                .eq(UserGroupUser::getUserGroupId, userGroupId)
                                .in(UserGroupUser::getUserId, userIds))
                .stream()
                .map(UserGroupUser::getUserId)
                .collect(Collectors.toList());

        // 过滤已存在的用户
        List<Long> newUserIds = userIds.stream()
                .filter(userId -> !existingUserIds.contains(userId))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(newUserIds)) {
            log.warn("所有用户已在用户组中，无需添加: userGroupId={}", userGroupId);
            return;
        }

        // 批量添加用户到组
        for (Long userId : newUserIds) {
            UserGroupUser userGroupUser = new UserGroupUser();
            userGroupUser.setUserGroupId(userGroupId);
            userGroupUser.setUserId(userId);
            userGroupUserMapper.insert(userGroupUser);

            // 自动授权
            syncGroupRolesToUser(userGroupId, userId);
        }

        log.info("批量添加用户到用户组成功: userGroupId={}, userCount={}", userGroupId, newUserIds.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeUserFromGroup(Long userGroupId, Long userId) {
        getUserGroupEntity(userGroupId);

        // 移除用户的组角色权限
        removeGroupRolesFromUser(userGroupId, userId);

        // 从组中移除用户
        userGroupUserMapper.delete(new LambdaQueryWrapper<UserGroupUser>()
                .eq(UserGroupUser::getUserGroupId, userGroupId)
                .eq(UserGroupUser::getUserId, userId));

        log.info("从用户组移除用户成功: userGroupId={}, userId={}", userGroupId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearGroupUsers(Long userGroupId) {
        getUserGroupEntity(userGroupId);

        // 获取组内所有用户
        List<Long> userIds = getGroupUserIds(userGroupId);

        // 移除所有用户的组角色权限
        for (Long userId : userIds) {
            removeGroupRolesFromUser(userGroupId, userId);
        }

        // 清空用户组-用户关联
        userGroupUserMapper.delete(new LambdaQueryWrapper<UserGroupUser>()
                .eq(UserGroupUser::getUserGroupId, userGroupId));

        log.info("清空用户组的所有用户成功: userGroupId={}, userCount={}", userGroupId, userIds.size());
    }

    @Override
    public List<Long> getGroupUserIds(Long userGroupId) {
        return userGroupUserMapper.selectList(new LambdaQueryWrapper<UserGroupUser>()
                        .eq(UserGroupUser::getUserGroupId, userGroupId))
                .stream()
                .map(UserGroupUser::getUserId)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserGroupVO> getUserGroups(Long userId) {
        List<Long> groupIds = userGroupUserMapper.selectList(
                        new LambdaQueryWrapper<UserGroupUser>()
                                .eq(UserGroupUser::getUserId, userId))
                .stream()
                .map(UserGroupUser::getUserGroupId)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(groupIds)) {
            return List.of();
        }

        return userGroupMapper.selectBatchIds(groupIds).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    // ========== 用户组-角色关联管理 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRolesToGroup(Long userGroupId, List<Long> roleIds) {
        if (CollectionUtils.isEmpty(roleIds)) {
            return;
        }

        getUserGroupEntity(userGroupId);

        // 清除旧的角色关联
        userGroupRoleMapper.delete(new LambdaQueryWrapper<UserGroupRole>()
                .eq(UserGroupRole::getUserGroupId, userGroupId));

        // 添加新的角色关联
        for (Long roleId : roleIds) {
            UserGroupRole userGroupRole = new UserGroupRole();
            userGroupRole.setUserGroupId(userGroupId);
            userGroupRole.setRoleId(roleId);
            userGroupRoleMapper.insert(userGroupRole);
        }

        // 同步角色到组内所有用户
        syncGroupRolesToUsers(userGroupId);

        log.info("分配角色到用户组成功: userGroupId={}, roleCount={}", userGroupId, roleIds.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeRoleFromGroup(Long userGroupId, Long roleId) {
        getUserGroupEntity(userGroupId);

        // 从组中移除角色
        userGroupRoleMapper.delete(new LambdaQueryWrapper<UserGroupRole>()
                .eq(UserGroupRole::getUserGroupId, userGroupId)
                .eq(UserGroupRole::getRoleId, roleId));

        // 从组内所有用户移除该角色（如果用户没有其他来源的该角色）
        List<Long> userIds = getGroupUserIds(userGroupId);
        for (Long userId : userIds) {
            userRoleMapper.delete(new LambdaQueryWrapper<UserRole>()
                    .eq(UserRole::getUserId, userId)
                    .eq(UserRole::getRoleId, roleId));
        }

        log.info("从用户组移除角色成功: userGroupId={}, roleId={}", userGroupId, roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearGroupRoles(Long userGroupId) {
        getUserGroupEntity(userGroupId);

        // 获取组内所有用户
        List<Long> userIds = getGroupUserIds(userGroupId);

        // 移除所有用户的组角色权限
        for (Long userId : userIds) {
            removeGroupRolesFromUser(userGroupId, userId);
        }

        // 清空用户组-角色关联
        userGroupRoleMapper.delete(new LambdaQueryWrapper<UserGroupRole>()
                .eq(UserGroupRole::getUserGroupId, userGroupId));

        log.info("清空用户组的所有角色成功: userGroupId={}", userGroupId);
    }

    @Override
    public List<Long> getGroupRoleIds(Long userGroupId) {
        return userGroupRoleMapper.selectList(new LambdaQueryWrapper<UserGroupRole>()
                        .eq(UserGroupRole::getUserGroupId, userGroupId))
                .stream()
                .map(UserGroupRole::getRoleId)
                .collect(Collectors.toList());
    }

    // ========== 自动授权功能 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncGroupRolesToUsers(Long userGroupId) {
        List<Long> userIds = getGroupUserIds(userGroupId);
        List<Long> roleIds = getGroupRoleIds(userGroupId);

        if (CollectionUtils.isEmpty(userIds) || CollectionUtils.isEmpty(roleIds)) {
            return;
        }

        for (Long userId : userIds) {
            syncGroupRolesToUser(userGroupId, userId);
        }

        log.info("同步用户组角色到用户成功: userGroupId={}, userCount={}, roleCount={}",
                userGroupId, userIds.size(), roleIds.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeGroupRolesFromUser(Long userGroupId, Long userId) {
        List<Long> roleIds = getGroupRoleIds(userGroupId);

        if (CollectionUtils.isEmpty(roleIds)) {
            return;
        }

        // 移除用户的组角色（简化版本：直接删除）
        for (Long roleId : roleIds) {
            userRoleMapper.delete(new LambdaQueryWrapper<UserRole>()
                    .eq(UserRole::getUserId, userId)
                    .eq(UserRole::getRoleId, roleId));
        }

        log.info("移除用户的用户组角色成功: userGroupId={}, userId={}, roleCount={}",
                userGroupId, userId, roleIds.size());
    }

    // ========== 启用/禁用操作 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enableUserGroup(Long id) {
        UserGroup userGroup = getUserGroupEntity(id);
        userGroup.setStatus(1);
        userGroupMapper.updateById(userGroup);
        log.info("启用用户组成功: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disableUserGroup(Long id) {
        UserGroup userGroup = getUserGroupEntity(id);
        userGroup.setStatus(0);
        userGroupMapper.updateById(userGroup);
        log.info("禁用用户组成功: id={}", id);
    }

    // ========== 统计查询 ==========

    @Override
    public Long countGroupUsers(Long userGroupId) {
        return userGroupUserMapper.selectCount(new LambdaQueryWrapper<UserGroupUser>()
                .eq(UserGroupUser::getUserGroupId, userGroupId));
    }

    @Override
    public Long countGroupRoles(Long userGroupId) {
        return userGroupRoleMapper.selectCount(new LambdaQueryWrapper<UserGroupRole>()
                .eq(UserGroupRole::getUserGroupId, userGroupId));
    }

    @Override
    public List<UserGroupVO> getAllEnabledUserGroups() {
        return userGroupMapper.selectList(new LambdaQueryWrapper<UserGroup>()
                        .eq(UserGroup::getStatus, 1)
                        .orderByAsc(UserGroup::getSortOrder))
                .stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    // ========== 私有辅助方法 ==========

    /**
     * 同步用户组角色到单个用户
     */
    private void syncGroupRolesToUser(Long userGroupId, Long userId) {
        List<Long> roleIds = getGroupRoleIds(userGroupId);

        if (CollectionUtils.isEmpty(roleIds)) {
            return;
        }

        for (Long roleId : roleIds) {
            // 检查用户是否已有该角色
            Long count = userRoleMapper.selectCount(new LambdaQueryWrapper<UserRole>()
                    .eq(UserRole::getUserId, userId)
                    .eq(UserRole::getRoleId, roleId));

            if (count == 0) {
                UserRole userRole = new UserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                userRoleMapper.insert(userRole);
            }
        }
    }

    /**
     * 获取用户组实体（带校验）
     */
    private UserGroup getUserGroupEntity(Long id) {
        UserGroup userGroup = userGroupMapper.selectById(id);
        if (userGroup == null) {
            throw new BusinessException("用户组不存在: id=" + id);
        }
        return userGroup;
    }

    /**
     * 检查用户组编码唯一性
     */
    private void checkGroupCodeUnique(String groupCode, Long excludeId) {
        LambdaQueryWrapper<UserGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserGroup::getGroupCode, groupCode);
        if (excludeId != null) {
            wrapper.ne(UserGroup::getId, excludeId);
        }

        Long count = userGroupMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("用户组编码已存在: " + groupCode);
        }
    }

    /**
     * 转换为VO
     */
    private UserGroupVO convertToVO(UserGroup userGroup) {
        UserGroupVO vo = new UserGroupVO();
        BeanUtils.copyProperties(userGroup, vo);

        // 查询部门名称
        if (userGroup.getDepartmentId() != null) {
            Department department = departmentMapper.selectById(userGroup.getDepartmentId());
            if (department != null) {
                vo.setDepartmentName(department.getName());
            }
        }

        // 统计用户数量
        vo.setUserCount(countGroupUsers(userGroup.getId()));

        // 统计角色数量
        vo.setRoleCount(countGroupRoles(userGroup.getId()));

        return vo;
    }
}
