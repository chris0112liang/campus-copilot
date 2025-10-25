package com.smartcampus.system.service;

import com.smartcampus.common.model.vo.MenuTreeVO;
import com.smartcampus.system.entity.Menu;

import java.util.List;

/**
 * 菜单服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供菜单管理相关业务逻辑，包括菜单树构建、权限验证等功能
 */
public interface MenuService {

    /**
     * 查询菜单树（完整树形结构）
     *
     * @param menuName 菜单名称（模糊查询，可为空）
     * @param status 菜单状态（可为空）
     * @return 菜单树列表
     */
    List<Menu> listMenuTree(String menuName, Integer status);

    /**
     * 根据用户ID查询用户可见菜单树
     *
     * @param userId 用户ID
     * @return 菜单树列表
     */
    List<Menu> listMenuTreeByUserId(Long userId);

    /**
     * 根据用户ID查询用户可见菜单树（前端路由格式）
     *
     * @param userId 用户ID
     * @return 菜单树VO列表（前端路由格式）
     */
    List<MenuTreeVO> getMenuTreeByUserId(Long userId);

    /**
     * 根据用户ID查询用户拥有的菜单列表（扁平结构）
     *
     * @param userId 用户ID
     * @return 菜单列表
     */
    List<Menu> listMenusByUserId(Long userId);

    /**
     * 根据角色ID查询角色拥有的菜单列表
     *
     * @param roleId 角色ID
     * @return 菜单列表
     */
    List<Menu> listMenusByRoleId(Long roleId);

    /**
     * 根据ID查询菜单详情
     *
     * @param id 菜单ID
     * @return 菜单信息
     */
    Menu getMenuById(Long id);

    /**
     * 创建菜单
     *
     * @param menu 菜单信息
     * @return 创建成功返回 true
     */
    Boolean createMenu(Menu menu);

    /**
     * 更新菜单
     *
     * @param menu 菜单信息
     * @return 更新成功返回 true
     */
    Boolean updateMenu(Menu menu);

    /**
     * 删除菜单
     *
     * @param id 菜单ID
     * @return 删除成功返回 true
     * @throws com.smartcampus.common.core.exception.BusinessException 存在子菜单时抛出
     */
    Boolean deleteMenu(Long id);

    /**
     * 检查菜单是否有子菜单
     *
     * @param menuId 菜单ID
     * @return 有子菜单返回 true
     */
    Boolean hasChildren(Long menuId);

    /**
     * 查询所有菜单列表（扁平结构）
     *
     * @return 菜单列表
     */
    List<Menu> listAllMenus();

    /**
     * 根据用户ID获取用户权限标识列表
     *
     * @param userId 用户ID
     * @return 权限标识列表（如 ["system:user:query", "system:role:create"]）
     */
    List<String> getPermissionsByUserId(Long userId);

    /**
     * 构建菜单树形结构（VO格式）
     *
     * @param allMenus 所有菜单列表
     * @param parentId 父菜单ID
     * @return 菜单树VO列表
     */
    List<MenuTreeVO> buildMenuTreeVO(List<Menu> allMenus, Long parentId);
}
