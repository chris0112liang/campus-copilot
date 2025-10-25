package com.smartcampus.finance.controller;
import com.smartcampus.finance.BaseTest;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.finance.dto.GenerateBillDTO;
import com.smartcampus.finance.service.StudentFeeService;
import com.smartcampus.finance.vo.StudentFeeVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 学生缴费账单Controller测试类
 *
 * 测试覆盖:
 * 1. 批量生成账单（成功、重复生成、参数校验）
 * 2. 查询账单详情（成功、不存在）
 * 3. 分页查询（成功、多条件筛选）
 * 4. 查询我的账单（成功、无账单）
 * 5. 分页查询欠费账单（成功）
 * 6. 催缴单个账单（成功、账单不存在、已缴清）
 * 7. 批量催缴账单（成功、部分失败）
 * 8. 统计缴费情况（成功、按学年学期统计）
 *
 * @author BaSui
 * @date 2025-10-10
 */
@DisplayName("学生缴费账单Controller测试")
class StudentFeeControllerTest extends BaseTest {

    @Mock
    private StudentFeeService studentFeeService;

    @InjectMocks
    private StudentFeeController studentFeeController;

    private GenerateBillDTO testGenerateDTO;
    private StudentFeeVO testFeeVO;

    @BeforeEach
    public void setUp() {
        super.setUp();
        // 准备批量生成账单DTO
        testGenerateDTO = new GenerateBillDTO();
        testGenerateDTO.setAcademicYear("2024-2025");
        testGenerateDTO.setSemester(1);
        testGenerateDTO.setGradeList(Arrays.asList(2024));
        testGenerateDTO.setMajorIdList(Arrays.asList(1L));

        // 准备学生账单VO
        testFeeVO = new StudentFeeVO();
        testFeeVO.setId(1L);
        testFeeVO.setBillNo("BILL20251009000001");
        testFeeVO.setStudentId(10001L);
        testFeeVO.setStudentName("张三");
        testFeeVO.setStudentNo("2024001");
        testFeeVO.setMajorId(1L);
        testFeeVO.setMajorName("计算机科学与技术");
        testFeeVO.setGrade(2024);
        testFeeVO.setAcademicYear("2024-2025");
        testFeeVO.setSemester(1);
        testFeeVO.setTotalAmount(new BigDecimal("8800.00"));
        testFeeVO.setPaidAmount(new BigDecimal("0.00"));
        testFeeVO.setUnpaidAmount(new BigDecimal("8800.00"));
        testFeeVO.setPaymentStatus(0); // 未缴费
        testFeeVO.setPaymentStatusName("未缴费");
        testFeeVO.setCreateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("批量生成账单 - 成功")
    void testGenerateBills_Success() {
        // Mock行为 - 成功生成10条账单
        when(studentFeeService.generateBills(any())).thenReturn(10);

        // 执行测试
        var result = studentFeeController.generateBills(testGenerateDTO);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(10, result.getData());

        // 验证调用
        verify(studentFeeService, times(1)).generateBills(any());
    }

    @Test
    @DisplayName("批量生成账单 - 重复生成")
    void testGenerateBills_Duplicate() {
        // Mock行为 - 重复生成时返回0
        when(studentFeeService.generateBills(any())).thenReturn(0);

        // 执行测试
        var result = studentFeeController.generateBills(testGenerateDTO);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(0, result.getData());

        // 验证调用
        verify(studentFeeService, times(1)).generateBills(any());
    }

    @Test
    @DisplayName("批量生成账单 - 参数校验失败")
    void testGenerateBills_ValidationFailed() {
        // Mock行为 - 参数校验失败时抛异常
        when(studentFeeService.generateBills(any()))
                .thenThrow(new BusinessException("学年不能为空"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentFeeController.generateBills(testGenerateDTO);
        });

        // 验证异常信息
        assertEquals("学年不能为空", exception.getMessage());
    }

    @Test
    @DisplayName("查询账单详情 - 成功")
    void testGetById_Success() {
        // Mock行为
        when(studentFeeService.getById(1L)).thenReturn(testFeeVO);

        // 执行测试
        var result = studentFeeController.getById(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("BILL20251009000001", result.getData().getBillNo());
        assertEquals("张三", result.getData().getStudentName());
        assertEquals(new BigDecimal("8800.00"), result.getData().getTotalAmount());

        // 验证调用
        verify(studentFeeService, times(1)).getById(1L);
    }

    @Test
    @DisplayName("查询账单详情 - 不存在")
    void testGetById_NotFound() {
        // Mock行为 - 账单不存在时抛异常
        when(studentFeeService.getById(999L))
                .thenThrow(new BusinessException("账单不存在"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentFeeController.getById(999L);
        });

        // 验证异常信息
        assertEquals("账单不存在", exception.getMessage());
    }

    @Test
    @DisplayName("分页查询账单 - 成功")
    void testPage_Success() {
        // 准备Mock分页数据
        Page<StudentFeeVO> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Arrays.asList(testFeeVO));
        mockPage.setTotal(1);

        // Mock行为
        when(studentFeeService.page(eq(1), eq(10), isNull(), isNull(), isNull(), isNull(), isNull(), isNull()))
                .thenReturn(mockPage);

        // 执行测试
        var result = studentFeeController.page(1, 10, null, null, null, null, null, null);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().getTotal());
        assertEquals(1, result.getData().getRecords().size());

        // 验证调用
        verify(studentFeeService, times(1)).page(eq(1), eq(10), isNull(), isNull(), isNull(), isNull(), isNull(), isNull());
    }

