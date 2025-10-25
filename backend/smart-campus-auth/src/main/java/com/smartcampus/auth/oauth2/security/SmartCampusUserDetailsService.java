package com.smartcampus.auth.oauth2.security;

import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * OAuth2用户详情服务
 * 
 * <p>为OAuth2 Authorization Server提供用户认证信息</p>
 * <p>从 smart-campus-auth-center 迁移</p>
 * <p>仅在OAuth2模式下启用</p>
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Slf4j
@Service("oauth2UserDetailsService")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "auth.mode", havingValue = "oauth2")
public class SmartCampusUserDetailsService implements UserDetailsService {

    private final UserService userService;

    /**
     * 根据用户名加载用户详情
     * 
     * @param username 用户名
     * @return UserDetails Spring Security用户详情
     * @throws UsernameNotFoundException 用户不存在
     * @throws DisabledException 账号已禁用
     * @throws LockedException 账号已锁定
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("OAuth2模式: 加载用户 {}", username);
        
        User user = userService.getUserByUsername(username);
        if (user == null) {
            log.warn("用户不存在: {}", username);
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        // 检查账号状态
        if (user.getStatus() != null && user.getStatus() == 0) {
            log.warn("账号已被禁用: {}", username);
            throw new DisabledException("账号已被禁用");
        }

        // 检查账号锁定状态
        if (user.getLockTime() != null && user.getLockTime().isAfter(LocalDateTime.now())) {
            log.warn("账号已被锁定: {}, 解锁时间: {}", username, user.getLockTime());
            throw new LockedException("账号已被锁定，解锁时间: " + user.getLockTime());
        }

        // 加载用户权限
        Set<GrantedAuthority> authorities = loadUserAuthorities(user.getId());

        log.debug("用户 {} 加载成功，权限数量: {}", username, authorities.size());

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities(authorities)
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }

    /**
     * 加载用户权限（角色+权限）
     * 
     * @param userId 用户ID
     * @return 权限集合
     */
    private Set<GrantedAuthority> loadUserAuthorities(Long userId) {
        Set<GrantedAuthority> authorities = new HashSet<>();

        // 加载角色
        List<String> roles = userService.getUserRoles(userId);
        if (roles != null) {
            roles.stream()
                    .filter(role -> role != null && !role.isEmpty())
                    .forEach(role -> {
                        authorities.add(new SimpleGrantedAuthority(role));
                        log.trace("添加角色: {}", role);
                    });
        }

        // 加载权限
        List<String> permissions = userService.getUserPermissions(userId);
        if (permissions != null) {
            permissions.stream()
                    .filter(permission -> permission != null && !permission.isEmpty())
                    .forEach(permission -> {
                        authorities.add(new SimpleGrantedAuthority(permission));
                        log.trace("添加权限: {}", permission);
                    });
        }

        // 如果没有任何权限，添加默认角色
        if (authorities.isEmpty()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
            log.debug("用户 {} 没有角色/权限，添加默认角色 ROLE_USER", userId);
        }

        return authorities;
    }
}
