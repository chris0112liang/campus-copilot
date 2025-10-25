package com.smartcampus.finance.service.impl;

import com.smartcampus.finance.BaseTest;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.finance.dto.PaymentDTO;
import com.smartcampus.finance.entity.PaymentRecord;
import com.smartcampus.finance.entity.StudentFee;
import com.smartcampus.finance.mapper.PaymentRecordMapper;
import com.smartcampus.finance.mapper.StudentFeeMapper;
import com.smartcampus.finance.vo.PaymentRecordVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 缴费记录服务测试类
 *
 * 测试覆盖:
 * 1. 创建缴费记录（成功、账单不存在、已缴清、金额校验、状态自动更新）
 * 2. 查询缴费记录（按ID、分页、按账单ID）
 * 3. 生成电子收据（成功、记录不存在、未支付成功）
 *
 * @author BaSui
 * @date 2025-10-09
 */
@DisplayName("缴费记录服务测试")
class PaymentRecordServiceImplTest extends BaseTest {

    @Mock
    private PaymentRecordMapper paymentRecordMapper;

    @Mock
    private StudentFeeMapper studentFeeMapper;

    @InjectMocks
    private PaymentRecordServiceImpl paymentRecordService;

    private PaymentDTO testPaymentDTO;
    private StudentFee testFee;
    private PaymentRecord testRecord;

    @BeforeEach
    @Override
    public void setUp() {
        ReflectionTestUtils.setField(paymentRecordService, "baseMapper", paymentRecordMapper);
        // 艹，这个SB的MyBatis-Plus需要手动设置baseMapper
        org.springframework.test.util.ReflectionTestUtils.setField(paymentRecordService, "baseMapper", paymentRecordMapper);

        // 准备缴费DTO
        testPaymentDTO = new PaymentDTO();
        testPaymentDTO.setFeeId(1L);
        testPaymentDTO.setPaymentAmount(new BigDecimal("3400.00"));
        testPaymentDTO.setPaymentMethod(1); // 微信支付
        testPaymentDTO.setChannelTransactionNo("WX123456789");
        testPaymentDTO.setOperatorId(1001L);
        testPaymentDTO.setOperatorName("财务管理员");
        testPaymentDTO.setRemark("第一次缴费");

        // 准备学生账单数据
        testFee = new StudentFee();
        testFee.setId(1L);
        testFee.setBillNo("BILL20241009000001");
        testFee.setStudentId(1001L);
        testFee.setStudentName("张三");
        testFee.setStudentNo("2024001");
        testFee.setTotalAmount(new BigDecimal("6800.00"));
        testFee.setPaidAmount(BigDecimal.ZERO);
        testFee.setUnpaidAmount(new BigDecimal("6800.00"));
        testFee.setPaymentStatus(0); // 未缴费
        testFee.setDueDate(LocalDate.of(2024, 9, 15));

        // 准备缴费记录数据
        testRecord = new PaymentRecord();
        testRecord.setId(1L);
        testRecord.setTransactionNo("PAY20241009170000123456");
        testRecord.setFeeId(1L);
        testRecord.setBillNo("BILL20241009000001");
        testRecord.setStudentId(1001L);
        testRecord.setStudentName("张三");
        testRecord.setStudentNo("2024001");
        testRecord.setPaymentAmount(new BigDecimal("3400.00"));
        testRecord.setPaymentMethod(1); // 现金
        testRecord.setPaymentStatus(1); // 支付成功
        testRecord.setInitiateTime(LocalDateTime.now());
        testRecord.setCompleteTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("创建缴费记录 - 成功（部分缴费）")
    void testCreatePayment_PartialPayment() {
        // 准备Mock数据
        when(studentFeeMapper.selectById(1L)).thenReturn(testFee);
        when(paymentRecordMapper.insert(any(PaymentRecord.class))).thenAnswer(invocation -> {
            PaymentRecord record = invocation.getArgument(0);
            record.setId(1L);
            assertNotNull(record.getTransactionNo());
            assertTrue(record.getTransactionNo().startsWith("PAY"));
            return 1;
        });

        doNothing().when(studentFeeMapper).updatePaidAmount(eq(1L), eq(new BigDecimal("3400.00")));
        // 执行测试
        Long recordId = paymentRecordService.createPayment(testPaymentDTO);

        // 验证结果
        assertNotNull(recordId);
        assertEquals(1L, recordId);

        // 验证调用
        verify(studentFeeMapper, times(2)).selectById(1L);
        verify(paymentRecordMapper, times(1)).insert(any(PaymentRecord.class));
        verify(studentFeeMapper, times(1)).updatePaidAmount(eq(1L), eq(new BigDecimal("3400.00")));
    }

    @Test
    @DisplayName("创建缴费记录 - 成功（全额缴清）")
    void testCreatePayment_FullPayment() {
        // 修改缴费金额为全额
        testPaymentDTO.setPaymentAmount(new BigDecimal("6800.00"));

        // 准备Mock数据
        when(studentFeeMapper.selectById(1L)).thenReturn(testFee);
        when(paymentRecordMapper.insert(any(PaymentRecord.class))).thenAnswer(invocation -> {
            PaymentRecord record = invocation.getArgument(0);
            record.setId(1L);
            return 1;
        });
        // 执行测试
        doNothing().when(studentFeeMapper).updatePaidAmount(eq(1L), eq(new BigDecimal("6800.00")));
        Long recordId = paymentRecordService.createPayment(testPaymentDTO);

        // 验证结果
        assertNotNull(recordId);

        // 验证调用
        verify(studentFeeMapper, times(1)).updatePaidAmount(eq(1L), eq(new BigDecimal("6800.00")));
    }

    @Test
    @DisplayName("创建缴费记录 - 账单不存在")
    void testCreatePayment_FeeNotFound() {
        // 准备Mock数据 - 账单不存在
        when(studentFeeMapper.selectById(1L)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            paymentRecordService.createPayment(testPaymentDTO);
        });

        // 验证异常信息
        assertEquals("账单不存在", exception.getMessage());

        // 验证没有调用insert
        verify(paymentRecordMapper, never()).insert(any(PaymentRecord.class));
        verify(studentFeeMapper, never()).updateById(any(StudentFee.class));
    }

