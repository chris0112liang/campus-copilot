package com.smartcampus.system.service.impl;

import com.smartcampus.system.entity.RoleMenu;
import com.smartcampus.system.mapper.RoleMenuMapper;
import com.smartcampus.system.service.RoleMenuService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色菜单关联服务实现类
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 实现角色菜单关联管理功能
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class RoleMenuServiceImpl implements RoleMenuService {

    private final RoleMenuMapper roleMenuMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean assignMenusToRole(Long roleId, List<Long> menuIds) {
        if (roleId == null || roleId <= 0) {
            throw new IllegalArgumentException("角色ID不能为空或小于等于0");
        }
        
        // 1. 删除旧的角色菜单关联
        roleMenuMapper.deleteByRoleId(roleId);
        
        // 2. 如果菜单ID列表为空或null，则仅删除不插入
        if (menuIds == null || menuIds.isEmpty()) {
            return true;
        }
        
        // 3. 批量插入新的角色菜单关联
        List<RoleMenu> roleMenus = menuIds.stream()
                .map(menuId -> {
                    RoleMenu roleMenu = new RoleMenu();
                    roleMenu.setRoleId(roleId);
                    roleMenu.setMenuId(menuId);
                    return roleMenu;
                })
                .collect(Collectors.toList());
        
        return roleMenuMapper.batchInsert(roleMenus) > 0;
    }

    @Override
    public List<Long> listMenuIdsByRoleId(Long roleId) {
        if (roleId == null || roleId <= 0) {
            return new ArrayList<>();
        }
        return roleMenuMapper.selectMenuIdsByRoleId(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteByRoleId(Long roleId) {
        if (roleId == null || roleId <= 0) {
            throw new IllegalArgumentException("角色ID不能为空或小于等于0");
        }
        return roleMenuMapper.deleteByRoleId(roleId) >= 0;
    }
}
