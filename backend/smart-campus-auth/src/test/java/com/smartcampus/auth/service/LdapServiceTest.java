package com.smartcampus.auth.service;

import com.smartcampus.auth.service.impl.LdapServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.query.LdapQuery;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * LDAP服务测试
 *
 * @author BaSui
 * @date 2025-10-16
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LDAP集成服务测试")
@ExtendWith(MockitoExtension.class)
class LdapServiceTest {

    @Mock
    private LdapTemplate ldapTemplate;

    private LdapService ldapService;

    @BeforeEach
    public void setUp() {
        ldapService = new LdapServiceImpl(ldapTemplate);
    }

    // ==================== LDAP认证测试 ====================

    @Test
    @DisplayName("LDAP认证 - 成功")
    void testAuthenticate_Success() {
        // Given
        String username = "testuser";
        String password = "password123";
        
        // Mock LDAP认证成功（返回true）
        when(ldapTemplate.authenticate(anyString(), anyString(), eq(password))).thenReturn(true);

        // When
        boolean authenticated = ldapService.authenticate(username, password);

        // Then
        assertThat(authenticated).isTrue();
    }

    @Test
    @DisplayName("LDAP认证 - 失败")
    void testAuthenticate_Failed() {
        // Given
        String username = "testuser";
        String password = "wrongpassword";

        // Mock LDAP认证失败（抛异常）
        doThrow(new RuntimeException("Invalid credentials"))
            .when(ldapTemplate).authenticate(anyString(), anyString(), eq(password));

        // When
        boolean authenticated = ldapService.authenticate(username, password);

        // Then
        assertThat(authenticated).isFalse();
    }

    @Test
    @DisplayName("LDAP认证 - 返回false")
    void testAuthenticate_ReturnsFalseWithoutException() {
        // Given
        String username = "testuser";
        String password = "password123";

        // Mock LDAP认证返回false但不抛异常
        when(ldapTemplate.authenticate(anyString(), anyString(), eq(password))).thenReturn(false);

        // When
        boolean authenticated = ldapService.authenticate(username, password);

        // Then
        assertThat(authenticated).isFalse();
    }

    // ==================== 用户信息查询测试 ====================

    @Test
    @DisplayName("查询LDAP用户")
    void testFindUserByUsername() {
        // Given
        String username = "testuser";
        LdapService.LdapUserInfo expectedUser = LdapService.LdapUserInfo.builder()
            .username("testuser")
            .displayName("Test User")
            .email("testuser@example.com")
            .build();

        when(ldapTemplate.findOne(any(LdapQuery.class), eq(LdapService.LdapUserInfo.class)))
            .thenReturn(expectedUser);

        // When
        LdapService.LdapUserInfo user = ldapService.findUserByUsername(username);

        // Then
        assertThat(user).isNotNull();
        assertThat(user.getUsername()).isEqualTo("testuser");
    }

    @Test
    @DisplayName("查询不存在的用户")
    void testFindUserByUsername_NotFound() {
        // Given
        when(ldapTemplate.findOne(any(LdapQuery.class), eq(LdapService.LdapUserInfo.class)))
            .thenReturn(null);

        // When
        LdapService.LdapUserInfo user = ldapService.findUserByUsername("nonexistent");

        // Then
        assertThat(user).isNull();
    }
}
