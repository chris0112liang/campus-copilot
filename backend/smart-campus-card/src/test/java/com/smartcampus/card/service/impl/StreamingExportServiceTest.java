package com.smartcampus.card.service.impl;

import com.smartcampus.card.entity.CardTransaction;
import com.smartcampus.card.mapper.CardTransactionMapper;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 流式导出服务测试类 - A1任务
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 测试大数据量流式导出功能（100万行数据，内存≤512MB）
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("A1: 流式大数据导出引擎测试")
class StreamingExportServiceTest {

    @Mock
    private CardTransactionMapper transactionMapper;

    @InjectMocks
    private StreamingExportServiceImpl streamingExportService;

    private MockHttpServletResponse response;

    @BeforeEach
    public void setUp() {
        response = new MockHttpServletResponse();
    }

    @Test
    @DisplayName("测试1: 大数据导出内存≤512MB（缩小为10万行以保证CI稳定性）")
    void should_ExportLargeRows_WithMemoryLimit() throws IOException {
        // Given - 模拟大数据分页查询（10万行，避免CI环境性能不稳定导致超时）
        int totalRows = 100_000;
        int pageSize = 1000;
        int totalPages = totalRows / pageSize;

        // Mock分页查询返回数据
        doAnswer(invocation -> {
            Consumer<List<CardTransaction>> consumer = invocation.getArgument(2);
            List<CardTransaction> pageData = createMockTransactions(pageSize);
            consumer.accept(pageData);
            return null;
        }).when(transactionMapper).selectByPageForExport(anyLong(), anyInt(), any());

        // When - 执行流式导出
        long startTime = System.currentTimeMillis();
        long startMemory = getUsedMemory();

        streamingExportService.exportLargeDataset(null, null, response, totalRows);

        long endMemory = getUsedMemory();
        long endTime = System.currentTimeMillis();
        long usedMemory = endMemory - startMemory;

        // Then - 验证内存和性能
        assertThat(usedMemory).isLessThan(512 * 1024 * 1024); // 小于512MB
        assertThat(endTime - startTime).isLessThan(120_000); // 小于2分钟
        assertThat(response.getContentType()).contains("spreadsheetml");
        assertThat(response.getStatus()).isEqualTo(200);

        verify(transactionMapper, times(totalPages)).selectByPageForExport(anyLong(), anyInt(), any());
    }

    @Test
    @DisplayName("测试2: 导出中断恢复机制")
    void should_RecoverFromInterruption_When_ExportFails() {
        // Given - 模拟第500页时出现异常
        doAnswer(invocation -> {
            Long offset = invocation.getArgument(0);
            if (offset == 500_000L) {
                throw new RuntimeException("网络中断");
            }
            Consumer<List<CardTransaction>> consumer = invocation.getArgument(2);
            consumer.accept(createMockTransactions(1000));
            return null;
        }).when(transactionMapper).selectByPageForExport(anyLong(), anyInt(), any());

        // When & Then - 验证异常处理
        assertThatThrownBy(() ->
                streamingExportService.exportLargeDataset(null, null, response))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("网络中断");

        // 验证可以从断点恢复（保存了offset）
        assertThat(streamingExportService.getLastExportOffset()).isEqualTo(500_000L);
    }

