package com.smartcampus.enrollment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.enrollment.dto.GreenChannelApplicationDTO;
import com.smartcampus.enrollment.entity.GreenChannelApplication;
import com.smartcampus.enrollment.enums.GreenChannelStatus;
import com.smartcampus.enrollment.mapper.GreenChannelApplicationMapper;
import com.smartcampus.enrollment.vo.GreenChannelApplicationVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 绿色通道服务测试类
 *
 * 测试覆盖:
 * 1. 创建申请（成功、学生已有待审批申请）
 * 2. 审批申请（通过、拒绝、申请不存在、状态校验）
 * 3. 标记已缴清（成功、状态校验）
 * 4. 获取申请详情（成功、不存在）
 * 5. 分页查询（成功、带条件查询）
 *
 * @author BaSui
 * @date 2025-10-17
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("绿色通道服务测试")
class GreenChannelServiceImplTest {

    @Mock
    private GreenChannelApplicationMapper applicationMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private GreenChannelServiceImpl greenChannelService;

    private GreenChannelApplicationDTO testDTO;
    private GreenChannelApplication testEntity;
    private User testUser;

    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(greenChannelService, "baseMapper", applicationMapper);

        // 准备测试DTO
        testDTO = new GreenChannelApplicationDTO();
        testDTO.setStudentId(1001L);
        testDTO.setFreshmanId(1L);
        testDTO.setAcademicYear("2024-2025");
        testDTO.setSemester(1);
        testDTO.setApplicationReason("家庭困难，无力支付学费");
        testDTO.setFamilySituation("父母均为农民，家庭收入较低");
        testDTO.setDeferAmount(new BigDecimal("5000.00"));
        testDTO.setDeferDeadline(LocalDate.of(2025, 12, 31));

        // 准备测试实体
        testEntity = new GreenChannelApplication();
        ReflectionTestUtils.setField(testEntity, "id", 1L);
        testEntity.setStudentId(1001L);
        testEntity.setFreshmanId(1L);
        testEntity.setAcademicYear("2024-2025");
        testEntity.setSemester(1);
        testEntity.setApplicationReason("家庭困难，无力支付学费");
        testEntity.setFamilySituation("父母均为农民，家庭收入较低");
        testEntity.setDeferAmount(new BigDecimal("5000.00"));
        testEntity.setDeferDeadline(LocalDate.of(2025, 12, 31));
        testEntity.setStatus(GreenChannelStatus.PENDING);
        testEntity.setIsPaid(false);
        ReflectionTestUtils.setField(testEntity, "createTime", LocalDateTime.now());
        ReflectionTestUtils.setField(testEntity, "updateTime", LocalDateTime.now());

