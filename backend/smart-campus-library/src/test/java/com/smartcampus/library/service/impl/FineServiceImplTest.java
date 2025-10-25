package com.smartcampus.library.service.impl;
import com.smartcampus.library.BaseTest;
import com.smartcampus.library.dto.FinePayDTO;
import com.smartcampus.library.entity.BorrowRecord;
import com.smartcampus.library.entity.Fine;
import com.smartcampus.library.mapper.BorrowRecordMapper;
import com.smartcampus.library.mapper.FineMapper;
import com.smartcampus.library.vo.CreditScoreVO;
import com.smartcampus.library.vo.FineStatisticsVO;
import com.smartcampus.library.vo.FineVO;
import com.smartcampus.library.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.redis.core.RedisTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 罚款服务测试类 - TDD驱动
 *
 * @author BaSui
 * @date 2025-01-03
 */
@DisplayName("罚款服务TDD测试套件")
class FineServiceImplTest extends BaseTest {

    @InjectMocks
    private FineServiceImpl fineService;

    @Mock
    private FineMapper fineMapper;

    @Mock
    private BorrowRecordMapper borrowRecordMapper;

    @Mock
    private NotificationService notificationService;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private org.springframework.data.redis.core.ValueOperations<String, Object> valueOperations;

    private Fine testFine;
    private FineVO testFineVO;
    private BorrowRecord testBorrowRecord;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // Mock Redis操作 (使用lenient模式，因为不是所有测试都使用Redis)
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        
        // 初始化测试数据
        testFine = new Fine();
        testFine.setId(1L);
        testFine.setUserId(100L);
        testFine.setBorrowId(200L);
        testFine.setAmount(new BigDecimal("5.00"));
        testFine.setReason("图书逾期归还");
        testFine.setStatus(0); // 未缴纳
        testFine.setCreateTime(LocalDateTime.now());
        testFine.setDueDate(LocalDate.now().plusDays(7));

        testFineVO = new FineVO();
        testFineVO.setId(1L);
        testFineVO.setUserId(100L);
        testFineVO.setAmount(new BigDecimal("5.00"));
        testFineVO.setReason("图书逾期归还");
        testFineVO.setStatus(0);

