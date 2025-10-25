package com.smartcampus.feedback.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.smartcampus.common.persistence.service.OperationLogService;
import org.apache.ibatis.reflection.MetaObject;
import org.mockito.Mockito;
import org.redisson.api.RedissonClient;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.time.LocalDateTime;

/**
 * Feedback模块测试配置
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 提供测试所需的Mock Bean配置（包括Mock Redis）
 */
@TestConfiguration
public class FeedbackTestConfig {
    
    /**
     * Mock OperationLogService Bean
     * 用于满足LogAspect的依赖注入需求
     */
    @Bean
    @Primary
    public OperationLogService operationLogService() {
        return Mockito.mock(OperationLogService.class);
    }

    /**
     * Mock RedissonClient Bean
     * 测试环境不需要真实Redis连接
     */
    @Bean
    @Primary
    public RedissonClient redissonClient() {
        return Mockito.mock(RedissonClient.class);
    }

    /**
     * MyBatis-Plus 元数据处理器
     * 用于自动填充 createTime、updateTime、deleted 字段
     */
    @Bean
    public MetaObjectHandler metaObjectHandler() {
        return new MetaObjectHandler() {
            @Override
            public void insertFill(MetaObject metaObject) {
                this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
                this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
                this.strictInsertFill(metaObject, "deleted", Integer.class, 0);
            }

            @Override
            public void updateFill(MetaObject metaObject) {
                this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
            }
        };
    }
}
