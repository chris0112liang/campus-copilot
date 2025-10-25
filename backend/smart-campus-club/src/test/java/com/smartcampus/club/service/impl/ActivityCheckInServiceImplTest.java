package com.smartcampus.club.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.club.entity.Activity;
import com.smartcampus.club.entity.ActivityCheckIn;
import com.smartcampus.club.entity.ActivityEnrollment;
import com.smartcampus.club.enums.ActivityStatus;
import com.smartcampus.club.enums.EnrollmentStatus;
import com.smartcampus.club.mapper.ActivityCheckInMapper;
import com.smartcampus.club.mapper.ActivityEnrollmentMapper;
import com.smartcampus.club.mapper.ActivityMapper;
import com.smartcampus.club.service.SecondClassService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

/**
 * 活动签到服务测试类 - TDD测试驱动开发
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 活动签到管理测试用例（先写测试，再写实现）
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("活动签到服务测试 - TDD")
class ActivityCheckInServiceImplTest  {

    @Mock
    private ActivityCheckInMapper checkInMapper;

    @Mock
    private ActivityMapper activityMapper;

    @Mock
    private ActivityEnrollmentMapper enrollmentMapper;

    @Mock
    private SecondClassService secondClassService;

    @InjectMocks
    private ActivityCheckInServiceImpl checkInService;

    private Activity activity;
    private ActivityEnrollment enrollment;
    private ActivityCheckIn checkIn;

    @BeforeEach
    public void setUp() {
        activity = new Activity();
        activity.setId(1L);
        activity.setActivityName("AI技术讲座");
        activity.setStatus(ActivityStatus.IN_PROGRESS.getCode());
        activity.setSecondClassCredit(2);

        enrollment = new ActivityEnrollment();
        enrollment.setId(1L);
        enrollment.setActivityId(1L);
        enrollment.setStudentId(1001L);
        enrollment.setStudentName("张三");
        enrollment.setStatus(EnrollmentStatus.APPROVED.getCode());

        checkIn = new ActivityCheckIn();
        checkIn.setId(1L);
        checkIn.setActivityId(1L);
        checkIn.setEnrollmentId(1L);
        checkIn.setStudentId(1001L);
        checkIn.setStudentName("张三");
        checkIn.setCheckInType(1); // 二维码签到
        checkIn.setCreditAwarded(0);
    }

    @Test
    @DisplayName("生成活动签到二维码 - 成功")
    void generateQRCode_Success() {
        // Given
        given(activityMapper.selectById(1L)).willReturn(activity);
        given(activityMapper.updateById(any(Activity.class))).willReturn(1);

        // When
        String qrCode = checkInService.generateQRCode(1L);

        // Then
        assertThat(qrCode).isNotNull();
        assertThat(qrCode).startsWith("CHECKIN_1_");
        verify(activityMapper).updateById(activity);
    }

    @Test
    @DisplayName("生成活动签到二维码 - 活动不存在")
    void generateQRCode_ActivityNotFound() {
        // Given
        given(activityMapper.selectById(1L)).willReturn(null);

        // When & Then
        assertThatThrownBy(() -> checkInService.generateQRCode(1L))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("活动不存在");
    }

    @Test
    @DisplayName("扫码签到 - 成功")
    void checkInByQRCode_Success() {
        // Given
        String qrCode = "CHECKIN_1_abc123";
        activity.setQrCode(qrCode);
        given(activityMapper.selectById(1L)).willReturn(activity);
        given(enrollmentMapper.selectByActivityIdAndStudentId(1L, 1001L)).willReturn(enrollment);
        given(checkInMapper.selectByEnrollmentId(1L)).willReturn(null);
        given(checkInMapper.insert(any(ActivityCheckIn.class))).willReturn(1);

        // When
        boolean result = checkInService.checkInByQRCode(qrCode, 1001L, "张三", null);

        // Then
        assertThat(result).isTrue();
        verify(checkInMapper).insert(any(ActivityCheckIn.class));
    }

    @Test
    @DisplayName("扫码签到 - 二维码无效")
    void checkInByQRCode_InvalidQRCode() {
        // Given
        String qrCode = "CHECKIN_1_abc123";
        activity.setQrCode("CHECKIN_1_different");
        given(activityMapper.selectById(1L)).willReturn(activity);

        // When & Then
        assertThatThrownBy(() -> checkInService.checkInByQRCode(qrCode, 1001L, "张三", null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("二维码无效或已过期");
    }

    @Test
    @DisplayName("扫码签到 - 重复签到")
    void checkInByQRCode_Duplicate() {
        // Given
        String qrCode = "CHECKIN_1_abc123";
        activity.setQrCode(qrCode);
        given(activityMapper.selectById(1L)).willReturn(activity);
        given(enrollmentMapper.selectByActivityIdAndStudentId(1L, 1001L)).willReturn(enrollment);
        given(checkInMapper.selectByEnrollmentId(1L)).willReturn(checkIn);

        // When & Then
        assertThatThrownBy(() -> checkInService.checkInByQRCode(qrCode, 1001L, "张三", null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("已经签到过");
    }

    @Test
    @DisplayName("扫码签到 - 未报名活动")
    void checkInByQRCode_NotEnrolled() {
        // Given
        String qrCode = "CHECKIN_1_abc123";
        activity.setQrCode(qrCode);
        given(activityMapper.selectById(1L)).willReturn(activity);
        given(enrollmentMapper.selectByActivityIdAndStudentId(1L, 1001L)).willReturn(null);

        // When & Then
        assertThatThrownBy(() -> checkInService.checkInByQRCode(qrCode, 1001L, "张三", null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("未报名该活动");
    }

    @Test
    @DisplayName("手动签到 - 成功")
    void manualCheckIn_Success() {
        // Given
        given(activityMapper.selectById(1L)).willReturn(activity);
        given(enrollmentMapper.selectByActivityIdAndStudentId(1L, 1001L)).willReturn(enrollment);
        given(checkInMapper.selectByEnrollmentId(1L)).willReturn(null);
        given(checkInMapper.insert(any(ActivityCheckIn.class))).willReturn(1);

        // When
        boolean result = checkInService.manualCheckIn(1L, 1001L, "张三");

        // Then
        assertThat(result).isTrue();
        verify(checkInMapper).insert(any(ActivityCheckIn.class));
    }

    @Test
    @DisplayName("查询活动签到记录")
    void listCheckInRecords_Success() {
        // Given
        Page<ActivityCheckIn> page = new Page<>(1, 10);
        Page<ActivityCheckIn> resultPage = new Page<>(1, 10);
        resultPage.setRecords(Arrays.asList(checkIn));
        resultPage.setTotal(1);

        given(checkInMapper.selectByActivityId(any(), eq(1L))).willReturn(resultPage);

        // When
        Page<ActivityCheckIn> result = checkInService.listCheckInRecords(page, 1L);

        // Then
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getRecords().get(0).getActivityId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("查询学生签到记录")
    void listStudentCheckIns_Success() {
        // Given
        given(checkInMapper.selectByStudentId(1001L)).willReturn(Arrays.asList(checkIn));

        // When
        List<ActivityCheckIn> result = checkInService.listStudentCheckIns(1001L);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStudentId()).isEqualTo(1001L);
    }

    @Test
    @DisplayName("统计活动签到率")
    void calculateCheckInRate_Success() {
        // Given
        activity.setCurrentParticipants(100);
        given(activityMapper.selectById(1L)).willReturn(activity);
        given(checkInMapper.countByActivityId(1L)).willReturn(80);

        // When
        double rate = checkInService.calculateCheckInRate(1L);

        // Then
        assertThat(rate).isEqualTo(0.8);
    }

    @Test
    @DisplayName("统计活动签到率 - 无报名人数")
    void calculateCheckInRate_NoParticipants() {
        // Given
        activity.setCurrentParticipants(0);
        given(activityMapper.selectById(1L)).willReturn(activity);

        // When
        double rate = checkInService.calculateCheckInRate(1L);

        // Then
        assertThat(rate).isEqualTo(0.0);
    }

    @Test
    @DisplayName("发放第二课堂学分 - 成功")
    void awardSecondClassCredit_Success() {
        // Given
        checkIn.setCreditAwarded(0);
        given(checkInMapper.selectById(1L)).willReturn(checkIn);
        given(activityMapper.selectById(1L)).willReturn(activity);
        given(secondClassService.recordCredit(1001L, 1L, 1L)).willReturn(true);

        // When
        boolean result = checkInService.awardSecondClassCredit(1L);

        // Then
        assertThat(result).isTrue();
        verify(secondClassService).recordCredit(1001L, 1L, 1L);
    }

    @Test
    @DisplayName("发放第二课堂学分 - 已发放")
    void awardSecondClassCredit_AlreadyAwarded() {
        // Given
        checkIn.setCreditAwarded(1);
        given(checkInMapper.selectById(1L)).willReturn(checkIn);

        // When & Then
        assertThatThrownBy(() -> checkInService.awardSecondClassCredit(1L))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("学分已发放");
    }

    @Test
    @DisplayName("批量发放学分")
    void batchAwardCredits_Success() {
        // Given
        ActivityCheckIn checkIn2 = new ActivityCheckIn();
        checkIn2.setId(2L);
        checkIn2.setActivityId(1L);
        checkIn2.setStudentId(1002L);
        checkIn2.setCreditAwarded(0);

        checkIn.setCreditAwarded(0);

        given(checkInMapper.selectByActivityId(1L)).willReturn(Arrays.asList(checkIn, checkIn2));
        given(activityMapper.selectById(1L)).willReturn(activity);
        given(secondClassService.recordCredit(1001L, 1L, 1L)).willReturn(true);
        given(secondClassService.recordCredit(1002L, 1L, 2L)).willReturn(true);

        // When
        int count = checkInService.batchAwardCredits(1L);

        // Then
        assertThat(count).isEqualTo(2);
        verify(secondClassService).recordCredit(1001L, 1L, 1L);
        verify(secondClassService).recordCredit(1002L, 1L, 2L);
    }
}
