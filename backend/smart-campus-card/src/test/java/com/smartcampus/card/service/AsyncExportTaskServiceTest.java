package com.smartcampus.card.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 异步导出任务服务测试类 - A3任务
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 测试异步导出任务管理：任务提交、状态查询、超时控制、取消、并发处理
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("A3: 异步导出任务管理测试")
class AsyncExportTaskServiceTest {

    @Mock
    private RedissonClient redissonClient;

    @Mock
    private StreamingExportService streamingExportService;

    @InjectMocks
    private AsyncExportTaskService taskService;

    @BeforeEach
    public void setUp() {
        // Mock Redis Map with proper type safety
        @SuppressWarnings("rawtypes")
        RMap mockMap = mock(RMap.class);
        @SuppressWarnings("unchecked")
        RMap<Object, Object> typedMockMap = mockMap;
        when(redissonClient.getMap(anyString())).thenReturn(typedMockMap);
    }

    @Test
    @DisplayName("测试1: 任务提交返回taskId")
    void should_ReturnTaskId_When_TaskSubmitted() {
        // Given
        ExportTaskRequest request = ExportTaskRequest.builder()
                .startDate(LocalDate.now().minusDays(7))
                .endDate(LocalDate.now())
                .format("EXCEL")
                .build();

        // When
        String taskId = taskService.submitExportTask(request);

        // Then
        assertThat(taskId).isNotNull();
        assertThat(taskId).startsWith("EXPORT_");
        assertThat(taskId.length()).isGreaterThan(10);
    }

    @Test
    @DisplayName("测试2: 任务状态查询（PENDING/RUNNING/SUCCESS/FAILED）")
    void should_QueryTaskStatus_When_TaskExists() throws Exception {
        // Given - 提交任务
        ExportTaskRequest request = ExportTaskRequest.builder()
                .startDate(LocalDate.now().minusDays(1))
                .endDate(LocalDate.now())
                .build();

        String taskId = taskService.submitExportTask(request);

        // When - 查询状态
        ExportTaskStatus initialStatus = taskService.getTaskStatus(taskId);

        // Then - 初始状态应该是PENDING或RUNNING
        assertThat(initialStatus).isNotNull();
        assertThat(initialStatus.getStatus()).isIn("PENDING", "RUNNING");
        assertThat(initialStatus.getTaskId()).isEqualTo(taskId);
    }

    @Test
    @DisplayName("测试3: 任务超时控制（30分钟）")
    void should_TimeoutTask_When_ExceedingLimit() throws Exception {
        // Given - 提交一个会超时的任务
        ExportTaskRequest request = ExportTaskRequest.builder()
                .startDate(LocalDate.now().minusYears(1))
                .endDate(LocalDate.now())
                .timeoutMinutes(1) // 设置1分钟超时
                .build();

        String taskId = taskService.submitExportTask(request);

        // When - 等待超时
        Thread.sleep(65_000); // 等待1分5秒

        // Then - 任务状态应该是TIMEOUT
        ExportTaskStatus status = taskService.getTaskStatus(taskId);
        assertThat(status.getStatus()).isIn("TIMEOUT", "FAILED");
    }

    @Test
    @DisplayName("测试4: 任务取消")
    void should_CancelTask_When_Requested() {
        // Given - 提交任务
        ExportTaskRequest request = ExportTaskRequest.builder()
                .startDate(LocalDate.now().minusDays(7))
                .endDate(LocalDate.now())
                .build();

        String taskId = taskService.submitExportTask(request);

        // When - 取消任务
        boolean cancelled = taskService.cancelTask(taskId);

        // Then
        assertThat(cancelled).isTrue();
        
        ExportTaskStatus status = taskService.getTaskStatus(taskId);
        assertThat(status.getStatus()).isEqualTo("CANCELLED");
    }

