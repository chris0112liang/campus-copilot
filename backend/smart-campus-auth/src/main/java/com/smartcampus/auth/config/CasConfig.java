package com.smartcampus.auth.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * CAS配置类
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Configuration
@ConditionalOnProperty(name = "auth.cas.enabled", havingValue = "true")
public class CasConfig {
    
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
