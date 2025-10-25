package com.smartcampus.sfa.service;
import com.smartcampus.sfa.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.sfa.entity.ScholarshipApplication;
import com.smartcampus.sfa.enums.ApplicationStatus;
import com.smartcampus.sfa.mapper.ScholarshipApplicationMapper;
import com.smartcampus.sfa.service.impl.ScholarshipApplicationServiceImpl;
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
 * 奖学金评审功能测试类 - TDD方式开发
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("奖学金评审功能测试")
class ScholarshipReviewServiceImplTest extends BaseTest {

    @Mock
    private ScholarshipApplicationMapper applicationMapper;

    @InjectMocks
    private ScholarshipApplicationServiceImpl applicationService;

    private ScholarshipApplication application;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        application = new ScholarshipApplication();
        application.setId(1L);
        application.setScholarshipId(1L);
        application.setStudentId(1001L);
        application.setStudentName("张三");
        application.setStudentNo("2024001");
        application.setAcademicYear("2024-2025");
        application.setSemester("1");
        application.setGpa(new BigDecimal("3.9"));
        application.setEvaluationScore(new BigDecimal("92.0"));
        application.setStatus(ApplicationStatus.PENDING);
        application.setCreateTime(LocalDateTime.now());
    }

    // ================== 初审测试 ==================

    @Test
    @DisplayName("测试1: 初审通过 - 成功")
    void testFirstReviewApprove_Success() {
        // Given
        when(applicationMapper.selectById(1L)).thenReturn(application);
        when(applicationMapper.updateById(any(ScholarshipApplication.class))).thenReturn(1);

        // When
        applicationService.firstReview(1L, true, 2001L, "李老师", "成绩优异，符合要求");

        // Then
        verify(applicationMapper, times(1)).selectById(1L);
        verify(applicationMapper, times(1)).updateById(argThat((ScholarshipApplication app) ->
                app.getStatus() == ApplicationStatus.FIRST_APPROVED &&
                app.getFirstReviewerId().equals(2001L) &&
                app.getFirstReviewerName().equals("李老师") &&
                app.getFirstReviewComment().equals("成绩优异，符合要求") &&
                app.getFirstReviewTime() != null
        ));
    }

    @Test
    @DisplayName("测试2: 初审驳回 - 成功")
    void testFirstReviewReject_Success() {
        // Given
        when(applicationMapper.selectById(1L)).thenReturn(application);
        when(applicationMapper.updateById(any(ScholarshipApplication.class))).thenReturn(1);

        // When
        applicationService.firstReview(1L, false, 2001L, "李老师", "成绩不符合要求");

        // Then
        verify(applicationMapper, times(1)).updateById(argThat((ScholarshipApplication app) ->
                app.getStatus() == ApplicationStatus.FIRST_REJECTED &&
                app.getFirstReviewComment().equals("成绩不符合要求")
        ));
    }

    @Test
    @DisplayName("测试3: 初审 - 申请不存在")
    void testFirstReview_ApplicationNotFound_ThrowsException() {
        // Given
        when(applicationMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThrows(BusinessException.class, () -> {
            applicationService.firstReview(999L, true, 2001L, "李老师", "通过");
        }, "申请不存在应抛出异常");

        verify(applicationMapper, never()).updateById(any(ScholarshipApplication.class));
    }

    @Test
    @DisplayName("测试4: 初审 - 状态不是待审核")
    void testFirstReview_InvalidStatus_ThrowsException() {
        // Given: 申请已经初审通过
        application.setStatus(ApplicationStatus.FIRST_APPROVED);
        when(applicationMapper.selectById(1L)).thenReturn(application);

        // When & Then
        assertThrows(BusinessException.class, () -> {
            applicationService.firstReview(1L, true, 2001L, "李老师", "通过");
        }, "非待审核状态不能初审应抛出异常");

        verify(applicationMapper, never()).updateById(any(ScholarshipApplication.class));
    }

    // ================== 复审测试 ==================

    @Test
    @DisplayName("测试5: 复审通过 - 成功")
    void testSecondReviewApprove_Success() {
        // Given: 初审已通过
        application.setStatus(ApplicationStatus.FIRST_APPROVED);
        application.setFirstReviewerId(2001L);
        application.setFirstReviewerName("李老师");
        application.setFirstReviewComment("初审通过");
        application.setFirstReviewTime(LocalDateTime.now());

        when(applicationMapper.selectById(1L)).thenReturn(application);
        when(applicationMapper.updateById(any(ScholarshipApplication.class))).thenReturn(1);

        // When
        applicationService.secondReview(1L, true, 3001L, "王主任", "复审通过，建议公示");

        // Then
        verify(applicationMapper, times(1)).updateById(argThat((ScholarshipApplication app) ->
                app.getStatus() == ApplicationStatus.SECOND_APPROVED &&
                app.getSecondReviewerId().equals(3001L) &&
                app.getSecondReviewerName().equals("王主任") &&
                app.getSecondReviewComment().equals("复审通过，建议公示") &&
                app.getSecondReviewTime() != null
        ));
    }

    @Test
    @DisplayName("测试6: 复审驳回 - 成功")
    void testSecondReviewReject_Success() {
        // Given: 初审已通过
        application.setStatus(ApplicationStatus.FIRST_APPROVED);
        when(applicationMapper.selectById(1L)).thenReturn(application);
        when(applicationMapper.updateById(any(ScholarshipApplication.class))).thenReturn(1);

        // When
        applicationService.secondReview(1L, false, 3001L, "王主任", "材料不完整");

        // Then
        verify(applicationMapper, times(1)).updateById(argThat((ScholarshipApplication app) ->
                app.getStatus() == ApplicationStatus.SECOND_REJECTED &&
                app.getSecondReviewComment().equals("材料不完整")
        ));
    }

    @Test
    @DisplayName("测试7: 复审 - 状态不是初审通过")
    void testSecondReview_InvalidStatus_ThrowsException() {
        // Given: 申请还在待审核状态
        application.setStatus(ApplicationStatus.PENDING);
        when(applicationMapper.selectById(1L)).thenReturn(application);

        // When & Then
        assertThrows(BusinessException.class, () -> {
            applicationService.secondReview(1L, true, 3001L, "王主任", "通过");
        }, "非初审通过状态不能复审应抛出异常");

        verify(applicationMapper, never()).updateById(any(ScholarshipApplication.class));
    }

    // ================== 公示测试 ==================

    @Test
    @DisplayName("测试8: 批量开始公示 - 成功")
    void testStartPublicize_Success() {
        // Given: 多个复审通过的申请
        ScholarshipApplication app1 = createApprovedApplication(1L);
        ScholarshipApplication app2 = createApprovedApplication(2L);

        when(applicationMapper.selectById(1L)).thenReturn(app1);
        when(applicationMapper.selectById(2L)).thenReturn(app2);
        when(applicationMapper.updateById(any(ScholarshipApplication.class))).thenReturn(1);

        LocalDateTime startTime = LocalDateTime.now();
        LocalDateTime endTime = startTime.plusDays(7);

        // When
        applicationService.startPublicize(Arrays.asList(1L, 2L), startTime, endTime);

        // Then
        verify(applicationMapper, times(2)).updateById(argThat((ScholarshipApplication app) ->
                app.getStatus() == ApplicationStatus.PUBLICIZING &&
                app.getPublicizeStartTime().equals(startTime) &&
                app.getPublicizeEndTime().equals(endTime)
        ));
    }

    @Test
    @DisplayName("测试9: 开始公示 - 状态不是复审通过")
    void testStartPublicize_InvalidStatus_ThrowsException() {
        // Given: 申请还在待审核状态
        application.setStatus(ApplicationStatus.PENDING);
        when(applicationMapper.selectById(1L)).thenReturn(application);

        LocalDateTime startTime = LocalDateTime.now();
        LocalDateTime endTime = startTime.plusDays(7);

        // When & Then
        assertThrows(BusinessException.class, () -> {
            applicationService.startPublicize(Arrays.asList(1L), startTime, endTime);
        }, "非复审通过状态不能公示应抛出异常");

        verify(applicationMapper, never()).updateById(any(ScholarshipApplication.class));
    }

    @Test
    @DisplayName("测试10: 开始公示 - 公示结束时间早于开始时间")
    void testStartPublicize_InvalidTime_ThrowsException() {
        // Given
        LocalDateTime startTime = LocalDateTime.now();
        LocalDateTime endTime = startTime.minusDays(1); // 结束时间早于开始时间

        // When & Then
        assertThrows(BusinessException.class, () -> {
            applicationService.startPublicize(Arrays.asList(1L), startTime, endTime);
        }, "公示结束时间早于开始时间应抛出异常");

        // 时间验证在查询数据库之前，所以不会调用selectById和updateById
    }

    // ================== 批准申请测试 ==================

    @Test
    @DisplayName("测试11: 批准申请 - 成功")
    void testApproveApplication_Success() {
        // Given: 公示中的申请
        application.setStatus(ApplicationStatus.PUBLICIZING);
        application.setPublicizeStartTime(LocalDateTime.now().minusDays(7));
        application.setPublicizeEndTime(LocalDateTime.now().minusDays(1));

        when(applicationMapper.selectById(1L)).thenReturn(application);
        when(applicationMapper.updateById(any(ScholarshipApplication.class))).thenReturn(1);

        // When
        applicationService.approveApplication(1L);

        // Then
        verify(applicationMapper, times(1)).updateById(argThat((ScholarshipApplication app) ->
                app.getStatus() == ApplicationStatus.APPROVED
        ));
    }

    @Test
    @DisplayName("测试12: 批准申请 - 状态不是公示中")
    void testApproveApplication_InvalidStatus_ThrowsException() {
        // Given: 申请还在待审核状态
        application.setStatus(ApplicationStatus.PENDING);
        when(applicationMapper.selectById(1L)).thenReturn(application);

        // When & Then
        assertThrows(BusinessException.class, () -> {
            applicationService.approveApplication(1L);
        }, "非公示中状态不能批准应抛出异常");

        verify(applicationMapper, never()).updateById(any(ScholarshipApplication.class));
    }

    @Test
    @DisplayName("测试13: 批准申请 - 公示期未结束")
    void testApproveApplication_PublicizeNotEnded_ThrowsException() {
        // Given: 公示期未结束
        application.setStatus(ApplicationStatus.PUBLICIZING);
        application.setPublicizeStartTime(LocalDateTime.now().minusDays(3));
        application.setPublicizeEndTime(LocalDateTime.now().plusDays(4)); // 未来时间

        when(applicationMapper.selectById(1L)).thenReturn(application);

        // When & Then
        assertThrows(BusinessException.class, () -> {
            applicationService.approveApplication(1L);
        }, "公示期未结束不能批准应抛出异常");

        verify(applicationMapper, never()).updateById(any(ScholarshipApplication.class));
    }

    // ================== 辅助方法 ==================

    /**
     * 创建一个复审通过的申请
     */
    private ScholarshipApplication createApprovedApplication(Long id) {
        ScholarshipApplication app = new ScholarshipApplication();
        app.setId(id);
        app.setStatus(ApplicationStatus.SECOND_APPROVED);
        app.setStudentId(1000L + id);
        app.setStudentName("学生" + id);
        return app;
    }
}
