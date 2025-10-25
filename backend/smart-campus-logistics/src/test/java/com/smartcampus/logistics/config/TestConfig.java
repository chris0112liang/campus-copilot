package com.smartcampus.logistics.config;

import com.smartcampus.notice.service.NoticeService;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * Logistics模块测试配置
 * 
 * 解决@Lazy NoticeService导致的PageResult ClassNotFoundException问题
 * 使用Mock替代真实的NoticeService，避免类加载问题
 *
 * @author BaSui
 * @date 2025-10-20
 */
@TestConfiguration
public class TestConfig {
    
    /**
     * Mock NoticeService
     * 避免加载真实的NoticeService导致PageResult类加载失败
     */
    @Bean
    @Primary
    public NoticeService noticeService() {
        return Mockito.mock(NoticeService.class);
    }
}
