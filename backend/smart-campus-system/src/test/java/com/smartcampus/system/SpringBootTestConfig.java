package com.smartcampus.system;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.smartcampus.system.service.PermissionCacheService;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import javax.sql.DataSource;

import static org.mockito.ArgumentMatchers.any;
import java.time.LocalDateTime;
import java.util.function.Supplier;

import static org.mockito.Mockito.*;

/**
 * Spring Boot 集成测试配置类
 *
 * 艹，@SpringBootTest需要找到@SpringBootConfiguration
 * system模块是library模块，没有主启动类，所以BaSui我专门创建这个测试配置
 * 
 * 注意：@WebMvcTest使用独立的WebMvcTestConfig（在config子包）
 * 
 * @author BaSui
 * @date 2025-10-10
 */
@SpringBootConfiguration
@EnableAutoConfiguration(exclude = {
    RedisAutoConfiguration.class,
    RedisRepositoriesAutoConfiguration.class,
    org.redisson.spring.starter.RedissonAutoConfigurationV2.class
})
@ComponentScan(basePackages = "com.smartcampus.system")
public class SpringBootTestConfig {
    
    /**
     * 配置 MyBatis Mapper 扫描
     * 艹，只有在有 DataSource 的时候才扫描 Mapper（@SpringBootTest 场景）
     * @WebMvcTest 场景没有 DataSource，所以不会扫描 Mapper
     */
    @org.springframework.context.annotation.Configuration
    @MapperScan("com.smartcampus.system.mapper")
    @ConditionalOnBean(DataSource.class)
    static class MapperScanConfig {
    }
    
    /**
     * 配置 SqlSessionFactory（MyBatis 核心）
     * 艹，没有这个Bean，Mapper就无法初始化！
     * 测试环境使用 Spring Boot 自动配置的 DataSource（H2内存数据库）
     * 
     * @ConditionalOnBean 确保只有在有 DataSource 时才创建
     * 这样 @WebMvcTest 测试不会尝试创建这个Bean（因为没有DataSource）
     */
    @Bean
    @ConditionalOnBean(DataSource.class)
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource) throws Exception {
        SqlSessionFactoryBean sessionFactory = new SqlSessionFactoryBean();
        sessionFactory.setDataSource(dataSource);
        
        // 配置MyBatis-Plus拦截器（分页插件）
        sessionFactory.setPlugins(mybatisPlusInterceptor());
        
        // 配置类型别名包
        sessionFactory.setTypeAliasesPackage("com.smartcampus.system.entity");
        
        return sessionFactory.getObject();
    }
    
    /**
     * 配置 SqlSessionTemplate（MyBatis 会话模板）
     * 艹，Mapper 需要这个Bean来执行SQL！
     * MapperFactoryBean 会自动注入 sqlSessionTemplate 或 sqlSessionFactory
     */
    @Bean
    @ConditionalOnBean(SqlSessionFactory.class)
    public SqlSessionTemplate sqlSessionTemplate(SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }
    
    /**
     * 配置MyBatis-Plus分页插件
     * 艹，测试环境必须配置分页插件，否则分页查询的count会返回0！
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // H2数据库使用H2方言
        PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(DbType.H2);
        // 单页分页条数限制
        paginationInterceptor.setMaxLimit(500L);
        // 溢出总页数后是否继续查询
        paginationInterceptor.setOverflow(false);
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
        interceptor.addInnerInterceptor(paginationInterceptor);
        return interceptor;
    }

    /**
     * 测试环境雪花ID填充器
     */
    @Bean
    public MetaObjectHandler testMetaObjectHandler() {
        return new MetaObjectHandler() {
            @Override
            public void insertFill(MetaObject metaObject) {
                fillIfNull(metaObject, "id", IdWorker::getId);
                fillIfNull(metaObject, "createTime", LocalDateTime::now);
                fillIfNull(metaObject, "updateTime", LocalDateTime::now);
                fillIfNull(metaObject, "deleted", () -> 0);
            }

            @Override
            public void updateFill(MetaObject metaObject) {
                metaObject.setValue("updateTime", LocalDateTime.now());
            }

            private void fillIfNull(MetaObject metaObject, String fieldName, Supplier<?> supplier) {
                // 检查字段是否存在
                if (!metaObject.hasGetter(fieldName) || !metaObject.hasSetter(fieldName)) {
                    return;
                }
                
                Object current = metaObject.getValue(fieldName);
                if (current == null) {
                    metaObject.setValue(fieldName, supplier.get());
                }
            }
        };
    }
    
    /**
     * Mock PermissionCacheService for testing
     * 艹，PermissionDelegationService依赖PermissionCacheService（使用Redis）
     * 测试环境没有Redis，所以Mock掉这个Service
     */
    @Bean
    public PermissionCacheService permissionCacheService() {
        PermissionCacheService mockService = mock(PermissionCacheService.class);
        // Mock所有方法为空操作（不抛异常）
        doNothing().when(mockService).refreshUserPermissions(any());
        return mockService;
    }
    
    /**
     * Mock RedisConnectionFactory for testing
     * 艹，Spring Data Redis 需要 ConnectionFactory 来初始化 RedisKeyValueAdapter
     */
    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        return mock(RedisConnectionFactory.class);
    }
    
    /**
     * Mock PermissionCacheService for testing
     * 注意：RedisTemplate Beans 已移至 RedisTestConfig，使用共享缓存
     */
}
