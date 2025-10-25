package com.smartcampus.auth.filter;

import com.smartcampus.auth.config.GatewaySecurityProperties;
import com.smartcampus.auth.gateway.service.ApiKeyDbService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * HMAC 签名验签过滤器
 *
 * Canonical String:
 *   METHOD + "\n" + PATH + "\n" + TIMESTAMP + "\n" + QUERY + "\n" + BODY_SHA256_HEX
 *
 * 签名头：X-API-Key, X-Signature(Base64), X-Timestamp(ms)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HmacSignatureFilter extends OncePerRequestFilter {

    private final GatewaySecurityProperties properties;
    private final MeterRegistry meterRegistry;
    private final ApiKeyDbService apiKeyDbService;
    private final StringRedisTemplate redisTemplate;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {

        GatewaySecurityProperties.Hmac hmacCfg = properties.getHmac();
        if (!hmacCfg.isEnabled()) {
            filterChain.doFilter(request, response);
            return;
        }

        String apiKey = request.getHeader("X-API-Key");
        String signature = request.getHeader(hmacCfg.getHeaderSignature());
        String ts = request.getHeader(hmacCfg.getHeaderTimestamp());

        Tags tags = Tags.of("method", request.getMethod(), "uri", truncatePath(request.getRequestURI()));

        if (!StringUtils.hasText(apiKey) || !StringUtils.hasText(signature) || !StringUtils.hasText(ts)) {
            reject(response, "Missing signature headers");
            counter("smartcampus.gateway.hmac.failure", tags.and("reason", "headers")).increment();
            return;
        }

        long now = System.currentTimeMillis();
        long timestamp;
        try {
            timestamp = Long.parseLong(ts);
        } catch (NumberFormatException e) {
            reject(response, "Invalid timestamp");
            counter("smartcampus.gateway.hmac.failure", tags.and("reason", "timestamp")).increment();
            return;
        }

        if (Math.abs(now - timestamp) > hmacCfg.getAllowedSkewSeconds() * 1000L) {
            reject(response, "Timestamp skew too large");
            counter("smartcampus.gateway.hmac.failure", tags.and("reason", "skew")).increment();
            return;
        }

        String secret = apiKeyDbService.findSecretByApiKey(apiKey);
        if (!StringUtils.hasText(secret)) {
            reject(response, "Unknown API Key");
            counter("smartcampus.gateway.hmac.failure", tags.and("reason", "unknown_key")).increment();
            return;
        }

        CachedBodyRequest wrapped = new CachedBodyRequest(request);
        String method = wrapped.getMethod();
        String path = wrapped.getRequestURI();
        String query = hmacCfg.isIncludeQuery() ? String.valueOf(wrapped.getQueryString()) : "";
        String bodySha256 = hmacCfg.isIncludeBody() ? sha256Hex(wrapped.getCachedBody()) : "";

        String canonical = method + "\n" + path + "\n" + ts + "\n" + (query == null ? "" : query) + "\n" + bodySha256;

        try {
            String expected = hmac(canonical, secret, hmacCfg.getAlgorithm());
            if (!constantTimeEquals(expected, signature)) {
                // 尝试旧密钥（轮换宽限期内）
                String prev = apiKeyDbService.findPreviousSecretWithinGrace(apiKey);
                if (!StringUtils.hasText(prev) || !constantTimeEquals(hmac(canonical, prev, hmacCfg.getAlgorithm()), signature)) {
                    reject(response, "Signature mismatch");
                    counter("smartcampus.gateway.hmac.failure", tags.and("reason", "mismatch")).increment();
                    return;
                }
            }
        } catch (Exception e) {
            reject(response, "Signature error");
            counter("smartcampus.gateway.hmac.failure", tags.and("reason", "error")).increment();
            return;
        }

        // Anti-replay: X-Nonce + timestamp window
        if (hmacCfg.isNonceEnabled()) {
            String nonce = request.getHeader(hmacCfg.getHeaderNonce());
            if (!StringUtils.hasText(nonce)) {
                reject(response, "Missing nonce");
                counter("smartcampus.gateway.hmac.failure", tags.and("reason", "nonce_missing")).increment();
                return;
            }
            String key = hmacCfg.getNonceKeyPrefix() + ":" + apiKey + ":" + nonce;
            Boolean set = redisTemplate.opsForValue().setIfAbsent(key, ts, java.time.Duration.ofSeconds(hmacCfg.getNonceTtlSeconds()));
            if (set == null || !set) {
                reject(response, "Nonce replay");
                counter("smartcampus.gateway.hmac.failure", tags.and("reason", "nonce_replay")).increment();
                return;
            }
        }

        counter("smartcampus.gateway.hmac.success", tags).increment();
        filterChain.doFilter(wrapped, response);
    }

    private void reject(HttpServletResponse response, String msg) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"" + msg + "\",\"data\":null}");
    }

    private String sha256Hex(byte[] bytes) {
        if (bytes == null) return "";
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(bytes);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    private String hmac(String data, String secret, String algorithm) throws NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance(algorithm);
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), algorithm));
        byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(raw);
    }

    private boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null) return false;
        if (a.length() != b.length()) return false;
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }

    private String truncatePath(String p) {
        if (p == null) return "/";
        return p.length() > 100 ? p.substring(0, 100) : p;
    }

    /**
     * 可重复读取 Body 的 Request 包装器
     */
    static class CachedBodyRequest extends HttpServletRequestWrapper {
        private final byte[] cachedBody;

        CachedBodyRequest(HttpServletRequest request) throws IOException {
            super(request);
            try (InputStream is = request.getInputStream()) {
                this.cachedBody = is.readAllBytes();
            }
        }

        byte[] getCachedBody() { return cachedBody; }

        @Override
        public ServletInputStream getInputStream() {
            final ByteArrayInputStream bais = new ByteArrayInputStream(cachedBody);
            return new ServletInputStream() {
                @Override public int read() { return bais.read(); }
                @Override public boolean isFinished() { return bais.available() == 0; }
                @Override public boolean isReady() { return true; }
                @Override public void setReadListener(ReadListener readListener) { }
            };
        }

        @Override
        public BufferedReader getReader() {
            return new BufferedReader(new InputStreamReader(getInputStream(), StandardCharsets.UTF_8));
        }
    }

    private Counter counter(String name, Tags tags) {
        return Counter.builder(name).tags(tags).register(meterRegistry);
    }
}
