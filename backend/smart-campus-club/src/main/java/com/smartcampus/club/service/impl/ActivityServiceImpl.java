package com.smartcampus.club.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.club.entity.Activity;
import com.smartcampus.club.enums.ActivityStatus;
import com.smartcampus.club.enums.ActivityType;
import com.smartcampus.club.mapper.ActivityMapper;
import com.smartcampus.club.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 活动服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 活动发布管理服务实现（TDD开发）
 */
@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {

    private final ActivityMapper activityMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createActivity(Activity activity) {
        // 参数校验
        validateActivityForCreate(activity);

        // 设置初始状态
        activity.setStatus(ActivityStatus.PENDING_APPROVAL.getCode());
        activity.setCurrentParticipants(0);

        return activityMapper.insert(activity) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approveActivity(Long activityId, boolean approved, String rejectReason) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在: " + activityId);
        }

        if (!activity.getStatus().equals(ActivityStatus.PENDING_APPROVAL.getCode())) {
            throw new IllegalArgumentException("活动状态不是待审批，无法审批");
        }

        if (approved) {
            // 审批通过，进入报名阶段
            activity.setStatus(ActivityStatus.ENROLLING.getCode());
            activity.setRejectReason(null);
        } else {
            // 审批不通过
            activity.setRejectReason(rejectReason);
        }

        return activityMapper.updateById(activity) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelActivity(Long activityId, String reason) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在: " + activityId);
        }

        activity.setStatus(ActivityStatus.CANCELLED.getCode());
        activity.setRemark(reason);

        return activityMapper.updateById(activity) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean endActivity(Long activityId) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在: " + activityId);
        }

        activity.setStatus(ActivityStatus.FINISHED.getCode());

        return activityMapper.updateById(activity) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateActivity(Long activityId, Activity updateData) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在: " + activityId);
        }

        // 更新允许修改的字段
        if (StringUtils.hasText(updateData.getDescription())) {
            activity.setDescription(updateData.getDescription());
        }
        if (StringUtils.hasText(updateData.getLocation())) {
            activity.setLocation(updateData.getLocation());
        }
        if (StringUtils.hasText(updateData.getCoverUrl())) {
            activity.setCoverUrl(updateData.getCoverUrl());
        }
        if (updateData.getMaxParticipants() != null) {
            activity.setMaxParticipants(updateData.getMaxParticipants());
        }

        return activityMapper.updateById(activity) > 0;
    }

    @Override
    public Page<Activity> listActivities(Page<Activity> page, Long clubId, Integer activityType, Integer status) {
        LambdaQueryWrapper<Activity> queryWrapper = new LambdaQueryWrapper<>();

        if (clubId != null) {
            queryWrapper.eq(Activity::getClubId, clubId);
        }
        if (activityType != null) {
            queryWrapper.eq(Activity::getActivityType, activityType);
        }
        if (status != null) {
            queryWrapper.eq(Activity::getStatus, status);
        }

        queryWrapper.orderByDesc(Activity::getCreateTime);

        return activityMapper.selectPage(page, queryWrapper);
    }

    @Override
    public Activity getActivityById(Long activityId) {
        return activityMapper.selectById(activityId);
    }

    /**
     * 校验活动创建参数
     *
     * @param activity 活动信息
     */
    private void validateActivityForCreate(Activity activity) {
        if (!StringUtils.hasText(activity.getActivityName())) {
            throw new IllegalArgumentException("活动名称不能为空");
        }
        if (activity.getStartTime() == null || activity.getEndTime() == null) {
            throw new IllegalArgumentException("活动开始时间和结束时间不能为空");
        }
        if (activity.getEndTime().isBefore(activity.getStartTime()) || activity.getEndTime().isEqual(activity.getStartTime())) {
            throw new IllegalArgumentException("结束时间必须晚于开始时间");
        }
        if (activity.getMaxParticipants() != null && activity.getMaxParticipants() <= 0) {
            throw new IllegalArgumentException("最大参与人数必须大于0");
        }
        if (activity.getActivityType() == null || !ActivityType.isValid(activity.getActivityType())) {
            throw new IllegalArgumentException("活动类型无效，必须是1-5之间");
        }
    }
}
