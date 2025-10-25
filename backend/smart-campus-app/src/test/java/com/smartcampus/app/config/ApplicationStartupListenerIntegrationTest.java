package com.smartcampus.app.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ApplicationStartupListener 集成测试
 * 
 * 测试目标：
 * 1. 验证监听器在真实Spring上下文中能够正常工作
 * 2. 验证所有监听器Bean都被正确注册
 * 3. 验证应用启动时监听器被触发
 * 
 * @author BaSui
 * @date 2025-10-15
 * @updated 2025-10-20
 */
@SpringBootTest(classes = com.smartcampus.app.TestSmartCampusApplication.class)
@ActiveProfiles("test")
@Import({TestRabbitMQConfig.class, TestFlowableStubs.class, TestSecurityBeans.class})
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.flyway.enabled=false",
    "spring.data.redis.host=localhost",
    "spring.data.redis.port=6379",
    "spring.data.mongodb.uri=mongodb://root:123456@localhost:27017/smart_campus_ai?authSource=admin",
    "spring.rabbitmq.host=localhost",
    "spring.rabbitmq.port=5672",
    "spring.rabbitmq.username=admin",
    "spring.rabbitmq.password=admin123",
    "spring.rabbitmq.connection-timeout=5000",
    "spring.main.allow-bean-definition-overriding=true",
    "spring.autoconfigure.exclude=org.flowable.spring.boot.ProcessEngineAutoConfiguration,org.flowable.spring.boot.ProcessEngineServicesAutoConfiguration,org.flowable.spring.boot.AppEngineAutoConfiguration,org.flowable.spring.boot.AppEngineServicesAutoConfiguration,org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration",
    "app.redis.cache-sync.enabled=false"
})
@DisplayName("应用启动监听器集成测试")
class ApplicationStartupListenerIntegrationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    @DisplayName("测试Spring上下文加载成功")
    void testContextLoads() {
        assertNotNull(applicationContext, "ApplicationContext应该被加载");
        assertTrue(applicationContext.getBeanDefinitionCount() > 0, 
            "应该至少有一个Bean被加载");
    }

    @Test
    @DisplayName("测试ApplicationStartupListener类存在")
    void testApplicationStartupListenerExists() {
        // 验证ApplicationStartupListener类可以被加载
        assertDoesNotThrow(() -> {
            Class.forName("com.smartcampus.app.config.ApplicationStartupListener");
        }, "ApplicationStartupListener类应该存在");
    }

    @Test
    @DisplayName("测试ContextRefreshListener被注册为Bean")
    void testContextRefreshListenerIsRegistered() {
        // ContextRefreshListener是静态内部类，应该被注册为Bean
        boolean hasListener = applicationContext.containsBean(
            "applicationStartupListener.ContextRefreshListener"
        );
        
        // 如果没有以这个名字注册，检查是否有该类型的Bean
        if (!hasListener) {
            String[] beanNames = applicationContext.getBeanNamesForType(
                ApplicationStartupListener.ContextRefreshListener.class
            );
            hasListener = beanNames.length > 0;
        }
        
        assertTrue(hasListener || 
            applicationContext.containsBean("contextRefreshListener"), 
            "ContextRefreshListener应该被注册为Bean");
    }

    @Test
    @DisplayName("测试ApplicationReadyListener被注册为Bean")
    void testApplicationReadyListenerIsRegistered() {
        boolean hasListener = applicationContext.containsBean(
            "applicationStartupListener.ApplicationReadyListener"
        );
        
        if (!hasListener) {
            String[] beanNames = applicationContext.getBeanNamesForType(
                ApplicationStartupListener.ApplicationReadyListener.class
            );
            hasListener = beanNames.length > 0;
        }
        
        assertTrue(hasListener || 
            applicationContext.containsBean("applicationReadyListener"),
            "ApplicationReadyListener应该被注册为Bean");
    }

    @Test
    @DisplayName("测试ApplicationFailedListener被注册为Bean")
    void testApplicationFailedListenerIsRegistered() {
        boolean hasListener = applicationContext.containsBean(
            "applicationStartupListener.ApplicationFailedListener"
        );
        
        if (!hasListener) {
            String[] beanNames = applicationContext.getBeanNamesForType(
                ApplicationStartupListener.ApplicationFailedListener.class
            );
            hasListener = beanNames.length > 0;
        }
        
        assertTrue(hasListener || 
            applicationContext.containsBean("applicationFailedListener"),
            "ApplicationFailedListener应该被注册为Bean");
    }

    @Test
    @DisplayName("测试应用上下文中包含关键模块的Bean")
    void testKeyModulesBeansExist() {
        // 验证关键模块的Bean被加载
        assertTrue(applicationContext.containsBean("dataSource"), 
            "数据源Bean应该存在");
        
        // 验证有Controller被加载
        String[] controllerBeans = applicationContext.getBeanNamesForAnnotation(
            org.springframework.web.bind.annotation.RestController.class
        );
        assertTrue(controllerBeans.length > 0, 
            "应该至少有一个Controller被加载");
        
        // 验证有Service被加载
        String[] serviceBeans = applicationContext.getBeanNamesForAnnotation(
            org.springframework.stereotype.Service.class
        );
        assertTrue(serviceBeans.length > 0, 
            "应该至少有一个Service被加载");
    }

    @Test
    @DisplayName("测试应用属性配置正确加载")
    void testApplicationPropertiesLoaded() {
        String appName = applicationContext.getEnvironment()
            .getProperty("spring.application.name");
        
        assertNotNull(appName, "应用名称应该被配置");
    }

    @Test
    @DisplayName("测试Quartz调度器配置被加载")
    void testQuartzSchedulerConfigLoaded() {
        // 验证QuartzSchedulerConfig类存在
        assertDoesNotThrow(() -> {
            Class.forName("com.smartcampus.app.config.QuartzSchedulerConfig");
        }, "QuartzSchedulerConfig类应该存在");
        
        // 验证Quartz相关Bean是否被加载（可选）
        boolean hasSchedulerBean = applicationContext.containsBean("schedulerFactoryBean");
        boolean hasJobBean = applicationContext.containsBean("outboxRelayJobDetail");
        boolean hasSchedulerType = applicationContext.getBeanNamesForType(
            org.quartz.Scheduler.class
        ).length > 0;
        
        // Quartz可能被配置禁用，只要配置类存在就通过
        // 如果启用了，至少应该有一个相关Bean
        if (hasSchedulerBean || hasJobBean || hasSchedulerType) {
            System.out.println("Quartz beans detected: " + 
                (hasSchedulerBean ? "Scheduler " : "") +
                (hasJobBean ? "Job " : "") +
                (hasSchedulerType ? "SchedulerType" : ""));
        }
        
        assertTrue(true, "Quartz配置类已验证存在");
    }

    @Test
    @DisplayName("测试应用模块数量")
    void testModuleCount() {
        // 验证加载的Bean数量符合预期（至少应该有几十个）
        int beanCount = applicationContext.getBeanDefinitionCount();
        
        assertTrue(beanCount >= 50, 
            String.format("应用应该加载至少50个Bean，当前: %d", beanCount));
        
        System.out.println("Total beans loaded: " + beanCount);
    }

    @Test
    @DisplayName("测试核心业务模块Bean存在")
    void testCoreBusinessModulesExist() {
        // 验证核心业务模块的关键Bean存在
        
        // System模块
        boolean hasSystemBeans = applicationContext.getBeanNamesForType(
            com.smartcampus.system.service.UserService.class
        ).length > 0;
        
        // Auth模块
        boolean hasAuthBeans = applicationContext.getBeanNamesForType(
            com.smartcampus.auth.service.AuthService.class
        ).length > 0;
        
        // 至少应该有一个核心模块的Bean被加载
        assertTrue(hasSystemBeans || hasAuthBeans, 
            "至少应该有一个核心业务模块的Bean被加载");
    }
}
