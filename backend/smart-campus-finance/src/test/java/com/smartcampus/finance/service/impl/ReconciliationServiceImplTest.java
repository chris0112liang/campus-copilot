package com.smartcampus.finance.service.impl;

import com.smartcampus.finance.entity.PaymentRecord;
import com.smartcampus.finance.entity.Reconciliation;
import com.smartcampus.finance.integration.BankReconciliationService;
import com.smartcampus.finance.mapper.PaymentRecordMapper;
import com.smartcampus.finance.mapper.ReconciliationMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 对账服务测试 - TDD实践
 *
 * @author BaSui
 * @date 2025-10-23
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("对账服务测试")
class ReconciliationServiceImplTest {

    @Mock
    private ReconciliationMapper reconciliationMapper;

    @Mock
    private PaymentRecordMapper paymentRecordMapper;

    @Mock
    private BankReconciliationService bankReconciliationService;

    @InjectMocks
    private ReconciliationServiceImpl reconciliationService;

    private LocalDate testDate;
    private List<PaymentRecord> mockPayments;

    @BeforeEach
    void setUp() {
        testDate = LocalDate.of(2025, 10, 23);
        
        // 准备模拟缴费数据
        PaymentRecord payment1 = new PaymentRecord();
        payment1.setId(1L);
        payment1.setPaymentAmount(new BigDecimal("5000.00"));
        payment1.setPaymentDate(testDate.atStartOfDay());
        
        PaymentRecord payment2 = new PaymentRecord();
        payment2.setId(2L);
        payment2.setPaymentAmount(new BigDecimal("3000.00"));
        payment2.setPaymentDate(testDate.atStartOfDay());
        
        PaymentRecord payment3 = new PaymentRecord();
        payment3.setId(3L);
        payment3.setPaymentAmount(new BigDecimal("2000.00"));
        payment3.setPaymentDate(testDate.atStartOfDay());
        
        mockPayments = Arrays.asList(payment1, payment2, payment3);
    }

    @Test
    @DisplayName("执行银行对账-金额完全匹配-已平账")
    void testExecuteReconciliation_BankType_ExactMatch() {
        // Given
        when(paymentRecordMapper.selectList(any())).thenReturn(mockPayments);
        when(bankReconciliationService.getBankAmount(testDate, 1)).thenReturn(null); // Mock模式返回null，表示使用系统金额
        when(reconciliationMapper.insert(any(Reconciliation.class))).thenReturn(1);
        
        // When
        Reconciliation result = reconciliationService.executeReconciliation(testDate, 1);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getBatchNo()).startsWith("RECON20251023");
        assertThat(result.getReconciliationDate()).isEqualTo(testDate);
        assertThat(result.getReconciliationType()).isEqualTo(1);
        assertThat(result.getSystemAmount()).isEqualByComparingTo("10000.00"); // 5000+3000+2000
        assertThat(result.getRecordCount()).isEqualTo(3);
        assertThat(result.getStatus()).isEqualTo(2); // 2-已平账
        
