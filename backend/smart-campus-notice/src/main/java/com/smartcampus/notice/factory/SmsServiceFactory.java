package com.smartcampus.notice.factory;

import com.smartcampus.notice.service.SmsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 短信服务工厂类
 * 根据配置动态选择短信服务提供商
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SmsServiceFactory {
    
    private final Map<String, SmsService> smsServiceMap;
    
    @Value("${sms.default-provider:aliyun}")
    private String defaultProvider;
    
    /**
     * 获取默认短信服务
     */
    public SmsService getDefaultSmsService() {
        return getSmsService(defaultProvider);
    }
    
    /**
     * 根据提供商名称获取短信服务
     */
    public SmsService getSmsService(String providerName) {
        String beanName = providerName + "SmsService";
        SmsService smsService = smsServiceMap.get(beanName);
        
        if (smsService == null) {
            log.warn("未找到短信服务提供商: {}, 使用默认提供商: {}", providerName, defaultProvider);
            smsService = smsServiceMap.get(defaultProvider + "SmsService");
        }
        
        if (smsService == null) {
            throw new IllegalStateException("没有可用的短信服务提供商");
        }
        
        return smsService;
    }
}