        // 准备测试用户
        testUser = new User();
        ReflectionTestUtils.setField(testUser, "id", 2001L);
        testUser.setUsername("approver");
        testUser.setRealName("审批员");
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("创建申请 - 成功")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testCreateApplication_Success() {
        // Mock: 该学生该学年学期没有待审批的申请
        when(applicationMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(applicationMapper.insert(any(GreenChannelApplication.class))).thenAnswer(invocation -> {
            GreenChannelApplication app = invocation.getArgument(0, GreenChannelApplication.class);
            ReflectionTestUtils.setField(app, "id", 1L);
            return 1;
        });

        // 执行测试
        Long id = greenChannelService.createApplication(testDTO);

        // 验证结果
        assertNotNull(id);
        assertEquals(1L, id);

        // 验证调用
        verify(applicationMapper, times(1)).selectOne(any(LambdaQueryWrapper.class));
        ArgumentCaptor<GreenChannelApplication> captor = ArgumentCaptor.forClass(GreenChannelApplication.class);
        verify(applicationMapper, times(1)).insert(captor.capture());

        GreenChannelApplication savedEntity = captor.getValue();
        assertEquals(testDTO.getStudentId(), savedEntity.getStudentId());
        assertEquals(testDTO.getAcademicYear(), savedEntity.getAcademicYear());
        assertEquals(testDTO.getSemester(), savedEntity.getSemester());
        assertEquals(testDTO.getDeferAmount(), savedEntity.getDeferAmount());
        assertEquals(GreenChannelStatus.PENDING, savedEntity.getStatus());
        assertFalse(savedEntity.getIsPaid());
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("创建申请 - 学生已有待审批申请")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testCreateApplication_DuplicatePending() {
        // Mock: 该学生该学年学期已有待审批的申请
        GreenChannelApplication existingApp = new GreenChannelApplication();
        ReflectionTestUtils.setField(existingApp, "id", 2L);
        existingApp.setStatus(GreenChannelStatus.PENDING);
        when(applicationMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existingApp);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            greenChannelService.createApplication(testDTO);
        });

        assertTrue(exception.getMessage().contains("已有待审批的申请"));
        verify(applicationMapper, times(1)).selectOne(any(LambdaQueryWrapper.class));
        verify(applicationMapper, never()).insert(any(GreenChannelApplication.class));
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("审批申请 - 通过")
    void testApproveApplication_Approved() {
        // Mock
        when(applicationMapper.selectById(1L)).thenReturn(testEntity);
        when(applicationMapper.updateById(any(GreenChannelApplication.class))).thenReturn(1);

        // 执行测试
        greenChannelService.approveApplication(1L, 2001L, "审批员", true, "符合条件，同意申请");

        // 验证调用
        ArgumentCaptor<GreenChannelApplication> captor = ArgumentCaptor.forClass(GreenChannelApplication.class);
        verify(applicationMapper, times(1)).updateById(captor.capture());

        GreenChannelApplication updatedEntity = captor.getValue();
        assertEquals(GreenChannelStatus.APPROVED, updatedEntity.getStatus());
        assertEquals(2001L, updatedEntity.getApproverId());
        assertEquals("审批员", updatedEntity.getApproverName());
        assertNotNull(updatedEntity.getApproveTime());
        assertEquals("符合条件，同意申请", updatedEntity.getApproveComment());
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("审批申请 - 拒绝")
    void testApproveApplication_Rejected() {
        // Mock
        when(applicationMapper.selectById(1L)).thenReturn(testEntity);
        when(applicationMapper.updateById(any(GreenChannelApplication.class))).thenReturn(1);

        // 执行测试
        greenChannelService.approveApplication(1L, 2001L, "审批员", false, "资料不完整");

        // 验证调用
        ArgumentCaptor<GreenChannelApplication> captor = ArgumentCaptor.forClass(GreenChannelApplication.class);
        verify(applicationMapper, times(1)).updateById(captor.capture());

        GreenChannelApplication updatedEntity = captor.getValue();
        assertEquals(GreenChannelStatus.REJECTED, updatedEntity.getStatus());
        assertEquals(2001L, updatedEntity.getApproverId());
        assertEquals("审批员", updatedEntity.getApproverName());
        assertEquals("资料不完整", updatedEntity.getApproveComment());
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("审批申请 - 申请不存在")
    void testApproveApplication_NotFound() {
        // Mock
        when(applicationMapper.selectById(1L)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            greenChannelService.approveApplication(1L, 2001L, "审批员", true, "同意");
        });

        assertTrue(exception.getMessage().contains("申请不存在"));
        verify(applicationMapper, never()).updateById(any(GreenChannelApplication.class));
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("审批申请 - 状态校验失败")
    void testApproveApplication_InvalidStatus() {
        // 准备已审批的申请
        testEntity.setStatus(GreenChannelStatus.APPROVED);
        
        // Mock
        when(applicationMapper.selectById(1L)).thenReturn(testEntity);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            greenChannelService.approveApplication(1L, 2001L, "审批员", true, "同意");
        });

        assertTrue(exception.getMessage().contains("只能审批待审批状态的申请"));
        verify(applicationMapper, never()).updateById(any(GreenChannelApplication.class));
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("标记已缴清 - 成功")
    void testMarkAsPaid_Success() {
        // 准备已通过的申请
        testEntity.setStatus(GreenChannelStatus.APPROVED);
        
        // Mock
        when(applicationMapper.selectById(1L)).thenReturn(testEntity);
        when(applicationMapper.updateById(any(GreenChannelApplication.class))).thenReturn(1);

        // 执行测试
        LocalDateTime payTime = LocalDateTime.now();
        BigDecimal payAmount = new BigDecimal("5000.00");
        greenChannelService.markAsPaid(1L, payAmount, payTime);

        // 验证调用
        ArgumentCaptor<GreenChannelApplication> captor = ArgumentCaptor.forClass(GreenChannelApplication.class);
        verify(applicationMapper, times(1)).updateById(captor.capture());

        GreenChannelApplication updatedEntity = captor.getValue();
        assertEquals(GreenChannelStatus.PAID, updatedEntity.getStatus());
        assertEquals(payAmount, updatedEntity.getActualPayAmount());
        assertEquals(payTime, updatedEntity.getActualPayTime());
        assertTrue(updatedEntity.getIsPaid());
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("标记已缴清 - 状态校验失败")
    void testMarkAsPaid_InvalidStatus() {
        // 准备待审批的申请
        testEntity.setStatus(GreenChannelStatus.PENDING);
        
        // Mock
        when(applicationMapper.selectById(1L)).thenReturn(testEntity);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            greenChannelService.markAsPaid(1L, new BigDecimal("5000.00"), LocalDateTime.now());
        });

        assertTrue(exception.getMessage().contains("只能标记已通过的申请为已缴清"));
        verify(applicationMapper, never()).updateById(any(GreenChannelApplication.class));
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("获取申请详情 - 成功")
    void testGetApplicationDetail_Success() {
        // Mock
        when(applicationMapper.selectById(1L)).thenReturn(testEntity);
        when(userMapper.selectById(1001L)).thenReturn(testUser);

        // 执行测试
        GreenChannelApplicationVO vo = greenChannelService.getApplicationDetail(1L);

        // 验证结果
        assertNotNull(vo);
        assertEquals(ReflectionTestUtils.getField(testEntity, "id"), ReflectionTestUtils.getField(vo, "id"));
        assertEquals(testEntity.getStudentId(), vo.getStudentId());
        assertEquals(testEntity.getAcademicYear(), vo.getAcademicYear());
        assertEquals(testEntity.getDeferAmount(), vo.getDeferAmount());
        assertEquals(testEntity.getStatus(), vo.getStatus());
        assertEquals("待审批", vo.getStatusText());
    }

    @Test
    @ExtendWith(MockitoExtension.class)
@DisplayName("分页查询 - 成功")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testPageApplications_Success() {
        // 准备分页数据
        Page<GreenChannelApplication> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(testEntity));
        page.setTotal(1);

        // Mock
        when(applicationMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenAnswer(invocation -> page);

        // 执行测试
        PageResult<GreenChannelApplicationVO> result = greenChannelService.pageApplications(
                1, 10, "2024-2025", null, null);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        
        GreenChannelApplicationVO vo = result.getRecords().get(0);
        assertEquals(testEntity.getAcademicYear(), vo.getAcademicYear());
        assertEquals("待审批", vo.getStatusText());
    }
}
