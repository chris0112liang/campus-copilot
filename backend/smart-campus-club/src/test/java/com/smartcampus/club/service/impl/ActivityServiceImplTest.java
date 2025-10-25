package com.smartcampus.club.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.club.entity.Activity;
import com.smartcampus.club.enums.ActivityStatus;
import com.smartcampus.club.enums.ActivityType;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

/**
 * 活动服务测试类 - TDD测试驱动开发
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 活动发布管理测试用例（先写测试，再写实现）
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("活动服务测试 - TDD")
class ActivityServiceImplTest  {

    @Mock
    private ActivityMapper activityMapper;

    @InjectMocks
    private ActivityServiceImpl activityService;

    private Activity activity;

    @BeforeEach
    public void setUp() {
        activity = new Activity();
        activity.setId(1L);
        activity.setClubId(1L);
        activity.setClubName("计算机协会");
        activity.setActivityName("AI技术讲座");
        activity.setActivityType(ActivityType.LECTURE.getCode());
        activity.setDescription("人工智能技术分享");
        activity.setCoverUrl("http://example.com/cover.jpg");
        activity.setStartTime(LocalDateTime.now().plusDays(7));
        activity.setEndTime(LocalDateTime.now().plusDays(7).plusHours(2));
        activity.setLocation("学术报告厅");
        activity.setMaxParticipants(100);
        activity.setCurrentParticipants(0);
        activity.setSecondClassCredit(ActivityType.LECTURE.getDefaultCredit());
        activity.setRequireApproval(1);
        activity.setStatus(ActivityStatus.PENDING_APPROVAL.getCode());
    }

    @Test
    @DisplayName("创建活动 - 成功")
    void createActivity_Success() {
        // Given
        given(activityMapper.insert(any(Activity.class))).willReturn(1);

        // When
        boolean result = activityService.createActivity(activity);

        // Then
        assertThat(result).isTrue();
        assertThat(activity.getStatus()).isEqualTo(ActivityStatus.PENDING_APPROVAL.getCode());
        assertThat(activity.getCurrentParticipants()).isEqualTo(0);
        verify(activityMapper).insert(activity);
    }

    @Test
    @DisplayName("创建活动 - 活动名称为空")
    void createActivity_EmptyName() {
        // Given
        activity.setActivityName(null);

        // When & Then
        assertThatThrownBy(() -> activityService.createActivity(activity))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("活动名称不能为空");
    }

    @Test
    @DisplayName("创建活动 - 开始时间晚于结束时间")
    void createActivity_InvalidTime() {
        // Given
        activity.setStartTime(LocalDateTime.now().plusDays(7));
        activity.setEndTime(LocalDateTime.now().plusDays(6)); // 结束时间早于开始时间

        // When & Then
        assertThatThrownBy(() -> activityService.createActivity(activity))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("结束时间必须晚于开始时间");
    }

    @Test
    @DisplayName("创建活动 - 最大人数小于等于0")
    void createActivity_InvalidMaxParticipants() {
        // Given
        activity.setMaxParticipants(-10);

        // When & Then
        assertThatThrownBy(() -> activityService.createActivity(activity))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("最大参与人数必须大于0");
    }

    @Test
    @DisplayName("创建活动 - 活动类型无效")
    void createActivity_InvalidType() {
        // Given
        activity.setActivityType(99); // 无效类型

        // When & Then
        assertThatThrownBy(() -> activityService.createActivity(activity))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("活动类型无效");
    }

    @Test
    @DisplayName("审批活动 - 通过")
    void approveActivity_Approved() {
        // Given
        activity.setStatus(ActivityStatus.PENDING_APPROVAL.getCode());
        given(activityMapper.selectById(1L)).willReturn(activity);
        given(activityMapper.updateById(any(Activity.class))).willReturn(1);

        // When
        boolean result = activityService.approveActivity(1L, true, null);

        // Then
        assertThat(result).isTrue();
        assertThat(activity.getStatus()).isEqualTo(ActivityStatus.ENROLLING.getCode());
        assertThat(activity.getRejectReason()).isNull();
        verify(activityMapper).updateById(activity);
    }

    @Test
    @DisplayName("审批活动 - 驳回")
    void approveActivity_Rejected() {
        // Given
        activity.setStatus(ActivityStatus.PENDING_APPROVAL.getCode());
        given(activityMapper.selectById(1L)).willReturn(activity);
        given(activityMapper.updateById(any(Activity.class))).willReturn(1);

        // When
        boolean result = activityService.approveActivity(1L, false, "活动描述不够详细");

        // Then
        assertThat(result).isTrue();
        assertThat(activity.getStatus()).isEqualTo(ActivityStatus.PENDING_APPROVAL.getCode());
        assertThat(activity.getRejectReason()).isEqualTo("活动描述不够详细");
        verify(activityMapper).updateById(activity);
    }

    @Test
    @DisplayName("审批活动 - 活动不存在")
    void approveActivity_NotFound() {
        // Given
        given(activityMapper.selectById(1L)).willReturn(null);

        // When & Then
        assertThatThrownBy(() -> activityService.approveActivity(1L, true, null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("活动不存在");
    }

    @Test
    @DisplayName("审批活动 - 活动状态不是待审批")
    void approveActivity_InvalidStatus() {
        // Given
        activity.setStatus(ActivityStatus.ENROLLING.getCode());
        given(activityMapper.selectById(1L)).willReturn(activity);

        // When & Then
        assertThatThrownBy(() -> activityService.approveActivity(1L, true, null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("活动状态不是待审批");
    }

    @Test
    @DisplayName("取消活动 - 成功")
    void cancelActivity_Success() {
        // Given
        activity.setStatus(ActivityStatus.ENROLLING.getCode());
        given(activityMapper.selectById(1L)).willReturn(activity);
        given(activityMapper.updateById(any(Activity.class))).willReturn(1);

        // When
        boolean result = activityService.cancelActivity(1L, "场地临时调整");

        // Then
        assertThat(result).isTrue();
        assertThat(activity.getStatus()).isEqualTo(ActivityStatus.CANCELLED.getCode());
        assertThat(activity.getRemark()).isEqualTo("场地临时调整");
        verify(activityMapper).updateById(activity);
    }

    @Test
    @DisplayName("结束活动 - 成功")
    void endActivity_Success() {
        // Given
        activity.setStatus(ActivityStatus.IN_PROGRESS.getCode());
        given(activityMapper.selectById(1L)).willReturn(activity);
        given(activityMapper.updateById(any(Activity.class))).willReturn(1);

        // When
        boolean result = activityService.endActivity(1L);

        // Then
        assertThat(result).isTrue();
        assertThat(activity.getStatus()).isEqualTo(ActivityStatus.FINISHED.getCode());
        verify(activityMapper).updateById(activity);
    }

    @Test
    @DisplayName("更新活动信息 - 成功")
    void updateActivity_Success() {
        // Given
        activity.setStatus(ActivityStatus.ENROLLING.getCode());
        given(activityMapper.selectById(1L)).willReturn(activity);
        given(activityMapper.updateById(any(Activity.class))).willReturn(1);

        Activity updateData = new Activity();
        updateData.setDescription("更新后的活动描述");
        updateData.setLocation("新的活动地点");

        // When
        boolean result = activityService.updateActivity(1L, updateData);

        // Then
        assertThat(result).isTrue();
        assertThat(activity.getDescription()).isEqualTo("更新后的活动描述");
        assertThat(activity.getLocation()).isEqualTo("新的活动地点");
        verify(activityMapper).updateById(activity);
    }

    @Test
    @DisplayName("查询活动列表 - 分页")
    void listActivities_Paginated() {
        // Given
        Page<Activity> page = new Page<>(1, 10);
        Page<Activity> resultPage = new Page<>(1, 10);
        resultPage.setRecords(Arrays.asList(activity));
        resultPage.setTotal(1);

        given(activityMapper.selectPage(any(), any())).willReturn(resultPage);

        // When
        Page<Activity> result = activityService.listActivities(page, null, null, null);

        // Then
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getTotal()).isEqualTo(1);
    }

    @Test
    @DisplayName("按社团查询活动列表")
    void listActivitiesByClub_Success() {
        // Given
        Page<Activity> page = new Page<>(1, 10);
        Page<Activity> resultPage = new Page<>(1, 10);
        resultPage.setRecords(Arrays.asList(activity));
        resultPage.setTotal(1);

        given(activityMapper.selectPage(any(), any())).willReturn(resultPage);

        // When
        Page<Activity> result = activityService.listActivities(page, 1L, null, null);

        // Then
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getRecords().get(0).getClubId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("按类型查询活动列表")
    void listActivitiesByType_Success() {
        // Given
        Page<Activity> page = new Page<>(1, 10);
        Page<Activity> resultPage = new Page<>(1, 10);
        resultPage.setRecords(Arrays.asList(activity));
        resultPage.setTotal(1);

        given(activityMapper.selectPage(any(), any())).willReturn(resultPage);

        // When
        Page<Activity> result = activityService.listActivities(page, null, ActivityType.LECTURE.getCode(), null);

        // Then
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getRecords().get(0).getActivityType()).isEqualTo(ActivityType.LECTURE.getCode());
    }

    @Test
    @DisplayName("按状态查询活动列表")
    void listActivitiesByStatus_Success() {
        // Given
        Page<Activity> page = new Page<>(1, 10);
        Page<Activity> resultPage = new Page<>(1, 10);
        resultPage.setRecords(Arrays.asList(activity));
        resultPage.setTotal(1);

        given(activityMapper.selectPage(any(), any())).willReturn(resultPage);

        // When
        Page<Activity> result = activityService.listActivities(page, null, null, ActivityStatus.ENROLLING.getCode());

        // Then
        assertThat(result.getRecords()).hasSize(1);
    }

    @Test
    @DisplayName("查询活动详情 - 存在")
    void getActivityById_Found() {
        // Given
        given(activityMapper.selectById(1L)).willReturn(activity);

        // When
        Activity result = activityService.getActivityById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getActivityName()).isEqualTo("AI技术讲座");
    }

    @Test
    @DisplayName("查询活动详情 - 不存在")
    void getActivityById_NotFound() {
        // Given
        given(activityMapper.selectById(1L)).willReturn(null);

        // When
        Activity result = activityService.getActivityById(1L);

        // Then
        assertThat(result).isNull();
    }
}
