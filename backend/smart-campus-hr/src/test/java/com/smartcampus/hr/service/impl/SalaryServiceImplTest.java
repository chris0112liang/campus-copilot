package com.smartcampus.hr.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.hr.BaseTest;
import com.smartcampus.hr.dto.SalaryAdjustmentDTO;
import com.smartcampus.hr.dto.SalaryDTO;
import com.smartcampus.hr.entity.Employee;
import com.smartcampus.hr.entity.Salary;
import com.smartcampus.hr.entity.SalaryAdjustment;
import com.smartcampus.hr.mapper.EmployeeMapper;
import com.smartcampus.hr.mapper.SalaryAdjustmentMapper;
import com.smartcampus.hr.mapper.SalaryMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 薪资服务测试类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("薪资服务测试")
class SalaryServiceImplTest extends BaseTest {

    @Mock
    private SalaryMapper salaryMapper;

    @Mock
    private SalaryAdjustmentMapper adjustmentMapper;

    @Mock
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private SalaryServiceImpl salaryService;

    private SalaryDTO testSalaryDTO;
    private Salary testSalary;
    private Employee testEmployee;

    @BeforeEach
    @Override
    public void setUp() {
        // 准备薪资测试数据
        testSalaryDTO = new SalaryDTO();
        testSalaryDTO.setEmployeeId(1L);
        testSalaryDTO.setSalaryYear(2025);
        testSalaryDTO.setSalaryMonth(1);
        testSalaryDTO.setBasicSalary(new BigDecimal("10000"));
        testSalaryDTO.setPerformanceBonus(new BigDecimal("2000"));
        testSalaryDTO.setAllowance(new BigDecimal("500"));
        testSalaryDTO.setOvertimePay(new BigDecimal("300"));
        testSalaryDTO.setSocialInsurance(new BigDecimal("1000"));
        testSalaryDTO.setHousingFund(new BigDecimal("1200"));
        testSalaryDTO.setTaxAmount(new BigDecimal("800"));

        testSalary = new Salary();
        testSalary.setId(1L);
        testSalary.setEmployeeId(1L);
        testSalary.setSalaryYear(2025);
        testSalary.setSalaryMonth(1);
        testSalary.setBasicSalary(new BigDecimal("10000"));
        testSalary.setPerformanceBonus(new BigDecimal("2000"));
        testSalary.setAllowance(new BigDecimal("500"));
        testSalary.setOvertimePay(new BigDecimal("300"));
        testSalary.setSocialInsurance(new BigDecimal("1000"));
        testSalary.setHousingFund(new BigDecimal("1200"));
        testSalary.setTaxAmount(new BigDecimal("800"));
        testSalary.setActualSalary(new BigDecimal("9800"));
        testSalary.setPaymentStatus(0); // 待发放

        testEmployee = new Employee();
        testEmployee.setId(1L);
        testEmployee.setEmployeeCode("EMP001");
        testEmployee.setName("张三");
    }

    @Test
    @DisplayName("生成工资条 - 成功")
    void testGenerateSalary_Success() {
        // 准备Mock数据
        when(employeeMapper.selectById(1L)).thenReturn(testEmployee);
        doAnswer(invocation -> {
            Salary salary = invocation.getArgument(0);
            salary.setId(1L);
            return 1;
        }).when(salaryMapper).insert(any(Salary.class));

        // 执行测试
        Long id = salaryService.generateSalary(testSalaryDTO);

        // 验证结果
        assertNotNull(id);
        assertEquals(1L, id);

        // 验证调用
        verify(employeeMapper, times(1)).selectById(1L);
        verify(salaryMapper, times(1)).insert(any(Salary.class));
    }

    @Test
    @DisplayName("生成工资条 - 计算准确性验证")
    void testGenerateSalary_CalculationAccuracy() {
        // 准备Mock数据
        when(employeeMapper.selectById(1L)).thenReturn(testEmployee);
        doAnswer(invocation -> {
            Salary salary = invocation.getArgument(0);
            // 验证实发工资 = 基本工资 + 绩效 + 补贴 + 加班费 - 社保 - 公积金 - 个税
            // 10000 + 2000 + 500 + 300 - 1000 - 1200 - 800 = 9800
            assertEquals(new BigDecimal("9800"), salary.getActualSalary());
            salary.setId(1L);
            return 1;
        }).when(salaryMapper).insert(any(Salary.class));

        // 执行测试
        Long id = salaryService.generateSalary(testSalaryDTO);

        // 验证结果
        assertNotNull(id);
        verify(salaryMapper, times(1)).insert(any(Salary.class));
    }

    @Test
    @DisplayName("批量生成工资条 - 成功")
    void testBatchGenerateSalary_Success() {
        // 准备Mock数据 - 2个员工
        List<Employee> employees = new ArrayList<>();
        employees.add(testEmployee);
        Employee emp2 = new Employee();
        emp2.setId(2L);
        emp2.setEmployeeCode("EMP002");
        employees.add(emp2);

        when(employeeMapper.selectList(any())).thenReturn(employees);
        // Mock selectById for generateSalary method calls
        when(employeeMapper.selectById(1L)).thenReturn(testEmployee);
        when(employeeMapper.selectById(2L)).thenReturn(emp2);
        doAnswer(invocation -> {
            Salary salary = invocation.getArgument(0);
            salary.setId(salary.getEmployeeId()); // 模拟生成ID
            return 1;
        }).when(salaryMapper).insert(any(Salary.class));

        // 执行测试
        List<Long> ids = salaryService.batchGenerateSalary(2025, 1);

        // 验证结果
        assertNotNull(ids);
        assertEquals(2, ids.size());

        // 验证调用
        verify(employeeMapper, times(1)).selectList(any());
        verify(salaryMapper, times(2)).insert(any(Salary.class));
    }

