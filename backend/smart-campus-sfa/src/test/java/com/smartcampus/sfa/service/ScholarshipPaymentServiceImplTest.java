package com.smartcampus.sfa.service;
import com.smartcampus.sfa.BaseTest;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.sfa.entity.Scholarship;
import com.smartcampus.sfa.entity.ScholarshipApplication;
import com.smartcampus.sfa.enums.ApplicationStatus;
import com.smartcampus.sfa.mapper.ScholarshipApplicationMapper;
import com.smartcampus.sfa.mapper.ScholarshipMapper;
import com.smartcampus.sfa.service.impl.ScholarshipApplicationServiceImpl;
import com.smartcampus.sfa.vo.ScholarshipStatisticsVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 奖学金发放功能测试类 - TDD方式开发
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("奖学金发放功能测试")
class ScholarshipPaymentServiceImplTest extends BaseTest {

    @Mock
    private ScholarshipApplicationMapper applicationMapper;

    @Mock
    private ScholarshipMapper scholarshipMapper;

    @InjectMocks
    private ScholarshipApplicationServiceImpl applicationService;

    private ScholarshipApplication application;
    private Scholarship scholarship;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 准备奖学金数据
        scholarship = new Scholarship();
        scholarship.setId(1L);
        scholarship.setName("国家奖学金");
        scholarship.setAmount(new BigDecimal("8000.00"));

