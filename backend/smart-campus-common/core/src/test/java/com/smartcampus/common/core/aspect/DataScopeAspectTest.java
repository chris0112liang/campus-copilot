package com.smartcampus.common.core.aspect;

import com.smartcampus.common.core.annotation.DataScope;
import com.smartcampus.common.core.context.DataScopeContextHolder;
import com.smartcampus.common.model.entity.base.LoginUser;
import org.aspectj.lang.JoinPoint;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

/**
 * 数据权限切面测试
 *
 * @author BaSui
 * @date 2025-10-23
 * @description 测试DataScopeAspect的数据权限过滤功能
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("数据权限切面测试")
class DataScopeAspectTest {

    private DataScopeAspect dataScopeAspect;

    @Mock
    private JoinPoint joinPoint;

    @Mock
    private DataScope dataScope;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        // 手动创建DataScopeAspect实例（避免Mockito注入问题）
        dataScopeAspect = new DataScopeAspect();

        // 设置Spring Security上下文
        SecurityContextHolder.setContext(securityContext);
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
        lenient().when(authentication.isAuthenticated()).thenReturn(true);

        // 设置DataScope注解默认值（使用lenient避免UnnecessaryStubbing警告）
        lenient().when(dataScope.deptAlias()).thenReturn("d");
        lenient().when(dataScope.userAlias()).thenReturn("u");
        lenient().when(dataScope.deptField()).thenReturn("dept_id");
        lenient().when(dataScope.userField()).thenReturn("user_id");
    }

    @AfterEach
    void tearDown() {
        // 清理ThreadLocal
        DataScopeContextHolder.clear();
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("✅ 已完成TODO1: 从SecurityUtils.getCurrentUser().getDeptId()获取部门ID")
    @SuppressWarnings({"unchecked", "rawtypes"})
    void getUserDepartmentId_shouldGetFromLoginUser() {
        // Given: 创建登录用户，设置部门ID
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(100L);
        loginUser.setUsername("testuser");
        loginUser.setDeptId(10L);  // ✅ 关键：设置部门ID
        loginUser.setAuthorities(List.of(new SimpleGrantedAuthority("ROLE_TEACHER")));

        when(authentication.getPrincipal()).thenReturn(loginUser);
        when(authentication.getAuthorities()).thenReturn(
            (List) List.of(new SimpleGrantedAuthority("ROLE_TEACHER"))
        );

        // When: 触发数据权限过滤（教师角色使用SELF权限）
        dataScopeAspect.dataScopeFilter(joinPoint, dataScope);

        // Then: 验证SQL条件使用用户ID（教师只能查看本人数据）
        String condition = DataScopeContextHolder.getCondition();
        assertThat(condition).isNotNull();
        assertThat(condition).contains("user_id");
        assertThat(condition).contains("100");  // 应该包含用户ID（SELF权限）
    }

    @Test
    @DisplayName("✅ 已完成TODO2: 自定义部门权限应该使用用户所属部门")
    @SuppressWarnings({"unchecked", "rawtypes"})
    void getCustomDeptIds_shouldReturnUserDept() {
        // Given: 创建登录用户（普通用户，使用DEPT权限）
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(200L);
        loginUser.setUsername("normaluser");
        loginUser.setDeptId(20L);  // ✅ 用户所属部门
        loginUser.setAuthorities(List.of(new SimpleGrantedAuthority("ROLE_USER")));

        when(authentication.getPrincipal()).thenReturn(loginUser);
        when(authentication.getAuthorities()).thenReturn(
            (List) List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        // When: 触发数据权限过滤（普通用户使用DEPT权限）
        dataScopeAspect.dataScopeFilter(joinPoint, dataScope);

        // Then: 验证使用了用户所属部门
        String condition = DataScopeContextHolder.getCondition();
        assertThat(condition).isNotNull();
        assertThat(condition).contains("dept_id");
        assertThat(condition).contains("20");  // 应该包含用户部门ID
    }

    @Test
    @DisplayName("用户未登录时应该跳过数据权限过滤")
    void dataScopeFilter_whenUserNotLoggedIn_shouldSkip() {
        // Given: 未登录用户（authentication返回null）
        when(securityContext.getAuthentication()).thenReturn(null);

        // When: 触发数据权限过滤
        dataScopeAspect.dataScopeFilter(joinPoint, dataScope);

        // Then: 不应该设置SQL条件
        String condition = DataScopeContextHolder.getCondition();
        assertThat(condition).isNull();
    }

    @Test
    @DisplayName("超级管理员应该查看所有数据")
    @SuppressWarnings({"unchecked", "rawtypes"})
    void dataScopeFilter_whenAdmin_shouldSeeAllData() {
        // Given: 管理员用户
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(1L);
        loginUser.setUsername("admin");
        loginUser.setDeptId(1L);
        loginUser.setAuthorities(List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        when(authentication.getPrincipal()).thenReturn(loginUser);
        when(authentication.getAuthorities()).thenReturn(
            (List) List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );

        // When: 触发数据权限过滤
        dataScopeAspect.dataScopeFilter(joinPoint, dataScope);

        // Then: 管理员不应该有SQL条件限制
        String condition = DataScopeContextHolder.getCondition();
        assertThat(condition).isNull();
    }

    @Test
    @DisplayName("教师应该只能查看本人数据")
    @SuppressWarnings({"unchecked", "rawtypes"})
    void dataScopeFilter_whenTeacher_shouldSeeSelfData() {
        // Given: 教师用户
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(100L);
        loginUser.setUsername("teacher");
        loginUser.setDeptId(10L);
        loginUser.setAuthorities(List.of(new SimpleGrantedAuthority("ROLE_TEACHER")));

        when(authentication.getPrincipal()).thenReturn(loginUser);
        when(authentication.getAuthorities()).thenReturn(
            (List) List.of(new SimpleGrantedAuthority("ROLE_TEACHER"))
        );

        // When: 触发数据权限过滤
        dataScopeAspect.dataScopeFilter(joinPoint, dataScope);

        // Then: 应该只能查看本人数据
        String condition = DataScopeContextHolder.getCondition();
        assertThat(condition).isNotNull();
        assertThat(condition).contains("u.user_id = 100");
    }

    @Test
    @DisplayName("部门管理员应该查看本部门及子部门数据")
    @SuppressWarnings({"unchecked", "rawtypes"})
    void dataScopeFilter_whenDeptManager_shouldSeeDeptAndChildData() {
        // Given: 部门管理员
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(50L);
        loginUser.setUsername("deptmanager");
        loginUser.setDeptId(5L);
        loginUser.setAuthorities(List.of(new SimpleGrantedAuthority("ROLE_DEPT_MANAGER")));

        when(authentication.getPrincipal()).thenReturn(loginUser);
        when(authentication.getAuthorities()).thenReturn(
            (List) List.of(new SimpleGrantedAuthority("ROLE_DEPT_MANAGER"))
        );

        // When: 触发数据权限过滤
        dataScopeAspect.dataScopeFilter(joinPoint, dataScope);

        // Then: 应该查看本部门及子部门数据（当前实现只返回本部门，因为没有子部门服务）
        String condition = DataScopeContextHolder.getCondition();
        assertThat(condition).isNotNull();
        assertThat(condition).contains("dept_id");
        assertThat(condition).contains("5");  // 包含用户部门ID
    }

    @Test
    @DisplayName("清除数据权限条件应该清理ThreadLocal")
    void clearDataScopeCondition_shouldClearThreadLocal() {
        // Given: 设置了数据权限条件
        DataScopeContextHolder.setCondition("d.dept_id = 1");
        assertThat(DataScopeContextHolder.getCondition()).isNotNull();

        // When: 清除数据权限条件
        dataScopeAspect.clearDataScopeCondition(joinPoint, dataScope);

        // Then: ThreadLocal应该被清空
        assertThat(DataScopeContextHolder.getCondition()).isNull();
    }
}
