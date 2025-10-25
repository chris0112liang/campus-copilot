package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.dorm.entity.DormUtilityBill;
import com.smartcampus.dorm.entity.DormUtilityReading;
import com.smartcampus.dorm.mapper.DormUtilityBillMapper;
import com.smartcampus.dorm.mapper.DormUtilityReadingMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

/**
 * 水电费管理服务测试类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("水电费管理服务测试")
class DormUtilityBillServiceImplTest {

    @Mock
    private DormUtilityReadingMapper readingMapper;

    @Mock
    private DormUtilityBillMapper billMapper;

    @InjectMocks
    private DormUtilityBillServiceImpl utilityBillService;

    private DormUtilityReading reading;
    private DormUtilityBill bill;

    @BeforeEach
    public void setUp() {
        reading = new DormUtilityReading();
        reading.setId(1L);
        reading.setRoomId(101L);
        reading.setReadingDate(LocalDate.now());
        reading.setUtilityType(1);
        reading.setCurrentReading(new BigDecimal("100.5"));
        reading.setPreviousReading(new BigDecimal("90.0"));
        reading.setUsage(new BigDecimal("10.5"));
        reading.setReaderId(1L);
        reading.setReaderName("张三");

        bill = new DormUtilityBill();
        bill.setId(1L);
        bill.setRoomId(101L);
        bill.setBillingMonth(YearMonth.now());
        bill.setUtilityType(1);
        bill.setUsage(new BigDecimal("10.5"));
        bill.setUnitPrice(new BigDecimal("5.0"));
        bill.setTotalAmount(new BigDecimal("52.50"));
        bill.setStatus(0);
    }

    @Test
    @DisplayName("创建抄表记录 - 成功")
    void createReading_Success() {
        // Given
        given(readingMapper.insert(any(DormUtilityReading.class))).willReturn(1);

        // When
        boolean result = utilityBillService.createReading(reading);

        // Then
        assertThat(result).isTrue();
        verify(readingMapper).insert(reading);
    }

    @Test
    @DisplayName("创建抄表记录 - 房间ID为空")
    void createReading_NullRoomId() {
        // Given
        reading.setRoomId(null);

        // When & Then
        assertThatThrownBy(() -> utilityBillService.createReading(reading))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("房间ID不能为空");
    }

    @Test
    @DisplayName("创建抄表记录 - 用量无效")
    void createReading_InvalidUsage() {
        // Given
        reading.setUsage(new BigDecimal("-1"));

        // When & Then
        assertThatThrownBy(() -> utilityBillService.createReading(reading))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("用量不能为负数");
    }

    @Test
    @DisplayName("生成账单 - 成功")
    void generateBill_Success() {
        // Given
        given(billMapper.insert(any(DormUtilityBill.class))).willReturn(1);

        // When
        boolean result = utilityBillService.generateBill(bill);

        // Then
        assertThat(result).isTrue();
        verify(billMapper).insert(bill);
    }

    @Test
    @DisplayName("缴费 - 成功")
    void payBill_Success() {
        // Given
        given(billMapper.selectById(1L)).willReturn(bill);
        given(billMapper.updateById(any(DormUtilityBill.class))).willReturn(1);

        // When
        boolean result = utilityBillService.payBill(1L, new BigDecimal("52.50"), "支付宝");

        // Then
        assertThat(result).isTrue();
        assertThat(bill.getStatus()).isEqualTo(1);
        assertThat(bill.getPaymentMethod()).isEqualTo("支付宝");
        verify(billMapper).updateById(bill);
    }

    @Test
    @DisplayName("缴费 - 账单不存在")
    void payBill_NotFound() {
        // Given
        given(billMapper.selectById(1L)).willReturn(null);

        // When & Then
        assertThatThrownBy(() -> utilityBillService.payBill(1L, new BigDecimal("52.50"), "支付宝"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("账单不存在");
    }

    @Test
    @DisplayName("缴费 - 已支付")
    void payBill_AlreadyPaid() {
        // Given
        bill.setStatus(1);
        given(billMapper.selectById(1L)).willReturn(bill);

        // When & Then
        assertThatThrownBy(() -> utilityBillService.payBill(1L, new BigDecimal("52.50"), "支付宝"))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("账单已支付");
    }

    @Test
    @DisplayName("查询房间抄表记录 - 成功")
    void getRoomReadings_Success() {
        // Given
        given(readingMapper.selectByRoomId(101L)).willReturn(Arrays.asList(reading));

        // When
        List<DormUtilityReading> result = utilityBillService.getRoomReadings(101L);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getRoomId()).isEqualTo(101L);
    }

    @Test
    @DisplayName("查询房间账单 - 成功")
    void getRoomBills_Success() {
        // Given
        given(billMapper.selectByRoomId(101L)).willReturn(Arrays.asList(bill));

        // When
        List<DormUtilityBill> result = utilityBillService.getRoomBills(101L);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getRoomId()).isEqualTo(101L);
    }

    @Test
    @DisplayName("查询欠费账单 - 成功")
    void getUnpaidBills_Success() {
        // Given
        Page<DormUtilityBill> page = new Page<>(1, 10);
        Page<DormUtilityBill> resultPage = new Page<>(1, 10);
        resultPage.setRecords(Arrays.asList(bill));
        resultPage.setTotal(1);
        
        given(billMapper.selectUnpaid(page)).willReturn(resultPage);

        // When
        Page<DormUtilityBill> result = utilityBillService.getUnpaidBills(page);

        // Then
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getTotal()).isEqualTo(1);
    }

    @Test
    @DisplayName("计算总费用 - 成功")
    void calculateTotalAmount_Success() {
        // Given
        given(billMapper.sumByRoomIdAndMonth(101L, YearMonth.now())).willReturn(new BigDecimal("52.50"));

        // When
        BigDecimal result = utilityBillService.calculateTotalAmount(101L, YearMonth.now());

        // Then
        assertThat(result).isEqualByComparingTo(new BigDecimal("52.50"));
    }
}
