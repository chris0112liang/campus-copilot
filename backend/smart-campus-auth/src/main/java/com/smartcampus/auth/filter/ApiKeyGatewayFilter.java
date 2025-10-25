package com.smartcampus.auth.filter;

import com.smartcampus.auth.config.GatewaySecurityProperties;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.List;

import com.smartcampus.auth.gateway.service.ApiKeyDbService;

/**
 * 基于请求头的 API Key 鉴权 + IP 白名单过滤器（精简版网关能力）
 *
 * - 开关由 {@code security.gateway.api-key-enabled} 和 {@code security.gateway.ip-allowlist} 控制
 * - 仅在生产需求下启用；默认关闭，避免影响现有 JWT 认证逻辑
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ApiKeyGatewayFilter extends OncePerRequestFilter {

    private final GatewaySecurityProperties properties;
    private final MeterRegistry meterRegistry;
    private final ApiKeyDbService apiKeyDbService;
    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        List<String> ignores = properties.getAnonymousPaths();
        for (String pattern : ignores) {
            if (PATH_MATCHER.match(pattern, path)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        Tags tags = Tags.of("method", request.getMethod(), "uri", truncatePath(request.getRequestURI()));

        // 1) IP 白名单（若配置了则生效）
        if (!properties.getIpAllowlist().isEmpty()) {
            String clientIp = getClientIp(request);
            if (!ipAllowed(clientIp, properties.getIpAllowlist())) {
                log.warn("IP not allowed: ip={}, path={}", clientIp, request.getRequestURI());
                counter("smartcampus.gateway.apikey.failure", tags.and("reason", "ip")).increment();
                unauthorized(response, "IP not allowed");
                return;
            }
        }

        // 2) API Key 校验（显式开启时才生效）
        if (properties.isApiKeyEnabled()) {
            String apiKey = request.getHeader("X-API-Key");
            String apiSecret = request.getHeader("X-API-Secret");
            if (!StringUtils.hasText(apiKey) || !StringUtils.hasText(apiSecret)) {
                counter("smartcampus.gateway.apikey.failure", tags.and("reason", "headers")).increment();
                unauthorized(response, "Missing API Key or Secret");
                return;
            }
            boolean ok = apiKeyDbService.validateApiKey(apiKey, apiSecret);
            if (!ok) {
                counter("smartcampus.gateway.apikey.failure", tags.and("reason", "mismatch")).increment();
                unauthorized(response, "API Key invalid");
                return;
            }

            // 权限校验
            String appId = apiKeyDbService.findAppIdByApiKey(apiKey);
            String perm = derivePermission(request.getRequestURI(), request.getMethod());
            if (StringUtils.hasText(appId) && StringUtils.hasText(perm)) {
                java.util.Set<String> perms = apiKeyDbService.permissionsByAppId(appId);
                if (!hasPermission(perms, perm)) {
                    counter("smartcampus.gateway.apikey.failure", tags.and("reason", "forbidden")).increment();
                    response.setStatus(HttpStatus.FORBIDDEN.value());
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":403,\"message\":\"Permission denied\",\"data\":null}");
                    return;
                }
            }
        }

        counter("smartcampus.gateway.apikey.success", tags).increment();
        filterChain.doFilter(request, response);
    }

    private void unauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"" + message + "\",\"data\":null}");
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(ip)) {
            return ip.split(",")[0].trim();
        }
        ip = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(ip)) {
            return ip;
        }
        ip = request.getRemoteAddr();
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            try {
                return InetAddress.getLocalHost().getHostAddress();
            } catch (UnknownHostException ignored) {}
        }
        return ip;
    }

    private boolean ipAllowed(String ip, List<String> allowlist) {
        // 简化：仅支持精确匹配或通配 192.168.*.*
        for (String rule : allowlist) {
            if (rule.contains("*")) {
                // 转换 * 为正则 .*
                String regex = rule.replace(".", "\\.").replace("*", ".*");
                if (ip.matches(regex)) return true;
            } else if (rule.equals(ip)) {
                return true;
            }
        }
        return false;
    }

    private String truncatePath(String p) {
        if (p == null) return "/";
        return p.length() > 100 ? p.substring(0, 100) : p;
    }

    private Counter counter(String name, Tags tags) {
        return Counter.builder(name).tags(tags).register(meterRegistry);
    }

    private boolean hasPermission(java.util.Set<String> perms, String need) {
        if (perms == null || perms.isEmpty()) return false;
        if (perms.contains("*:*")) return true;
        String[] parts = need.split(":");
        if (parts.length == 2) {
            String res = parts[0];
            String op = parts[1];
            return perms.contains(need) || perms.contains(res + ":*") || perms.contains("*:" + op);
        }
        return perms.contains(need);
    }

    private String derivePermission(String path, String method) {
        if (!StringUtils.hasText(path)) return null;
        String[] parts = path.split("/");
        if (parts.length < 4) return null;
        String resource = parts[2];
        String action = parts[3];

        String op;
        switch (action.toLowerCase()) {
            case "list": case "get": case "query": case "detail":
                op = "read"; break;
            case "create": case "add":
                op = "create"; break;
            case "update": case "edit":
                op = "update"; break;
            case "delete": case "remove":
                op = "delete"; break;
            default:
                op = switch (method.toUpperCase()) {
                    case "GET" -> "read";
                    case "POST" -> "create";
                    case "PUT", "PATCH" -> "update";
                    case "DELETE" -> "delete";
                    default -> action.toLowerCase();
                };
        }
        return resource + ":" + op;
    }
}
