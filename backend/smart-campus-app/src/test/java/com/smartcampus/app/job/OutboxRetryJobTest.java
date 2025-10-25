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
 * OutboxRetryJob 测试类
 * 
 * 测试目标：
 * 1. 验证Job能够正确执行重试逻辑
 * 2. 验证Job能够调用OutboxProcessor.retryFailed()方法
 * 3. 验证Job能够正确处理异常
 * 
 * @author BaSui
 * @date 2025-10-15
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Outbox补偿任务测试")
class OutboxRetryJobTest {

    @Mock
    private OutboxProcessor outboxProcessor;

    @Mock
    private JobExecutionContext context;

    private OutboxRetryJob job;

    @BeforeEach
   public void setUp() {
        job = new OutboxRetryJob(outboxProcessor);
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试重试任务正常执行")
    void testExecuteInternal_Success() throws JobExecutionException {
        // Given: 准备测试数据
        doNothing().when(outboxProcessor).retryFailed();

        // When: 执行任务
        job.executeInternal(context);

        // Then: 验证结果
        verify(outboxProcessor, times(1)).retryFailed();
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试重试任务执行时处理异常")
    void testExecuteInternal_WithException() {
        // Given: 模拟异常场景
        doThrow(new RuntimeException("重试失败"))
            .when(outboxProcessor).retryFailed();

        // When & Then: 执行任务应抛出异常
        assertThrows(RuntimeException.class, () -> {
            job.executeInternal(context);
        });

        verify(outboxProcessor, times(1)).retryFailed();
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试Job是否正确注入依赖")
    void testDependencyInjection() {
        assertNotNull(job, "Job实例不应为null");
        assertNotNull(outboxProcessor, "OutboxProcessor依赖不应为null");
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试重试任务可以被多次执行")
    void testExecuteInternal_MultipleTimes() throws JobExecutionException {
        // Given: 准备测试数据
        doNothing().when(outboxProcessor).retryFailed();

        // When: 多次执行任务
        job.executeInternal(context);
        job.executeInternal(context);

        // Then: 验证每次都调用了retryFailed方法
        verify(outboxProcessor, times(2)).retryFailed();
    }
}
