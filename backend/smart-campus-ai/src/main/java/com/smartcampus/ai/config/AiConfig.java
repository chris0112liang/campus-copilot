package com.smartcampus.ai.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;


/**
 * AI模块配置类
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 配置AI服务相关的Bean
 */
@Configuration
public class AiConfig {

    /**
     * RestTemplate Bean用于调用外部AI服务API
     */
    @Bean("aiRestTemplate")
    public RestTemplate aiRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();

        // 可以在这里配置超时时间、拦截器等
        // restTemplate.setRequestFactory(new HttpComponentsClientHttpRequestFactory());

        return restTemplate;
    }

    /**
     * WebClient Bean用于响应式调用外部AI服务API（支持流式传输）
     */
    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .build();
    }
}