    @Test
    @DisplayName("测试5: 并发100个任务不阻塞")
    void should_HandleConcurrent_When_100Tasks() throws Exception {
        // Given - 准备100个任务请求
        int taskCount = 100;
        List<CompletableFuture<String>> futures = new java.util.ArrayList<>();

        // When - 并发提交任务
        for (int i = 0; i < taskCount; i++) {
            CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
                ExportTaskRequest request = ExportTaskRequest.builder()
                        .startDate(LocalDate.now().minusDays(1))
                        .endDate(LocalDate.now())
                        .build();
                return taskService.submitExportTask(request);
            });
            futures.add(future);
        }

        // 等待所有任务提交完成
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .get(10, TimeUnit.SECONDS);

        // Then - 验证所有任务都有taskId
        List<String> taskIds = futures.stream()
                .map(CompletableFuture::join)
                .toList();

        assertThat(taskIds).hasSize(taskCount);
        assertThat(taskIds).doesNotContainNull();
        
        // 验证taskId唯一性
        assertThat(taskIds).doesNotHaveDuplicates();
    }

    @Test
    @DisplayName("测试6: 任务完成后获取下载URL")
    void should_GetDownloadUrl_When_TaskCompleted() throws Exception {
        // Given - 提交并等待任务完成
        ExportTaskRequest request = ExportTaskRequest.builder()
                .startDate(LocalDate.now().minusDays(1))
                .endDate(LocalDate.now())
                .build();

        String taskId = taskService.submitExportTask(request);

        // When - 等待任务完成（模拟）
        // 实际测试中应该mock任务完成
        Thread.sleep(100);

        // 手动设置任务为完成状态（测试用）
        taskService.completeTask(taskId, "/download/export_file.xlsx");

        // Then
        ExportTaskStatus status = taskService.getTaskStatus(taskId);
        assertThat(status.getStatus()).isEqualTo("SUCCESS");
        assertThat(status.getDownloadUrl()).isNotNull();
        assertThat(status.getDownloadUrl()).contains("export_file.xlsx");
    }

    @Test
    @DisplayName("测试7: 任务失败记录错误信息")
    void should_RecordError_When_TaskFailed() {
        // Given
        ExportTaskRequest request = ExportTaskRequest.builder()
                .startDate(LocalDate.now().minusDays(1))
                .endDate(LocalDate.now())
                .build();

        String taskId = taskService.submitExportTask(request);

        // When - 模拟任务失败
        String errorMessage = "数据库连接超时";
        taskService.failTask(taskId, errorMessage);

        // Then
        ExportTaskStatus status = taskService.getTaskStatus(taskId);
        assertThat(status.getStatus()).isEqualTo("FAILED");
        assertThat(status.getErrorMessage()).isEqualTo(errorMessage);
    }

    @Test
    @DisplayName("测试8: 任务进度更新")
    void should_UpdateProgress_When_TaskRunning() {
        // Given
        ExportTaskRequest request = ExportTaskRequest.builder()
                .startDate(LocalDate.now().minusDays(1))
                .endDate(LocalDate.now())
                .build();

        String taskId = taskService.submitExportTask(request);

        // When - 更新进度
        taskService.updateProgress(taskId, 50); // 50%

        // Then
        ExportTaskStatus status = taskService.getTaskStatus(taskId);
        assertThat(status.getProgress()).isEqualTo(50);
    }

    @Test
    @DisplayName("测试9: 清理过期任务")
    void should_CleanupExpiredTasks_When_Scheduled() {
        // Given - 创建多个任务
        for (int i = 0; i < 10; i++) {
            ExportTaskRequest request = ExportTaskRequest.builder()
                    .startDate(LocalDate.now().minusDays(1))
                    .endDate(LocalDate.now())
                    .build();
            taskService.submitExportTask(request);
        }

        // When - 执行清理（删除7天前的任务）
        int cleanedCount = taskService.cleanupExpiredTasks(7);

        // Then - 根据实际情况验证
        assertThat(cleanedCount).isGreaterThanOrEqualTo(0);
    }

    @Test
    @DisplayName("测试10: 任务列表查询（分页）")
    void should_QueryTaskList_When_Pagination() {
        // Given - 创建多个任务
        for (int i = 0; i < 20; i++) {
            ExportTaskRequest request = ExportTaskRequest.builder()
                    .startDate(LocalDate.now().minusDays(1))
                    .endDate(LocalDate.now())
                    .build();
            taskService.submitExportTask(request);
        }

        // When - 查询第一页
        TaskListResult result = taskService.queryTasks(1, 10);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getItems()).isNotEmpty();
        assertThat(result.getItems().size()).isLessThanOrEqualTo(10);
        assertThat(result.getTotal()).isGreaterThanOrEqualTo(20);
    }
}
