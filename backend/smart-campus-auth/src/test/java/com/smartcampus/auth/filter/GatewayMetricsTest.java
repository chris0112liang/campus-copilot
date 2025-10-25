package com.smartcampus.auth.filter;

import com.smartcampus.auth.config.GatewaySecurityProperties;
import com.smartcampus.auth.gateway.service.ApiKeyDbService;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.Collections;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GatewayMetricsTest {

    @Test
    void apiKeyPermissionDenied_shouldIncreaseCounter() throws Exception {
        GatewaySecurityProperties props = new GatewaySecurityProperties();
        props.setApiKeyEnabled(true);
        MeterRegistry registry = new SimpleMeterRegistry();

        ApiKeyDbService stub = new ApiKeyDbService() {
            @Override public boolean validateApiKey(String apiKey, String apiSecret) { return true; }
            @Override public String findSecretByApiKey(String apiKey) { return null; }
            @Override public String findAppIdByApiKey(String apiKey) { return "app1"; }
            @Override public Set<String> permissionsByAppId(String appId) { return Collections.emptySet(); }
            @Override public String findPreviousSecretWithinGrace(String apiKey) { return null; }
            @Override public boolean createOrUpdate(String apiKey, String appId, String appName, String apiSecret, String status, String permissionsJson, Integer perMinuteLimit) { return false; }
            @Override public boolean createOrUpdate(String apiKey, String appId, String appName, String apiSecret, String status, String permissionsJson, Integer perMinuteLimit, java.time.LocalDateTime vf, java.time.LocalDateTime vt) { return false; }
            @Override public boolean softDelete(String apiKey) { return false; }
            @Override public boolean rotateSecret(String apiKey, String newSecret, String newSecretRef) { return false; }
        };

        ApiKeyGatewayFilter filter = new ApiKeyGatewayFilter(props, registry, stub);
        MockHttpServletRequest req = new MockHttpServletRequest("DELETE", "/api/user/delete");
        req.addHeader("X-API-Key", "k");
        req.addHeader("X-API-Secret", "s");
        MockHttpServletResponse resp = new MockHttpServletResponse();

        filter.doFilter(req, resp, new MockFilterChain());

        assertEquals(403, resp.getStatus());
        double count = registry.get("smartcampus.gateway.apikey.failure").counter().count();
        assertTrue(count > 0);
    }

    @Test
    void hmacMissingHeaders_shouldIncreaseCounter() throws Exception {
        GatewaySecurityProperties props = new GatewaySecurityProperties();
        props.getHmac().setEnabled(true);
        props.getHmac().setNonceEnabled(false);
        MeterRegistry registry = new SimpleMeterRegistry();

        ApiKeyDbService stub = new ApiKeyDbService() {
            @Override public boolean validateApiKey(String apiKey, String apiSecret) { return true; }
            @Override public String findSecretByApiKey(String apiKey) { return "secret"; }
            @Override public String findAppIdByApiKey(String apiKey) { return "app1"; }
            @Override public Set<String> permissionsByAppId(String appId) { return Collections.singleton("*:*"); }
            @Override public String findPreviousSecretWithinGrace(String apiKey) { return null; }
            @Override public boolean createOrUpdate(String apiKey, String appId, String appName, String apiSecret, String status, String permissionsJson, Integer perMinuteLimit) { return false; }
            @Override public boolean createOrUpdate(String apiKey, String appId, String appName, String apiSecret, String status, String permissionsJson, Integer perMinuteLimit, java.time.LocalDateTime vf, java.time.LocalDateTime vt) { return false; }
            @Override public boolean softDelete(String apiKey) { return false; }
            @Override public boolean rotateSecret(String apiKey, String newSecret, String newSecretRef) { return false; }
        };

        HmacSignatureFilter filter = new HmacSignatureFilter(props, registry, stub, null);
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/user/create");
        req.addHeader("X-API-Key", "k");
        // Missing signature/timestamp
        MockHttpServletResponse resp = new MockHttpServletResponse();

        filter.doFilter(req, resp, new MockFilterChain());

        assertEquals(401, resp.getStatus());
        double count = registry.get("smartcampus.gateway.hmac.failure").counter().count();
        assertTrue(count > 0);
    }
}
