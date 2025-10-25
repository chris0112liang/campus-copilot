package com.smartcampus.card.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 权限校验服务，避免各个控制器重复撸权限判断逻辑。
 *
 * 这里采用“满足任意一个权限即可通过”的策略，与 @PreAuthorize(hasAnyAuthority ...) 保持一致。
 */
@Component
public class AuthorityValidationService {

    /**
     * 检查当前用户是否具备任意一个目标权限。
     *
     * @param authorities 允许的权限列表
     * @throws AccessDeniedException 当权限缺失时抛出
     */
    public void ensureAuthority(String... authorities) {
        if (authorities == null || authorities.length == 0) {
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("未登录或登录状态无效");
        }

        Set<String> owned = authentication.getAuthorities()
            .stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.toSet());

        boolean match = Arrays.stream(authorities)
            .filter(authority -> authority != null && !authority.isBlank())
            .anyMatch(owned::contains);

        if (!match) {
            throw new AccessDeniedException(
                "缺少必要权限：" + Arrays.toString(authorities)
            );
        }
    }
}
