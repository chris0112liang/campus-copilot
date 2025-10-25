package com.smartcampus.edu.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.smartcampus.system.service.UserService;
import com.smartcampus.system.mapper.UserMapper;
import com.smartcampus.system.entity.User;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.jdbc.datasource.init.DatabasePopulator;
import org.springframework.jdbc.datasource.init.DatabasePopulatorUtils;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.function.Supplier;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * 完整测试配置类
 * 
 * @author BaSui
 * @date 2025-10-19
 * @description 提供测试所需的完整配置，解决跨模块依赖和MyBatis配置问题
 */
@TestConfiguration
@MapperScan(basePackages = "com.smartcampus.edu.mapper")
public class TestConfig {
    
    /**
     * Mock UserService（跨模块依赖smart-campus-system）
     */
    @Bean
    @Primary
    public UserService userService() {
        UserService mockService = mock(UserService.class);
        
        // Mock getUserById 方法返回一个测试用户
        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setUsername("testuser");
        mockUser.setRealName("测试用户");
        when(mockService.getUserById(anyLong())).thenReturn(mockUser);
        
        return mockService;
    }
    
    /**
     * Mock UserMapper（跨模块依赖smart-campus-system）
     */
    @Bean
    @Primary
    public UserMapper userMapper() {
        return mock(UserMapper.class);
    }
    
    /**
     * Mock SemesterService（跨模块依赖smart-campus-system）
     * CourseScheduleServiceImpl 和 GraduationAuditServiceImpl 依赖此Bean
     */
    @Bean
    @Primary
    public com.smartcampus.system.service.SemesterService semesterService() {
        return mock(com.smartcampus.system.service.SemesterService.class);
    }
    
    /**
     * Mock RedisConnectionFactory（避免Redis依赖）
     */
    @Bean
    @Primary
    public RedisConnectionFactory redisConnectionFactory() {
        return mock(RedisConnectionFactory.class);
    }
    
    /**
     * Mock RedissonClient（避免Redisson依赖）
     * EnrollmentServiceImpl 依赖此Bean用于分布式锁
     */
    @Bean
    @Primary
    public org.redisson.api.RedissonClient redissonClient() {
        return mock(org.redisson.api.RedissonClient.class);
    }
    
    /**
     * 初始化数据库Schema
     * 在 DataSource 创建后立即执行 schema-h2.sql
     */
    @Bean
    public DatabasePopulator databasePopulator(DataSource dataSource) {
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.addScript(new ClassPathResource("schema-h2.sql"));
        populator.setContinueOnError(false);
        populator.setIgnoreFailedDrops(false);
        populator.setSeparator(";");
        
        // 立即执行SQL脚本
        DatabasePopulatorUtils.execute(populator, dataSource);
        
        return populator;
    }
    
    /**
     * 配置 SqlSessionFactory（MyBatis 核心）
     * 只在有 DataSource 时创建
     */
    @Bean
    @ConditionalOnBean(DataSource.class)
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource) throws Exception {
        SqlSessionFactoryBean sessionFactory = new SqlSessionFactoryBean();
        sessionFactory.setDataSource(dataSource);
        
        // 配置MyBatis-Plus拦截器（分页插件）
        sessionFactory.setPlugins(mybatisPlusInterceptor());
        
        // 配置类型别名包
        sessionFactory.setTypeAliasesPackage("com.smartcampus.edu.entity");
        
        return sessionFactory.getObject();
    }
    
    /**
     * 配置 SqlSessionTemplate（MyBatis 会话模板）
     */
    @Bean
    @ConditionalOnBean(SqlSessionFactory.class)
    public SqlSessionTemplate sqlSessionTemplate(SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }
    
    /**
     * 配置MyBatis-Plus分页插件
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // H2数据库使用H2方言
        PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(DbType.H2);
        paginationInterceptor.setMaxLimit(500L);
        paginationInterceptor.setOverflow(false);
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
}