        testBorrowRecord = new BorrowRecord();
        testBorrowRecord.setId(200L);
        testBorrowRecord.setUserId(100L);
        testBorrowRecord.setBookId(300L);
        testBorrowRecord.setDueDate(LocalDate.now().minusDays(5));
        testBorrowRecord.setReturnDate(LocalDate.now());
    }

    @Test
    @DisplayName("1. 罚款计算规则测试 - 逾期天数 * 罚款单价")
    void should_CalculateFine_When_BookIsOverdue_Then_ReturnCorrectAmount() {
        // Given
        Long borrowId = 200L;
        Integer overdueDays = 5;
        BigDecimal dailyFineRate = new BigDecimal("1.00");
        BigDecimal expectedFine = new BigDecimal("5.00");

        when(borrowRecordMapper.selectById(borrowId)).thenReturn(testBorrowRecord);

        // When
        BigDecimal actualFine = fineService.calculateFineAmount(borrowId, overdueDays, dailyFineRate);

        // Then
        assertNotNull(actualFine);
        assertEquals(expectedFine, actualFine);
        verify(borrowRecordMapper, times(1)).selectById(borrowId);
    }

    @Test
    @DisplayName("2. 罚款上限验证 - 最大罚款金额限制")
    void should_ApplyMaximumLimit_When_FineExceedsLimit_Then_ReturnMaxAmount() {
        // Given
        Long borrowId = 200L;
        Integer overdueDays = 100;
        BigDecimal dailyFineRate = new BigDecimal("1.00");
        BigDecimal maxFineLimit = new BigDecimal("50.00");
        
        when(borrowRecordMapper.selectById(borrowId)).thenReturn(testBorrowRecord);

        // When
        BigDecimal actualFine = fineService.calculateFineAmountWithLimit(
            borrowId, overdueDays, dailyFineRate, maxFineLimit
        );

        // Then
        assertNotNull(actualFine);
        assertEquals(maxFineLimit, actualFine);
        assertTrue(actualFine.compareTo(maxFineLimit) <= 0);
    }

    @Test
    @DisplayName("3. 并发罚款处理测试 - 防止重复罚款")
    void should_PreventDuplicate_When_ConcurrentFineCreation_Then_CreateOnlyOnce() throws InterruptedException {
        // Given
        Long borrowId = 200L;
        int threadCount = 10;
        CountDownLatch latch = new CountDownLatch(threadCount);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        when(borrowRecordMapper.selectById(borrowId)).thenReturn(testBorrowRecord);
        when(fineMapper.selectByBorrowId(borrowId)).thenReturn(null).thenReturn(testFine);

        // When
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    fineService.createFineWithIdempotency(borrowId);
                } catch (Exception e) {
                    // 预期会有并发冲突
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await();
        executor.shutdown();

        // Then
        verify(fineMapper, atMost(1)).insert(any(Fine.class));
    }

    @Test
    @DisplayName("4. 罚款减免流程测试")
    void should_ReduceFine_When_ValidReason_Then_UpdateAmount() {
        // Given
        Long fineId = 1L;
        BigDecimal originalAmount = new BigDecimal("10.00");
        BigDecimal reduceAmount = new BigDecimal("3.00");
        String reason = "首次违规，申请减免";
        
        testFine.setAmount(originalAmount);
        when(fineMapper.selectById(fineId)).thenReturn(testFine);

        // When
        fineService.reduceFine(fineId, reduceAmount.doubleValue(), reason);

        // Then
        ArgumentCaptor<Fine> fineCaptor = ArgumentCaptor.forClass(Fine.class);
        verify(fineMapper).updateById(fineCaptor.capture());
        
        Fine updatedFine = fineCaptor.getValue();
        assertEquals(new BigDecimal("7.00"), updatedFine.getAmount());
        assertNotNull(updatedFine.getReductionReason());
        assertEquals(reason, updatedFine.getReductionReason());
    }

    @Test
    @DisplayName("5. 批量罚款生成测试")
    void should_CreateMultipleFines_When_BatchProcess_Then_AllCreated() {
        // Given
        List<FineVO> fineList = Arrays.asList(
            createTestFineVO(1L, 100L, "5.00"),
            createTestFineVO(2L, 101L, "10.00"),
            createTestFineVO(3L, 102L, "15.00")
        );

        when(fineMapper.insert(any(Fine.class))).thenReturn(1);

        // When
        Map<String, Object> result = fineService.batchCreateFines(fineList);

        // Then
        assertNotNull(result);
        assertEquals(3, result.get("totalCount"));
        assertEquals(3, result.get("successCount"));
        assertEquals(0, result.get("failCount"));
        verify(fineMapper, times(3)).insert(any(Fine.class));
    }

    @Test
    @DisplayName("6. 罚款支付测试 - 支付成功更新状态")
    void should_UpdateStatus_When_PaymentSuccess_Then_StatusChanged() {
        // Given
        Long fineId = 1L;
        FinePayDTO payDTO = new FinePayDTO();
        payDTO.setPaymentMethod("ONLINE");
        payDTO.setTransactionId("TXN123456");
        
        when(fineMapper.selectById(fineId)).thenReturn(testFine);

        // When
        Map<String, Object> result = fineService.payFine(fineId, payDTO);

        // Then
        assertNotNull(result);
        assertEquals("SUCCESS", result.get("status"));
        
        ArgumentCaptor<Fine> fineCaptor = ArgumentCaptor.forClass(Fine.class);
        verify(fineMapper).updateById(fineCaptor.capture());
        
        Fine paidFine = fineCaptor.getValue();
        assertEquals(1, paidFine.getStatus()); // 1表示已缴纳
        assertNotNull(paidFine.getPayTime());
    }

    @Test
    @DisplayName("7. 罚款通知机制测试")
    void should_SendNotification_When_FineCreated_Then_MessageSent() {
        // Given
        Long userId = 100L;
        Integer overdueDays = 5;
        
        List<Fine> unpaidFines = Arrays.asList(testFine);
        when(fineMapper.selectUnpaidByUserId(userId)).thenReturn(unpaidFines);
        when(notificationService.send(any())).thenReturn(true);

        // When
        int sentCount = fineService.sendReminders(userId, overdueDays);

        // Then
        assertEquals(1, sentCount);
        verify(notificationService, times(1)).send(any());
    }

    @Test
    @DisplayName("8. 罚款统计测试")
    void should_CalculateStatistics_When_QueryPeriod_Then_ReturnStats() {
        // Given
        String startDate = "2025-01-01";
        String endDate = "2025-10-31";
        Long userId = 100L;
        
        FineStatisticsVO expectedStats = new FineStatisticsVO();
        expectedStats.setTotalAmount(new BigDecimal("50.00"));
        expectedStats.setPaidAmount(new BigDecimal("30.00"));
        expectedStats.setUnpaidAmount(new BigDecimal("20.00"));
        expectedStats.setTotalCount(10);
        
        when(fineMapper.selectStatistics(startDate, endDate, userId)).thenReturn(expectedStats);

        // When
        FineStatisticsVO actualStats = fineService.getStatistics(startDate, endDate, userId);

        // Then
        assertNotNull(actualStats);
        assertEquals(expectedStats.getTotalAmount(), actualStats.getTotalAmount());
        assertEquals(expectedStats.getTotalCount(), actualStats.getTotalCount());
    }

    @Test
    @DisplayName("9. 信用积分计算测试")
    void should_CalculateCreditScore_When_UserHasFines_Then_ReturnScore() {
        // Given
        Long userId = 100L;
        
        // When
        CreditScoreVO creditScore = fineService.getCreditScore(userId);

        // Then
        assertNotNull(creditScore);
        assertTrue(creditScore.getScore() >= 0 && creditScore.getScore() <= 100);
        assertNotNull(creditScore.getLevel());
    }

    @Test
    @DisplayName("10. 罚款缓存测试")
    void should_UseCache_When_FrequentQuery_Then_ReturnFromCache() {
        // Given
        Long fineId = 1L;
        String cacheKey = "fine:detail:" + fineId;
        
        when(valueOperations.get(cacheKey)).thenReturn(testFineVO);

        // When
        FineVO cachedFine = fineService.getFineById(fineId);

        // Then
        assertNotNull(cachedFine);
        assertEquals(testFineVO.getId(), cachedFine.getId());
        verify(fineMapper, never()).selectById(fineId); // 不应该查询数据库
    }

    // 辅助方法
    private FineVO createTestFineVO(Long id, Long userId, String amount) {
        FineVO vo = new FineVO();
        vo.setId(id);
        vo.setUserId(userId);
        vo.setAmount(new BigDecimal(amount));
        vo.setReason("图书逾期");
        vo.setStatus(0);
        return vo;
    }
}
