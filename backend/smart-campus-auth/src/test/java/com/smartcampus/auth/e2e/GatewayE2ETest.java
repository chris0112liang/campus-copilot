package com.smartcampus.auth.e2e;

import com.smartcampus.auth.config.GatewaySecurityProperties;
import com.smartcampus.auth.filter.HmacSignatureFilter;
import com.smartcampus.auth.filter.RateLimitingFilter;
import com.smartcampus.auth.gateway.service.ApiKeyDbService;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.transaction.TransactionAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(classes = GatewayE2ETest.TestApp.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class GatewayE2ETest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @Container
    @SuppressWarnings("resource") // Testcontainers框架自动管理容器生命周期，无需手动关闭
    static GenericContainer<?> redis = new GenericContainer<>("redis:7-alpine").withExposedPorts(6379);

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", postgres::getJdbcUrl);
        r.add("spring.datasource.username", postgres::getUsername);
        r.add("spring.datasource.password", postgres::getPassword);
        r.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        r.add("spring.data.redis.host", () -> "localhost");
        r.add("spring.data.redis.port", () -> redis.getMappedPort(6379));

        r.add("security.gateway.hmac.enabled", () -> true);
        r.add("security.gateway.hmac.nonce-enabled", () -> true);
        r.add("security.gateway.hmac.include-body", () -> false);
        r.add("security.gateway.hmac.include-query", () -> false);
        r.add("security.gateway.rate-limit.enabled", () -> true);
    }

    @Autowired JdbcTemplate jdbc;
    @Autowired StringRedisTemplate redisTemplate;
    @Autowired GatewaySecurityProperties props;
    @Autowired RateLimitingFilter rateLimitingFilter;
    @Autowired HmacSignatureFilter hmacFilter;
    @Autowired ApiKeyDbService apiKeyDbService;

    private final String apiKey = "k-e2e";
    private final String secret = "s-new";

    @BeforeAll
    static void initAll() { }

    @BeforeEach
    void setupSchemaAndData() {
        // schema
        jdbc.execute("CREATE TABLE IF NOT EXISTS gateway_api_key (" +
                "id BIGINT PRIMARY KEY, app_id VARCHAR(64), api_key VARCHAR(128) UNIQUE, api_secret VARCHAR(255), api_secret_ref VARCHAR(255)," +
                "previous_api_secret VARCHAR(255), previous_api_secret_ref VARCHAR(255), prev_secret_valid_to TIMESTAMPTZ NULL, app_name VARCHAR(128), status VARCHAR(32), permissions TEXT, rate_limit INT, valid_from TIMESTAMPTZ NULL, valid_to TIMESTAMPTZ NULL, expired_at TIMESTAMPTZ NULL, create_time TIMESTAMPTZ NULL, update_time TIMESTAMPTZ NULL, deleted SMALLINT DEFAULT 0)");
        jdbc.execute("CREATE TABLE IF NOT EXISTS gateway_api_permission (" +
                "id BIGINT PRIMARY KEY, app_id VARCHAR(64), permission VARCHAR(128), create_time TIMESTAMPTZ NULL, update_time TIMESTAMPTZ NULL, deleted SMALLINT DEFAULT 0)");
        jdbc.execute("CREATE TABLE IF NOT EXISTS gateway_rate_limit_policy (" +
                "id BIGINT PRIMARY KEY, scope VARCHAR(32), scope_key VARCHAR(128), algorithm VARCHAR(32), window_seconds INT, limit_per_window INT, bucket_capacity INT, bucket_refill_tokens INT, bucket_refill_seconds INT, enabled BOOLEAN, remark TEXT, create_time TIMESTAMPTZ NULL, update_time TIMESTAMPTZ NULL, deleted SMALLINT DEFAULT 0)");

        // data
        jdbc.update("DELETE FROM gateway_api_key");
        jdbc.update("DELETE FROM gateway_api_permission");
        jdbc.update("DELETE FROM gateway_rate_limit_policy");

        // insert api key
        jdbc.update("INSERT INTO gateway_api_key (id, app_id, api_key, api_secret, status, permissions, rate_limit, deleted, valid_from) VALUES (?,?,?,?,?,?,?,0,?)",
                System.nanoTime(), "app-e2e", apiKey, secret, "ACTIVE", "['user:read']", 0, LocalDateTime.now().minusHours(1));
        // permission rows not required due to apikey filter not used here (we test HMAC + RL), but keep minimal
        jdbc.update("INSERT INTO gateway_api_permission (id, app_id, permission, deleted) VALUES (?,?,?,0)", System.nanoTime(), "app-e2e", "user:read");

        // rate limit policy - API_KEY token bucket capacity 1 -> second immediate call blocked
        jdbc.update("INSERT INTO gateway_rate_limit_policy (id, scope, scope_key, algorithm, bucket_capacity, bucket_refill_tokens, bucket_refill_seconds, enabled, deleted) VALUES (?,?,?,?,?,?,?,?,0)",
                System.nanoTime(), "API_KEY", apiKey, "TOKEN_BUCKET", 1, 1, 5, true);
    }

    @Test
    @Order(1)
    void hmac_ok_and_ratelimit_blocks_second_call() throws Exception {
        String ts = String.valueOf(System.currentTimeMillis());
        String nonce1 = UUID.randomUUID().toString();
        MockHttpServletRequest req1 = new MockHttpServletRequest("GET", "/api/test");
        req1.addHeader("X-API-Key", apiKey);
        req1.addHeader(props.getHmac().getHeaderTimestamp(), ts);
        req1.addHeader(props.getHmac().getHeaderSignature(), sign("GET\n/api/test\n" + ts + "\n\n", secret, props.getHmac().getAlgorithm()));
        req1.addHeader(props.getHmac().getHeaderNonce(), nonce1);
        MockHttpServletResponse resp1 = new MockHttpServletResponse();

        boolean[] hit = {false};
        // chain: rateLimit -> hmac -> target
        rateLimitingFilter.doFilter(req1, resp1, new Chain(nextReq -> {
            try {
                hmacFilter.doFilter((HttpServletRequest) nextReq, resp1, new Chain(finalReq -> hit[0] = true));
            } catch (Exception e) { throw new RuntimeException(e); }
        }));

        assertThat(resp1.getStatus()).isIn(0, 200); // MockResp default 200
        assertThat(hit[0]).isTrue();

        // second request immediately -> token bucket should block
        String nonce2 = UUID.randomUUID().toString();
        MockHttpServletRequest req2 = new MockHttpServletRequest("GET", "/api/test");
        req2.addHeader("X-API-Key", apiKey);
        String ts2 = String.valueOf(System.currentTimeMillis());
        req2.addHeader(props.getHmac().getHeaderTimestamp(), ts2);
        req2.addHeader(props.getHmac().getHeaderSignature(), sign("GET\n/api/test\n" + ts2 + "\n\n", secret, props.getHmac().getAlgorithm()));
        req2.addHeader(props.getHmac().getHeaderNonce(), nonce2);
        MockHttpServletResponse resp2 = new MockHttpServletResponse();
        rateLimitingFilter.doFilter(req2, resp2, new Chain(nextReq -> {
            try {
                hmacFilter.doFilter((HttpServletRequest) nextReq, resp2, new Chain(finalReq -> {}));
            } catch (Exception e) { throw new RuntimeException(e); }
        }));

        assertThat(resp2.getStatus()).isEqualTo(429);
    }

    @Test
    @Order(2)
    void nonce_replay_should_be_blocked() throws Exception {
        String ts = String.valueOf(System.currentTimeMillis());
        String nonce = UUID.randomUUID().toString();
        String sig = sign("POST\n/api/any\n" + ts + "\n\n", secret, props.getHmac().getAlgorithm());

        // first ok
        MockHttpServletRequest r1 = new MockHttpServletRequest("POST", "/api/any");
        r1.addHeader("X-API-Key", apiKey);
        r1.addHeader(props.getHmac().getHeaderTimestamp(), ts);
        r1.addHeader(props.getHmac().getHeaderSignature(), sig);
        r1.addHeader(props.getHmac().getHeaderNonce(), nonce);
        MockHttpServletResponse s1 = new MockHttpServletResponse();
        hmacFilter.doFilter(r1, s1, new Chain(finalReq -> {}));
        assertThat(s1.getStatus()).isIn(0, 200);

        // replay with same nonce
        MockHttpServletRequest r2 = new MockHttpServletRequest("POST", "/api/any");
        r2.addHeader("X-API-Key", apiKey);
        r2.addHeader(props.getHmac().getHeaderTimestamp(), ts);
        r2.addHeader(props.getHmac().getHeaderSignature(), sig);
        r2.addHeader(props.getHmac().getHeaderNonce(), nonce);
        MockHttpServletResponse s2 = new MockHttpServletResponse();
        hmacFilter.doFilter(r2, s2, new Chain(finalReq -> {}));
        assertThat(s2.getStatus()).isEqualTo(401);
    }

    private static String sign(String data, String secret, String algo) throws NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance(algo);
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), algo));
        return Base64.getEncoder().encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    }

    // Simple chain adapter
    static class Chain implements FilterChain {
        interface Next { void go(ServletRequest req) throws IOException, ServletException; }
        private final Next next;
        Chain(Next n) { this.next = n; }
        @Override public void doFilter(ServletRequest request, ServletResponse response) throws IOException, ServletException { next.go(request); }
    }

    @SpringBootConfiguration
    @ImportAutoConfiguration({DataSourceAutoConfiguration.class, org.springframework.boot.autoconfigure.jdbc.JdbcTemplateAutoConfiguration.class,
            TransactionAutoConfiguration.class, RedisAutoConfiguration.class,
            com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration.class})
    @ComponentScan(basePackages = "")
    static class TestApp {
        @Bean GatewaySecurityProperties gatewaySecurityProperties() { return new GatewaySecurityProperties(); }
        @Bean SimpleMeterRegistry meterRegistry() { return new SimpleMeterRegistry(); }
        @Bean RateLimitingFilter rateLimitingFilter(StringRedisTemplate redisTemplate, GatewaySecurityProperties props, SimpleMeterRegistry meter, com.smartcampus.auth.gateway.service.RateLimitPolicyService svc) {
            return new RateLimitingFilter(redisTemplate, props, meter, svc);
        }
        @Bean HmacSignatureFilter hmacSignatureFilter(GatewaySecurityProperties props, SimpleMeterRegistry meter, ApiKeyDbService apiKeyDbService, StringRedisTemplate redisTemplate) {
            return new HmacSignatureFilter(props, meter, apiKeyDbService, redisTemplate);
        }
        @Bean ApiKeyDbService apiKeyDbService(JdbcTemplate jdbc) {
            return new ApiKeyDbService() {
                @Override public boolean validateApiKey(String key, String sec) { String s = findSecretByApiKey(key); return s != null && s.equals(sec); }
                @Override public String findSecretByApiKey(String key) { return jdbc.query("select api_secret from gateway_api_key where api_key=? and deleted=0", ps -> ps.setString(1, key), rs -> rs.next() ? rs.getString(1) : null); }
                @Override public String findAppIdByApiKey(String apiKey) { return jdbc.query("select app_id from gateway_api_key where api_key=? and deleted=0", ps -> ps.setString(1, apiKey), rs -> rs.next() ? rs.getString(1) : null); }
                @Override public java.util.Set<String> permissionsByAppId(String appId) { return java.util.Collections.emptySet(); }
                @Override public String findPreviousSecretWithinGrace(String apiKey) { return jdbc.query("select previous_api_secret from gateway_api_key where api_key=? and deleted=0 and (prev_secret_valid_to is null or prev_secret_valid_to>now())", ps -> ps.setString(1, apiKey), rs -> rs.next() ? rs.getString(1) : null); }
                @Override public boolean createOrUpdate(String a,String b,String c,String d,String e,String f,Integer g){ return false; }
                @Override public boolean createOrUpdate(String a,String b,String c,String d,String e,String f,Integer g, java.time.LocalDateTime vf, java.time.LocalDateTime vt){ return false; }
                @Override public boolean softDelete(String apiKey) { return false; }
                @Override public boolean rotateSecret(String apiKey, String newSecret, String newSecretRef) { return false; }
            }; }
        @Bean com.smartcampus.auth.gateway.service.RateLimitPolicyService rateLimitPolicyService() {
            return (apiKey, path) -> {
                com.smartcampus.auth.gateway.entity.RateLimitPolicyEntity p = new com.smartcampus.auth.gateway.entity.RateLimitPolicyEntity();
                p.setScope("API_KEY"); p.setScopeKey(apiKey); p.setAlgorithm("TOKEN_BUCKET"); p.setBucketCapacity(1); p.setBucketRefillTokens(1); p.setBucketRefillSeconds(5); p.setEnabled(true); return p;
            };
        }
    }
}
