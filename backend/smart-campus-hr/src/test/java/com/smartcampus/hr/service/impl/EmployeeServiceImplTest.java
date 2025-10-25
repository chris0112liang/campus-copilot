package com.smartcampus.hr.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.hr.BaseTest;
import com.smartcampus.hr.dto.EmployeeDTO;
import com.smartcampus.hr.dto.ResignationDTO;
import com.smartcampus.hr.entity.Employee;
import com.smartcampus.hr.entity.EmployeeOnboarding;
import com.smartcampus.hr.entity.EmployeeResignation;
import com.smartcampus.hr.mapper.EmployeeMapper;
import com.smartcampus.hr.mapper.EmployeeOnboardingMapper;
import com.smartcampus.hr.mapper.EmployeeResignationMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.doAnswer;

/**
 * 员工档案服务测试类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("员工档案服务测试")
class EmployeeServiceImplTest extends BaseTest {

    @Mock
    private EmployeeMapper employeeMapper;

    @Mock
    private EmployeeOnboardingMapper onboardingMapper;

    @Mock
    private EmployeeResignationMapper resignationMapper;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private EmployeeDTO testDTO;
    private Employee testEntity;

    @BeforeEach
    @Override
    public void setUp() {
        ReflectionTestUtils.setField(employeeService, "baseMapper", employeeMapper);

        // 准备测试数据
        testDTO = new EmployeeDTO();
        testDTO.setEmployeeCode("EMP001");
        testDTO.setName("张三");
        testDTO.setIdCard("110101199001011234");
        testDTO.setPhone("13800138001");
        testDTO.setEmail("zhangsan@example.com");
        testDTO.setDepartmentId(1L);
        testDTO.setPositionId(1L);
        testDTO.setHireDate(LocalDate.now());
        testDTO.setProbationEndDate(LocalDate.now().plusMonths(3));
        testDTO.setEmployeeStatus(0); // 试用期
        testDTO.setEmployeeType(0); // 全职
        testDTO.setContractStartDate(LocalDate.now());
        testDTO.setContractEndDate(LocalDate.now().plusYears(3));

        testEntity = new Employee();
        testEntity.setId(1L);
        testEntity.setEmployeeCode("EMP001");
        testEntity.setName("张三");
        testEntity.setIdCard("110101199001011234");
        testEntity.setPhone("13800138001");
        testEntity.setEmail("zhangsan@example.com");
        testEntity.setDepartmentId(1L);
        testEntity.setPositionId(1L);
        testEntity.setHireDate(LocalDate.now());
        testEntity.setProbationEndDate(LocalDate.now().plusMonths(3));
        testEntity.setEmployeeStatus(0);
        testEntity.setEmployeeType(0);
        testEntity.setContractStartDate(LocalDate.now());
        testEntity.setContractEndDate(LocalDate.now().plusYears(3));
    }

    @Test
    @DisplayName("新增员工 - 成功")
    void testAdd_Success() {
        // 准备Mock数据 - 不存在重复工号
        when(employeeMapper.selectOne(any())).thenReturn(null);
        doAnswer(invocation -> {
            Employee employee = invocation.getArgument(0);
            employee.setId(1L);
            return 1;
        }).when(employeeMapper).insert(any(Employee.class));

        // 执行测试
        Long id = employeeService.add(testDTO);

        // 验证结果
        assertNotNull(id);
        assertEquals(1L, id);

        // 验证调用
        verify(employeeMapper, times(1)).selectOne(any());
        verify(employeeMapper, times(1)).insert(any(Employee.class));
    }

    @Test
    @DisplayName("新增员工 - 工号重复校验")
    void testAdd_DuplicateEmployeeCode() {
        // 准备Mock数据 - 存在重复工号
        when(employeeMapper.selectOne(any())).thenReturn(testEntity);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            employeeService.add(testDTO);
        });

        assertEquals("工号已存在", exception.getMessage());
        verify(employeeMapper, times(1)).selectOne(any());
        verify(employeeMapper, never()).insert(any(Employee.class));
    }

    @Test
    @DisplayName("修改员工 - 成功")
    void testUpdate_Success() {
        testDTO.setId(1L);

        // 准备Mock数据
        when(employeeMapper.selectById(1L)).thenReturn(testEntity);
        doReturn(1).when(employeeMapper).updateById(any(Employee.class));

        // 执行测试
        assertDoesNotThrow(() -> employeeService.update(testDTO));

        // 验证调用
        verify(employeeMapper, times(1)).selectById(1L);
        verify(employeeMapper, times(1)).updateById(any(Employee.class));
    }

    @Test
    @DisplayName("删除员工 - 成功")
    void testDelete_Success() {
        // 准备Mock数据
        when(employeeMapper.selectById(1L)).thenReturn(testEntity);
        when(employeeMapper.deleteById(1L)).thenReturn(1);

        // 执行测试
        assertDoesNotThrow(() -> employeeService.delete(1L));

        // 验证调用
        verify(employeeMapper, times(1)).selectById(1L);
        verify(employeeMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("查询员工详情 - 成功")
    void testGetById_Success() {
        // 准备Mock数据
        when(employeeMapper.selectById(1L)).thenReturn(testEntity);

        // 执行测试
        Employee result = employeeService.getById(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals("EMP001", result.getEmployeeCode());
        assertEquals("张三", result.getName());

        // 验证调用
        verify(employeeMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("员工入职 - 成功")
    void testOnboard_Success() {
        // 准备Mock数据
        when(employeeMapper.selectById(1L)).thenReturn(testEntity);
        doAnswer(invocation -> {
            EmployeeOnboarding onboarding = invocation.getArgument(0);
            onboarding.setId(1L);
            return 1;
        }).when(onboardingMapper).insert(any(EmployeeOnboarding.class));

        // 执行测试
        assertDoesNotThrow(() -> employeeService.onboard(1L, 3));

        // 验证调用
        verify(employeeMapper, times(1)).selectById(1L);
        verify(onboardingMapper, times(1)).insert(any(EmployeeOnboarding.class));
    }

    @Test
    @DisplayName("员工转正 - 成功（试用期满）")
    void testConvertToRegular_Success() {
        // 准备Mock数据 - 试用期已满
        testEntity.setProbationEndDate(LocalDate.now().minusDays(1));
        testEntity.setEmployeeStatus(0); // 试用期
        when(employeeMapper.selectById(1L)).thenReturn(testEntity);
        doReturn(1).when(employeeMapper).updateById(any(Employee.class));

        // 执行测试
        assertDoesNotThrow(() -> employeeService.convertToRegular(1L));

        // 验证调用
        verify(employeeMapper, times(1)).selectById(1L);
        verify(employeeMapper, times(1)).updateById(any(Employee.class));
    }

    @Test
    @DisplayName("员工转正 - 失败（试用期未满）")
    void testConvertToRegular_ProbationNotOver() {
        // 准备Mock数据 - 试用期未满
        testEntity.setProbationEndDate(LocalDate.now().plusDays(30));
        testEntity.setEmployeeStatus(0); // 试用期
        when(employeeMapper.selectById(1L)).thenReturn(testEntity);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            employeeService.convertToRegular(1L);
        });

        assertEquals("试用期未满，不能转正", exception.getMessage());
        verify(employeeMapper, times(1)).selectById(1L);
        verify(employeeMapper, never()).updateById(any(Employee.class));
    }

    @Test
    @DisplayName("离职申请 - 成功")
    void testApplyResignation_Success() {
        // 准备测试数据
        ResignationDTO dto = new ResignationDTO();
        dto.setEmployeeId(1L);
        dto.setResignationType(0); // 主动离职
        dto.setResignationDate(LocalDate.now().plusMonths(1));
        dto.setApplyDate(LocalDate.now());
        dto.setReason("个人原因");

        // 准备Mock数据
        when(employeeMapper.selectById(1L)).thenReturn(testEntity);
        doAnswer(invocation -> {
            EmployeeResignation resignation = invocation.getArgument(0);
            resignation.setId(1L);
            return 1;
        }).when(resignationMapper).insert(any(EmployeeResignation.class));

        // 执行测试
        Long id = employeeService.applyResignation(dto);

        // 验证结果
        assertNotNull(id);
        assertEquals(1L, id);

        // 验证调用
        verify(employeeMapper, times(1)).selectById(1L);
        verify(resignationMapper, times(1)).insert(any(EmployeeResignation.class));
    }

    @Test
    @DisplayName("离职审批 - 通过")
    void testApproveResignation_Approved() {
        // 准备Mock数据
        EmployeeResignation resignation = new EmployeeResignation();
        resignation.setId(1L);
        resignation.setEmployeeId(1L);
        resignation.setApprovalStatus(0); // 待审批

        when(resignationMapper.selectById(1L)).thenReturn(resignation);
        doReturn(1).when(resignationMapper).updateById(any(EmployeeResignation.class));

        // 执行测试
        assertDoesNotThrow(() -> employeeService.approveResignation(1L, true, "同意离职"));

        // 验证调用
        verify(resignationMapper, times(1)).selectById(1L);
        verify(resignationMapper, times(1)).updateById(any(EmployeeResignation.class));
    }

    @Test
    @DisplayName("离职审批 - 拒绝")
    void testApproveResignation_Rejected() {
        // 准备Mock数据
        EmployeeResignation resignation = new EmployeeResignation();
        resignation.setId(1L);
        resignation.setEmployeeId(1L);
        resignation.setApprovalStatus(0); // 待审批

        when(resignationMapper.selectById(1L)).thenReturn(resignation);
        doReturn(1).when(resignationMapper).updateById(any(EmployeeResignation.class));

        // 执行测试
        assertDoesNotThrow(() -> employeeService.approveResignation(1L, false, "不同意离职"));

        // 验证调用
        verify(resignationMapper, times(1)).selectById(1L);
        verify(resignationMapper, times(1)).updateById(any(EmployeeResignation.class));
    }

    @Test
    @DisplayName("离职交接 - 确认")
    void testConfirmHandover_Success() {
        // 准备Mock数据
        EmployeeResignation resignation = new EmployeeResignation();
        resignation.setId(1L);
        resignation.setEmployeeId(1L);
        resignation.setApprovalStatus(1); // 已通过
        resignation.setHandoverStatus(0); // 待交接

        when(resignationMapper.selectById(1L)).thenReturn(resignation);
        doReturn(1).when(resignationMapper).updateById(any(EmployeeResignation.class));

        // 执行测试
        assertDoesNotThrow(() -> employeeService.confirmHandover(1L));

        // 验证调用
        verify(resignationMapper, times(1)).selectById(1L);
        verify(resignationMapper, times(1)).updateById(any(EmployeeResignation.class));
    }

    @Test
    @DisplayName("离职结算 - 完成")
    void testSettleResignation_Success() {
        // 准备Mock数据
        EmployeeResignation resignation = new EmployeeResignation();
        resignation.setId(1L);
        resignation.setEmployeeId(1L);
        resignation.setApprovalStatus(1); // 已通过
        resignation.setHandoverStatus(1); // 已交接
        resignation.setSettlementStatus(0); // 待结算

        when(resignationMapper.selectById(1L)).thenReturn(resignation);
        when(employeeMapper.selectById(1L)).thenReturn(testEntity);
        doReturn(1).when(resignationMapper).updateById(any(EmployeeResignation.class));
        doReturn(1).when(employeeMapper).updateById(any(Employee.class));

        // 执行测试
        assertDoesNotThrow(() -> employeeService.settleResignation(1L));

        // 验证调用
        verify(resignationMapper, times(1)).selectById(1L);
        verify(employeeMapper, times(1)).selectById(1L);
        verify(resignationMapper, times(1)).updateById(any(EmployeeResignation.class));
        verify(employeeMapper, times(1)).updateById(any(Employee.class));
    }
}
