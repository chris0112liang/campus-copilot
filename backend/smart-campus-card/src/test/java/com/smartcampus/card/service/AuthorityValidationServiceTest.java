package com.smartcampus.card.service;
import com.smartcampus.card.BaseTest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * AuthorityValidationService 单元测试
 *
 * 验证未登录、缺失权限、任意匹配等边界场景，确保鉴权兜底稳如老狗。
 */
class AuthorityValidationServiceTest extends BaseTest {

    private final AuthorityValidationService authorityValidationService = new AuthorityValidationService();

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("未提供权限列表时直接放行")
    void ensureAuthority_NoAuthoritiesProvided_ShouldPass() {
        SecurityContextHolder.clearContext();

        assertDoesNotThrow(() -> authorityValidationService.ensureAuthority());
        assertDoesNotThrow(() -> authorityValidationService.ensureAuthority((String[]) null));
    }

    @Test
    @DisplayName("未登录用户访问直接抛出拒绝")
    void ensureAuthority_NoAuthentication_ShouldThrow() {
        SecurityContextHolder.clearContext();

        AccessDeniedException exception = assertThrows(
            AccessDeniedException.class,
            () -> authorityValidationService.ensureAuthority("card:merchant:list")
        );

        assertTrue(exception.getMessage().contains("未登录"), "异常消息应提示登录状态无效");
    }

    @Test
    @DisplayName("命中单个权限时顺利通关")
    void ensureAuthority_WithMatchingAuthority_ShouldPass() {
        setAuthentication("card:merchant:list");

        assertDoesNotThrow(() -> authorityValidationService.ensureAuthority("card:merchant:list"));
    }

    @Test
    @DisplayName("多权限匹配任意一个即可通过")
    void ensureAuthority_WithAnyMatchingAuthority_ShouldPass() {
        setAuthentication("card:merchant:statistics");

        assertDoesNotThrow(() -> authorityValidationService.ensureAuthority(
            "card:merchant:settle",
            "card:merchant:statistics"
        ));
    }

    @Test
    @DisplayName("权限缺失时抛出缺少必要权限提示")
    void ensureAuthority_MissingAuthority_ShouldThrow() {
        setAuthentication("card:merchant:list");

        AccessDeniedException exception = assertThrows(
            AccessDeniedException.class,
            () -> authorityValidationService.ensureAuthority("card:merchant:create")
        );

        assertTrue(exception.getMessage().contains("缺少必要权限"), "异常消息应包含缺少必要权限提示");
    }

    @Test
    @DisplayName("忽略空白权限字符串也能正确匹配")
    void ensureAuthority_BlankAuthoritiesIgnored_ShouldPass() {
        setAuthentication("card:merchant:export");

        assertDoesNotThrow(() -> authorityValidationService.ensureAuthority(
            "",
            null,
            "card:merchant:export"
        ));
    }

    private void setAuthentication(String... authorities) {
        SecurityContextHolder.getContext()
            .setAuthentication(new UsernamePasswordAuthenticationToken(
                "tester",
                "password",
                java.util.Arrays.stream(authorities)
                    .map(SimpleGrantedAuthority::new)
                    .toList()
            ));
    }
}
