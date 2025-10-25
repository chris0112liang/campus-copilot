package com.smartcampus.auth.filter;

import com.smartcampus.auth.config.GatewaySecurityProperties;
import com.smartcampus.auth.gateway.entity.RateLimitPolicyEntity;
import com.smartcampus.auth.gateway.service.RateLimitPolicyService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * Redis + Lua 简易限流过滤器（固定窗口）
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnBean(StringRedisTemplate.class)
public class RateLimitingFilter extends OncePerRequestFilter {

    private final StringRedisTemplate redisTemplate;
    private final GatewaySecurityProperties properties;
    private final MeterRegistry meterRegistry;
    private final RateLimitPolicyService policyService;

    private static final DefaultRedisScript<Long> INCR_EXPIRE_SCRIPT;
    private static final DefaultRedisScript<Long> TOKEN_BUCKET_SCRIPT;
    static {
        String lua = "local current=redis.call('INCR', KEYS[1]);" +
                "if tonumber(current)==1 then redis.call('EXPIRE', KEYS[1], ARGV[1]); end;" +
                "return current;";
        INCR_EXPIRE_SCRIPT = new DefaultRedisScript<>(lua, Long.class);

        String bucket = "local key=KEYS[1];"
                + "local capacity=tonumber(ARGV[1]);"
                + "local refill=tonumber(ARGV[2]);"
                + "local interval=tonumber(ARGV[3]);"
                + "local now=tonumber(ARGV[4]);"
                + "local requested=tonumber(ARGV[5]);"
                + "local data=redis.call('HMGET', key, 'tokens','ts');"
                + "local tokens=tonumber(data[1]);"
                + "local ts=tonumber(data[2]);"
                + "if tokens==nil then tokens=capacity end;"
                + "if ts==nil then ts=now end;"
                + "local elapsed=now-ts;"
                + "if elapsed>=interval*1000 then "
                + "  local add=math.floor(elapsed/(interval*1000))*refill;"
                + "  tokens=math.min(capacity, tokens+add);"
                + "  ts=now;"
                + "end;"
                + "local allowed=0;"
                + "if tokens>=requested then tokens=tokens-requested; allowed=1; end;"
                + "redis.call('HMSET', key, 'tokens', tokens, 'ts', ts);"
                + "redis.call('EXPIRE', key, math.max(interval*2,60));"
                + "return allowed;";
        TOKEN_BUCKET_SCRIPT = new DefaultRedisScript<>(bucket, Long.class);
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {

        GatewaySecurityProperties.RateLimit rl = properties.getRateLimit();
        if (!rl.isEnabled()) {
            filterChain.doFilter(request, response);
            return;
        }

        String method = request.getMethod();
        String path = truncatePath(request.getRequestURI());
        Tags tags = Tags.of("method", method, "uri", path);

        try {
            boolean exceed = false;

            RateLimitPolicyEntity policy = policyService.resolvePolicy(request.getHeader("X-API-Key"), path);
            if (policy != null && "TOKEN_BUCKET".equalsIgnoreCase(policy.getAlgorithm())) {
                String key = rl.getRedisKeyPrefix() + ":tb:" + scopeKey(policy, request);
                Long allowed = redisTemplate.execute(TOKEN_BUCKET_SCRIPT, Collections.singletonList(key),
                        String.valueOf(nullTo(policy.getBucketCapacity(), 100)),
                        String.valueOf(nullTo(policy.getBucketRefillTokens(), 50)),
                        String.valueOf(nullTo(policy.getBucketRefillSeconds(), 1)),
                        String.valueOf(System.currentTimeMillis()),
                        "1");
                if (allowed == null || allowed == 0L) {
                    exceed = true;
                    counter("smartcampus.gateway.ratelimit.blocked", tags.and("type", "TB")).increment();
                } else {
                    counter("smartcampus.gateway.ratelimit.allowed", tags.and("type", "TB")).increment();
                }
            } else {
                // per-IP
                if (rl.getPerIpLimit() > 0) {
                    String clientIp = resolveClientIp(request);
                    String key = rl.getRedisKeyPrefix() + ":ip:" + clientIp + ":" + windowKey(rl.getWindowSeconds());
                    Long count = redisTemplate.execute(INCR_EXPIRE_SCRIPT, Collections.singletonList(key), String.valueOf(rl.getWindowSeconds()));
                    if (count != null && count > rl.getPerIpLimit()) {
                        exceed = true;
                        counter("smartcampus.gateway.ratelimit.blocked", tags.and("type", "IP")).increment();
                    } else {
                        counter("smartcampus.gateway.ratelimit.allowed", tags.and("type", "IP")).increment();
                    }
                }

                // per-API-Key（policy 覆盖）
                int perKey = rl.getPerApiKeyLimit();
                int win = rl.getWindowSeconds();
                if (policy != null && policy.getLimitPerWindow() != null) perKey = policy.getLimitPerWindow();
                if (policy != null && policy.getWindowSeconds() != null) win = policy.getWindowSeconds();
                if (!exceed && perKey > 0) {
                    String apiKey = request.getHeader("X-API-Key");
                    if (StringUtils.hasText(apiKey)) {
                        String key = rl.getRedisKeyPrefix() + ":ak:" + apiKey + ":" + windowKey(win);
                        Long count = redisTemplate.execute(INCR_EXPIRE_SCRIPT, Collections.singletonList(key), String.valueOf(win));
                        if (count != null && count > perKey) {
                            exceed = true;
                            counter("smartcampus.gateway.ratelimit.blocked", tags.and("type", "API_KEY")).increment();
                        } else {
                            counter("smartcampus.gateway.ratelimit.allowed", tags.and("type", "API_KEY")).increment();
                        }
                    }
                }
            }

            if (exceed) {
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":429,\"message\":\"Too Many Requests\",\"data\":null}");
                return;
            }

        } catch (Exception ex) {
            log.warn("RateLimiting failed, degrade to pass: {}", ex.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    private String resolveClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(ip)) return ip.split(",")[0].trim();
        ip = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(ip)) return ip;
        return request.getRemoteAddr();
    }

    private String windowKey(int windowSec) {
        long now = System.currentTimeMillis() / 1000;
        return String.valueOf(now - (now % windowSec));
    }

    private String truncatePath(String p) {
        if (p == null) return "/";
        return p.length() > 100 ? p.substring(0, 100) : p;
    }

    private Counter counter(String name, Tags tags) {
        return Counter.builder(name).tags(tags).register(meterRegistry);
    }

    private String scopeKey(RateLimitPolicyEntity p, HttpServletRequest req) {
        if ("API_KEY".equalsIgnoreCase(p.getScope())) return req.getHeader("X-API-Key");
        if ("ROUTE".equalsIgnoreCase(p.getScope())) return p.getScopeKey();
        return "global";
    }

    private int nullTo(Integer v, int d) { return v == null ? d : v; }
}
