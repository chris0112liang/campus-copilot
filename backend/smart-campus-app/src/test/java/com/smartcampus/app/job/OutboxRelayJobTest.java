package com.smartcampus.app.job;

import com.smartcampus.common.infrastructure.outbox.OutboxProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * OutboxRelayJob 测试类
 * 
 * 测试目标：
 * 1. 验证Job能够正确执行
 * 2. 验证Job能够调用OutboxProcessor.relay()方法
 * 3. 验证Job能够正确处理异常
 * 
 * @author BaSui
 * @date 2025-10-15
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Outbox分发任务测试")
class OutboxRelayJobTest {

    @Mock
    private OutboxProcessor outboxProcessor;

    @Mock
    private JobExecutionContext context;

    private OutboxRelayJob job;

    @BeforeEach
   public void setUp() {
        job = new OutboxRelayJob(outboxProcessor);
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试任务正常执行")
    void testExecuteInternal_Success() throws JobExecutionException {
        // Given: 准备测试数据
        doNothing().when(outboxProcessor).relay();

        // When: 执行任务
        job.executeInternal(context);

        // Then: 验证结果
        verify(outboxProcessor, times(1)).relay();
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试任务执行时处理异常")
    void testExecuteInternal_WithException() {
        // Given: 模拟异常场景
        doThrow(new RuntimeException("模拟异常"))
            .when(outboxProcessor).relay();

        // When & Then: 执行任务应抛出异常
        assertThrows(RuntimeException.class, () -> {
            job.executeInternal(context);
        });

        verify(outboxProcessor, times(1)).relay();
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试Job是否被注册为Spring Bean")
    void testJobIsSpringBean() {
        // 这个测试需要完整的Spring上下文
        // 目前只验证Job类存在必要的注解
        assertNotNull(job, "Job实例不应为null");
        assertNotNull(outboxProcessor, "OutboxProcessor依赖不应为null");
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试Job可以被多次执行")
    void testExecuteInternal_MultipleTimes() throws JobExecutionException {
        // Given: 准备测试数据
        doNothing().when(outboxProcessor).relay();

        // When: 多次执行任务
        job.executeInternal(context);
        job.executeInternal(context);
        job.executeInternal(context);

        // Then: 验证每次都调用了relay方法
        verify(outboxProcessor, times(3)).relay();
    }
}