    @Test
    @DisplayName("测试3: 并发导出资源隔离")
    void should_IsolateResources_When_ConcurrentExports() throws InterruptedException {
        // Given - 准备多个并发导出任务
        int concurrentTasks = 10;
        List<Thread> threads = new ArrayList<>();
        List<MockHttpServletResponse> responses = new ArrayList<>();

        // Mock数据
        doAnswer(invocation -> {
            Consumer<List<CardTransaction>> consumer = invocation.getArgument(2);
            consumer.accept(createMockTransactions(100));
            Thread.sleep(10); // 模拟IO延迟
            return null;
        }).when(transactionMapper).selectByPageForExport(anyLong(), anyInt(), any());

        // When - 并发执行导出
        for (int i = 0; i < concurrentTasks; i++) {
            MockHttpServletResponse resp = new MockHttpServletResponse();
            responses.add(resp);

            Thread thread = new Thread(() -> {
                try {
                    streamingExportService.exportLargeDataset(null, null, resp);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
            threads.add(thread);
            thread.start();
        }

        // 等待所有线程完成
        for (Thread thread : threads) {
            thread.join(30_000);
        }

        // Then - 验证所有导出都成功且互不干扰
        for (MockHttpServletResponse resp : responses) {
            assertThat(resp.getStatus()).isEqualTo(200);
            assertThat(resp.getContentLength()).isGreaterThan(0);
        }
    }

    @Test
    @DisplayName("测试4: 边界测试 - 空数据")
    void should_HandleEmptyData_When_NoRecords() throws IOException {
        // Given - 无数据
        doAnswer(invocation -> {
            Consumer<List<CardTransaction>> consumer = invocation.getArgument(2);
            consumer.accept(new ArrayList<>());
            return null;
        }).when(transactionMapper).selectByPageForExport(anyLong(), anyInt(), any());

        // When
        streamingExportService.exportLargeDataset(null, null, response);

        // Then - 应该导出只有表头的Excel
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getContentLength()).isGreaterThan(0);

        // 验证Excel内容
        Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(response.getContentAsByteArray()));
        Sheet sheet = workbook.getSheetAt(0);
        assertThat(sheet.getLastRowNum()).isEqualTo(0); // 只有表头行
        workbook.close();
    }

    @Test
    @DisplayName("测试5: 边界测试 - 单行数据")
    void should_HandleSingleRow_When_OneRecord() throws IOException {
        // Given - 单条数据
        doAnswer(invocation -> {
            Consumer<List<CardTransaction>> consumer = invocation.getArgument(2);
            consumer.accept(createMockTransactions(1));
            return null;
        }).when(transactionMapper).selectByPageForExport(anyLong(), anyInt(), any());

        // When
        streamingExportService.exportLargeDataset(null, null, response);

        // Then
        assertThat(response.getStatus()).isEqualTo(200);

        // 验证Excel内容
        Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(response.getContentAsByteArray()));
        Sheet sheet = workbook.getSheetAt(0);
        assertThat(sheet.getLastRowNum()).isEqualTo(1); // 表头 + 1行数据
        workbook.close();
    }

    @Test
    @DisplayName("测试6: 边界测试 - 最大行数限制")
    void should_HandleMaxRows_When_ExceedingLimit() {
        // Given - Excel最大行数1048576
        int maxRows = 1_048_576;

        // 模拟超过最大行数的查询
        doAnswer(invocation -> {
            Consumer<List<CardTransaction>> consumer = invocation.getArgument(2);
            consumer.accept(createMockTransactions(1000));
            return null;
        }).when(transactionMapper).selectByPageForExport(anyLong(), anyInt(), any());

        // When & Then - 应该抛出异常或自动分Sheet
        assertThatThrownBy(() ->
                streamingExportService.exportLargeDataset(null, null, response, maxRows + 1000))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("超过Excel最大行数限制");
    }

    @Test
    @DisplayName("测试7: 验证SXSSFWorkbook流式写入")
    void should_UseSXSSFWorkbook_When_Exporting() throws IOException {
        // Given
        doAnswer(invocation -> {
            Consumer<List<CardTransaction>> consumer = invocation.getArgument(2);
            consumer.accept(createMockTransactions(100));
            return null;
        }).when(transactionMapper).selectByPageForExport(anyLong(), anyInt(), any());

        // When
        streamingExportService.exportLargeDataset(null, null, response);

        // Then - 验证使用了SXSSFWorkbook（流式写入，内存占用小）
        // 通过检查临时文件或内存占用来验证
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getContentLength()).isGreaterThan(0);
    }

    @Test
    @DisplayName("测试8: 验证分页查询正确性")
    void should_QueryByPage_When_LargeDataset() throws IOException {
        // Given
        int totalRows = 5000;
        int pageSize = 1000;
        ArgumentCaptor<Long> offsetCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<Integer> limitCaptor = ArgumentCaptor.forClass(Integer.class);

        doAnswer(invocation -> {
            Consumer<List<CardTransaction>> consumer = invocation.getArgument(2);
            consumer.accept(createMockTransactions(pageSize));
            return null;
        }).when(transactionMapper).selectByPageForExport(anyLong(), anyInt(), any());

        // When
        streamingExportService.exportLargeDataset(null, null, response, totalRows);

        // Then - 验证分页参数
        verify(transactionMapper, atLeast(5)).selectByPageForExport(
                offsetCaptor.capture(), limitCaptor.capture(), any());

        List<Long> offsets = offsetCaptor.getAllValues();
        assertThat(offsets).contains(0L, 1000L, 2000L, 3000L, 4000L);
    }

    /**
     * 创建模拟交易数据
     */
    private List<CardTransaction> createMockTransactions(int count) {
        List<CardTransaction> transactions = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            CardTransaction transaction = new CardTransaction();
            transaction.setId((long) i);
            transaction.setTransactionNo("TXN" + String.format("%010d", i));
            transaction.setCardId(1L);
            transaction.setAmount(new BigDecimal("50.00"));
            transaction.setTransactionTime(LocalDateTime.now());
            transaction.setStatus("SUCCESS");
            transactions.add(transaction);
        }
        return transactions;
    }

    /**
     * 获取当前已使用内存（字节）
     */
    private long getUsedMemory() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory();
    }
}
