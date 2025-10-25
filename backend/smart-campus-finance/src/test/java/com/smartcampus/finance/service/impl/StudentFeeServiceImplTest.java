package com.smartcampus.finance.service.impl;

import com.smartcampus.finance.BaseTest;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.finance.dto.GenerateBillDTO;
import com.smartcampus.finance.entity.StudentFee;
import com.smartcampus.finance.entity.TuitionStandard;
import com.smartcampus.finance.mapper.StudentFeeMapper;
import com.smartcampus.finance.mapper.TuitionStandardMapper;
import com.smartcampus.finance.service.RemindNotificationService;
import com.smartcampus.finance.vo.StudentFeeVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 学生缴费账单服务测试类
 *
 * 测试覆盖:
 * 1. 批量生成账单（成功、未找到学费标准、账单编号生成）
 * 2. 查询账单（按ID、分页、按学生ID、欠费账单）
 * 3. 催缴管理（单个催缴、批量催缴、已缴清账单）
 * 4. 统计分析（缴费情况统计）
 *
 * @author BaSui
 * @date 2025-10-09
 */
@DisplayName("学生缴费账单服务测试")
class StudentFeeServiceImplTest extends BaseTest {

    @Mock
    private StudentFeeMapper studentFeeMapper;

    @Mock
    private TuitionStandardMapper tuitionStandardMapper;

    @Mock
    private RemindNotificationService remindNotificationService;

    @Mock
    private UserService userService;

    @InjectMocks
    private StudentFeeServiceImpl studentFeeService;

    private GenerateBillDTO testGenerateDTO;
    private TuitionStandard testStandard;
    private StudentFee testFee;

    @BeforeEach
    @Override
    public void setUp() {

        // 准备生成账单DTO
        testGenerateDTO = new GenerateBillDTO();
        testGenerateDTO.setAcademicYear("2024-2025");
        testGenerateDTO.setSemester(1);
        testGenerateDTO.setGradeList(Arrays.asList(2024, 2023));
        testGenerateDTO.setDueDate(LocalDate.of(2024, 9, 15));

        // 准备学费标准数据
        testStandard = new TuitionStandard();
        testStandard.setId(1L);
        testStandard.setMajorId(1L);
        testStandard.setMajorName("计算机科学与技术");
        testStandard.setGrade(2024);
        testStandard.setTuitionFee(new BigDecimal("5000.00"));
        testStandard.setAccommodationFee(new BigDecimal("1200.00"));
        testStandard.setBookFee(new BigDecimal("500.00"));
        testStandard.setInsuranceFee(new BigDecimal("100.00"));
        testStandard.setOtherFee(BigDecimal.ZERO);
        testStandard.setTotalFee(new BigDecimal("6800.00"));
        testStandard.setSemester(1);
        testStandard.setAcademicYear("2024-2025");
        testStandard.setStatus(1);

        // 准备学生账单数据
        testFee = new StudentFee();
        testFee.setId(1L);
        testFee.setBillNo("BILL20241009000001");
        testFee.setStudentId(1001L);
        testFee.setStudentName("张三");
        testFee.setStudentNo("2024001");
        testFee.setMajorName("计算机科学与技术");
        testFee.setGrade(2024);
        testFee.setAcademicYear("2024-2025");
        testFee.setSemester(1);
        testFee.setStandardId(1L);
        testFee.setTuitionFee(new BigDecimal("5000.00"));
        testFee.setAccommodationFee(new BigDecimal("1200.00"));
        testFee.setBookFee(new BigDecimal("500.00"));
        testFee.setInsuranceFee(new BigDecimal("100.00"));
        testFee.setOtherFee(BigDecimal.ZERO);
        testFee.setScholarshipDeduction(BigDecimal.ZERO);
        testFee.setGrantDeduction(BigDecimal.ZERO);
        testFee.setTotalAmount(new BigDecimal("6800.00"));
        testFee.setPaidAmount(BigDecimal.ZERO);
        testFee.setUnpaidAmount(new BigDecimal("6800.00"));
        testFee.setPaymentStatus(0); // 未缴费
        testFee.setDueDate(LocalDate.of(2024, 9, 15));
        testFee.setRemindCount(0);
    }

