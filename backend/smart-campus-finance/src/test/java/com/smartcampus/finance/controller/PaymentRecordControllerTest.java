package com.smartcampus.finance.controller;
import com.smartcampus.finance.BaseTest;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.finance.dto.PaymentDTO;
import com.smartcampus.finance.service.PaymentRecordService;
import com.smartcampus.finance.vo.PaymentRecordVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 缴费记录Controller测试类
 *
 * 测试覆盖:
 * 1. 创建缴费记录（成功、账单不存在、金额超出欠费）
 * 2. 查询缴费记录详情（成功、不存在）
 * 3. 分页查询（成功、多条件筛选）
 * 4. 按账单查询缴费记录（成功）
 * 5. 生成电子收据（成功、未支付成功）
 *
 * @author BaSui
 * @date 2025-10-10
 */
@DisplayName("缴费记录Controller测试")
class PaymentRecordControllerTest extends BaseTest {

    @Mock
    private PaymentRecordService paymentRecordService;

    @InjectMocks
    private PaymentRecordController paymentRecordController;

    private PaymentDTO testPaymentDTO;
    private PaymentRecordVO testVO;

    @BeforeEach
    public void setUp() {
        super.setUp();
        // 准备缴费DTO
        testPaymentDTO = new PaymentDTO();
        testPaymentDTO.setFeeId(1L);
        testPaymentDTO.setPaymentAmount(new BigDecimal("8800.00"));
        testPaymentDTO.setPaymentMethod(1); // 微信支付
        testPaymentDTO.setChannelTransactionNo("WX123456789");
        testPaymentDTO.setOperatorId(1001L);
        testPaymentDTO.setOperatorName("财务管理员");
        testPaymentDTO.setRemark("全额缴费");

        // 准备缴费记录VO
        testVO = new PaymentRecordVO();
        testVO.setId(1L);
        testVO.setTransactionNo("PAY20251009170000123456");
        testVO.setFeeId(1L);
        testVO.setBillNo("BILL20251009000001");
        testVO.setStudentId(10001L);
        testVO.setStudentName("张三");
        testVO.setStudentNo("2025001");
        testVO.setPaymentAmount(new BigDecimal("8800.00"));
        testVO.setPaymentMethodName("微信支付");
        testVO.setPaymentStatusName("支付成功");
        testVO.setInitiateTime(LocalDateTime.now());
        testVO.setCompleteTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("创建缴费记录 - 成功")
    void testCreatePayment_Success() {
        // Mock行为
        when(paymentRecordService.createPayment(any())).thenReturn(1L);

        // 执行测试
        var result = paymentRecordController.createPayment(testPaymentDTO);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(1L, result.getData());

        // 验证调用
        verify(paymentRecordService, times(1)).createPayment(any());
    }

    @Test
    @DisplayName("创建缴费记录 - 账单不存在")
    void testCreatePayment_FeeNotFound() {
        // Mock行为 - 账单不存在时抛异常
        when(paymentRecordService.createPayment(any()))
                .thenThrow(new BusinessException("账单不存在"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            paymentRecordController.createPayment(testPaymentDTO);
        });

        // 验证异常信息
        assertEquals("账单不存在", exception.getMessage());
    }

    @Test
    @DisplayName("创建缴费记录 - 账单已缴清")
    void testCreatePayment_AlreadyPaid() {
        // Mock行为 - 账单已缴清时抛异常
        when(paymentRecordService.createPayment(any()))
                .thenThrow(new BusinessException("该账单已缴清"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            paymentRecordController.createPayment(testPaymentDTO);
        });

        // 验证异常信息
        assertEquals("该账单已缴清", exception.getMessage());
    }

    @Test
    @DisplayName("创建缴费记录 - 缴费金额超出欠费金额")
    void testCreatePayment_AmountExceedsUnpaid() {
        // 准备超额缴费DTO
        PaymentDTO exceedDTO = new PaymentDTO();
        exceedDTO.setFeeId(1L);
        exceedDTO.setPaymentAmount(new BigDecimal("10000.00")); // 超出欠费金额

        // Mock行为 - 金额超出时抛异常
        when(paymentRecordService.createPayment(any()))
                .thenThrow(new BusinessException("缴费金额不能大于欠费金额"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            paymentRecordController.createPayment(exceedDTO);
        });

        // 验证异常信息
        assertEquals("缴费金额不能大于欠费金额", exception.getMessage());
    }

    @Test
    @DisplayName("创建缴费记录 - 缴费金额必须大于0")
    void testCreatePayment_AmountMustBePositive() {
        // 准备非法金额DTO
        PaymentDTO invalidDTO = new PaymentDTO();
        invalidDTO.setFeeId(1L);
        invalidDTO.setPaymentAmount(BigDecimal.ZERO);

        // Mock行为 - 金额非法时抛异常
        when(paymentRecordService.createPayment(any()))
                .thenThrow(new BusinessException("缴费金额必须大于0"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            paymentRecordController.createPayment(invalidDTO);
        });

        // 验证异常信息
        assertEquals("缴费金额必须大于0", exception.getMessage());
    }

    @Test
    @DisplayName("查询缴费记录详情 - 成功")
    void testGetById_Success() {
        // Mock行为
        when(paymentRecordService.getById(1L)).thenReturn(testVO);

        // 执行测试
        var result = paymentRecordController.getById(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("PAY20251009170000123456", result.getData().getTransactionNo());
        assertEquals("张三", result.getData().getStudentName());
        assertEquals("微信支付", result.getData().getPaymentMethodName());

        // 验证调用
        verify(paymentRecordService, times(1)).getById(1L);
    }

    @Test
    @DisplayName("查询缴费记录详情 - 不存在")
    void testGetById_NotFound() {
        // Mock行为 - 记录不存在时抛异常
        when(paymentRecordService.getById(9999L)).thenThrow(new BusinessException("缴费记录不存在"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            paymentRecordController.getById(9999L);
        });

        // 验证异常信息
        assertEquals("缴费记录不存在", exception.getMessage());
    }

    @Test
    @DisplayName("分页查询缴费记录 - 成功")
    void testPage_Success() {
        // 准备Mock分页数据
        Page<PaymentRecordVO> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Arrays.asList(testVO));
        mockPage.setTotal(1);

        // Mock行为
        when(paymentRecordService.page(eq(1), eq(10), eq("张三"), isNull(), eq(1), eq(2)))
                .thenReturn(mockPage);

        // 执行测试
        var result = paymentRecordController.page(1, 10, "张三", null, 1, 2);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().getTotal());
        assertEquals(1, result.getData().getRecords().size());

        // 验证调用
        verify(paymentRecordService, times(1)).page(eq(1), eq(10), eq("张三"), isNull(), eq(1), eq(2));
    }

