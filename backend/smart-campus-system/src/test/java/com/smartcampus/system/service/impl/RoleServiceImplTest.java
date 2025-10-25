package com.smartcampus.system.service.impl;
import com.smartcampus.system.BaseTest;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.system.entity.Role;
import com.smartcampus.system.entity.UserRole;
import com.smartcampus.system.mapper.RoleMapper;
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
 * RoleServiceImpl 单元测试
 * 艹，这个Service方法还真不少，BaSui我给你测个底朝天！
 *
 * @author BaSui
 * @date 2025-10-09
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("角色服务测试")
class RoleServiceImplTest extends BaseTest {

    @Mock
    private RoleMapper roleMapper;

    @Mock
    private UserRoleMapper userRoleMapper;

    @Mock
    private RoleMenuMapper roleMenuMapper;

    @InjectMocks
    private RoleServiceImpl roleService;

    private Role testRole;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        testRole = new Role();
        testRole.setId(1L);
        testRole.setRoleName("系统管理员");
        testRole.setRoleKey("ROLE_ADMIN");
        testRole.setStatus(1);
        testRole.setRemark("系统管理员角色");
    }

    @Test
    @DisplayName("根据角色标识获取角色 - 成功")
    void getRoleByKey_success() {
        // Given
        when(roleMapper.selectOne(any())).thenReturn(testRole);

        // When
        Role result = roleService.getRoleByKey("ROLE_ADMIN");

        // Then
        assertNotNull(result);
        assertEquals("ROLE_ADMIN", result.getRoleKey());
        assertEquals("系统管理员", result.getRoleName());
        verify(roleMapper, times(1)).selectOne(any());
    }

    @Test
    @DisplayName("根据角色标识获取角色 - 角色不存在")
    void getRoleByKey_notFound() {
        // Given
        when(roleMapper.selectOne(any())).thenReturn(null);

        // When
        Role result = roleService.getRoleByKey("ROLE_NONEXIST");

        // Then
        assertNull(result);
        verify(roleMapper, times(1)).selectOne(any());
    }

    @Test
    @DisplayName("根据角色标识获取角色 - 参数为空")
    void getRoleByKey_nullParameter() {
        // When
        Role result1 = roleService.getRoleByKey(null);
        Role result2 = roleService.getRoleByKey("");
        Role result3 = roleService.getRoleByKey("   ");

        // Then
        assertNull(result1);
        assertNull(result2);
        assertNull(result3);
        verify(roleMapper, never()).selectOne(any());
    }

    @Test
    @DisplayName("判断角色标识是否存在 - 存在")
    void existsByRoleKey_exists() {
        // Given
        when(roleMapper.selectCount(any())).thenReturn(1L);

        // When
        boolean result = roleService.existsByRoleKey("ROLE_ADMIN");

        // Then
        assertTrue(result);
        verify(roleMapper, times(1)).selectCount(any());
    }

    @Test
    @DisplayName("判断角色标识是否存在 - 不存在")
    void existsByRoleKey_notExists() {
        // Given
        when(roleMapper.selectCount(any())).thenReturn(0L);

        // When
        boolean result = roleService.existsByRoleKey("ROLE_NONEXIST");

        // Then
        assertFalse(result);
        verify(roleMapper, times(1)).selectCount(any());
    }

    @Test
    @DisplayName("判断角色标识是否存在 - 参数为空")
    void existsByRoleKey_nullParameter() {
        // When
        boolean result1 = roleService.existsByRoleKey(null);
        boolean result2 = roleService.existsByRoleKey("");

        // Then
        assertFalse(result1);
        assertFalse(result2);
        verify(roleMapper, never()).selectCount(any());
    }

    @Test
    @DisplayName("分页查询角色 - 成功")
    void listRoles_success() {
        // Given
        Page<Role> page = new Page<>(1L, 10L);
        page.setRecords(Collections.singletonList(testRole));
        page.setTotal(1);

        when(roleMapper.selectPage(any(), any()))
            .thenReturn(page);

        // When
        Page<Role> result = roleService.listRoles(1L, 10L, "系统", "ADMIN", 1);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        verify(roleMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("查询所有角色 - 成功")
    void listAllRoles_success() {
        // Given
        List<Role> roles = Arrays.asList(testRole);
        when(roleMapper.selectList(any())).thenReturn(roles);

        // When
        List<Role> result = roleService.listAllRoles();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(roleMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("根据ID获取角色 - 成功")
    void getRoleById_success() {
        // Given
        when(roleMapper.selectById(1L)).thenReturn(testRole);

        // When
        Role result = roleService.getRoleById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("系统管理员", result.getRoleName());
        verify(roleMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("根据ID获取角色 - 角色不存在")
    void getRoleById_notFound() {
        // Given
        when(roleMapper.selectById(999L)).thenReturn(null);

        // When
        Role result = roleService.getRoleById(999L);

        // Then
        assertNull(result);
        verify(roleMapper, times(1)).selectById(999L);
    }

    @Test
    @DisplayName("根据ID获取角色 - 非法参数")
    void getRoleById_invalidParameter() {
        // When & Then
        IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class,
            () -> roleService.getRoleById(null));
        IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class,
            () -> roleService.getRoleById(0L));
        IllegalArgumentException exception3 = assertThrows(IllegalArgumentException.class,
            () -> roleService.getRoleById(-1L));

        assertTrue(exception1.getMessage().contains("不能为空"));
        assertTrue(exception2.getMessage().contains("小于等于0"));
        assertTrue(exception3.getMessage().contains("小于等于0"));
        verify(roleMapper, never()).selectById(anyLong());
    }

    @Test
    @DisplayName("创建角色 - 成功")
    void createRole_success() {
        // Given
        Role newRole = new Role();
        newRole.setRoleName("教务管理员");
        newRole.setRoleKey("ROLE_EDU_ADMIN");

        when(roleMapper.selectCount(any())).thenReturn(0L);
        when(roleMapper.insert(any(Role.class))).thenReturn(1);

        // When
        Boolean result = roleService.createRole(newRole);

        // Then
        assertTrue(result);
        assertEquals(1, newRole.getStatus()); // 默认状态应该是1
        verify(roleMapper, times(1)).insert(any(Role.class));
    }

    @Test
    @DisplayName("创建角色 - 角色标识已存在")
    void createRole_roleKeyExists() {
        // Given
        when(roleMapper.selectCount(any())).thenReturn(1L);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> roleService.createRole(testRole));
        assertEquals(ErrorCode.ROLE_KEY_ALREADY_EXISTS.getCode(), exception.getCode());
        verify(roleMapper, never()).insert(any(Role.class));
    }

    @Test
    @DisplayName("更新角色 - 成功")
    void updateRole_success() {
        // Given
        testRole.setRoleName("更新后的名称");
        when(roleMapper.selectById(1L)).thenReturn(testRole);
        // 注意：角色标识没有改变，不需要Mock selectCount
        when(roleMapper.updateById(any(Role.class))).thenReturn(1);

        // When
        Boolean result = roleService.updateRole(testRole);

        // Then
        assertTrue(result);
        verify(roleMapper, times(1)).updateById(any(Role.class));
    }

    @Test
    @DisplayName("更新角色 - 角色不存在")
    void updateRole_roleNotFound() {
        // Given
        when(roleMapper.selectById(999L)).thenReturn(null);
        testRole.setId(999L);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> roleService.updateRole(testRole));
        assertEquals(ErrorCode.ROLE_NOT_FOUND.getCode(), exception.getCode());
        verify(roleMapper, never()).updateById(any(Role.class));
    }

    @Test
    @DisplayName("更新角色 - 角色标识冲突")
    void updateRole_roleKeyConflict() {
        // Given
        Role existRole = new Role();
        existRole.setId(1L);
        existRole.setRoleKey("ROLE_ADMIN");

        Role updateRole = new Role();
        updateRole.setId(1L);
        updateRole.setRoleKey("ROLE_USER"); // 改成新的标识

        when(roleMapper.selectById(1L)).thenReturn(existRole);
        when(roleMapper.selectCount(any())).thenReturn(1L);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> roleService.updateRole(updateRole));
        assertEquals(ErrorCode.ROLE_KEY_ALREADY_EXISTS.getCode(), exception.getCode());
        verify(roleMapper, never()).updateById(any(Role.class));
    }

    @Test
    @DisplayName("更新角色 - 非法参数")
    void updateRole_invalidParameter() {
        // Given
        Role invalidRole = new Role();

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> roleService.updateRole(invalidRole));
        assertTrue(exception.getMessage().contains("不能为空"));
        verify(roleMapper, never()).updateById(any(Role.class));
    }

    @Test
    @DisplayName("删除角色 - 成功")
    void deleteRole_success() {
        // Given
        when(roleMapper.selectById(1L)).thenReturn(testRole);
        when(userRoleMapper.selectCount(any())).thenReturn(0L);
        when(roleMenuMapper.deleteByRoleId(1L)).thenReturn(1); // 返回int，不是void
        when(roleMapper.deleteById(1L)).thenReturn(1);

        // When
        Boolean result = roleService.deleteRole(1L);

        // Then
        assertTrue(result);
        verify(roleMapper, times(1)).deleteById(1L);
        verify(roleMenuMapper, times(1)).deleteByRoleId(1L);
    }

    @Test
    @DisplayName("删除角色 - 角色不存在")
    void deleteRole_roleNotFound() {
        // Given
        when(roleMapper.selectById(999L)).thenReturn(null);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> roleService.deleteRole(999L));
        assertEquals(ErrorCode.ROLE_NOT_FOUND.getCode(), exception.getCode());
        verify(roleMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("删除角色 - 有用户关联")
    void deleteRole_hasUsers() {
        // Given
        when(roleMapper.selectById(1L)).thenReturn(testRole);
        when(userRoleMapper.selectCount(any())).thenReturn(5L);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> roleService.deleteRole(1L));
        assertEquals(ErrorCode.ROLE_HAS_USERS.getCode(), exception.getCode());
        verify(roleMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("删除角色 - 非法参数")
    void deleteRole_invalidParameter() {
        // When & Then
        IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class,
            () -> roleService.deleteRole(null));
        IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class,
            () -> roleService.deleteRole(0L));

        assertTrue(exception1.getMessage().contains("不能为空"));
        assertTrue(exception2.getMessage().contains("小于等于0"));
        verify(roleMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("批量删除角色 - 成功")
    void batchDeleteRoles_success() {
        // Given
        List<Long> ids = Arrays.asList(1L, 2L, 3L);

        when(roleMapper.selectById(anyLong())).thenReturn(testRole);
        when(userRoleMapper.selectCount(any())).thenReturn(0L);
        when(roleMenuMapper.deleteByRoleId(anyLong())).thenReturn(1); // 返回int，不是void
        when(roleMapper.deleteById(anyLong())).thenReturn(1);

        // When
        Boolean result = roleService.batchDeleteRoles(ids);

        // Then
        assertTrue(result);
        verify(roleMapper, times(3)).deleteById(anyLong());
    }

    @Test
    @DisplayName("批量删除角色 - 参数为空")
    void batchDeleteRoles_emptyIds() {
        // When & Then
        IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class,
            () -> roleService.batchDeleteRoles(null));
        IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class,
            () -> roleService.batchDeleteRoles(Collections.emptyList()));

        assertTrue(exception1.getMessage().contains("不能为空"));
        assertTrue(exception2.getMessage().contains("不能为空"));
        verify(roleMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("获取用户角色标识列表 - 成功")
    void getRoleKeysByUserId_success() {
        // Given
        List<UserRole> userRoles = Arrays.asList(
            createUserRole(1L, 1L),
            createUserRole(1L, 2L)
        );
        // 创建完整的Role对象，避免Lambda缓存问题
        Role role1 = new Role();
        role1.setId(1L);
        role1.setRoleKey("ROLE_ADMIN");
        role1.setStatus(1);

        Role role2 = new Role();
        role2.setId(2L);
        role2.setRoleKey("ROLE_USER");
        role2.setStatus(1);

        List<Role> roles = Arrays.asList(role1, role2);

        when(userRoleMapper.selectList(any())).thenReturn(userRoles);
        when(roleMapper.selectList(any())).thenReturn(roles);

        // When
        List<String> result = roleService.getRoleKeysByUserId(1L);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("ROLE_ADMIN"));
        assertTrue(result.contains("ROLE_USER"));
        verify(userRoleMapper, times(1)).selectList(any());
        verify(roleMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("获取用户角色标识列表 - 用户无角色")
    void getRoleKeysByUserId_noRoles() {
        // Given
        when(userRoleMapper.selectList(any()))
            .thenReturn(Collections.emptyList());

        // When
        List<String> result = roleService.getRoleKeysByUserId(1L);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(userRoleMapper, times(1)).selectList(any());
        verify(roleMapper, never()).selectList(any());
    }

    @Test
    @DisplayName("获取用户角色标识列表 - 非法参数")
    void getRoleKeysByUserId_invalidParameter() {
        // When & Then
        IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class,
            () -> roleService.getRoleKeysByUserId(null));
        IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class,
            () -> roleService.getRoleKeysByUserId(0L));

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

}
