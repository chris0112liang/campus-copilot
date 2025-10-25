package com.smartcampus.system.service.impl;
import com.smartcampus.system.BaseTest;

import com.smartcampus.system.entity.UserRole;
import com.smartcampus.system.mapper.UserRoleMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * UserRoleServiceImpl 单元测试
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用户角色关联服务实现类的单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("用户角色关联服务测试")
class UserRoleServiceImplTest extends BaseTest {

    @Mock
    private UserRoleMapper userRoleMapper;

    @InjectMocks
    private UserRoleServiceImpl userRoleService;

    private Long testUserId;
    private Long testRoleId;
    private UserRole testUserRole;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        testUserId = 1L;
        testRoleId = 1L;

        testUserRole = new UserRole();
        testUserRole.setUserId(testUserId);
        testUserRole.setRoleId(testRoleId);
        testUserRole.setCreateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("分配角色 - 成功场景")
    void assignRole_Success() {
        // Arrange - 角色不存在
        when(userRoleMapper.selectCount(any())).thenReturn(0L);
        when(userRoleMapper.insert(any(UserRole.class))).thenReturn(1);

        // Act
        boolean result = userRoleService.assignRole(testUserId, testRoleId);

        // Assert
        assertTrue(result, "分配角色应该成功");
        verify(userRoleMapper, times(1)).selectCount(any());
        verify(userRoleMapper, times(1)).insert(any(UserRole.class));
    }

    @Test
    @DisplayName("分配角色 - 角色已存在")
    void assignRole_RoleExists() {
        // Arrange - 角色已存在
        when(userRoleMapper.selectCount(any())).thenReturn(1L);

        // Act
        boolean result = userRoleService.assignRole(testUserId, testRoleId);

        // Assert
        assertTrue(result, "角色已存在应返回true");
        verify(userRoleMapper, times(1)).selectCount(any());
        verify(userRoleMapper, never()).insert(any(UserRole.class));
    }

    @Test
    @DisplayName("分配角色 - 用户ID为空")
    void assignRole_UserIdNull() {
        // Act
        boolean result = userRoleService.assignRole(null, testRoleId);

        // Assert
        assertFalse(result, "用户ID为空应返回false");
        verify(userRoleMapper, never()).insert(any(UserRole.class));
    }

    @Test
    @DisplayName("分配角色 - 角色ID为空")
    void assignRole_RoleIdNull() {
        // Act
        boolean result = userRoleService.assignRole(testUserId, null);

        // Assert
        assertFalse(result, "角色ID为空应返回false");
        verify(userRoleMapper, never()).insert(any(UserRole.class));
    }

    @Test
    @DisplayName("分配角色 - 插入失败")
    void assignRole_InsertFailed() {
        // Arrange
        when(userRoleMapper.selectCount(any())).thenReturn(0L);
        when(userRoleMapper.insert(any(UserRole.class))).thenReturn(0);

        // Act
        boolean result = userRoleService.assignRole(testUserId, testRoleId);

        // Assert
        assertFalse(result, "插入失败应返回false");
        verify(userRoleMapper, times(1)).insert(any(UserRole.class));
    }

    @Test
    @DisplayName("批量分配角色 - 成功场景")
    void assignRoles_Success() {
        // Arrange
        List<Long> roleIds = Arrays.asList(1L, 2L, 3L);
        when(userRoleMapper.selectCount(any())).thenReturn(0L);
        when(userRoleMapper.insert(any(UserRole.class))).thenReturn(1);

        // Act
        int result = userRoleService.assignRoles(testUserId, roleIds);

        // Assert
        assertEquals(3, result, "应成功分配3个角色");
        verify(userRoleMapper, times(3)).selectCount(any());
        verify(userRoleMapper, times(3)).insert(any(UserRole.class));
    }

    @Test
    @DisplayName("批量分配角色 - 用户ID为空")
    void assignRoles_UserIdNull() {
        // Act
        int result = userRoleService.assignRoles(null, Arrays.asList(1L, 2L));

        // Assert
        assertEquals(0, result, "用户ID为空应返回0");
        verify(userRoleMapper, never()).insert(any(UserRole.class));
    }

