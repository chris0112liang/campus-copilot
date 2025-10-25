package com.smartcampus.club.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.club.entity.Activity;
import com.smartcampus.club.entity.ActivityEnrollment;
import com.smartcampus.club.enums.ActivityStatus;
import com.smartcampus.club.enums.EnrollmentStatus;
import com.smartcampus.club.mapper.ActivityEnrollmentMapper;
import com.smartcampus.club.mapper.ActivityMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

/**
 * 活动报名服务测试类 - TDD测试驱动开发
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 活动报名管理测试用例（先写测试，再写实现）
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("活动报名服务测试 - TDD")
class ActivityEnrollmentServiceImplTest  {

    @Mock
    private ActivityEnrollmentMapper enrollmentMapper;

    @Mock
    private ActivityMapper activityMapper;

    @InjectMocks
    private ActivityEnrollmentServiceImpl enrollmentService;

    private Activity activity;
    private ActivityEnrollment enrollment;

    @BeforeEach
    public void setUp() {
        activity = new Activity();
        activity.setId(1L);
        activity.setClubId(1L);
        activity.setActivityName("AI技术讲座");
        activity.setStatus(ActivityStatus.ENROLLING.getCode());
        activity.setMaxParticipants(100);
        activity.setCurrentParticipants(50);
        activity.setRequireApproval(0); // 无需审核

        enrollment = new ActivityEnrollment();
        enrollment.setId(1L);
        enrollment.setActivityId(1L);
        enrollment.setStudentId(1001L);
        enrollment.setStudentName("张三");
        enrollment.setStudentPhone("13800138000");
        enrollment.setEnrollReason("对AI技术很感兴趣");
        enrollment.setStatus(EnrollmentStatus.PENDING.getCode());
        enrollment.setEnrollTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("学生报名活动 - 成功（无需审核）")
    void enrollActivity_Success_NoApproval() {
        // Given
        given(activityMapper.selectById(1L)).willReturn(activity);
        given(enrollmentMapper.selectByActivityIdAndStudentId(1L, 1001L)).willReturn(null);
        given(enrollmentMapper.insert(any(ActivityEnrollment.class))).willReturn(1);
        given(activityMapper.updateById(any(Activity.class))).willReturn(1);

        // When
        boolean result = enrollmentService.enrollActivity(enrollment);

        // Then
        assertThat(result).isTrue();
        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.APPROVED.getCode()); // 无需审核直接通过
        assertThat(activity.getCurrentParticipants()).isEqualTo(51); // 人数+1
        verify(enrollmentMapper).insert(enrollment);
        verify(activityMapper).updateById(activity);
    }

    @Test
    @DisplayName("学生报名活动 - 成功（需要审核）")
    void enrollActivity_Success_RequireApproval() {
        // Given
        activity.setRequireApproval(1); // 需要审核
        given(activityMapper.selectById(1L)).willReturn(activity);
        given(enrollmentMapper.selectByActivityIdAndStudentId(1L, 1001L)).willReturn(null);
        given(enrollmentMapper.insert(any(ActivityEnrollment.class))).willReturn(1);

        // When
        boolean result = enrollmentService.enrollActivity(enrollment);

        // Then
        assertThat(result).isTrue();
        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.PENDING.getCode()); // 待审核
        assertThat(activity.getCurrentParticipants()).isEqualTo(50); // 人数不变
        verify(enrollmentMapper).insert(enrollment);
    }

    @Test
    @DisplayName("学生报名活动 - 活动已满员")
    void enrollActivity_Full() {
        // Given
        activity.setCurrentParticipants(100); // 已满员
        given(activityMapper.selectById(1L)).willReturn(activity);

        // When & Then
        assertThatThrownBy(() -> enrollmentService.enrollActivity(enrollment))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("活动报名已满");
    }

    @Test
    @DisplayName("学生报名活动 - 重复报名")
    void enrollActivity_Duplicate() {
        // Given
        ActivityEnrollment existingEnrollment = new ActivityEnrollment();
        existingEnrollment.setStatus(EnrollmentStatus.APPROVED.getCode());
        given(activityMapper.selectById(1L)).willReturn(activity);
        given(enrollmentMapper.selectByActivityIdAndStudentId(1L, 1001L)).willReturn(existingEnrollment);

        // When & Then
        assertThatThrownBy(() -> enrollmentService.enrollActivity(enrollment))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("已经报名该活动");
    }

    @Test
    @DisplayName("学生报名活动 - 活动已结束")
    void enrollActivity_ActivityEnded() {
        // Given
        activity.setStatus(ActivityStatus.FINISHED.getCode());
        given(activityMapper.selectById(1L)).willReturn(activity);

        // When & Then
        assertThatThrownBy(() -> enrollmentService.enrollActivity(enrollment))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("活动不在报名状态");
    }

    @Test
    @DisplayName("学生报名活动 - 活动不存在")
    void enrollActivity_ActivityNotFound() {
        // Given
        given(activityMapper.selectById(1L)).willReturn(null);

        // When & Then
        assertThatThrownBy(() -> enrollmentService.enrollActivity(enrollment))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("活动不存在");
    }

    @Test
    @DisplayName("审核报名 - 通过")
    void approveEnrollment_Approved() {
        // Given
        enrollment.setStatus(EnrollmentStatus.PENDING.getCode());
        given(enrollmentMapper.selectById(1L)).willReturn(enrollment);
        given(activityMapper.selectById(1L)).willReturn(activity);
        given(enrollmentMapper.updateById(any(ActivityEnrollment.class))).willReturn(1);
        given(activityMapper.updateById(any(Activity.class))).willReturn(1);

        // When
        boolean result = enrollmentService.approveEnrollment(1L, true, null);

        // Then
        assertThat(result).isTrue();
        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.APPROVED.getCode());
        assertThat(enrollment.getApprovalTime()).isNotNull();
        assertThat(activity.getCurrentParticipants()).isEqualTo(51); // 人数+1
        verify(enrollmentMapper).updateById(enrollment);
        verify(activityMapper).updateById(activity);
    }

    @Test
    @DisplayName("审核报名 - 拒绝")
    void approveEnrollment_Rejected() {
        // Given
        enrollment.setStatus(EnrollmentStatus.PENDING.getCode());
        given(enrollmentMapper.selectById(1L)).willReturn(enrollment);
        given(enrollmentMapper.updateById(any(ActivityEnrollment.class))).willReturn(1);

        // When
        boolean result = enrollmentService.approveEnrollment(1L, false, "名额已满");

        // Then
        assertThat(result).isTrue();
        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.REJECTED.getCode());
        assertThat(enrollment.getRejectReason()).isEqualTo("名额已满");
        assertThat(enrollment.getApprovalTime()).isNotNull();
        verify(enrollmentMapper).updateById(enrollment);
    }

    @Test
    @DisplayName("审核报名 - 报名记录不存在")
    void approveEnrollment_NotFound() {
        // Given
        given(enrollmentMapper.selectById(1L)).willReturn(null);

        // When & Then
        assertThatThrownBy(() -> enrollmentService.approveEnrollment(1L, true, null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("报名记录不存在");
    }

    @Test
    @DisplayName("学生取消报名 - 成功")
    void cancelEnrollment_Success() {
        // Given
        enrollment.setStatus(EnrollmentStatus.APPROVED.getCode());
        given(enrollmentMapper.selectById(1L)).willReturn(enrollment);
        given(activityMapper.selectById(1L)).willReturn(activity);
        given(enrollmentMapper.updateById(any(ActivityEnrollment.class))).willReturn(1);
        given(activityMapper.updateById(any(Activity.class))).willReturn(1);

        // When
        boolean result = enrollmentService.cancelEnrollment(1L, 1001L);

        // Then
        assertThat(result).isTrue();
        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.CANCELLED.getCode());
        assertThat(activity.getCurrentParticipants()).isEqualTo(49); // 人数-1
        verify(enrollmentMapper).updateById(enrollment);
        verify(activityMapper).updateById(activity);
    }

    @Test
    @DisplayName("学生取消报名 - 活动已开始")
    void cancelEnrollment_ActivityStarted() {
        // Given
        activity.setStatus(ActivityStatus.IN_PROGRESS.getCode());
        enrollment.setStatus(EnrollmentStatus.APPROVED.getCode());
        given(enrollmentMapper.selectById(1L)).willReturn(enrollment);
        given(activityMapper.selectById(1L)).willReturn(activity);

        // When & Then
        assertThatThrownBy(() -> enrollmentService.cancelEnrollment(1L, 1001L))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("活动已开始，无法取消报名");
    }

    @Test
    @DisplayName("学生取消报名 - 非本人操作")
    void cancelEnrollment_NotOwner() {
        // Given
        enrollment.setStudentId(1001L);
        enrollment.setStatus(EnrollmentStatus.APPROVED.getCode());
        given(enrollmentMapper.selectById(1L)).willReturn(enrollment);

        // When & Then
        assertThatThrownBy(() -> enrollmentService.cancelEnrollment(1L, 1002L)) // 不同学生ID
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("只能取消自己的报名");
    }

    @Test
    @DisplayName("查询学生报名记录")
    void listStudentEnrollments_Success() {
        // Given
        given(enrollmentMapper.selectByStudentId(1001L)).willReturn(Arrays.asList(enrollment));

        // When
        List<ActivityEnrollment> result = enrollmentService.listStudentEnrollments(1001L);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStudentId()).isEqualTo(1001L);
    }

    @Test
    @DisplayName("查询活动报名名单")
    void listActivityEnrollments_Success() {
        // Given
        Page<ActivityEnrollment> page = new Page<>(1, 10);
        Page<ActivityEnrollment> resultPage = new Page<>(1, 10);
        resultPage.setRecords(Arrays.asList(enrollment));
        resultPage.setTotal(1);

        given(enrollmentMapper.selectByActivityId(any(), eq(1L))).willReturn(resultPage);

        // When
        Page<ActivityEnrollment> result = enrollmentService.listActivityEnrollments(page, 1L);

        // Then
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getRecords().get(0).getActivityId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("查询待审核报名")
    void listPendingEnrollments_Success() {
        // Given
        Page<ActivityEnrollment> page = new Page<>(1, 10);
        Page<ActivityEnrollment> resultPage = new Page<>(1, 10);
        resultPage.setRecords(Arrays.asList(enrollment));
        resultPage.setTotal(1);

        given(enrollmentMapper.selectPending(any())).willReturn(resultPage);

        // When
        Page<ActivityEnrollment> result = enrollmentService.listPendingEnrollments(page);

        // Then
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getRecords().get(0).getStatus()).isEqualTo(EnrollmentStatus.PENDING.getCode());
    }

    @Test
    @DisplayName("统计活动报名人数")
    void countActivityEnrollments_Success() {
        // Given
        given(enrollmentMapper.countByActivityId(1L)).willReturn(50);

        // When
        int result = enrollmentService.countActivityEnrollments(1L);

        // Then
        assertThat(result).isEqualTo(50);
    }
}
