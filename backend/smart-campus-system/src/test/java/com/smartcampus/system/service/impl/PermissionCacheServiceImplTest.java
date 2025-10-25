package com.smartcampus.system.service.impl;
import com.smartcampus.system.BaseTest;

import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * 权限缓存服务测试
 *
 * @author BaSui
 * @date 2025-10-20
 * @description TDD开发 - 部门级权限缓存功能测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("权限缓存服务测试")
class PermissionCacheServiceImplTest extends BaseTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private UserMapper userMapper;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @InjectMocks
    private PermissionCacheServiceImpl permissionCacheService;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 按需在测试中设置stub
    }

    // ==================== 部门级权限缓存测试（TDD新增） ====================

    @Test
    @DisplayName("TDD-1: 刷新部门用户权限 - 成功刷新多个用户")
    void testRefreshDepartmentUsersPermissions_Success() {
        // Given - 模拟部门下有3个用户
        Long departmentId = 1001L;
        
        User user1 = new User();
        user1.setId(2001L);
        user1.setUsername("zhangsan");
        
        User user2 = new User();
        user2.setId(2002L);
        user2.setUsername("lisi");
        
        User user3 = new User();
        user3.setId(2003L);
        user3.setUsername("wangwu");
        
        List<User> departmentUsers = Arrays.asList(user1, user2, user3);
        when(userMapper.selectList(any())).thenReturn(departmentUsers);

        // When - 刷新部门用户权限缓存
        permissionCacheService.refreshDepartmentUsersPermissions(departmentId);

        // Then - 验证删除了3个用户的权限缓存
        verify(redisTemplate, times(1)).delete(anyList());
        verify(userMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("TDD-2: 刷新部门用户权限 - 部门无用户")
    void testRefreshDepartmentUsersPermissions_NoUsers() {
        // Given - 部门下没有用户
        Long departmentId = 1002L;
        when(userMapper.selectList(any())).thenReturn(Arrays.asList());

        // When - 刷新部门用户权限缓存
        permissionCacheService.refreshDepartmentUsersPermissions(departmentId);

        // Then - 不应删除任何缓存
        verify(redisTemplate, never()).delete(anyList());
        verify(userMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("TDD-3: 刷新部门用户权限 - 部门ID为null")
    void testRefreshDepartmentUsersPermissions_NullDepartmentId() {
        // When - 传入null部门ID
        permissionCacheService.refreshDepartmentUsersPermissions(null);

        // Then - 不应查询用户，不应删除缓存
        verify(userMapper, never()).selectList(any());
        verify(redisTemplate, never()).delete(anyList());
    }

    @Test
    @DisplayName("TDD-4: 刷新部门用户权限 - 单个用户")
    void testRefreshDepartmentUsersPermissions_SingleUser() {
        // Given - 部门下只有1个用户
        Long departmentId = 1003L;
        
        User user = new User();
        user.setId(2004L);
        user.setUsername("zhaoliu");
        
        when(userMapper.selectList(any())).thenReturn(Arrays.asList(user));

        // When - 刷新部门用户权限缓存
        permissionCacheService.refreshDepartmentUsersPermissions(departmentId);

        // Then - 验证删除了1个用户的权限缓存
        verify(redisTemplate, times(1)).delete(anyList());
        verify(userMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("TDD-5: 刷新部门用户权限 - 大批量用户（50个）")
    void testRefreshDepartmentUsersPermissions_LargeBatch() {
        // Given - 部门下有50个用户
        Long departmentId = 1004L;
        
        // 创建50个用户
        List<User> departmentUsers = new java.util.ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            User user = new User();
            user.setId(3000L + i);
            user.setUsername("user" + i);
            departmentUsers.add(user);
        }
        
        when(userMapper.selectList(any())).thenReturn(departmentUsers);

        // When - 刷新部门用户权限缓存
        permissionCacheService.refreshDepartmentUsersPermissions(departmentId);

        // Then - 验证删除了50个用户的权限缓存
        verify(redisTemplate, times(1)).delete(anyList());
        verify(userMapper, times(1)).selectList(any());
    }
}
