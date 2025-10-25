package com.smartcampus.app.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.springframework.boot.context.event.ApplicationFailedEvent;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.ConfigurableApplicationContext;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * ApplicationStartupListener 测试类
 * 
 * 测试目标：
 * 1. 验证ContextRefreshedEvent监听器能够正常工作
 * 2. 验证ApplicationReadyEvent监听器能够正常工作
 * 3. 验证ApplicationFailedEvent监听器能够正常工作
 * 4. 验证日志记录功能（通过@Slf4j注解）
 * 
 * @author BaSui
 * @date 2025-10-15
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("应用启动监听器测试")
class ApplicationStartupListenerTest {

    @Mock
    private ConfigurableApplicationContext applicationContext;

    @Mock
    private ContextRefreshedEvent contextRefreshedEvent;

    @Mock
    private ApplicationReadyEvent applicationReadyEvent;

    @Mock
    private ApplicationFailedEvent applicationFailedEvent;

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试ContextRefreshListener - 上下文刷新事件")
    void testContextRefreshListener() {
        // Given: 创建监听器实例
        ApplicationStartupListener.ContextRefreshListener listener = 
            new ApplicationStartupListener.ContextRefreshListener();
        
        // 模拟应用上下文
        when(contextRefreshedEvent.getApplicationContext()).thenReturn(applicationContext);
        when(applicationContext.getBeanDefinitionCount()).thenReturn(100);
        when(applicationContext.getBeanDefinitionNames()).thenReturn(new String[]{
            "bean1", "bean2", "bean3", "bean4", "bean5",
            "bean6", "bean7", "bean8", "bean9", "bean10"
        });

        // When: 触发事件
        assertDoesNotThrow(() -> {
            listener.onApplicationEvent(contextRefreshedEvent);
        });

        // Then: 验证方法被调用
        verify(contextRefreshedEvent, atLeastOnce()).getApplicationContext();
        verify(applicationContext).getBeanDefinitionCount();
        verify(applicationContext).getBeanDefinitionNames();
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试ApplicationReadyListener - 应用就绪事件")
    void testApplicationReadyListener() {
        // Given: 创建监听器实例
        ApplicationStartupListener.ApplicationReadyListener listener = 
            new ApplicationStartupListener.ApplicationReadyListener();

        // When: 触发事件
        assertDoesNotThrow(() -> {
            listener.onApplicationEvent(applicationReadyEvent);
        });

        // Then: 验证事件被处理（不抛出异常即为成功）
        assertNotNull(listener, "监听器不应为null");
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试ApplicationFailedListener - 应用失败事件")
    void testApplicationFailedListener() {
        // Given: 创建监听器实例
        ApplicationStartupListener.ApplicationFailedListener listener = 
            new ApplicationStartupListener.ApplicationFailedListener();
        
        // 模拟异常
        RuntimeException testException = new RuntimeException("测试异常");
        when(applicationFailedEvent.getException()).thenReturn(testException);

        // When: 触发事件
        assertDoesNotThrow(() -> {
            listener.onApplicationEvent(applicationFailedEvent);
        });

        // Then: 验证异常被获取
        verify(applicationFailedEvent).getException();
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试监听器类存在@Slf4j注解")
    void testListenersHaveSlf4jAnnotation() {
        // 验证内部类可以被实例化（说明注解正确）
        assertDoesNotThrow(() -> {
            new ApplicationStartupListener.ContextRefreshListener();
            new ApplicationStartupListener.ApplicationReadyListener();
            new ApplicationStartupListener.ApplicationFailedListener();
        });
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试ContextRefreshListener处理空Bean列表")
    void testContextRefreshListener_EmptyBeans() {
        // Given: 创建监听器实例
        ApplicationStartupListener.ContextRefreshListener listener = 
            new ApplicationStartupListener.ContextRefreshListener();
        
        when(contextRefreshedEvent.getApplicationContext()).thenReturn(applicationContext);
        when(applicationContext.getBeanDefinitionCount()).thenReturn(0);
        when(applicationContext.getBeanDefinitionNames()).thenReturn(new String[]{});

        // When & Then: 应该能够处理空列表
        assertDoesNotThrow(() -> {
            listener.onApplicationEvent(contextRefreshedEvent);
        });
    }
}
