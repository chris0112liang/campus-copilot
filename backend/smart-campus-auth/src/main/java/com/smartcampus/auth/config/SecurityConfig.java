package com.smartcampus.auth.config;

import com.smartcampus.auth.filter.JwtAuthenticationFilter;
import com.smartcampus.auth.filter.ApiKeyGatewayFilter;
import com.smartcampus.auth.filter.RateLimitingFilter;
import com.smartcampus.auth.filter.HmacSignatureFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.XXssProtectionHeaderWriter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.beans.factory.ObjectProvider;
/**
 * Spring Security 配置类
 *
 * <p>配置Spring Security安全策略，包括：</p>
 * <ul>
 *   <li>JWT无状态认证</li>
 *   <li>XSS防护（CSP头部）</li>
 *   <li>CSRF禁用（前后端分离）</li>
 *   <li>HTTPS强制（HSTS头部 + requiresSecure）</li>
 *   <li>白名单路径配置</li>
 * </ul>
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ObjectProvider<ApiKeyGatewayFilter> apiKeyGatewayFilterProvider;
    private final ObjectProvider<RateLimitingFilter> rateLimitingFilterProvider;
    private final ObjectProvider<HmacSignatureFilter> hmacSignatureFilterProvider;

    @Value("${security.require-https:false}")
    private boolean requireHttps;

    /**
     * 配置密码编码器
     *
     * @return PasswordEncoder BCrypt密码编码器
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Druid 监控页面的安全过滤器链（优先级最高，Order=1）
     *
     * <p>单独配置 Druid 的访问规则，避免与主应用的 FilterChain 冲突</p>
     *
     * @param http HttpSecurity 对象
     * @return SecurityFilterChain Druid 的安全过滤器链
     * @throws Exception 配置异常
     */
    @Bean
    @Order(1)
    public SecurityFilterChain druidSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/druid/**")
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                );
        return http.build();
    }

    /**
     * 主应用的安全过滤器链（Order=2）
     *
     * <p>安全配置包括：</p>
     * <ol>
     *   <li>禁用CSRF（前后端分离项目）</li>
     *   <li>配置CSP头部（XSS防护）</li>
     *   <li>配置X-Frame-Options（防止点击劫持）</li>
     *   <li>配置X-Content-Type-Options（防止MIME嗅探）</li>
     *   <li>配置X-XSS-Protection（浏览器XSS过滤）</li>
     *   <li>配置HSTS头部（强制HTTPS，1年有效期）</li>
     *   <li>强制HTTPS（requiresSecure，生产环境启用）</li>
     *   <li>禁用Session（JWT无状态认证）</li>
     *   <li>配置请求授权规则</li>
     *   <li>添加JWT认证过滤器</li>
     * </ol>
     *
     * @param http HttpSecurity 对象
     * @return SecurityFilterChain 安全过滤器链
     * @throws Exception 配置异常
     */
    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        ApiKeyGatewayFilter apiKeyGatewayFilter = apiKeyGatewayFilterProvider.getIfAvailable();
        RateLimitingFilter rateLimitingFilter = rateLimitingFilterProvider.getIfAvailable();
        HmacSignatureFilter hmacSignatureFilter = hmacSignatureFilterProvider.getIfAvailable();
        http
                // 明确此 FilterChain 不处理 /druid/** 和 /dmn-api/**（避免多 Servlet 冲突）
                .securityMatcher(request -> {
                    String path = request.getRequestURI();
                    return !path.startsWith("/druid/") && !path.startsWith("/dmn-api/");
                })

                // 禁用 CSRF（前后端分离不需要）
                .csrf(AbstractHttpConfigurer::disable)

                // 配置安全响应头（XSS防护 + HTTPS强制）
                .headers(headers -> headers
                        // Content-Security-Policy（CSP）头部 - 防止XSS攻击（开发环境宽松配置）
                        .contentSecurityPolicy(csp -> csp
                                .policyDirectives("default-src 'self'; " +
                                        "script-src 'self' 'unsafe-inline' 'unsafe-eval'; " +
                                        "style-src 'self' 'unsafe-inline'; " +
                                        "img-src 'self' data: https:; " +
                                        "font-src 'self' data:; " +
                                        "connect-src 'self'; " +
                                        "worker-src 'self' blob:; " +  // 允许Knife4j的ACE编辑器创建Worker
                                        "frame-ancestors 'none'; " +
                                        "object-src 'none'; " +
                                        "base-uri 'self'; " +
                                        "form-action 'self'")
                        )
                        // X-Frame-Options - 防止点击劫持（Clickjacking）
                        .frameOptions(frame -> frame.deny())
                        // X-Content-Type-Options - 防止MIME类型嗅探
                        .contentTypeOptions(contentType -> contentType.disable())
                        // X-XSS-Protection - 启用浏览器XSS过滤
                        .xssProtection(xss -> xss
                                .headerValue(XXssProtectionHeaderWriter.HeaderValue.ENABLED_MODE_BLOCK)
                        )
                        // HSTS - 强制浏览器使用HTTPS（1年有效期，包含子域名）
                        .httpStrictTransportSecurity(hsts -> hsts
                                .maxAgeInSeconds(31536000)  // 1年 = 365天 * 24小时 * 60分钟 * 60秒
                                .includeSubDomains(true)
                                .preload(true)
                        )
                )

                // 禁用 Session（使用 JWT 无状态认证）
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // 配置请求授权规则
                .authorizeHttpRequests(auth -> auth
                        // 白名单：登录接口、验证码、API 文档、静态资源（无需认证）
                        // 使用 AntPathRequestMatcher 明确指定路径（多Servlet环境必须）
                        .requestMatchers(
                                new AntPathRequestMatcher("/api/auth/login"),
                                new AntPathRequestMatcher("/api/auth/captcha"),
                                new AntPathRequestMatcher("/api/auth/register"),
                                new AntPathRequestMatcher("/doc.html"),
                                new AntPathRequestMatcher("/webjars/**"),
                                new AntPathRequestMatcher("/v3/api-docs/**"),
                                new AntPathRequestMatcher("/swagger-resources/**"),
                                new AntPathRequestMatcher("/swagger-ui/**"),
                                new AntPathRequestMatcher("/favicon.ico"),
                                new AntPathRequestMatcher("/error"),
                                new AntPathRequestMatcher("/actuator/**")
                        ).permitAll()
                        // 其他所有请求需要认证（Druid 已在单独的 FilterChain 中配置）
                        .anyRequest().authenticated()
                )

                // 按配置强制HTTPS（生产建议开启）
                .requiresChannel(channel -> { if (requireHttps) channel.anyRequest().requiresSecure(); })

                // 在 UsernamePasswordAuthenticationFilter 之前添加过滤器（执行顺序：限流 -> API Key -> HMAC -> JWT）
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        if (rateLimitingFilter != null) {
            http.addFilterBefore(rateLimitingFilter, UsernamePasswordAuthenticationFilter.class);
        }
        if (apiKeyGatewayFilter != null) {
            http.addFilterBefore(apiKeyGatewayFilter, UsernamePasswordAuthenticationFilter.class);
        }
        if (hmacSignatureFilter != null) {
            http.addFilterBefore(hmacSignatureFilter, UsernamePasswordAuthenticationFilter.class);
        }

        return http.build();
    }
}