    @Test
    @DisplayName("按账单ID查询缴费记录 - 成功")
    void testPageByFeeId_Success() {
        // 准备Mock分页数据
        Page<PaymentRecordVO> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Arrays.asList(testVO));
        mockPage.setTotal(1);

        // Mock行为
        when(paymentRecordService.pageByFeeId(eq(1L), eq(1), eq(10)))
                .thenReturn(mockPage);

        // 执行测试
        var result = paymentRecordController.pageByFeeId(1L, 1, 10);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().getTotal());
        assertEquals(1L, result.getData().getRecords().get(0).getFeeId());

        // 验证调用
        verify(paymentRecordService, times(1)).pageByFeeId(eq(1L), eq(1), eq(10));
    }

    @Test
    @DisplayName("生成电子收据 - 成功")
    void testGenerateReceipt_Success() {
        // 准备Mock数据
        String receiptUrl = "/receipts/RECEIPT20251009170000123456.pdf";

        // Mock行为
        when(paymentRecordService.generateReceipt(1L)).thenReturn(receiptUrl);

        // 执行测试
        var result = paymentRecordController.generateReceipt(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(receiptUrl, result.getData());

        // 验证调用
        verify(paymentRecordService, times(1)).generateReceipt(1L);
    }

    @Test
    @DisplayName("生成电子收据 - 记录不存在")
    void testGenerateReceipt_RecordNotFound() {
        // Mock行为 - 记录不存在时抛异常
        when(paymentRecordService.generateReceipt(9999L))
                .thenThrow(new BusinessException("缴费记录不存在"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            paymentRecordController.generateReceipt(9999L);
        });

        // 验证异常信息
        assertEquals("缴费记录不存在", exception.getMessage());
    }

    @Test
    @DisplayName("生成电子收据 - 只有支付成功的记录才能生成收据")
    void testGenerateReceipt_OnlySuccessfulPayment() {
        // Mock行为 - 支付未成功时抛异常
        when(paymentRecordService.generateReceipt(1L))
                .thenThrow(new BusinessException("只有支付成功的记录才能生成收据"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            paymentRecordController.generateReceipt(1L);
        });

        // 验证异常信息
        assertEquals("只有支付成功的记录才能生成收据", exception.getMessage());
    }

    @Test
    @DisplayName("生成电子收据 - 已有收据不重复生成")
    void testGenerateReceipt_AlreadyExists() {
        // 准备已有收据URL
        String existingReceiptUrl = "/receipts/RECEIPT20251009170000123456.pdf";

        // Mock行为 - 已有收据直接返回
        when(paymentRecordService.generateReceipt(1L)).thenReturn(existingReceiptUrl);

        // 执行测试
        var result = paymentRecordController.generateReceipt(1L);

        // 验证结果 - 应该返回已有收据URL
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(existingReceiptUrl, result.getData());

        // 验证调用
        verify(paymentRecordService, times(1)).generateReceipt(1L);
    }
}
