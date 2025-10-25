package com.smartcampus.auth.filter;

import com.smartcampus.auth.config.GatewaySecurityProperties;
import com.smartcampus.auth.gateway.service.ApiKeyDbService;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("HMAC双密钥宽限期验签测试")
class HmacSignatureFilterDualKeyTest {

    @Test
    void shouldAcceptSignatureWithPreviousSecretWithinGrace() throws Exception {
        // Given
        GatewaySecurityProperties props = new GatewaySecurityProperties();
        props.getHmac().setEnabled(true);
        props.getHmac().setIncludeBody(false);
        props.getHmac().setIncludeQuery(false);
        props.getHmac().setNonceEnabled(false); // 关闭Nonce，避免依赖Redis
        props.getRotation().setGraceSeconds(300);

        String apiKey = "k1";
        String currentSecret = "s-new";
        String previousSecret = "s-old";

        ApiKeyDbService svc = new ApiKeyDbService() {
            @Override public boolean validateApiKey(String k, String s) { return false; }
            @Override public String findSecretByApiKey(String k) { return currentSecret; }
            @Override public String findAppIdByApiKey(String k) { return null; }
            @Override public java.util.Set<String> permissionsByAppId(String appId) { return java.util.Collections.emptySet(); }
            @Override public String findPreviousSecretWithinGrace(String k) { return previousSecret; }
            @Override public boolean createOrUpdate(String a, String b, String c, String d, String e, String f, Integer g) { return false; }
            @Override public boolean createOrUpdate(String a, String b, String c, String d, String e, String f, Integer g, java.time.LocalDateTime vf, java.time.LocalDateTime vt) { return false; }
            @Override public boolean softDelete(String apiKey) { return false; }
            @Override public boolean rotateSecret(String apiKey, String newSecret, String newSecretRef) { return false; }
        };

        HmacSignatureFilter filter = new HmacSignatureFilter(props, new SimpleMeterRegistry(), svc, null);

        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/test");
        MockHttpServletResponse resp = new MockHttpServletResponse();
        String ts = String.valueOf(System.currentTimeMillis());
        req.addHeader("X-API-Key", apiKey);
        req.addHeader(props.getHmac().getHeaderTimestamp(), ts);

        String canonical = "GET\n/api/test\n" + ts + "\n\n"; // 无Query/Body
        String sig = hmac(canonical, previousSecret, props.getHmac().getAlgorithm());
        req.addHeader(props.getHmac().getHeaderSignature(), sig);

        final boolean[] invoked = {false};
        filter.doFilter(req, resp, new FilterChain() {
            @Override
            public void doFilter(ServletRequest request, ServletResponse response) throws IOException, ServletException {
                invoked[0] = true;
            }
        });

        // Then
        assertThat(invoked[0]).isTrue();
        assertThat(resp.getStatus()).isEqualTo(200);
    }

    private static String hmac(String data, String secret, String algorithm) throws NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance(algorithm);
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), algorithm));
        byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(raw);
    }
}
