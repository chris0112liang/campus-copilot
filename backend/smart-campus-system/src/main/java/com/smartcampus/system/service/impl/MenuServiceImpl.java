package com.smartcampus.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.common.cache.CacheHelper;
import com.smartcampus.common.cache.CacheNames;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.model.vo.MenuTreeVO;
import com.smartcampus.system.entity.Menu;
import com.smartcampus.system.mapper.MenuMapper;
import com.smartcampus.system.mapper.RoleMenuMapper;
import com.smartcampus.system.mapper.UserRoleMapper;
import com.smartcampus.system.service.MenuService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 菜单服务实现类
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 实现菜单管理的业务逻辑，包括菜单树构建、权限验证等功能
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class MenuServiceImpl implements MenuService {

    private final MenuMapper menuMapper;
    private final RoleMenuMapper roleMenuMapper;
    private final UserRoleMapper userRoleMapper;

    @Autowired(required = false)
    private CacheHelper cacheHelper;

    @Override
    public List<Menu> listMenuTree(String menuName, Integer status) {
        // 如果有查询条件，不使用缓存
        if (StringUtils.hasText(menuName) || status != null) {
            return queryMenuTree(menuName, status);
        }
        
        // 无条件查询，使用缓存（1小时）
        if (cacheHelper != null) {
            return cacheHelper.getList(
                CacheNames.MENU + "tree",
                key -> queryMenuTree(null, null),
                1, TimeUnit.HOURS
            );
        }
        
        return queryMenuTree(null, null);
    }

    /**
     * 查询菜单树（不使用缓存）
     */
    private List<Menu> queryMenuTree(String menuName, Integer status) {
        LambdaQueryWrapper<Menu> wrapper = new LambdaQueryWrapper<>();
        
        // 条件查询
        if (StringUtils.hasText(menuName)) {
            wrapper.like(Menu::getMenuName, menuName);
        }
        if (status != null) {
            wrapper.eq(Menu::getStatus, status);
        }
        
        // 按排序号升序
        wrapper.orderByAsc(Menu::getOrderNum);
        
        List<Menu> allMenus = menuMapper.selectList(wrapper);
        
        // 构建树形结构（从根节点开始，parentId=0）
        return buildTree(allMenus, 0L);
    }

    @Override
    public List<Menu> listMenuTreeByUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不能为空或小于等于0");
        }
        
        // 查询用户可见的菜单列表
        List<Menu> menus = menuMapper.selectMenusByUserId(userId);
        
        // 构建树形结构
        return buildTree(menus, 0L);
    }

    @Override
    public List<Menu> listMenusByUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不能为空或小于等于0");
        }
        return menuMapper.selectMenusByUserId(userId);
    }

    @Override
    public List<Menu> listMenusByRoleId(Long roleId) {
        if (roleId == null || roleId <= 0) {
            throw new IllegalArgumentException("角色ID不能为空或小于等于0");
        }
        return menuMapper.selectMenusByRoleId(roleId);
    }

    @Override
    public Menu getMenuById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("菜单ID不能为空或小于等于0");
        }
        return menuMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean createMenu(Menu menu) {
        // 校验父菜单是否存在
        if (menu.getParentId() != null && menu.getParentId() > 0) {
            Menu parentMenu = menuMapper.selectById(menu.getParentId());
            if (parentMenu == null) {
                throw new BusinessException(ErrorCode.PARENT_MENU_NOT_FOUND);
            }
        }
        
        // 设置默认状态为启用
        if (menu.getStatus() == null) {
            menu.setStatus(1);
        }
        
        // 设置默认排序号
        if (menu.getOrderNum() == null) {
            menu.setOrderNum(0);
        }
        
        return menuMapper.insert(menu) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateMenu(Menu menu) {
        if (menu.getId() == null || menu.getId() <= 0) {
            throw new IllegalArgumentException("菜单ID不能为空或小于等于0");
        }
        
        // 检查菜单是否存在
        Menu existMenu = menuMapper.selectById(menu.getId());
        if (existMenu == null) {
            throw new BusinessException(ErrorCode.MENU_NOT_FOUND);
        }
        
        // 不能将父菜单设置为自己
        if (menu.getParentId() != null && menu.getParentId().equals(menu.getId())) {
            throw new BusinessException(ErrorCode.INVALID_PARENT_MENU);
        }
        
        // 校验父菜单是否存在
        if (menu.getParentId() != null && menu.getParentId() > 0) {
            Menu parentMenu = menuMapper.selectById(menu.getParentId());
            if (parentMenu == null) {
                throw new BusinessException(ErrorCode.PARENT_MENU_NOT_FOUND);
            }
        }
        
        return menuMapper.updateById(menu) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteMenu(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("菜单ID不能为空或小于等于0");
        }
        
        // 检查菜单是否存在
        Menu menu = menuMapper.selectById(id);
        if (menu == null) {
            throw new BusinessException(ErrorCode.MENU_NOT_FOUND);
        }
        
        // 检查是否有子菜单
        if (hasChildren(id)) {
            throw new BusinessException(ErrorCode.MENU_HAS_CHILDREN);
        }
        
        // 删除角色菜单关联
        roleMenuMapper.deleteByMenuId(id);
        
        // 逻辑删除菜单
        return menuMapper.deleteById(id) > 0;
    }

    @Override
    public Boolean hasChildren(Long menuId) {
        if (menuId == null || menuId <= 0) {
            return false;
        }
        
        LambdaQueryWrapper<Menu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Menu::getParentId, menuId);
        
        return menuMapper.selectCount(wrapper) > 0;
    }

    @Override
    public List<Menu> listAllMenus() {
        LambdaQueryWrapper<Menu> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Menu::getOrderNum);
        return menuMapper.selectList(wrapper);
    }

    /**
     * 递归构建菜单树
     *
     * @param allMenus 所有菜单列表
     * @param parentId 父菜单ID
     * @return 菜单树列表
     */
    private List<Menu> buildTree(List<Menu> allMenus, Long parentId) {
        if (allMenus == null || allMenus.isEmpty()) {
            return new ArrayList<>();
        }

        return allMenus.stream()
                .filter(menu -> menu.getParentId().equals(parentId))
                .peek(menu -> {
                    // 递归查找子菜单
                    buildTree(allMenus, menu.getId());
                    // 这里需要在Menu实体类中添加children字段，或者使用VO对象
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<MenuTreeVO> getMenuTreeByUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不能为空或小于等于0");
        }

        // 查询用户可见的菜单列表（只查询类型为1-目录和2-菜单的，过滤掉按钮）
        List<Menu> menus = menuMapper.selectMenusByUserId(userId).stream()
                .filter(menu -> menu.getType() != null && menu.getType() <= 2) // 只包含目录和菜单
                .collect(Collectors.toList());

        // 构建树形结构
        return buildMenuTreeVO(menus, 0L);
    }

    @Override
    public List<MenuTreeVO> buildMenuTreeVO(List<Menu> allMenus, Long parentId) {
        if (allMenus == null || allMenus.isEmpty()) {
            return new ArrayList<>();
        }

        return allMenus.stream()
                .filter(menu -> menu.getParentId().equals(parentId))
                .map(menu -> {
                    MenuTreeVO vo = new MenuTreeVO();
                    BeanUtils.copyProperties(menu, vo);

                    // 递归构建子菜单
                    List<MenuTreeVO> children = buildMenuTreeVO(allMenus, menu.getId());
                    vo.setChildren(children);

                    // 设置是否有子菜单标记
                    vo.setHasChildren(children != null && !children.isEmpty());

                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getPermissionsByUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不能为空或小于等于0");
        }

        // 1. 查询用户的所有角色
        LambdaQueryWrapper<com.smartcampus.system.entity.UserRole> userRoleWrapper = new LambdaQueryWrapper<>();
        userRoleWrapper.eq(com.smartcampus.system.entity.UserRole::getUserId, userId);
        List<com.smartcampus.system.entity.UserRole> userRoles = userRoleMapper.selectList(userRoleWrapper);

        if (userRoles.isEmpty()) {
            return new ArrayList<>();
        }

        // 2. 提取角色ID列表
        List<Long> roleIds = userRoles.stream()
                .map(com.smartcampus.system.entity.UserRole::getRoleId)
                .collect(Collectors.toList());

        // 3. 查询这些角色的所有菜单权限
        LambdaQueryWrapper<com.smartcampus.system.entity.RoleMenu> roleMenuWrapper = new LambdaQueryWrapper<>();
        roleMenuWrapper.in(com.smartcampus.system.entity.RoleMenu::getRoleId, roleIds);
        List<com.smartcampus.system.entity.RoleMenu> roleMenus = roleMenuMapper.selectList(roleMenuWrapper);

        if (roleMenus.isEmpty()) {
            return new ArrayList<>();
        }

        // 4. 提取菜单ID列表
        List<Long> menuIds = roleMenus.stream()
                .map(com.smartcampus.system.entity.RoleMenu::getMenuId)
                .distinct()
                .collect(Collectors.toList());

        // 5. 查询这些菜单，提取权限标识
        LambdaQueryWrapper<Menu> menuWrapper = new LambdaQueryWrapper<>();
        menuWrapper.in(Menu::getId, menuIds)
                .isNotNull(Menu::getPerms)
                .eq(Menu::getStatus, 1); // 只查询启用状态的菜单
        List<Menu> menus = menuMapper.selectList(menuWrapper);

        // 6. 提取权限标识并去重
        return menus.stream()
                .map(Menu::getPerms)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
    }
}