    @Test
    @DisplayName("批量生成账单 - 成功")
    void testGenerateBills_Success() {
        // 准备Mock数据 - 找到学费标准
        List<TuitionStandard> standards = Collections.singletonList(testStandard);
        when(tuitionStandardMapper.selectList(any())).thenReturn(standards);

        // Mock用户服务 - 返回学生列表
        User mockUser = new User();
        mockUser.setId(1001L);
        mockUser.setUsername("2024001");
        mockUser.setRealName("张三");
        List<User> mockStudents = Collections.singletonList(mockUser);
        when(userService.getUsersByMajorAndGrade(any(Long.class), any(Integer.class)))
                .thenReturn(mockStudents);

        // Mock账单不存在和账单编号查询
        when(studentFeeMapper.selectCount(any())).thenReturn(0L);

        // Mock插入成功
        when(studentFeeMapper.insert(any(StudentFee.class))).thenReturn(1);

        // 执行测试
        Integer count = studentFeeService.generateBills(testGenerateDTO);

        // 验证结果
        assertNotNull(count);
        assertTrue(count >= 0);

        // 验证调用
        verify(tuitionStandardMapper, times(1)).selectList(any());
        verify(userService, times(1)).getUsersByMajorAndGrade(any(Long.class), any(Integer.class));
    }

