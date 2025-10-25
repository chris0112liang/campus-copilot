package com.smartcampus.auth.config;

import com.smartcampus.auth.secret.EnvSecretsProvider;
import com.smartcampus.auth.secret.SecretsProvider;
import com.smartcampus.auth.secret.VaultSecretsProvider;
import lombok.Data;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class SecretsConfiguration {

    @Bean
    @ConfigurationProperties(prefix = "security.secrets")
    public SecretsProperties secretsProperties() { return new SecretsProperties(); }

    @Bean
    @ConditionalOnMissingBean
    public SecretsProvider secretsProvider(SecretsProperties props, Environment env) {
        if ("vault".equalsIgnoreCase(props.getProvider())) {
            return new VaultSecretsProvider(props.getVaultUrl(), props.getVaultToken(), props.getVaultMount());
        }
        return new EnvSecretsProvider(env);
    }

    @Data
    public static class SecretsProperties {
        private String provider = "env"; // env | vault
        private String vaultUrl;
        private String vaultToken;
        private String vaultMount = "secret";
    }
}
