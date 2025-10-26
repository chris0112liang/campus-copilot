package com.smartcampus.card.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * MyBatis-Plus 测试配置（性能优化版）
 *
 * <p>针对测试环境的轻量级配置，移除不必要的拦截器
 *
 * @author BaSui
 * @date 2025-10-25
 */
@TestConfiguration
public class TestMybatisPlusConfig {

    /**
     * MyBatis-Plus 拦截器（测试环境简化配置）
     */
    @Bean
    @Primary
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        
        // 分页插件（H2数据库）
        PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(DbType.H2);
        paginationInterceptor.setMaxLimit(1000L);  // 测试环境限制最大1000条
        interceptor.addInnerInterceptor(paginationInterceptor);
        
        // 乐观锁插件
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
        
        return interceptor;
    }
}