    @Test
    @DisplayName("发放工资 - 成功")
    void testPaySalary_Success() {
        // 准备Mock数据
        testSalary.setPaymentStatus(0); // 待发放
        when(salaryMapper.selectById(1L)).thenReturn(testSalary);
        doReturn(1).when(salaryMapper).updateById(any(Salary.class));

        // 执行测试
        assertDoesNotThrow(() -> salaryService.paySalary(1L));

        // 验证调用
        verify(salaryMapper, times(1)).selectById(1L);
        verify(salaryMapper, times(1)).updateById(any(Salary.class));
    }

    @Test
    @DisplayName("查询工资条 - 详情")
    void testGetSalaryById_Success() {
        // 准备Mock数据
        when(salaryMapper.selectById(1L)).thenReturn(testSalary);

        // 执行测试
        Salary result = salaryService.getSalaryById(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(new BigDecimal("10000"), result.getBasicSalary());
        assertEquals(new BigDecimal("9800"), result.getActualSalary());

        // 验证调用
        verify(salaryMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("查询员工工资历史 - 成功")
    void testGetEmployeeSalaryHistory_Success() {
        // 准备Mock数据
        List<Salary> salaries = new ArrayList<>();
        salaries.add(testSalary);
        when(salaryMapper.selectList(any())).thenReturn(salaries);

        // 执行测试
        List<Salary> result = salaryService.getEmployeeSalaryHistory(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());

        // 验证调用
        verify(salaryMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("薪资调整申请 - 提交")
    void testApplyAdjustment_Success() {
        // 准备测试数据
        SalaryAdjustmentDTO dto = new SalaryAdjustmentDTO();
        dto.setEmployeeId(1L);
        dto.setOldSalary(new BigDecimal("10000"));
        dto.setNewSalary(new BigDecimal("12000"));
        dto.setAdjustmentReason("绩效优秀");

        // 准备Mock数据
        when(employeeMapper.selectById(1L)).thenReturn(testEmployee);
        doAnswer(invocation -> {
            SalaryAdjustment adjustment = invocation.getArgument(0);
            adjustment.setId(1L);
            return 1;
        }).when(adjustmentMapper).insert(any(SalaryAdjustment.class));

        // 执行测试
        Long id = salaryService.applyAdjustment(dto);

        // 验证结果
        assertNotNull(id);
        assertEquals(1L, id);

        // 验证调用
        verify(employeeMapper, times(1)).selectById(1L);
        verify(adjustmentMapper, times(1)).insert(any(SalaryAdjustment.class));
    }

    @Test
    @DisplayName("薪资调整审批 - 通过")
    void testApproveAdjustment_Approved() {
        // 准备Mock数据
        SalaryAdjustment adjustment = new SalaryAdjustment();
        adjustment.setId(1L);
        adjustment.setEmployeeId(1L);
        adjustment.setOldSalary(new BigDecimal("10000"));
        adjustment.setNewSalary(new BigDecimal("12000"));
        adjustment.setApprovalStatus(0); // 待审批

        when(adjustmentMapper.selectById(1L)).thenReturn(adjustment);
        doReturn(1).when(adjustmentMapper).updateById(any(SalaryAdjustment.class));

        // 执行测试
        assertDoesNotThrow(() -> salaryService.approveAdjustment(1L, true, "同意调薪"));

        // 验证调用
        verify(adjustmentMapper, times(1)).selectById(1L);
        verify(adjustmentMapper, times(1)).updateById(any(SalaryAdjustment.class));
    }

    @Test
    @DisplayName("计算实发工资 - 准确性验证")
    void testCalculateActualSalary_Success() {
        // 准备Mock数据
        when(salaryMapper.selectById(1L)).thenReturn(testSalary);
        doReturn(1).when(salaryMapper).updateById(any(Salary.class));

        // 执行测试
        assertDoesNotThrow(() -> salaryService.calculateActualSalary(1L));

        // 验证调用
        verify(salaryMapper, times(1)).selectById(1L);
        verify(salaryMapper, times(1)).updateById(any(Salary.class));
    }

    @Test
    @DisplayName("发放工资 - 失败（已发放）")
    void testPaySalary_AlreadyPaid() {
        // 准备Mock数据 - 已发放
        testSalary.setPaymentStatus(1); // 已发放
        when(salaryMapper.selectById(1L)).thenReturn(testSalary);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            salaryService.paySalary(1L);
        });

        assertEquals("工资已发放，不能重复发放", exception.getMessage());
        verify(salaryMapper, times(1)).selectById(1L);
        verify(salaryMapper, never()).updateById(any(Salary.class));
    }
}