    @Test
    @DisplayName("批量分配角色 - 角色ID列表为空")
    void assignRoles_RoleIdsNull() {
        // Act
        int result = userRoleService.assignRoles(testUserId, null);

        // Assert
        assertEquals(0, result, "角色ID列表为空应返回0");
        verify(userRoleMapper, never()).insert(any(UserRole.class));
    }

    @Test
    @DisplayName("批量分配角色 - 角色ID列表为空列表")
    void assignRoles_RoleIdsEmpty() {
        // Act
        int result = userRoleService.assignRoles(testUserId, Collections.emptyList());

        // Assert
        assertEquals(0, result, "角色ID列表为空应返回0");
        verify(userRoleMapper, never()).insert(any(UserRole.class));
    }

    @Test
    @DisplayName("批量分配角色 - 部分成功")
    void assignRoles_PartialSuccess() {
        // Arrange
        List<Long> roleIds = Arrays.asList(1L, 2L, 3L);
        when(userRoleMapper.selectCount(any())).thenReturn(0L);
        when(userRoleMapper.insert(any(UserRole.class)))
                .thenReturn(1)
                .thenReturn(0)
                .thenReturn(1);

        // Act
        int result = userRoleService.assignRoles(testUserId, roleIds);

        // Assert
        assertEquals(2, result, "应成功分配2个角色（第2个失败）");
        verify(userRoleMapper, times(3)).insert(any(UserRole.class));
    }

    @Test
    @DisplayName("取消角色 - 成功场景")
    void revokeRole_Success() {
        // Arrange
        when(userRoleMapper.delete(any())).thenReturn(1);

        // Act
        boolean result = userRoleService.revokeRole(testUserId, testRoleId);

        // Assert
        assertTrue(result, "取消角色应该成功");
        verify(userRoleMapper, times(1)).delete(any());
    }

    @Test
    @DisplayName("取消角色 - 用户ID为空")
    void revokeRole_UserIdNull() {
        // Act
        boolean result = userRoleService.revokeRole(null, testRoleId);

        // Assert
        assertFalse(result, "用户ID为空应返回false");
        verify(userRoleMapper, never()).delete(any());
    }

    @Test
    @DisplayName("取消角色 - 角色ID为空")
    void revokeRole_RoleIdNull() {
        // Act
        boolean result = userRoleService.revokeRole(testUserId, null);

        // Assert
        assertFalse(result, "角色ID为空应返回false");
        verify(userRoleMapper, never()).delete(any());
    }

    @Test
    @DisplayName("取消角色 - 角色不存在")
    void revokeRole_NotExists() {
        // Arrange
        when(userRoleMapper.delete(any())).thenReturn(0);

        // Act
        boolean result = userRoleService.revokeRole(testUserId, testRoleId);

        // Assert
        assertFalse(result, "角色不存在应返回false");
        verify(userRoleMapper, times(1)).delete(any());
    }

    @Test
    @DisplayName("取消所有角色 - 成功场景")
    void revokeAllRoles_Success() {
        // Arrange
        when(userRoleMapper.delete(any())).thenReturn(3);

        // Act
        int result = userRoleService.revokeAllRoles(testUserId);

        // Assert
        assertEquals(3, result, "应取消3个角色");
        verify(userRoleMapper, times(1)).delete(any());
    }

    @Test
    @DisplayName("取消所有角色 - 用户ID为空")
    void revokeAllRoles_UserIdNull() {
        // Act
        int result = userRoleService.revokeAllRoles(null);

        // Assert
        assertEquals(0, result, "用户ID为空应返回0");
        verify(userRoleMapper, never()).delete(any());
    }