    @Test
    @DisplayName("分页查询账单 - 多条件筛选")
    void testPage_WithFilters() {
        // 准备Mock分页数据
        Page<StudentFeeVO> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Arrays.asList(testFeeVO));
        mockPage.setTotal(1);

        // Mock行为
        when(studentFeeService.page(eq(1), eq(10), eq("张三"), eq("2024001"), eq(2024), eq("2024-2025"), eq(1), eq(0)))
                .thenReturn(mockPage);

        // 执行测试
        var result = studentFeeController.page(1, 10, "张三", "2024001", 2024, "2024-2025", 1, 0);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().getTotal());

        // 验证调用
        verify(studentFeeService, times(1)).page(eq(1), eq(10), eq("张三"), eq("2024001"), eq(2024), eq("2024-2025"), eq(1), eq(0));
    }

    @Test
    @DisplayName("查询我的账单 - 成功")
    void testMyBills_Success() {
        // 准备测试数据
        Long studentId = 10001L;
        List<StudentFeeVO> bills = Arrays.asList(testFeeVO);

        // Mock行为
        when(studentFeeService.listByStudentId(studentId)).thenReturn(bills);

        // 执行测试
        var result = studentFeeController.myBills(studentId);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().size());
        assertEquals("张三", result.getData().get(0).getStudentName());

        // 验证调用
        verify(studentFeeService, times(1)).listByStudentId(studentId);
    }

    @Test
    @DisplayName("查询我的账单 - 无账单")
    void testMyBills_NoBills() {
        // 准备测试数据
        Long studentId = 10001L;

        // Mock行为 - 返回空列表
        when(studentFeeService.listByStudentId(studentId)).thenReturn(Arrays.asList());

        // 执行测试
        var result = studentFeeController.myBills(studentId);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(0, result.getData().size());

        // 验证调用
        verify(studentFeeService, times(1)).listByStudentId(studentId);
    }

    @Test
    @DisplayName("分页查询欠费账单 - 成功")
    void testPageUnpaid_Success() {
        // 准备Mock分页数据
        Page<StudentFeeVO> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Arrays.asList(testFeeVO));
        mockPage.setTotal(1);

        // Mock行为
        when(studentFeeService.pageUnpaid(eq(1), eq(10))).thenReturn(mockPage);

        // 执行测试
        var result = studentFeeController.pageUnpaid(1, 10);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().getTotal());
        assertEquals(0, result.getData().getRecords().get(0).getPaymentStatus()); // 未缴费

        // 验证调用
        verify(studentFeeService, times(1)).pageUnpaid(eq(1), eq(10));
    }

    @Test
    @DisplayName("催缴单个账单 - 成功")
    void testRemind_Success() {
        // Mock行为
        doNothing().when(studentFeeService).remind(1L);

        // 执行测试
        var result = studentFeeController.remind(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());

        // 验证调用
        verify(studentFeeService, times(1)).remind(1L);
    }

    @Test
    @DisplayName("催缴单个账单 - 账单不存在")
    void testRemind_BillNotFound() {
        // Mock行为 - 账单不存在时抛异常
        doThrow(new BusinessException("账单不存在")).when(studentFeeService).remind(999L);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentFeeController.remind(999L);
        });

        // 验证异常信息
        assertEquals("账单不存在", exception.getMessage());
    }

    @Test
    @DisplayName("催缴单个账单 - 账单已缴清")
    void testRemind_AlreadyPaid() {
        // Mock行为 - 账单已缴清时抛异常
        doThrow(new BusinessException("该账单已缴清，无需催缴")).when(studentFeeService).remind(1L);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentFeeController.remind(1L);
        });

        // 验证异常信息
        assertEquals("该账单已缴清，无需催缴", exception.getMessage());
    }

    @Test
    @DisplayName("批量催缴账单 - 成功")
    void testRemindBatch_Success() {
        // 准备测试数据
        List<Long> feeIds = Arrays.asList(1L, 2L, 3L);

        // Mock行为
        doNothing().when(studentFeeService).remindBatch(feeIds);

        // 执行测试
        var result = studentFeeController.remindBatch(feeIds);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());

        // 验证调用
        verify(studentFeeService, times(1)).remindBatch(feeIds);
    }

    @Test
    @DisplayName("批量催缴账单 - 部分失败")
    void testRemindBatch_PartialFailure() {
        // 准备测试数据
        List<Long> feeIds = Arrays.asList(1L, 2L, 999L);

        // Mock行为 - 部分失败时抛异常
        doThrow(new BusinessException("部分账单催缴失败")).when(studentFeeService).remindBatch(feeIds);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentFeeController.remindBatch(feeIds);
        });

        // 验证异常信息
        assertEquals("部分账单催缴失败", exception.getMessage());
    }

    @Test
    @DisplayName("批量催缴账单 - 空列表")
    void testRemindBatch_EmptyList() {
        // 准备测试数据
        List<Long> feeIds = Arrays.asList();

        // Mock行为 - 空列表时抛异常
        doThrow(new BusinessException("账单ID列表不能为空")).when(studentFeeService).remindBatch(feeIds);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentFeeController.remindBatch(feeIds);
        });

        // 验证异常信息
        assertEquals("账单ID列表不能为空", exception.getMessage());
    }

    @Test
    @DisplayName("统计缴费情况 - 成功")
    void testStatistics_Success() {
        // 准备测试数据
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalCount", 100);
        statistics.put("paidCount", 80);
        statistics.put("unpaidCount", 20);
        statistics.put("totalAmount", new BigDecimal("880000.00"));
        statistics.put("paidAmount", new BigDecimal("704000.00"));
        statistics.put("unpaidAmount", new BigDecimal("176000.00"));
        statistics.put("paymentRate", "80.00%");

        // Mock行为
        when(studentFeeService.statistics(isNull(), isNull())).thenReturn(statistics);

        // 执行测试
        var result = studentFeeController.statistics(null, null);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(100, result.getData().get("totalCount"));
        assertEquals(80, result.getData().get("paidCount"));
        assertEquals(20, result.getData().get("unpaidCount"));
        assertEquals("80.00%", result.getData().get("paymentRate"));

        // 验证调用
        verify(studentFeeService, times(1)).statistics(isNull(), isNull());
    }

    @Test
    @DisplayName("统计缴费情况 - 按学年学期统计")
    void testStatistics_WithFilters() {
        // 准备测试数据
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalCount", 50);
        statistics.put("paidCount", 40);
        statistics.put("unpaidCount", 10);
        statistics.put("paymentRate", "80.00%");

        // Mock行为
        when(studentFeeService.statistics(eq("2024-2025"), eq(1))).thenReturn(statistics);

        // 执行测试
        var result = studentFeeController.statistics("2024-2025", 1);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(50, result.getData().get("totalCount"));
        assertEquals(40, result.getData().get("paidCount"));

        // 验证调用
        verify(studentFeeService, times(1)).statistics(eq("2024-2025"), eq(1));
    }

    @Test
    @DisplayName("统计缴费情况 - 无数据")
    void testStatistics_NoData() {
        // 准备测试数据
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalCount", 0);
        statistics.put("paidCount", 0);
        statistics.put("unpaidCount", 0);
        statistics.put("totalAmount", new BigDecimal("0.00"));
        statistics.put("paidAmount", new BigDecimal("0.00"));
        statistics.put("unpaidAmount", new BigDecimal("0.00"));
        statistics.put("paymentRate", "0.00%");

        // Mock行为
        when(studentFeeService.statistics(eq("2025-2026"), eq(1))).thenReturn(statistics);

        // 执行测试
        var result = studentFeeController.statistics("2025-2026", 1);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(0, result.getData().get("totalCount"));
        assertEquals("0.00%", result.getData().get("paymentRate"));

        // 验证调用
        verify(studentFeeService, times(1)).statistics(eq("2025-2026"), eq(1));
    }
}
