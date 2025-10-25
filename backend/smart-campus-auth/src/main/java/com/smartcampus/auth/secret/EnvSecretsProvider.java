package com.smartcampus.auth.secret;

import org.springframework.core.env.Environment;

public class EnvSecretsProvider implements SecretsProvider {
    private final Environment env;
    public EnvSecretsProvider(Environment env) { this.env = env; }
    @Override
    public String get(String ref) {
        String v = System.getenv(ref);
        if (v != null && !v.isEmpty()) return v;
        return env.getProperty(ref);
    }
}