    @Test
    @DisplayName("取消所有角色 - 用户无角色")
    void revokeAllRoles_NoRoles() {
        // Arrange
        when(userRoleMapper.delete(any())).thenReturn(0);

        // Act
        int result = userRoleService.revokeAllRoles(testUserId);

        // Assert
        assertEquals(0, result, "用户无角色应返回0");
        verify(userRoleMapper, times(1)).delete(any());
    }

    @Test
    @DisplayName("获取用户角色ID列表 - 成功场景")
    void getUserRoleIds_Success() {
        // Arrange
        List<UserRole> userRoles = Arrays.asList(
                createUserRole(testUserId, 1L),
                createUserRole(testUserId, 2L),
                createUserRole(testUserId, 3L)
        );
        when(userRoleMapper.selectList(any())).thenReturn(userRoles);

        // Act
        List<Long> result = userRoleService.getUserRoleIds(testUserId);

        // Assert
        assertEquals(3, result.size(), "应返回3个角色ID");
        assertTrue(result.containsAll(Arrays.asList(1L, 2L, 3L)), "应包含正确的角色ID");
        verify(userRoleMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("获取用户角色ID列表 - 用户ID为空")
    void getUserRoleIds_UserIdNull() {
        // Act
        List<Long> result = userRoleService.getUserRoleIds(null);

        // Assert
        assertTrue(result.isEmpty(), "用户ID为空应返回空列表");
        verify(userRoleMapper, never()).selectList(any());
    }

    @Test
    @DisplayName("获取用户角色ID列表 - 用户无角色")
    void getUserRoleIds_NoRoles() {
        // Arrange
        when(userRoleMapper.selectList(any())).thenReturn(Collections.emptyList());

        // Act
        List<Long> result = userRoleService.getUserRoleIds(testUserId);

        // Assert
        assertTrue(result.isEmpty(), "用户无角色应返回空列表");
        verify(userRoleMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("检查用户是否拥有角色 - 存在")
    void hasRole_True() {
        // Arrange
        when(userRoleMapper.selectCount(any())).thenReturn(1L);

        // Act
        boolean result = userRoleService.hasRole(testUserId, testRoleId);

        // Assert
        assertTrue(result, "用户拥有该角色应返回true");
        verify(userRoleMapper, times(1)).selectCount(any());
    }

    @Test
    @DisplayName("检查用户是否拥有角色 - 不存在")
    void hasRole_False() {
        // Arrange
        when(userRoleMapper.selectCount(any())).thenReturn(0L);

        // Act
        boolean result = userRoleService.hasRole(testUserId, testRoleId);

        // Assert
        assertFalse(result, "用户不拥有该角色应返回false");
        verify(userRoleMapper, times(1)).selectCount(any());
    }

    @Test
    @DisplayName("检查用户是否拥有角色 - 用户ID为空")
    void hasRole_UserIdNull() {
        // Act
        boolean result = userRoleService.hasRole(null, testRoleId);

        // Assert
        assertFalse(result, "用户ID为空应返回false");
        verify(userRoleMapper, never()).selectCount(any());
    }

    @Test
    @DisplayName("检查用户是否拥有角色 - 角色ID为空")
    void hasRole_RoleIdNull() {
        // Act
        boolean result = userRoleService.hasRole(testUserId, null);

        // Assert
        assertFalse(result, "角色ID为空应返回false");
        verify(userRoleMapper, never()).selectCount(any());
    }

    @Test
    @DisplayName("检查用户是否拥有角色 - 计数为null")
    void hasRole_CountNull() {
        // Arrange
        when(userRoleMapper.selectCount(any())).thenReturn(null);

        // Act
        boolean result = userRoleService.hasRole(testUserId, testRoleId);

        // Assert
        assertFalse(result, "计数为null应返回false");
        verify(userRoleMapper, times(1)).selectCount(any());
    }

    // ========== 辅助方法 ==========

    /**
     * 创建UserRole对象
     */
    private UserRole createUserRole(Long userId, Long roleId) {
        UserRole userRole = new UserRole();
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        userRole.setCreateTime(LocalDateTime.now());
        return userRole;
    }
}
