package com.smartcampus.club.service.impl;

import com.smartcampus.club.dto.CertificateDTO;
import com.smartcampus.club.entity.Activity;
import com.smartcampus.club.entity.ActivityCheckIn;
import com.smartcampus.club.entity.SecondClassRecord;
import com.smartcampus.club.enums.ActivityType;
import com.smartcampus.club.mapper.ActivityCheckInMapper;
import com.smartcampus.club.mapper.ActivityMapper;
import com.smartcampus.club.mapper.SecondClassRecordMapper;
import com.smartcampus.club.service.CertificateService;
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
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

/**
 * 第二课堂服务测试类 - TDD测试驱动开发
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 第二课堂成绩单测试用例（先写测试，再写实现）
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("第二课堂服务测试 - TDD")
class SecondClassServiceImplTest  {

    @Mock
    private SecondClassRecordMapper recordMapper;

    @Mock
    private ActivityCheckInMapper checkInMapper;

    @Mock
    private ActivityMapper activityMapper;

    @Mock
    private CertificateService certificateService;

    @InjectMocks
    private SecondClassServiceImpl secondClassService;

    private SecondClassRecord record;
    private Activity activity;
    private ActivityCheckIn checkIn;

    @BeforeEach
    public void setUp() {
        activity = new Activity();
        activity.setId(1L);
        activity.setActivityName("AI技术讲座");
        activity.setActivityType(ActivityType.LECTURE.getCode());
        activity.setSecondClassCredit(2);

        checkIn = new ActivityCheckIn();
        checkIn.setId(1L);
        checkIn.setActivityId(1L);
        checkIn.setStudentId(1001L);
        checkIn.setStudentName("张三");
        checkIn.setCreditAwarded(0);

        record = new SecondClassRecord();
        record.setId(1L);
        record.setStudentId(1001L);
        record.setActivityId(1L);
        record.setActivityName("AI技术讲座");
        record.setActivityType(ActivityType.LECTURE.getCode());
        record.setCredit(2);
        record.setEarnedTime(LocalDateTime.now());
        record.setSemester(1);
        record.setAcademicYear(2024);
    }

    @Test
    @DisplayName("记录学分 - 成功")
    void recordCredit_Success() {
        // Given
        given(activityMapper.selectById(1L)).willReturn(activity);
        given(checkInMapper.selectById(1L)).willReturn(checkIn);
        given(recordMapper.selectByStudentIdAndActivityId(1001L, 1L)).willReturn(null);
        given(recordMapper.insert(any(SecondClassRecord.class))).willReturn(1);
        given(checkInMapper.updateById(any(ActivityCheckIn.class))).willReturn(1);

        // When
        boolean result = secondClassService.recordCredit(1001L, 1L, 1L);

        // Then
        assertThat(result).isTrue();
        verify(recordMapper).insert(any(SecondClassRecord.class));
        verify(checkInMapper).updateById(checkIn);
        assertThat(checkIn.getCreditAwarded()).isEqualTo(1);
    }

    @Test
    @DisplayName("记录学分 - 活动不存在")
    void recordCredit_ActivityNotFound() {
        // Given
        given(activityMapper.selectById(1L)).willReturn(null);

        // When & Then
        assertThatThrownBy(() -> secondClassService.recordCredit(1001L, 1L, 1L))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("活动不存在");
    }

    @Test
    @DisplayName("记录学分 - 重复记录")
    void recordCredit_Duplicate() {
        // Given
        given(activityMapper.selectById(1L)).willReturn(activity);
        given(recordMapper.selectByStudentIdAndActivityId(1001L, 1L)).willReturn(record);

        // When & Then
        assertThatThrownBy(() -> secondClassService.recordCredit(1001L, 1L, 1L))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("该活动学分已记录");
    }

    @Test
    @DisplayName("查询学生总学分 - 成功")
    void getTotalCredit_Success() {
        // Given
        given(recordMapper.sumCreditByStudentId(1001L)).willReturn(10);

        // When
        int totalCredit = secondClassService.getTotalCredit(1001L);

        // Then
        assertThat(totalCredit).isEqualTo(10);
    }

    @Test
    @DisplayName("按学年学期查询学分 - 成功")
    void getCreditBySemester_Success() {
        // Given
        given(recordMapper.sumCreditByStudentIdAndSemester(1001L, 2024, 1)).willReturn(5);

        // When
        int credit = secondClassService.getCreditBySemester(1001L, 2024, 1);

        // Then
        assertThat(credit).isEqualTo(5);
    }

    @Test
    @DisplayName("按活动类型查询学分 - 成功")
    void getCreditByActivityType_Success() {
        // Given
        given(recordMapper.sumCreditByStudentIdAndActivityType(1001L, ActivityType.LECTURE.getCode())).willReturn(4);

        // When
        int credit = secondClassService.getCreditByActivityType(1001L, ActivityType.LECTURE.getCode());

        // Then
        assertThat(credit).isEqualTo(4);
    }

    @Test
    @DisplayName("查询学分详情 - 成功")
    void getCreditDetails_Success() {
        // Given
        given(recordMapper.selectByStudentId(1001L)).willReturn(Arrays.asList(record));

        // When
        List<SecondClassRecord> result = secondClassService.getCreditDetails(1001L);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStudentId()).isEqualTo(1001L);
    }

    @Test
    @DisplayName("生成第二课堂证书 - 达标")
    void generateCertificate_Qualified() {
        // Given
        given(recordMapper.sumCreditByStudentId(1001L)).willReturn(10); // 假设需要8学分达标
        
        CertificateDTO certificateDTO = CertificateDTO.builder()
            .certificateNo("CERT-20250120-ABC12345")
            .studentId(1001L)
            .totalCredit(10)
            .requiredCredit(8)
            .status(1)
            .build();
        given(certificateService.generateSecondClassCertificate(1001L, 10, 8)).willReturn(certificateDTO);

        // When
        boolean result = secondClassService.generateCertificate(1001L, 8);

        // Then
        assertThat(result).isTrue();
        verify(certificateService).generateSecondClassCertificate(1001L, 10, 8);
    }

    @Test
    @DisplayName("生成第二课堂证书 - 未达标")
    void generateCertificate_Unqualified() {
        // Given
        given(recordMapper.sumCreditByStudentId(1001L)).willReturn(5); // 学分不足

        // When & Then
        assertThatThrownBy(() -> secondClassService.generateCertificate(1001L, 8))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("学分不足，无法生成证书");
    }

    @Test
    @DisplayName("查询学分排名 - 成功")
    void getRankings_Success() {
        // Given
        given(recordMapper.selectTopStudents(10)).willReturn(Arrays.asList(
            Map.of("studentId", 1001L, "totalCredit", 15),
            Map.of("studentId", 1002L, "totalCredit", 12)
        ));

        // When
        List<Map<String, Object>> result = secondClassService.getRankings(10);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).get("studentId")).isEqualTo(1001L);
        assertThat(result.get(0).get("totalCredit")).isEqualTo(15);
    }

    @Test
    @DisplayName("统计活动参与度 - 成功")
    void getParticipationStatistics_Success() {
        // Given
        given(recordMapper.countActivitiesByStudentId(1001L)).willReturn(8);

        // When
        int count = secondClassService.getParticipationStatistics(1001L);

        // Then
        assertThat(count).isEqualTo(8);
    }

    @Test
    @DisplayName("查询低学分预警学生 - 成功")
    void getLowCreditWarningStudents_Success() {
        // Given
        given(recordMapper.selectStudentsWithLowCredit(5)).willReturn(Arrays.asList(
            Map.of("studentId", 1003L, "totalCredit", 3),
            Map.of("studentId", 1004L, "totalCredit", 2)
        ));

        // When
        List<Map<String, Object>> result = secondClassService.getLowCreditWarningStudents(5);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).get("totalCredit")).isEqualTo(3);
    }

    @Test
    @DisplayName("按类型统计学分 - 成功")
    void getCreditStatisticsByType_Success() {
        // Given
        given(recordMapper.selectCreditStatisticsByType(1001L)).willReturn(Arrays.asList(
            Map.of("activityType", 1, "totalCredit", 4),
            Map.of("activityType", 2, "totalCredit", 6)
        ));

        // When
        List<Map<String, Object>> result = secondClassService.getCreditStatisticsByType(1001L);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).get("activityType")).isEqualTo(1);
        assertThat(result.get(0).get("totalCredit")).isEqualTo(4);
    }
}
