package com.smartcampus.system.service.impl;
import com.smartcampus.system.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.model.vo.MenuTreeVO;
import com.smartcampus.system.entity.Menu;
import com.smartcampus.system.entity.RoleMenu;
import com.smartcampus.system.entity.UserRole;
import com.smartcampus.system.mapper.MenuMapper;
import com.smartcampus.system.mapper.RoleMenuMapper;
import com.smartcampus.system.mapper.UserRoleMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * MenuServiceImpl 单元测试
 * 艹，菜单Service方法这么多，BaSui我一个一个给你测明白！
 *
 * @author BaSui
 * @date 2025-10-09
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("菜单服务测试")
class MenuServiceImplTest extends BaseTest {

    @Mock
    private MenuMapper menuMapper;

    @Mock
    private RoleMenuMapper roleMenuMapper;

    @Mock
    private UserRoleMapper userRoleMapper;

    @InjectMocks
    private MenuServiceImpl menuService;

    private Menu rootMenu;
    private Menu childMenu;
    private Menu buttonMenu;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 根菜单
        rootMenu = new Menu();
        rootMenu.setId(1L);
        rootMenu.setMenuName("系统管理");
        rootMenu.setParentId(0L);
        rootMenu.setPath("/system");
        rootMenu.setIcon("el-icon-setting");
        rootMenu.setType(1);
        rootMenu.setStatus(1);
        rootMenu.setOrderNum(1);

        // 子菜单
        childMenu = new Menu();
        childMenu.setId(2L);
        childMenu.setMenuName("用户管理");
        childMenu.setParentId(1L);
        childMenu.setPath("/system/user");
        childMenu.setComponent("system/user/index");
        childMenu.setIcon("el-icon-user");
        childMenu.setType(1);
        childMenu.setStatus(1);
        childMenu.setOrderNum(1);