        // 准备申请数据
        application = new ScholarshipApplication();
        application.setId(1L);
        application.setScholarshipId(1L);
        application.setStudentId(1001L);
        application.setStudentName("张三");
        application.setStudentNo("2024001");
        application.setAcademicYear("2024-2025");
        application.setSemester("1");
        application.setStatus(ApplicationStatus.APPROVED);
        application.setCreateTime(LocalDateTime.now());
    }

    // ================== 批量发放测试 ==================

    @Test
    @DisplayName("测试1: 批量发放奖学金 - 成功（使用奖学金设置的金额）")
    void testPayScholarships_Success_UseScholarshipAmount() {
        // Given
        when(applicationMapper.selectById(1L)).thenReturn(application);
        when(scholarshipMapper.selectById(1L)).thenReturn(scholarship);
        when(applicationMapper.updateById(any(ScholarshipApplication.class))).thenReturn(1);

        // When
        applicationService.payScholarships(Arrays.asList(1L), null);

        // Then
        verify(applicationMapper, times(1)).updateById(argThat((ScholarshipApplication app) ->
                app.getStatus() == ApplicationStatus.PAID &&
                app.getPaidAmount().compareTo(new BigDecimal("8000.00")) == 0 &&
                app.getPaidTime() != null
        ));
    }

    @Test
    @DisplayName("测试2: 批量发放奖学金 - 成功（使用自定义金额）")
    void testPayScholarships_Success_UseCustomAmount() {
        // Given
        when(applicationMapper.selectById(1L)).thenReturn(application);
        // 不需要mock scholarshipMapper，因为使用自定义金额时不会查询
        when(applicationMapper.updateById(any(ScholarshipApplication.class))).thenReturn(1);

        BigDecimal customAmount = new BigDecimal("7500.00");

        // When
        applicationService.payScholarships(Arrays.asList(1L), customAmount);

        // Then
        verify(applicationMapper, times(1)).updateById(argThat((ScholarshipApplication app) ->
                app.getStatus() == ApplicationStatus.PAID &&
                app.getPaidAmount().compareTo(customAmount) == 0 &&
                app.getPaidTime() != null
        ));
    }

    @Test
    @DisplayName("测试3: 批量发放奖学金 - 状态不是已批准")
    void testPayScholarships_InvalidStatus_ThrowsException() {
        // Given: 申请还在待审核状态
        application.setStatus(ApplicationStatus.PENDING);
        when(applicationMapper.selectById(1L)).thenReturn(application);

        // When & Then
        assertThrows(BusinessException.class, () -> {
            applicationService.payScholarships(Arrays.asList(1L), null);
        }, "非已批准状态不能发放应抛出异常");

        verify(applicationMapper, never()).updateById(any(ScholarshipApplication.class));
    }

    @Test
    @DisplayName("测试4: 批量发放奖学金 - 批量操作成功")
    void testPayScholarships_BatchSuccess() {
        // Given: 多个已批准的申请
        ScholarshipApplication app1 = createApprovedApplication(1L);
        ScholarshipApplication app2 = createApprovedApplication(2L);

        when(applicationMapper.selectById(1L)).thenReturn(app1);
        when(applicationMapper.selectById(2L)).thenReturn(app2);
        when(scholarshipMapper.selectById(1L)).thenReturn(scholarship);
        when(applicationMapper.updateById(any(ScholarshipApplication.class))).thenReturn(1);

        // When
        applicationService.payScholarships(Arrays.asList(1L, 2L), null);

        // Then
        verify(applicationMapper, times(2)).updateById(argThat((ScholarshipApplication app) ->
                app.getStatus() == ApplicationStatus.PAID &&
                app.getPaidAmount() != null &&
                app.getPaidTime() != null
        ));
    }

    // ================== 查询发放记录测试 ==================

    @Test
    @DisplayName("测试5: 查询发放记录 - 成功（按学年学期查询）")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testListPaidApplications_Success_ByAcademicYearAndSemester() {
        // Given
        application.setStatus(ApplicationStatus.PAID);
        application.setPaidTime(LocalDateTime.now());
        application.setPaidAmount(new BigDecimal("8000.00"));

        when(applicationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(application));

        // When
        List<ScholarshipApplication> result = applicationService.listPaidApplications(
                null, "2024-2025", "1");

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(ApplicationStatus.PAID, result.get(0).getStatus());
        verify(applicationMapper, times(1)).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("测试6: 查询发放记录 - 成功（按奖学金ID查询）")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testListPaidApplications_Success_ByScholarshipId() {
        // Given
        application.setStatus(ApplicationStatus.PAID);
        when(applicationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(application));

        // When
        List<ScholarshipApplication> result = applicationService.listPaidApplications(
                1L, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(applicationMapper, times(1)).selectList(any(LambdaQueryWrapper.class));
    }

    // ================== 统计测试 ==================

    @Test
    @DisplayName("测试7: 统计奖学金发放情况 - 成功")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testGetStatistics_Success() {
        // Given: Mock各种申请状态的数量
        // 总申请数
        when(applicationMapper.selectCount(argThat((LambdaQueryWrapper<ScholarshipApplication> wrapper) -> true)))
                .thenReturn(10L);

        // 已批准数量
        when(applicationMapper.selectCount(argThat((LambdaQueryWrapper<ScholarshipApplication> wrapper) -> true)))
                .thenReturn(8L);

        // 已发放数量和金额
        ScholarshipApplication paidApp1 = createPaidApplication(1L, new BigDecimal("8000.00"));
        ScholarshipApplication paidApp2 = createPaidApplication(2L, new BigDecimal("8000.00"));
        when(applicationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(paidApp1, paidApp2));

        when(scholarshipMapper.selectById(1L)).thenReturn(scholarship);

        // When
        ScholarshipStatisticsVO result = applicationService.getStatistics(1L, "2024-2025", "1");

        // Then
        assertNotNull(result);
        assertEquals("2024-2025", result.getAcademicYear());
        assertEquals("1", result.getSemester());
        assertEquals(1L, result.getScholarshipId());
        assertEquals("国家奖学金", result.getScholarshipName());
        assertEquals(2, result.getPaidCount());
        assertEquals(new BigDecimal("16000.00"), result.getTotalAmount());
        assertEquals(new BigDecimal("8000.00"), result.getAvgAmount());
    }

    @Test
    @DisplayName("测试8: 统计奖学金发放情况 - 无数据")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testGetStatistics_NoData() {
        // Given
        when(applicationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(applicationMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList());
        when(scholarshipMapper.selectById(1L)).thenReturn(scholarship);

        // When
        ScholarshipStatisticsVO result = applicationService.getStatistics(1L, "2024-2025", "1");

        // Then
        assertNotNull(result);
        assertEquals(0, result.getTotalApplications());
        assertEquals(0, result.getApprovedCount());
        assertEquals(0, result.getPaidCount());
        assertEquals(BigDecimal.ZERO, result.getTotalAmount());
    }

    // ================== 辅助方法 ==================

    /**
     * 创建一个已批准的申请
     */
    private ScholarshipApplication createApprovedApplication(Long id) {
        ScholarshipApplication app = new ScholarshipApplication();
        app.setId(id);
        app.setScholarshipId(1L);
        app.setStudentId(1000L + id);
        app.setStudentName("学生" + id);
        app.setAcademicYear("2024-2025");
        app.setSemester("1");
        app.setStatus(ApplicationStatus.APPROVED);
        return app;
    }

    /**
     * 创建一个已发放的申请
     */
    private ScholarshipApplication createPaidApplication(Long id, BigDecimal amount) {
        ScholarshipApplication app = createApprovedApplication(id);
        app.setStatus(ApplicationStatus.PAID);
        app.setPaidTime(LocalDateTime.now());
        app.setPaidAmount(amount);
        return app;
    }
}
