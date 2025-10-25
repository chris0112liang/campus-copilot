package com.smartcampus.common.core.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * HTTP客户端配置
 * 
 * 统一管理RestTemplate实例，避免每个服务各自创建
 * 
 * @author BaSui
 * @date 2025-10-19
 */
@Configuration
public class HttpClientConfig {

    /**
     * 告警服务专用RestTemplate
     * 
     * 特点：
     * - 连接超时5秒
     * - 读取超时10秒  
     * - 适用于钉钉、企业微信、邮件等告警渠道
     * 
     * @return RestTemplate实例
     */
    @Bean("alertRestTemplate")
    public RestTemplate alertRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout((int) Duration.ofSeconds(5).toMillis());
        factory.setReadTimeout((int) Duration.ofSeconds(10).toMillis());
        
        return new RestTemplate(factory);
    }

    /**
     * 通用RestTemplate
     * 
     * 特点：
     * - 连接超时3秒
     * - 读取超时5秒
     * - 适用于一般HTTP请求
     * 
     * @return RestTemplate实例
     */
    @Bean("defaultRestTemplate")
    public RestTemplate defaultRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);
        
        return new RestTemplate(factory);
    }
}