    @Test
    @DisplayName("创建缴费记录 - 账单已缴清")
    void testCreatePayment_AlreadyPaid() {
        // 准备Mock数据 - 账单已缴清
        testFee.setPaymentStatus(2); // 已缴清
        when(studentFeeMapper.selectById(1L)).thenReturn(testFee);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            paymentRecordService.createPayment(testPaymentDTO);
        });

        // 验证异常信息
        assertEquals("该账单已缴清，无需再次缴费", exception.getMessage());

        // 验证没有调用insert
        verify(paymentRecordMapper, never()).insert(any(PaymentRecord.class));
        verify(studentFeeMapper, never()).updateById(any(StudentFee.class));
    }

    @Test
    @DisplayName("创建缴费记录 - 缴费金额必须大于0")
    void testCreatePayment_AmountMustBePositive() {
        // 修改缴费金额为0
        testPaymentDTO.setPaymentAmount(BigDecimal.ZERO);

        // 准备Mock数据
        when(studentFeeMapper.selectById(1L)).thenReturn(testFee);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            paymentRecordService.createPayment(testPaymentDTO);
        });

        // 验证异常信息
        assertEquals("缴费金额必须大于0", exception.getMessage());

        // 验证没有调用insert
        verify(paymentRecordMapper, never()).insert(any(PaymentRecord.class));
        verify(studentFeeMapper, never()).updateById(any(StudentFee.class));
    }

    @Test
    @DisplayName("创建缴费记录 - 缴费金额不能大于欠费金额")
    void testCreatePayment_AmountExceedsUnpaid() {
        // 修改缴费金额超过欠费金额
        testPaymentDTO.setPaymentAmount(new BigDecimal("7000.00"));

        // 准备Mock数据
        when(studentFeeMapper.selectById(1L)).thenReturn(testFee);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            paymentRecordService.createPayment(testPaymentDTO);
        });

        // 验证异常信息
        assertEquals("缴费金额不能大于欠费金额", exception.getMessage());

        // 验证没有调用insert
        verify(paymentRecordMapper, never()).insert(any(PaymentRecord.class));
        verify(studentFeeMapper, never()).updateById(any(StudentFee.class));
    }

    @Test
    @DisplayName("根据ID查询缴费记录 - 成功")
    void testGetById_Success() {
        // 准备Mock数据
        when(paymentRecordMapper.selectById(1L)).thenReturn(testRecord);

        // 执行测试
        PaymentRecordVO vo = paymentRecordService.getById(1L);

        // 验证结果
        assertNotNull(vo);
        assertEquals(1L, vo.getId());
        assertEquals("PAY20241009170000123456", vo.getTransactionNo());
        assertEquals("张三", vo.getStudentName());
        assertEquals(new BigDecimal("3400.00"), vo.getPaymentAmount());
        assertEquals("现金", vo.getPaymentMethodName());
        assertEquals("支付成功", vo.getPaymentStatusName());

        // 验证调用
        verify(paymentRecordMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("根据ID查询缴费记录 - 记录不存在")
    void testGetById_NotFound() {
        // 准备Mock数据 - 记录不存在
        when(paymentRecordMapper.selectById(1L)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            paymentRecordService.getById(1L);
        });

        // 验证异常信息
        assertEquals("缴费记录不存在", exception.getMessage());
    }

    @Test
    @DisplayName("分页查询缴费记录 - 成功")
    void testPage_Success() {
        // 准备Mock数据
        Page<PaymentRecord> mockPage = new Page<>(1, 10);
        List<PaymentRecord> records = Collections.singletonList(testRecord);
        mockPage.setRecords(records);
        mockPage.setTotal(1);

        when(paymentRecordMapper.selectPage(any(), any()))
                .thenReturn(mockPage);

        // 执行测试
        Page<PaymentRecordVO> voPage = paymentRecordService.page(
                1, 10, "张三", "2024001", 1, 2);

        // 验证结果
        assertNotNull(voPage);
        assertEquals(1, voPage.getTotal());
        assertEquals(1, voPage.getRecords().size());
        assertEquals("张三", voPage.getRecords().get(0).getStudentName());
        assertEquals("现金", voPage.getRecords().get(0).getPaymentMethodName());

        // 验证调用
        verify(paymentRecordMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("根据账单ID分页查询缴费记录 - 成功")
    void testPageByFeeId_Success() {
        // 准备Mock数据
        Page<PaymentRecord> mockPage = new Page<>(1, 10);
        List<PaymentRecord> records = Collections.singletonList(testRecord);
        mockPage.setRecords(records);
        mockPage.setTotal(1);

        when(paymentRecordMapper.selectPage(any(), any()))
                .thenReturn(mockPage);

        // 执行测试
        Page<PaymentRecordVO> voPage = paymentRecordService.pageByFeeId(1L, 1, 10);

        // 验证结果
        assertNotNull(voPage);
        assertEquals(1, voPage.getTotal());
        assertEquals(1, voPage.getRecords().size());
        assertEquals(1L, voPage.getRecords().get(0).getFeeId());

        // 验证调用
        verify(paymentRecordMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("生成电子收据 - 成功")
    void testGenerateReceipt_Success() {
        // 准备Mock数据
        when(paymentRecordMapper.selectById(1L)).thenReturn(testRecord);
        when(paymentRecordMapper.updateById(any(PaymentRecord.class))).thenAnswer(invocation -> {
            PaymentRecord record = invocation.getArgument(0);
            // 验证收据编号已设置
            assertNotNull(record.getReceiptNo());
            assertTrue(record.getReceiptNo().startsWith("RCP"));
            return 1;
        });

        // 执行测试
        String receiptNo = paymentRecordService.generateReceipt(1L);

        // 验证结果
        assertNotNull(receiptNo);
        assertTrue(receiptNo.startsWith("RCP"));

        // 验证调用
        verify(paymentRecordMapper, times(1)).selectById(1L);
        verify(paymentRecordMapper, times(1)).updateById(any(PaymentRecord.class));
    }

    @Test
    @DisplayName("生成电子收据 - 记录不存在")
    void testGenerateReceipt_RecordNotFound() {
        // 准备Mock数据 - 记录不存在
        when(paymentRecordMapper.selectById(1L)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            paymentRecordService.generateReceipt(1L);
        });

        // 验证异常信息
        assertEquals("缴费记录不存在", exception.getMessage());

        // 验证没有调用updateById
        verify(paymentRecordMapper, never()).updateById(any(PaymentRecord.class));
    }

    @Test
    @DisplayName("生成电子收据 - 只有支付成功的记录才能生成收据")
    void testGenerateReceipt_OnlySuccessfulPayment() {
        // 准备Mock数据 - 支付状态不是成功
        testRecord.setPaymentStatus(0); // 待支付
        when(paymentRecordMapper.selectById(1L)).thenReturn(testRecord);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            paymentRecordService.generateReceipt(1L);
        });

        // 验证异常信息
        assertEquals("只有支付成功的记录才能生成收据", exception.getMessage());

        // 验证没有调用updateById
        verify(paymentRecordMapper, never()).updateById(any(PaymentRecord.class));
    }
}