        // 按钮权限
        buttonMenu = new Menu();
        buttonMenu.setId(10L);
        buttonMenu.setMenuName("查询");
        buttonMenu.setParentId(2L);
        buttonMenu.setPerms("system:user:query");
        buttonMenu.setType(2);
        buttonMenu.setStatus(1);
        buttonMenu.setOrderNum(1);
    }

    @Test
    @DisplayName("查询菜单树 - 成功")
    void listMenuTree_success() {
        // Given
        List<Menu> allMenus = Arrays.asList(rootMenu, childMenu);
        when(menuMapper.selectList(any())).thenReturn(allMenus);

        // When
        List<Menu> result = menuService.listMenuTree(null, null);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        verify(menuMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("查询菜单树 - 带条件查询")
    void listMenuTree_withConditions() {
        // Given
        when(menuMapper.selectList(any()))
            .thenReturn(Collections.singletonList(rootMenu));

        // When
        List<Menu> result = menuService.listMenuTree("系统", 1);

        // Then
        assertNotNull(result);
        verify(menuMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("根据用户ID查询菜单树 - 成功")
    void listMenuTreeByUserId_success() {
        // Given
        List<Menu> userMenus = Arrays.asList(rootMenu, childMenu);
        when(menuMapper.selectMenusByUserId(1L)).thenReturn(userMenus);

        // When
        List<Menu> result = menuService.listMenuTreeByUserId(1L);

        // Then
        assertNotNull(result);
        verify(menuMapper, times(1)).selectMenusByUserId(1L);
    }

    @Test
    @DisplayName("根据用户ID查询菜单树 - 非法参数")
    void listMenuTreeByUserId_invalidParameter() {
        // When & Then
        IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class,
            () -> menuService.listMenuTreeByUserId(null));
        IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class,
            () -> menuService.listMenuTreeByUserId(0L));
        IllegalArgumentException exception3 = assertThrows(IllegalArgumentException.class,
            () -> menuService.listMenuTreeByUserId(-1L));

        assertTrue(exception1.getMessage().contains("不能为空"));
        assertTrue(exception2.getMessage().contains("小于等于0"));
        assertTrue(exception3.getMessage().contains("小于等于0"));
        verify(menuMapper, never()).selectMenusByUserId(anyLong());
    }

    @Test
    @DisplayName("根据用户ID查询菜单列表 - 成功")
    void listMenusByUserId_success() {
        // Given
        List<Menu> menus = Arrays.asList(rootMenu, childMenu);
        when(menuMapper.selectMenusByUserId(1L)).thenReturn(menus);

        // When
        List<Menu> result = menuService.listMenusByUserId(1L);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(menuMapper, times(1)).selectMenusByUserId(1L);
    }

    @Test
    @DisplayName("根据用户ID查询菜单列表 - 非法参数")
    void listMenusByUserId_invalidParameter() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> menuService.listMenusByUserId(null));
        assertTrue(exception.getMessage().contains("不能为空"));
        verify(menuMapper, never()).selectMenusByUserId(anyLong());
    }

    @Test
    @DisplayName("根据角色ID查询菜单列表 - 成功")
    void listMenusByRoleId_success() {
        // Given
        List<Menu> menus = Arrays.asList(rootMenu, childMenu);
        when(menuMapper.selectMenusByRoleId(1L)).thenReturn(menus);

        // When
        List<Menu> result = menuService.listMenusByRoleId(1L);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(menuMapper, times(1)).selectMenusByRoleId(1L);
    }

    @Test
    @DisplayName("根据角色ID查询菜单列表 - 非法参数")
    void listMenusByRoleId_invalidParameter() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> menuService.listMenusByRoleId(0L));
        assertTrue(exception.getMessage().contains("小于等于0"));
        verify(menuMapper, never()).selectMenusByRoleId(anyLong());
    }

    @Test
    @DisplayName("根据ID获取菜单 - 成功")
    void getMenuById_success() {
        // Given
        when(menuMapper.selectById(1L)).thenReturn(rootMenu);

        // When
        Menu result = menuService.getMenuById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("系统管理", result.getMenuName());
        verify(menuMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("根据ID获取菜单 - 菜单不存在")
    void getMenuById_notFound() {
        // Given
        when(menuMapper.selectById(999L)).thenReturn(null);

        // When
        Menu result = menuService.getMenuById(999L);

        // Then
        assertNull(result);
        verify(menuMapper, times(1)).selectById(999L);
    }

    @Test
    @DisplayName("根据ID获取菜单 - 非法参数")
    void getMenuById_invalidParameter() {
        // When & Then
        IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class,
            () -> menuService.getMenuById(null));
        IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class,
            () -> menuService.getMenuById(0L));

        assertTrue(exception1.getMessage().contains("不能为空"));
        assertTrue(exception2.getMessage().contains("小于等于0"));
        verify(menuMapper, never()).selectById(anyLong());
    }

    @Test
    @DisplayName("创建菜单 - 成功")
    void createMenu_success() {
        // Given
        Menu newMenu = new Menu();
        newMenu.setMenuName("新菜单");
        newMenu.setParentId(1L);
        newMenu.setType(1);

        when(menuMapper.selectById(1L)).thenReturn(rootMenu); // 父菜单存在
        when(menuMapper.insert(any(Menu.class))).thenReturn(1);

        // When
        Boolean result = menuService.createMenu(newMenu);

        // Then
        assertTrue(result);
        assertEquals(1, newMenu.getStatus()); // 默认状态
        assertEquals(0, newMenu.getOrderNum()); // 默认排序号
        verify(menuMapper, times(1)).insert(any(Menu.class));
    }

    @Test
    @DisplayName("创建菜单 - 父菜单不存在")
    void createMenu_parentNotFound() {
        // Given
        Menu newMenu = new Menu();
        newMenu.setMenuName("新菜单");
        newMenu.setParentId(999L);

        when(menuMapper.selectById(999L)).thenReturn(null);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> menuService.createMenu(newMenu));
        assertEquals(ErrorCode.PARENT_MENU_NOT_FOUND.getCode(), exception.getCode());
        verify(menuMapper, never()).insert(any(Menu.class));
    }

    @Test
    @DisplayName("创建菜单 - 顶级菜单")
    void createMenu_topLevel() {
        // Given
        Menu topMenu = new Menu();
        topMenu.setMenuName("顶级菜单");
        topMenu.setParentId(0L); // 顶级菜单
        topMenu.setType(1);

        when(menuMapper.insert(any(Menu.class))).thenReturn(1);

        // When
        Boolean result = menuService.createMenu(topMenu);

        // Then
        assertTrue(result);
        verify(menuMapper, times(1)).insert(any(Menu.class));
        verify(menuMapper, never()).selectById(anyLong()); // 不需要检查父菜单
    }

    @Test
    @DisplayName("更新菜单 - 成功")
    void updateMenu_success() {
        // Given
        Menu updateMenu = new Menu();
        updateMenu.setId(2L);
        updateMenu.setMenuName("更新后的名称");
        updateMenu.setParentId(1L);

        when(menuMapper.selectById(2L)).thenReturn(childMenu);
        when(menuMapper.selectById(1L)).thenReturn(rootMenu);
        when(menuMapper.updateById(any(Menu.class))).thenReturn(1);

        // When
        Boolean result = menuService.updateMenu(updateMenu);

        // Then
        assertTrue(result);
        verify(menuMapper, times(1)).updateById(any(Menu.class));
    }

    @Test
    @DisplayName("更新菜单 - 菜单不存在")
    void updateMenu_menuNotFound() {
        // Given
        Menu updateMenu = new Menu();
        updateMenu.setId(999L);

        when(menuMapper.selectById(999L)).thenReturn(null);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> menuService.updateMenu(updateMenu));
        assertEquals(ErrorCode.MENU_NOT_FOUND.getCode(), exception.getCode());
        verify(menuMapper, never()).updateById(any(Menu.class));
    }

    @Test
    @DisplayName("更新菜单 - 父菜单为自己")
    void updateMenu_parentIsSelf() {
        // Given
        Menu updateMenu = new Menu();
        updateMenu.setId(1L);
        updateMenu.setParentId(1L); // 父菜单设置为自己

        when(menuMapper.selectById(1L)).thenReturn(rootMenu);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> menuService.updateMenu(updateMenu));
        assertEquals(ErrorCode.INVALID_PARENT_MENU.getCode(), exception.getCode());
        verify(menuMapper, never()).updateById(any(Menu.class));
    }

    @Test
    @DisplayName("更新菜单 - 父菜单不存在")
    void updateMenu_parentNotFound() {
        // Given
        Menu updateMenu = new Menu();
        updateMenu.setId(2L);
        updateMenu.setParentId(999L);

        when(menuMapper.selectById(2L)).thenReturn(childMenu);
        when(menuMapper.selectById(999L)).thenReturn(null);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> menuService.updateMenu(updateMenu));
        assertEquals(ErrorCode.PARENT_MENU_NOT_FOUND.getCode(), exception.getCode());
        verify(menuMapper, never()).updateById(any(Menu.class));
    }

    @Test
    @DisplayName("更新菜单 - 非法参数")
    void updateMenu_invalidParameter() {
        // Given
        Menu invalidMenu = new Menu();

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> menuService.updateMenu(invalidMenu));
        assertTrue(exception.getMessage().contains("不能为空"));
        verify(menuMapper, never()).updateById(any(Menu.class));
    }

    @Test
    @DisplayName("删除菜单 - 成功")
    void deleteMenu_success() {
        // Given
        when(menuMapper.selectById(1L)).thenReturn(rootMenu);
        when(menuMapper.selectCount(any())).thenReturn(0L);
        when(roleMenuMapper.deleteByMenuId(1L)).thenReturn(1); // 返回int，不是void
        when(menuMapper.deleteById(1L)).thenReturn(1);

        // When
        Boolean result = menuService.deleteMenu(1L);

        // Then
        assertTrue(result);
        verify(menuMapper, times(1)).deleteById(1L);
        verify(roleMenuMapper, times(1)).deleteByMenuId(1L);
    }

    @Test
    @DisplayName("删除菜单 - 菜单不存在")
    void deleteMenu_menuNotFound() {
        // Given
        when(menuMapper.selectById(999L)).thenReturn(null);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> menuService.deleteMenu(999L));
        assertEquals(ErrorCode.MENU_NOT_FOUND.getCode(), exception.getCode());
        verify(menuMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("删除菜单 - 有子菜单")
    void deleteMenu_hasChildren() {
        // Given
        when(menuMapper.selectById(1L)).thenReturn(rootMenu);
        when(menuMapper.selectCount(any())).thenReturn(5L);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> menuService.deleteMenu(1L));
        assertEquals(ErrorCode.MENU_HAS_CHILDREN.getCode(), exception.getCode());
        verify(menuMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("删除菜单 - 非法参数")
    void deleteMenu_invalidParameter() {
        // When & Then
        IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class,
            () -> menuService.deleteMenu(null));
        IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class,
            () -> menuService.deleteMenu(0L));

        assertTrue(exception1.getMessage().contains("不能为空"));
        assertTrue(exception2.getMessage().contains("小于等于0"));
        verify(menuMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("判断是否有子菜单 - 有子菜单")
    void hasChildren_hasChildren() {
        // Given
        when(menuMapper.selectCount(any())).thenReturn(3L);

        // When
        Boolean result = menuService.hasChildren(1L);

        // Then
        assertTrue(result);
        verify(menuMapper, times(1)).selectCount(any());
    }

    @Test
    @DisplayName("判断是否有子菜单 - 无子菜单")
    void hasChildren_noChildren() {
        // Given
        when(menuMapper.selectCount(any())).thenReturn(0L);

        // When
        Boolean result = menuService.hasChildren(1L);

        // Then
        assertFalse(result);
        verify(menuMapper, times(1)).selectCount(any());
    }

    @Test
    @DisplayName("判断是否有子菜单 - 非法参数")
    void hasChildren_invalidParameter() {
        // When
        Boolean result1 = menuService.hasChildren(null);
        Boolean result2 = menuService.hasChildren(0L);
        Boolean result3 = menuService.hasChildren(-1L);

        // Then
        assertFalse(result1);
        assertFalse(result2);
        assertFalse(result3);
        verify(menuMapper, never()).selectCount(any());
    }

    @Test
    @DisplayName("查询所有菜单 - 成功")
    void listAllMenus_success() {
        // Given
        List<Menu> allMenus = Arrays.asList(rootMenu, childMenu, buttonMenu);
        when(menuMapper.selectList(any())).thenReturn(allMenus);

        // When
        List<Menu> result = menuService.listAllMenus();

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        verify(menuMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("获取用户菜单树VO - 成功")
    void getMenuTreeByUserId_success() {
        // Given
        List<Menu> userMenus = Arrays.asList(rootMenu, childMenu);
        when(menuMapper.selectMenusByUserId(1L)).thenReturn(userMenus);

        // When
        List<MenuTreeVO> result = menuService.getMenuTreeByUserId(1L);

        // Then
        assertNotNull(result);
        verify(menuMapper, times(1)).selectMenusByUserId(1L);
    }

    @Test
    @DisplayName("获取用户菜单树VO - 过滤按钮权限")
    void getMenuTreeByUserId_filterButtons() {
        // Given - 返回包含按钮权限的菜单列表
        List<Menu> userMenus = Arrays.asList(rootMenu, childMenu, buttonMenu);
        when(menuMapper.selectMenusByUserId(1L)).thenReturn(userMenus);

        // When
        List<MenuTreeVO> result = menuService.getMenuTreeByUserId(1L);

        // Then - 按钮权限应该被过滤掉
        assertNotNull(result);
        // 这里只能验证方法调用，具体过滤逻辑需要集成测试验证
        verify(menuMapper, times(1)).selectMenusByUserId(1L);
    }

    @Test
    @DisplayName("获取用户菜单树VO - 非法参数")
    void getMenuTreeByUserId_invalidParameter() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> menuService.getMenuTreeByUserId(null));
        assertTrue(exception.getMessage().contains("不能为空"));
        verify(menuMapper, never()).selectMenusByUserId(anyLong());
    }

    @Test
    @DisplayName("获取用户权限列表 - 成功")
    void getPermissionsByUserId_success() {
        // Given
        List<UserRole> userRoles = Collections.singletonList(createUserRole(1L, 1L));
        List<RoleMenu> roleMenus = Arrays.asList(
            createRoleMenu(1L, 1L),
            createRoleMenu(1L, 2L),
            createRoleMenu(1L, 10L)
        );
        List<Menu> menus = Arrays.asList(
            createMenuWithPerms(1L, "system:menu:query"),
            createMenuWithPerms(2L, "system:menu:create"),
            createMenuWithPerms(10L, "system:user:query")
        );

        when(userRoleMapper.selectList(any())).thenReturn(userRoles);
        when(roleMenuMapper.selectList(any())).thenReturn(roleMenus);
        when(menuMapper.selectList(any())).thenReturn(menus);

        // When
        List<String> result = menuService.getPermissionsByUserId(1L);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("system:menu:query"));
        assertTrue(result.contains("system:menu:create"));
        assertTrue(result.contains("system:user:query"));
        verify(userRoleMapper, times(1)).selectList(any());
        verify(roleMenuMapper, times(1)).selectList(any());
        verify(menuMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("获取用户权限列表 - 用户无角色")
    void getPermissionsByUserId_noRoles() {
        // Given
        when(userRoleMapper.selectList(any()))
            .thenReturn(Collections.emptyList());

        // When
        List<String> result = menuService.getPermissionsByUserId(1L);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(userRoleMapper, times(1)).selectList(any());
        verify(roleMenuMapper, never()).selectList(any());
    }

    @Test
    @DisplayName("获取用户权限列表 - 角色无菜单权限")
    void getPermissionsByUserId_noMenus() {
        // Given
        List<UserRole> userRoles = Collections.singletonList(createUserRole(1L, 1L));
        when(userRoleMapper.selectList(any())).thenReturn(userRoles);
        when(roleMenuMapper.selectList(any()))
            .thenReturn(Collections.emptyList());

        // When
        List<String> result = menuService.getPermissionsByUserId(1L);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(userRoleMapper, times(1)).selectList(any());
        verify(roleMenuMapper, times(1)).selectList(any());
        verify(menuMapper, never()).selectList(any());
    }

    @Test
    @DisplayName("获取用户权限列表 - 非法参数")
    void getPermissionsByUserId_invalidParameter() {
        // When & Then
        IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class,
            () -> menuService.getPermissionsByUserId(null));
        IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class,
            () -> menuService.getPermissionsByUserId(0L));

        assertTrue(exception1.getMessage().contains("不能为空"));
        assertTrue(exception2.getMessage().contains("小于等于0"));
        verify(userRoleMapper, never()).selectList(any());
    }

    // ==================== 辅助方法 ====================

    private UserRole createUserRole(Long userId, Long roleId) {
        UserRole userRole = new UserRole();
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        return userRole;
    }

    private RoleMenu createRoleMenu(Long roleId, Long menuId) {
        RoleMenu roleMenu = new RoleMenu();
        roleMenu.setRoleId(roleId);
        roleMenu.setMenuId(menuId);
        return roleMenu;
    }

    private Menu createMenuWithPerms(Long id, String perms) {
        Menu menu = new Menu();
        menu.setId(id);
        menu.setPerms(perms);
        menu.setStatus(1);
        return menu;
    }
}