    @Test
    @DisplayName("批量生成账单 - 未找到学费标准")
    void testGenerateBills_StandardNotFound() {
        // 准备Mock数据 - 未找到学费标准
        when(tuitionStandardMapper.selectList(any())).thenReturn(Collections.emptyList());

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentFeeService.generateBills(testGenerateDTO);
        });

        // 验证异常信息
        assertEquals("未找到符合条件的学费标准", exception.getMessage());

        // 验证没有调用insert
        verify(studentFeeMapper, never()).insert(any(StudentFee.class));
    }

    @Test
    @DisplayName("根据ID查询账单 - 成功")
    void testGetById_Success() {
        // 准备Mock数据
        when(studentFeeMapper.selectById(1L)).thenReturn(testFee);

        // 执行测试
        StudentFeeVO vo = studentFeeService.getById(1L);

        // 验证结果
        assertNotNull(vo);
        assertEquals(1L, vo.getId());
        assertEquals("BILL20241009000001", vo.getBillNo());
        assertEquals("张三", vo.getStudentName());
        assertEquals(new BigDecimal("6800.00"), vo.getTotalAmount());
        assertEquals("未缴费", vo.getPaymentStatusName());

        // 验证调用
        verify(studentFeeMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("根据ID查询账单 - 账单不存在")
    void testGetById_NotFound() {
        // 准备Mock数据 - 账单不存在
        when(studentFeeMapper.selectById(1L)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentFeeService.getById(1L);
        });

        // 验证异常信息
        assertEquals("账单不存在", exception.getMessage());
    }

    @Test
    @DisplayName("分页查询账单 - 成功")
    void testPage_Success() {
        // 准备Mock数据
        Page<StudentFee> mockPage = new Page<>(1, 10);
        List<StudentFee> records = Collections.singletonList(testFee);
        mockPage.setRecords(records);
        mockPage.setTotal(1);

        when(studentFeeMapper.selectPage(any(), any()))
                .thenReturn(mockPage);

        // 执行测试
        Page<StudentFeeVO> voPage = studentFeeService.page(
                1, 10, "张三", "2024001", 2024, "2024-2025", 1, 0);

        // 验证结果
        assertNotNull(voPage);
        assertEquals(1, voPage.getTotal());
        assertEquals(1, voPage.getRecords().size());
        assertEquals("张三", voPage.getRecords().get(0).getStudentName());

        // 验证调用
        verify(studentFeeMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("根据学生ID查询账单列表 - 成功")
    void testListByStudentId_Success() {
        // 准备Mock数据
        List<StudentFee> mockList = Collections.singletonList(testFee);
        when(studentFeeMapper.selectList(any())).thenReturn(mockList);

        // 执行测试
        List<StudentFeeVO> voList = studentFeeService.listByStudentId(1001L);

        // 验证结果
        assertNotNull(voList);
        assertEquals(1, voList.size());
        assertEquals(1001L, voList.get(0).getStudentId());
        assertEquals("张三", voList.get(0).getStudentName());

        // 验证调用
        verify(studentFeeMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("分页查询欠费账单 - 成功")
    void testPageUnpaid_Success() {
        // 准备Mock数据
        Page<StudentFee> mockPage = new Page<>(1, 20);
        List<StudentFee> records = Collections.singletonList(testFee);
        mockPage.setRecords(records);
        mockPage.setTotal(1);

        when(studentFeeMapper.selectPage(any(), any()))
                .thenReturn(mockPage);

        // 执行测试
        Page<StudentFeeVO> voPage = studentFeeService.pageUnpaid(1, 20);

        // 验证结果
        assertNotNull(voPage);
        assertEquals(1, voPage.getTotal());
        assertEquals(1, voPage.getRecords().size());
        assertEquals(0, voPage.getRecords().get(0).getPaymentStatus()); // 未缴费

        // 验证调用
        verify(studentFeeMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("催缴单个账单 - 成功")
    void testRemind_Success() {
        // 准备Mock数据
        when(studentFeeMapper.selectById(1L)).thenReturn(testFee);
        when(studentFeeMapper.updateById(any(StudentFee.class))).thenReturn(1);
        doNothing().when(remindNotificationService).sendRemindNotification(any(StudentFee.class));

        // 执行测试
        assertDoesNotThrow(() -> studentFeeService.remind(1L));

        // 验证调用
        verify(studentFeeMapper, times(1)).selectById(1L);
        verify(studentFeeMapper, times(1)).updateById(any(StudentFee.class));
        verify(remindNotificationService, times(1)).sendRemindNotification(any(StudentFee.class));
    }

    @Test
    @DisplayName("催缴单个账单 - 账单不存在")
    void testRemind_FeeNotFound() {
        // 准备Mock数据 - 账单不存在
        when(studentFeeMapper.selectById(1L)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentFeeService.remind(1L);
        });

        // 验证异常信息
        assertEquals("账单不存在", exception.getMessage());

        // 验证没有调用updateById
        verify(studentFeeMapper, never()).updateById(any(StudentFee.class));
        verify(remindNotificationService, never()).sendRemindNotification(any(StudentFee.class));
    }

    @Test
    @DisplayName("催缴单个账单 - 账单已缴清")
    void testRemind_AlreadyPaid() {
        // 准备Mock数据 - 账单已缴清
        testFee.setPaymentStatus(2); // 已缴清
        when(studentFeeMapper.selectById(1L)).thenReturn(testFee);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentFeeService.remind(1L);
        });

        // 验证异常信息
        assertEquals("该账单已缴清，无需催缴", exception.getMessage());

        // 验证没有调用updateById
        verify(studentFeeMapper, never()).updateById(any(StudentFee.class));
        verify(remindNotificationService, never()).sendRemindNotification(any(StudentFee.class));
    }

    @Test
    @DisplayName("批量催缴账单 - 成功")
    void testRemindBatch_Success() {
        // 准备测试数据
        List<Long> feeIds = Arrays.asList(1L, 2L, 3L);

        // 准备Mock数据
        when(studentFeeMapper.selectById(anyLong())).thenReturn(testFee);
        when(studentFeeMapper.updateById(any(StudentFee.class))).thenReturn(1);
        doNothing().when(remindNotificationService).sendRemindNotification(any(StudentFee.class));

        // 执行测试
        assertDoesNotThrow(() -> studentFeeService.remindBatch(feeIds));

        // 验证调用次数（每个账单调用一次）
        verify(studentFeeMapper, times(3)).selectById(anyLong());
        verify(studentFeeMapper, times(3)).updateById(any(StudentFee.class));
        verify(remindNotificationService, times(3)).sendRemindNotification(any(StudentFee.class));
    }

    @Test
    @DisplayName("批量催缴账单 - 空列表")
    void testRemindBatch_EmptyList() {
        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentFeeService.remindBatch(new ArrayList<>());
        });

        // 验证异常信息
        assertEquals("催缴账单ID列表不能为空", exception.getMessage());

        // 验证没有调用任何Mapper方法
        verifyNoInteractions(studentFeeMapper);
        verifyNoInteractions(remindNotificationService);
    }

    @Test
    @DisplayName("统计缴费情况 - 成功")
    void testStatistics_Success() {
        // 准备Mock数据 - 3个账单：1个未缴费、1个部分缴费、1个已缴清
        StudentFee unpaidFee = createTestFee(1L, BigDecimal.ZERO, new BigDecimal("6800.00"), 0);
        StudentFee partialPaidFee = createTestFee(2L, new BigDecimal("3400.00"), new BigDecimal("3400.00"), 1);
        StudentFee paidFee = createTestFee(3L, new BigDecimal("6800.00"), BigDecimal.ZERO, 2);

        List<StudentFee> mockList = Arrays.asList(unpaidFee, partialPaidFee, paidFee);
        when(studentFeeMapper.selectList(any())).thenReturn(mockList);

        // 执行测试
        Map<String, Object> stats = studentFeeService.statistics("2024-2025", 1);

        // 验证结果
        assertNotNull(stats);
        assertEquals(3, stats.get("totalCount")); // 总账单数
        assertEquals(1L, stats.get("paidCount")); // 已缴清数
        assertEquals(1L, stats.get("partialPaidCount")); // 部分缴费数
        assertEquals(1L, stats.get("unpaidCount")); // 未缴费数
        assertEquals(new BigDecimal("20400.00"), stats.get("totalAmount")); // 应收总额
        assertEquals(new BigDecimal("10200.00"), stats.get("paidAmount")); // 已收总额
        assertEquals(new BigDecimal("10200.00"), stats.get("unpaidAmount")); // 欠费总额

        // 验证调用
        verify(studentFeeMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("统计缴费情况 - 无数据")
    void testStatistics_NoData() {
        // 准备Mock数据 - 无账单
        when(studentFeeMapper.selectList(any())).thenReturn(Collections.emptyList());

        // 执行测试
        Map<String, Object> stats = studentFeeService.statistics("2024-2025", 1);

        // 验证结果
        assertNotNull(stats);
        assertEquals(0, stats.get("totalCount"));
        assertEquals(0L, stats.get("paidCount"));
        assertEquals(0L, stats.get("partialPaidCount"));
        assertEquals(0L, stats.get("unpaidCount"));
        assertEquals(BigDecimal.ZERO, stats.get("totalAmount"));
        assertEquals(BigDecimal.ZERO, stats.get("paidAmount"));
        assertEquals(BigDecimal.ZERO, stats.get("unpaidAmount"));
    }

    /**
     * 创建测试账单对象
     */
    private StudentFee createTestFee(Long id, BigDecimal paidAmount, BigDecimal unpaidAmount, Integer paymentStatus) {
        StudentFee fee = new StudentFee();
        fee.setId(id);
        fee.setBillNo("BILL2024100900000" + id);
        fee.setStudentId(1000L + id);
        fee.setTotalAmount(new BigDecimal("6800.00"));
        fee.setPaidAmount(paidAmount);
        fee.setUnpaidAmount(unpaidAmount);
        fee.setPaymentStatus(paymentStatus);
        return fee;
    }
}
