package com.smartcampus.auth.secret;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.util.Map;

public class VaultSecretsProvider implements SecretsProvider {
    private final RestClient client;
    private final String token;
    private final String mountPath; // e.g., secret

    public VaultSecretsProvider(String url, String token, String mountPath) {
        this.client = RestClient.builder().baseUrl(url).defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE).build();
        this.token = token;
        this.mountPath = StringUtils.hasText(mountPath) ? mountPath : "secret";
    }

    @Override
    public String get(String ref) {
        // KV v2: GET /v1/{mount}/data/{path}
        String path = "/v1/" + mountPath + "/data/" + ref;
        Map<?,?> resp = client.get().uri(path).header("X-Vault-Token", token).retrieve().body(Map.class);
        Map<?,?> data = (Map<?,?>) ((Map<?,?>) resp.get("data")).get("data");
        Object value = data.get("value");
        return value == null ? null : String.valueOf(value);
    }

    @Override
    public boolean store(String ref, String secret) {
        String path = "/v1/" + mountPath + "/data/" + ref;
        Map<String, Object> payload = Map.of("data", Map.of("value", secret));
        client.post().uri(path).header("X-Vault-Token", token).body(payload).retrieve().toBodilessEntity();
        return true;
    }
}
