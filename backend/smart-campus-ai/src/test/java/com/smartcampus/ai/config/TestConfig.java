package com.smartcampus.ai.config;

import com.smartcampus.common.util.security.AesEncryptor;
import com.smartcampus.common.core.interceptor.CustomDataPermissionInterceptor;
import com.smartcampus.common.persistence.service.OnlineUserService;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.aop.AopAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * AI模块测试配置
 * 禁用AOP自动配置，避免加载Aspect依赖
 * 提供Mock的依赖Bean用于测试
 *
 * @author BaSui
 * @date 2025-10-16
 */
@TestConfiguration
@EnableAutoConfiguration(exclude = {AopAutoConfiguration.class})
public class TestConfig {
    
    /**
     * 提供Mock的AesEncryptor Bean
     * 避免测试依赖真实的加密配置
     */
    @Bean
    @Primary
    public AesEncryptor aesEncryptor() {
        AesEncryptor mockEncryptor = mock(AesEncryptor.class);
        
        // 配置Mock行为：加密返回带前缀的字符串
        when(mockEncryptor.encrypt(anyString())).thenAnswer(invocation -> {
            String plainText = invocation.getArgument(0);
            return "ENC:" + plainText;  // 简单模拟加密
        });
        
        // 配置Mock行为：解密去掉前缀
        when(mockEncryptor.decrypt(anyString())).thenAnswer(invocation -> {
            String encrypted = invocation.getArgument(0);
            if (encrypted != null && encrypted.startsWith("ENC:")) {
                return encrypted.substring(4);  // 简单模拟解密
            }
            return encrypted;
        });
        
        return mockEncryptor;
    }
    
    /**
     * 提供Mock的CustomDataPermissionInterceptor Bean
     * MybatisPlusConfig 需要这个拦截器，但测试环境不需要真实的数据权限拦截
     */
    @Bean
    @Primary
    public CustomDataPermissionInterceptor customDataPermissionInterceptor() {
        return mock(CustomDataPermissionInterceptor.class);
    }
    
    /**
     * 提供Mock的OnlineUserService Bean
     * MetricsConfig 需要这个服务来获取在线用户数，测试环境返回固定值
     */
    @Bean
    @Primary
    public OnlineUserService onlineUserService() {
        OnlineUserService mockService = mock(OnlineUserService.class);
        
        // 配置Mock行为：返回固定的在线用户数
        when(mockService.getOnlineUserCount()).thenReturn(0L);
        
        return mockService;
    }
}
