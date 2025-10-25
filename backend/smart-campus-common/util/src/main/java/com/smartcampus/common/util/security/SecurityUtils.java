package com.smartcampus.common.util.security;

import com.smartcampus.common.model.entity.base.LoginUser;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 安全工具类
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 用于获取当前登录用户信息
 */
public class SecurityUtils {

    /**
     * 获取当前登录用户
     */
    public static LoginUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser) {
            return (LoginUser) authentication.getPrincipal();
        }
        return null;
    }

    /**
     * 获取当前登录用户ID
     * 
     * @return 用户ID
     * @throws com.smartcampus.common.core.exception.BusinessException 用户未登录时抛出
     */
    public static Long getCurrentUserId() {
        // 优先从LoginUser获取（生产环境）
        LoginUser user = getCurrentUser();
        if (user != null && user.getUserId() != null) {
            return user.getUserId();
        }
        
        // 兼容测试环境：尝试从authentication.getName()解析用户ID
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() &&
            !"anonymousUser".equals(authentication.getPrincipal())) {
            String username = authentication.getName();
            try {
                return Long.parseLong(username);
            } catch (NumberFormatException e) {
                // 无法解析为Long，继续抛异常
            }
        }
        
        throw new com.smartcampus.common.core.exception.BusinessException("用户未登录");
    }

    /**
     * 获取当前登录用户名
     */
    public static String getCurrentUsername() {
        LoginUser user = getCurrentUser();
        return user != null ? user.getUsername() : null;
    }

    /**
     * 获取当前登录用户姓名
     */
    public static String getCurrentUserRealName() {
        LoginUser user = getCurrentUser();
        return user != null ? user.getRealName() : null;
    }

    /**
     * 判断是否已登录
     */
    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated();
    }

    /**
     * 判断是否有指定权限
     */
    public static boolean hasAuthority(String authority) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(granted -> granted.getAuthority().equals(authority));
    }

    /**
     * 获取当前用户的权限标识
     */
    public static Collection<? extends GrantedAuthority> getAuthorities() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return Collections.emptyList();
        }
        return authentication.getAuthorities();
    }

    /**
     * 获取当前用户角色集合
     */
    public static Set<String> getCurrentRoles() {
        return getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.toSet());
    }

    /**
     * 判断是否有任一权限
     */
    public static boolean hasAnyAuthority(String... authorities) {
        if (authorities == null || authorities.length == 0) {
            return false;
        }
        for (String authority : authorities) {
            if (hasAuthority(authority)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否有所有权限
     */
    public static boolean hasAllAuthorities(String... authorities) {
        if (authorities == null || authorities.length == 0) {
            return true;
        }
        for (String authority : authorities) {
            if (!hasAuthority(authority)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 获取用户角色类型
     */
    public static String getUserType() {
        LoginUser user = getCurrentUser();
        return user != null ? user.getUserType() : null;
    }

    /**
     * 判断是否是学生
     */
    public static boolean isStudent() {
        return "STUDENT".equals(getUserType());
    }

    /**
     * 判断是否是教师
     */
    public static boolean isTeacher() {
        return "TEACHER".equals(getUserType());
    }

    /**
     * 判断是否是管理员
     */
    public static boolean isAdmin() {
        return "ADMIN".equals(getUserType());
    }

    /**
     * 获取当前登录用户ID（兼容方法）
     * @deprecated Use {@link #getCurrentUserId()} instead
     */
    @Deprecated
    public static Long getUserId() {
        return getCurrentUserId();
    }

    /**
     * 判断当前用户是否拥有指定角色
     */
    public static boolean hasRole(String role) {
        if (role == null) {
            return false;
        }
        Set<String> roles = getCurrentRoles();
        return roles.contains(role) || roles.contains("ROLE_" + role);
    }

    /**
     * 判断当前用户是否拥有任一角色
     */
    public static boolean hasAnyRole(String... roles) {
        if (roles == null || roles.length == 0) {
            return false;
        }
        Set<String> currentRoles = getCurrentRoles();
        for (String role : roles) {
            if (currentRoles.contains(role) || currentRoles.contains("ROLE_" + role)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断当前用户是否有教师或管理员权限
     * 
     * @return 有权限返回true，否则返回false
     */
    public static boolean hasTeacherOrAdminRole() {
        return isTeacher() || isAdmin() || hasAnyRole("ROLE_TEACHER", "ROLE_ADMIN");
    }

    /**
     * 判断当前用户是否有管理员权限
     * 
     * @return 有权限返回true，否则返回false
     */
    public static boolean hasAdminRole() {
        return isAdmin() || hasRole("ROLE_ADMIN");
    }
}
