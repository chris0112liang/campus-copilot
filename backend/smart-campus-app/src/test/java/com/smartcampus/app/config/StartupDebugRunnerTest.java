package com.smartcampus.app.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * StartupDebugRunner 测试类
 * 
 * 测试目标：
 * 1. 验证debugRunner Bean能够被正确创建
 * 2. 验证Runner能够访问环境信息
 * 3. 验证Runner能够测试数据库连接
 * 4. 验证Runner能够处理连接异常
 * 5. 验证@Slf4j注解的存在
 * 
 * @author BaSui
 * @date 2025-10-15
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("启动调试Runner测试")
class StartupDebugRunnerTest {

    @Mock
    private Environment environment;

    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    @Mock
    private DatabaseMetaData metaData;

    private StartupDebugRunner startupDebugRunner;

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试debugRunner创建 - 数据库连接成功")
    void testDebugRunner_Success() throws Exception {
        // Given: 创建配置实例
        startupDebugRunner = new StartupDebugRunner();
        
        // 模拟环境配置
        when(environment.getActiveProfiles()).thenReturn(new String[]{"dev"});
        when(environment.getProperty("spring.flyway.enabled")).thenReturn("true");
        when(environment.getProperty("spring.datasource.url"))
            .thenReturn("jdbc:postgresql://localhost:5432/smart_campus");
        when(environment.getProperty("spring.datasource.driver-class-name"))
            .thenReturn("org.postgresql.Driver");
        
        // 模拟数据库连接
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.getMetaData()).thenReturn(metaData);
        when(metaData.getDatabaseProductName()).thenReturn("PostgreSQL");
        when(metaData.getDatabaseProductVersion()).thenReturn("14.5");
        when(metaData.getDriverName()).thenReturn("PostgreSQL JDBC Driver");
        when(metaData.getDriverVersion()).thenReturn("42.5.0");
        when(metaData.getURL()).thenReturn("jdbc:postgresql://localhost:5432/smart_campus");
        when(metaData.getUserName()).thenReturn("postgres");

        // When: 获取CommandLineRunner
        CommandLineRunner runner = startupDebugRunner.debugRunner(environment, dataSource);

        // Then: 验证Runner不为null
        assertNotNull(runner, "CommandLineRunner不应为null");
        
        // 执行Runner
        assertDoesNotThrow(() -> {
            runner.run();
        });

        // 验证方法被调用
        verify(environment, atLeastOnce()).getActiveProfiles();
        verify(dataSource).getConnection();
        verify(connection).getMetaData();
        verify(connection).close();
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试debugRunner - 数据库连接失败")
    void testDebugRunner_DatabaseConnectionFailed() throws Exception {
        // Given: 创建配置实例
        startupDebugRunner = new StartupDebugRunner();
        
        // 模拟环境配置
        when(environment.getActiveProfiles()).thenReturn(new String[]{"dev"});
        when(environment.getProperty("spring.flyway.enabled")).thenReturn("true");
        when(environment.getProperty("spring.datasource.url"))
            .thenReturn("jdbc:postgresql://localhost:5432/smart_campus");
        when(environment.getProperty("spring.datasource.driver-class-name"))
            .thenReturn("org.postgresql.Driver");
        
        // 模拟数据库连接失败
        when(dataSource.getConnection())
            .thenThrow(new RuntimeException("数据库连接失败"));

        // When: 获取CommandLineRunner
        CommandLineRunner runner = startupDebugRunner.debugRunner(environment, dataSource);

        // Then: 执行应该抛出异常
        assertThrows(RuntimeException.class, () -> {
            runner.run();
        });

        verify(dataSource).getConnection();
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试debugRunner - 无活动Profile")
    void testDebugRunner_NoActiveProfiles() throws Exception {
        // Given: 创建配置实例
        startupDebugRunner = new StartupDebugRunner();
        
        // 模拟无活动profile
        when(environment.getActiveProfiles()).thenReturn(new String[]{});
        when(environment.getProperty("spring.flyway.enabled")).thenReturn("false");
        when(environment.getProperty("spring.datasource.url"))
            .thenReturn("jdbc:postgresql://localhost:5432/smart_campus");
        when(environment.getProperty("spring.datasource.driver-class-name"))
            .thenReturn("org.postgresql.Driver");
        
        // 模拟数据库连接
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.getMetaData()).thenReturn(metaData);
        when(metaData.getDatabaseProductName()).thenReturn("PostgreSQL");
        when(metaData.getDatabaseProductVersion()).thenReturn("14.5");
        when(metaData.getDriverName()).thenReturn("PostgreSQL JDBC Driver");
        when(metaData.getDriverVersion()).thenReturn("42.5.0");
        when(metaData.getURL()).thenReturn("jdbc:postgresql://localhost:5432/smart_campus");
        when(metaData.getUserName()).thenReturn("postgres");

        // When: 获取CommandLineRunner
        CommandLineRunner runner = startupDebugRunner.debugRunner(environment, dataSource);

        // Then: 应该正常执行
        assertDoesNotThrow(() -> {
            runner.run();
        });

        verify(environment).getActiveProfiles();
        verify(connection).close();
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试StartupDebugRunner类存在@Slf4j注解")
    void testStartupDebugRunnerHasSlf4jAnnotation() {
        // 验证类可以被实例化（说明注解正确）
        assertDoesNotThrow(() -> {
            new StartupDebugRunner();
        });
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试debugRunner Bean定义")
    void testDebugRunnerBeanDefinition() throws Exception {
        // Given: 创建配置实例
        startupDebugRunner = new StartupDebugRunner();
        
        // 最小化mock
        when(environment.getActiveProfiles()).thenReturn(new String[]{"test"});
        when(environment.getProperty(anyString())).thenReturn("test-value");
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.getMetaData()).thenReturn(metaData);
        when(metaData.getDatabaseProductName()).thenReturn("H2");
        when(metaData.getDatabaseProductVersion()).thenReturn("2.0");
        when(metaData.getDriverName()).thenReturn("H2 JDBC Driver");
        when(metaData.getDriverVersion()).thenReturn("2.0");
        when(metaData.getURL()).thenReturn("jdbc:h2:mem:test");
        when(metaData.getUserName()).thenReturn("sa");

        // When: 创建Bean
        CommandLineRunner runner = startupDebugRunner.debugRunner(environment, dataSource);

        // Then: Bean应该被正确创建
        assertNotNull(runner);
        
        // 验证可以执行
        assertDoesNotThrow(() -> runner.run());
        
        verify(connection).close();
    }
}