        verify(paymentRecordMapper, times(1)).selectList(any());
        verify(reconciliationMapper, times(1)).insert(any(Reconciliation.class));
    }

    @Test
    @DisplayName("执行银行对账-有差异-状态为有差异")
    void testExecuteReconciliation_BankType_HasDifference() {
        // Given
        when(paymentRecordMapper.selectList(any())).thenReturn(mockPayments);
        // ✅ Mock银行返回的金额与系统金额有差异
        when(bankReconciliationService.getBankAmount(testDate, 1)).thenReturn(new BigDecimal("9900.00")); // 差100元
        when(reconciliationMapper.insert(any(Reconciliation.class))).thenReturn(1);
        
        // When
        Reconciliation result = reconciliationService.executeReconciliation(testDate, 1);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getSystemAmount()).isEqualByComparingTo("10000.00");
        assertThat(result.getExternalAmount()).isEqualByComparingTo("9900.00");
        assertThat(result.getDifferenceAmount()).isEqualByComparingTo("100.00"); // 10000 - 9900
        assertThat(result.getStatus()).isEqualTo(3); // 3-有差异
        assertThat(result.getDifferenceCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("执行第三方支付对账-微信支付")
    void testExecuteReconciliation_WechatType_Success() {
        // Given
        when(paymentRecordMapper.selectList(any())).thenReturn(mockPayments);
        when(bankReconciliationService.getBankAmount(testDate, 2)).thenReturn(null); // Mock模式
        when(reconciliationMapper.insert(any(Reconciliation.class))).thenReturn(1);
        
        // When
        Reconciliation result = reconciliationService.executeReconciliation(testDate, 2);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getReconciliationType()).isEqualTo(2); // 2-第三方支付
        assertThat(result.getSystemAmount()).isEqualByComparingTo("10000.00");
        assertThat(result.getRecordCount()).isEqualTo(3);
    }

    @Test
    @DisplayName("执行对账-无缴费记录-金额为零")
    void testExecuteReconciliation_NoPayments_ZeroAmount() {
        // Given
        when(paymentRecordMapper.selectList(any())).thenReturn(Arrays.asList());
        when(bankReconciliationService.getBankAmount(testDate, 1)).thenReturn(null); // Mock模式
        when(reconciliationMapper.insert(any(Reconciliation.class))).thenReturn(1);
        
        // When
        Reconciliation result = reconciliationService.executeReconciliation(testDate, 1);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getSystemAmount()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getExternalAmount()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getDifferenceAmount()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getRecordCount()).isEqualTo(0);
        assertThat(result.getStatus()).isEqualTo(2); // 已平账（都是0）
    }

    @Test
    @DisplayName("查询对账记录-按日期范围")
    void testGetReconciliationList_ByDateRange() {
        // Given
        LocalDate startDate = LocalDate.of(2025, 10, 1);
        LocalDate endDate = LocalDate.of(2025, 10, 31);
        
        Reconciliation recon1 = new Reconciliation();
        recon1.setId(1L);
        recon1.setReconciliationDate(LocalDate.of(2025, 10, 15));
        
        Reconciliation recon2 = new Reconciliation();
        recon2.setId(2L);
        recon2.setReconciliationDate(LocalDate.of(2025, 10, 20));
        
        when(reconciliationMapper.selectList(any())).thenReturn(Arrays.asList(recon1, recon2));
        
        // When
        List<Reconciliation> results = reconciliationService.getReconciliationList(startDate, endDate, null);
        
        // Then
        assertThat(results).hasSize(2);
        assertThat(results.get(0).getReconciliationDate()).isAfter(startDate.minusDays(1));
        assertThat(results.get(1).getReconciliationDate()).isBefore(endDate.plusDays(1));
    }

    @Test
    @DisplayName("查询对账记录-按类型过滤")
    void testGetReconciliationList_ByType() {
        // Given
        Reconciliation recon = new Reconciliation();
        recon.setId(1L);
        recon.setReconciliationType(1); // 银行流水
        
        when(reconciliationMapper.selectList(any())).thenReturn(Arrays.asList(recon));
        
        // When
        List<Reconciliation> results = reconciliationService.getReconciliationList(null, null, 1);
        
        // Then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getReconciliationType()).isEqualTo(1);
    }

    @Test
    @DisplayName("检查是否有差异-有差异返回true")
    void testHasDifference_WithDifference_ReturnsTrue() {
        // Given
        Reconciliation recon = new Reconciliation();
        recon.setId(1L);
        recon.setDifferenceAmount(new BigDecimal("100.00")); // 有差异
        
        when(reconciliationMapper.selectById(1L)).thenReturn(recon);
        
        // When
        boolean result = reconciliationService.hasDifference(1L);
        
        // Then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("检查是否有差异-无差异返回false")
    void testHasDifference_NoDifference_ReturnsFalse() {
        // Given
        Reconciliation recon = new Reconciliation();
        recon.setId(1L);
        recon.setDifferenceAmount(BigDecimal.ZERO); // 无差异
        
        when(reconciliationMapper.selectById(1L)).thenReturn(recon);
        
        // When
        boolean result = reconciliationService.hasDifference(1L);
        
        // Then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("检查是否有差异-记录不存在返回false")
    void testHasDifference_NotFound_ReturnsFalse() {
        // Given
        when(reconciliationMapper.selectById(999L)).thenReturn(null);
        
        // When
        boolean result = reconciliationService.hasDifference(999L);
        
        // Then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("批次号生成-格式正确")
    void testBatchNoGeneration_CorrectFormat() {
        // Given
        when(paymentRecordMapper.selectList(any())).thenReturn(mockPayments);
        when(bankReconciliationService.getBankAmount(testDate, 1)).thenReturn(null); // Mock模式
        when(reconciliationMapper.insert(any(Reconciliation.class))).thenReturn(1);
        
        // When
        Reconciliation result = reconciliationService.executeReconciliation(testDate, 1);
        
        // Then
        assertThat(result.getBatchNo()).matches("RECON\\d{8}\\d{4}");
        assertThat(result.getBatchNo()).startsWith("RECON20251023");
    }

    @Test
    @DisplayName("对账金额计算-处理null值")
    void testAmountCalculation_HandlesNull() {
        // Given
        PaymentRecord payment1 = new PaymentRecord();
        payment1.setId(1L);
        payment1.setPaymentAmount(new BigDecimal("5000.00"));
        
        PaymentRecord payment2 = new PaymentRecord();
        payment2.setId(2L);
        payment2.setPaymentAmount(null); // null金额
        
        PaymentRecord payment3 = new PaymentRecord();
        payment3.setId(3L);
        payment3.setPaymentAmount(new BigDecimal("3000.00"));
        
        when(paymentRecordMapper.selectList(any())).thenReturn(Arrays.asList(payment1, payment2, payment3));
        when(bankReconciliationService.getBankAmount(testDate, 1)).thenReturn(null); // Mock模式
        when(reconciliationMapper.insert(any(Reconciliation.class))).thenReturn(1);
        
        // When
        Reconciliation result = reconciliationService.executeReconciliation(testDate, 1);
        
        // Then
        assertThat(result.getSystemAmount()).isEqualByComparingTo("8000.00"); // 5000+0+3000
    }
}
