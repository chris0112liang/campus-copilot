package com.smartcampus.system.service.impl;
import com.smartcampus.system.BaseTest;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.util.security.PasswordUtil;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import com.smartcampus.system.service.MenuService;
import com.smartcampus.system.service.RoleService;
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
 * UserServiceImpl 单元测试
 *
 * @author BaSui
 * @date 2025-10-09
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("用户服务测试")
class UserServiceImplTest extends BaseTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private MenuService menuService;

    @Mock
    private RoleService roleService;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword(PasswordUtil.encode("password123"));
        testUser.setRealName("测试用户");
        testUser.setEmail("test@example.com");
        testUser.setPhone("13800138000");
        testUser.setStatus(1);
    }

    @Test
    @DisplayName("根据ID获取用户 - 成功")
    void getUserById_success() {
        // Given
        when(userMapper.selectById(1L)).thenReturn(testUser);

        // When
        User result = userService.getUserById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("testuser", result.getUsername());
        verify(userMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("根据ID获取用户 - 用户不存在")
    void getUserById_userNotFound() {
        // Given
        when(userMapper.selectById(999L)).thenReturn(null);

        // When
        User result = userService.getUserById(999L);

        // Then
        assertNull(result);
        verify(userMapper, times(1)).selectById(999L);
    }

    @Test
    @DisplayName("根据用户名获取用户 - 成功")
    void getUserByUsername_success() {
        // Given
        when(userMapper.selectOne(any())).thenReturn(testUser);

        // When
        User result = userService.getUserByUsername("testuser");

        // Then
        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        verify(userMapper, times(1)).selectOne(any());
    }

    @Test
    @DisplayName("根据用户名获取用户 - 用户不存在")
    void getUserByUsername_userNotFound() {
        // Given
        when(userMapper.selectOne(any())).thenReturn(null);

        // When
        User result = userService.getUserByUsername("nonexistent");

        // Then
        assertNull(result);
        verify(userMapper, times(1)).selectOne(any());
    }

    @Test
    @DisplayName("分页查询用户列表 - 成功")
    void listUsers_success() {
        // Given
        Page<User> page = new Page<>(1L, 10L);
        page.setRecords(Collections.singletonList(testUser));
        page.setTotal(1);

        when(userMapper.selectPage(any(), any()))
            .thenReturn(page);

        // When
        Page<User> result = userService.listUsers(1L, 10L, "test", null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        verify(userMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("创建用户 - 成功")
    void createUser_success() {
        // Given
        User newUser = new User();
        newUser.setUsername("newuser");
        newUser.setPassword("password123");
        newUser.setRealName("新用户");
        newUser.setEmail("new@example.com");
        newUser.setStatus(1);

        when(userMapper.selectOne(any())).thenReturn(null);
        when(userMapper.selectCount(any())).thenReturn(0L);
        when(userMapper.insert(any(User.class))).thenReturn(1);

        // When
        Boolean result = userService.createUser(newUser);

        // Then
        assertTrue(result);
        assertNotNull(newUser.getPassword());
        assertTrue(PasswordUtil.matches("password123", newUser.getPassword()));
        verify(userMapper, times(1)).insert(any(User.class));
    }

    @Test
    @DisplayName("创建用户 - 用户名已存在")
    void createUser_usernameExists() {
        // Given
        when(userMapper.selectOne(any())).thenReturn(testUser);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> userService.createUser(testUser));
        assertEquals(ErrorCode.USERNAME_ALREADY_EXISTS.getCode(), exception.getCode());
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    @DisplayName("更新用户 - 成功")
    void updateUser_success() {
        // Given
        testUser.setRealName("更新后的名字");
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        // When
        Boolean result = userService.updateUser(testUser);

        // Then
        assertTrue(result);
        verify(userMapper, times(1)).updateById(any(User.class));
    }

    @Test
    @DisplayName("更新用户 - 用户不存在")
    void updateUser_userNotFound() {
        // Given
        when(userMapper.selectById(999L)).thenReturn(null);
        testUser.setId(999L);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> userService.updateUser(testUser));
        assertEquals(ErrorCode.USER_NOT_FOUND.getCode(), exception.getCode());
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    @DisplayName("删除用户 - 成功")
    void deleteUser_success() {
        // Given
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(userMapper.deleteById(1L)).thenReturn(1);

        // When
        Boolean result = userService.deleteUser(1L);

        // Then
        assertTrue(result);
        verify(userMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("删除用户 - 用户不存在")
    void deleteUser_userNotFound() {
        // Given
        when(userMapper.selectById(999L)).thenReturn(null);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> userService.deleteUser(999L));
        assertEquals(ErrorCode.USER_NOT_FOUND.getCode(), exception.getCode());
        verify(userMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("修改密码 - 已迁移到auth模块")
    @SuppressWarnings("deprecation") // 测试已弃用的方法以确保迁移提示正确
    void changePassword_success() {
        // When & Then - 期望抛出迁移提示异常（方法直接抛异常，不需要Mock）
        BusinessException exception = assertThrows(BusinessException.class,
            () -> userService.changePassword(1L, "password123", "newPassword123"));
        assertTrue(exception.getMessage().contains("密码管理功能已迁移到 auth 模块"),
            "应该提示密码管理功能已迁移");
    }

    @Test
    @DisplayName("修改密码 - 已迁移到auth模块（验证旧密码错误场景）")
    @SuppressWarnings("deprecation") // 测试已弃用的方法以确保迁移提示正确
    void changePassword_wrongOldPassword() {
        // When & Then - 期望抛出迁移提示异常
        BusinessException exception = assertThrows(BusinessException.class,
            () -> userService.changePassword(1L, "wrongPassword", "newPassword123"));
        assertTrue(exception.getMessage().contains("密码管理功能已迁移到 auth 模块"),
            "应该提示密码管理功能已迁移");
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    @DisplayName("获取用户权限 - 成功")
    void getUserPermissions_success() {
        // Given
        List<String> expectedPermissions = Arrays.asList(
            "system:user:query",
            "system:user:create",
            "system:user:update"
        );
        when(menuService.getPermissionsByUserId(1L)).thenReturn(expectedPermissions);

        // When
        List<String> result = userService.getUserPermissions(1L);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("system:user:query"));
        verify(menuService, times(1)).getPermissionsByUserId(1L);
    }

    @Test
    @DisplayName("获取用户角色 - 成功")
    void getUserRoles_success() {
        // Given
        List<String> expectedRoles = Arrays.asList("ROLE_ADMIN", "ROLE_USER");
        when(roleService.getRoleKeysByUserId(1L)).thenReturn(expectedRoles);

        // When
        List<String> result = userService.getUserRoles(1L);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("ROLE_ADMIN"));
        verify(roleService, times(1)).getRoleKeysByUserId(1L);
    }
}
