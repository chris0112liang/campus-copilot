package com.smartcampus.auth.filter;

import com.smartcampus.auth.service.TokenBlacklistService;
import com.smartcampus.common.util.security.JwtUtil;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JWT 认证过滤器
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 从请求头中提取 JWT Token，验证有效性后将用户信息设置到 Spring Security 上下文中
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final TokenBlacklistService tokenBlacklistService;
    private final UserService userService;
    private final com.smartcampus.auth.service.SessionConcurrencyService sessionConcurrencyService;

    private static final String TOKEN_HEADER = "Authorization";
    private static final String TOKEN_PREFIX = "Bearer ";

    /**
     * JWT 过滤逻辑
     *
     * @param request HTTP 请求
     * @param response HTTP 响应
     * @param filterChain 过滤器链
     * @throws ServletException Servlet 异常
     * @throws IOException IO 异常
     */
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {
        // 1. 从请求头获取 Token
        String token = getTokenFromRequest(request);

        // 2. 验证 Token 并设置认证信息
        if (StringUtils.hasText(token) && !tokenBlacklistService.contains(token) && JwtUtil.validateToken(token)) {
            String username = JwtUtil.getUsername(token);
            Long userId = JwtUtil.getUserId(token);

            // 3. 验证会话是否有效（会话并发控制）
            if (userId != null && !sessionConcurrencyService.isSessionValid(userId, token)) {
                log.warn("会话已失效（可能被其他设备登录踢出）: userId={}, username={}", userId, username);
                filterChain.doFilter(request, response);
                return;
            }

            if (username != null && userId != null) {
                try {
                    // 4. 从数据库查询用户最新信息
                    User user = userService.getUserById(userId);
                    if (user == null) {
                        log.warn("用户不存在，拒绝认证: userId={}", userId);
                        // 不设置认证信息，让 Spring Security 处理未认证请求
                        filterChain.doFilter(request, response);
                        return;
                    }

                    // 5. 检查用户状态
                    if (user.getStatus() == 0) {
                        log.warn("用户已被禁用，拒绝认证: userId={}, username={}", userId, username);
                        // 不设置认证信息，让 Spring Security 处理未认证请求
                        filterChain.doFilter(request, response);
                        return;
                    }

                    // 6. 检查用户名是否匹配（防止用户名被修改）
                    if (!username.equals(user.getUsername())) {
                        log.warn("Token中的用户名与数据库不匹配，拒绝认证: token={}, db={}", username, user.getUsername());
                        // 不设置认证信息，让 Spring Security 处理未认证请求
                        filterChain.doFilter(request, response);
                        return;
                    }

                    // 7. 查询用户权限
                    List<String> permissions = userService.getUserPermissions(userId);
                    List<String> roles = userService.getUserRoles(userId);

                    // 8. 构建权限列表
                    List<SimpleGrantedAuthority> authorities = permissions.stream()
                            .map(SimpleGrantedAuthority::new)
                            .collect(Collectors.toList());

                    // 9. 添加角色权限
                    roles.stream()
                            .filter(role -> role.startsWith("ROLE_"))
                            .map(SimpleGrantedAuthority::new)
                            .forEach(authorities::add);

                    // 10. 创建认证对象
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    username,
                                    null,
                                    authorities
                            );

                    // 11. 设置用户ID到认证详情
                    authentication.setDetails(userId);

                    // 12. 将认证信息设置到 Security 上下文
                    SecurityContextHolder.getContext().setAuthentication(authentication);

                    log.debug("用户 {} 认证成功，权限数量: {}, 角色数量: {}",
                            username, permissions.size(), roles.size());

                } catch (Exception e) {
                    log.error("JWT认证过程中发生异常: userId={}, username={}", userId, username, e);
                    // 不抛出异常，继续执行过滤器链，让后续处理决定是否拒绝访问
                }
            }
        }

        // 13. 继续执行过滤器链
        filterChain.doFilter(request, response);
    }

    /**
     * 从请求头中提取 Token
     *
     * @param request HTTP 请求
     * @return Token 字符串，不存在或格式错误返回 null
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(TOKEN_HEADER);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(TOKEN_PREFIX)) {
            return bearerToken.substring(TOKEN_PREFIX.length());
        }
        return null;
    }
}
