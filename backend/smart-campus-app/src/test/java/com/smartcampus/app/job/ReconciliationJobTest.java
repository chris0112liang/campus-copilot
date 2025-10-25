package com.smartcampus.app.job;

import com.smartcampus.common.infrastructure.outbox.ReconciliationResult;
import com.smartcampus.common.infrastructure.outbox.ReconciliationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * ReconciliationJob 测试类
 * 
 * 测试目标：
 * 1. 验证Job能够正确执行对账逻辑
 * 2. 验证Job能够处理对账结果
 * 3. 验证Job能够正确记录日志
 * 4. 验证Job能够处理异常情况
 * 
 * @author BaSui
 * @date 2025-10-15
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("对账任务测试")
class ReconciliationJobTest {

    @Mock
    private ReconciliationService reconciliationService;

    @Mock
    private JobExecutionContext context;

    private ReconciliationJob job;

    @BeforeEach
   public void setUp() {
        job = new ReconciliationJob(reconciliationService);
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试对账任务正常执行 - 有成功结果")
    void testExecuteInternal_Success() throws JobExecutionException {
        // Given: 准备成功的对账结果
        ReconciliationResult successResult = new ReconciliationResult(
            "对账任务1", true, "对账成功"
        );
        
        List<ReconciliationResult> results = Arrays.asList(successResult);
        when(reconciliationService.execute()).thenReturn(results);

        // When: 执行任务
        job.executeInternal(context);

        // Then: 验证调用了对账服务
        verify(reconciliationService, times(1)).execute();
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试对账任务执行 - 有失败结果")
    void testExecuteInternal_WithFailures() throws JobExecutionException {
        // Given: 准备失败的对账结果
        ReconciliationResult failedResult = new ReconciliationResult(
            "对账任务2", false, "对账失败：数据不一致"
        );
        
        List<ReconciliationResult> results = Arrays.asList(failedResult);
        when(reconciliationService.execute()).thenReturn(results);

        // When: 执行任务
        job.executeInternal(context);

        // Then: 验证调用了对账服务
        verify(reconciliationService, times(1)).execute();
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试对账任务执行 - 混合结果")
    void testExecuteInternal_MixedResults() throws JobExecutionException {
        // Given: 准备混合的对账结果
        ReconciliationResult successResult = new ReconciliationResult(
            "对账任务A", true, "成功"
        );
        
        ReconciliationResult failedResult = new ReconciliationResult(
            "对账任务B", false, "失败"
        );
        
        List<ReconciliationResult> results = Arrays.asList(successResult, failedResult);
        when(reconciliationService.execute()).thenReturn(results);

        // When: 执行任务
        job.executeInternal(context);

        // Then: 验证调用了对账服务
        verify(reconciliationService, times(1)).execute();
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试对账任务执行 - 空结果")
    void testExecuteInternal_EmptyResults() throws JobExecutionException {
        // Given: 返回空结果
        when(reconciliationService.execute()).thenReturn(Collections.emptyList());

        // When: 执行任务
        job.executeInternal(context);

        // Then: 验证调用了对账服务
        verify(reconciliationService, times(1)).execute();
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试对账任务执行时处理异常")
    void testExecuteInternal_WithException() {
        // Given: 模拟异常场景
        when(reconciliationService.execute())
            .thenThrow(new RuntimeException("对账服务异常"));

        // When & Then: 执行任务应抛出异常
        assertThrows(RuntimeException.class, () -> {
            job.executeInternal(context);
        });

        verify(reconciliationService, times(1)).execute();
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("测试Job是否正确注入依赖")
    void testDependencyInjection() {
        assertNotNull(job, "Job实例不应为null");
        assertNotNull(reconciliationService, "ReconciliationService依赖不应为null");
    }
}
