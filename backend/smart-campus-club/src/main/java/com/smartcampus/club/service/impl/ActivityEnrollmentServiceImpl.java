package com.smartcampus.club.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.club.entity.Activity;
import com.smartcampus.club.entity.ActivityEnrollment;
import com.smartcampus.club.enums.ActivityStatus;
import com.smartcampus.club.enums.EnrollmentStatus;
import com.smartcampus.club.mapper.ActivityEnrollmentMapper;
import com.smartcampus.club.mapper.ActivityMapper;
import com.smartcampus.club.service.ActivityEnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 活动报名服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 活动报名管理服务实现（TDD开发）
 */
@Service
@RequiredArgsConstructor
public class ActivityEnrollmentServiceImpl implements ActivityEnrollmentService {

    private final ActivityEnrollmentMapper enrollmentMapper;
    private final ActivityMapper activityMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean enrollActivity(ActivityEnrollment enrollment) {
        // 查询活动信息
        Activity activity = activityMapper.selectById(enrollment.getActivityId());
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在: " + enrollment.getActivityId());
        }

        // 检查活动状态
        if (!activity.getStatus().equals(ActivityStatus.ENROLLING.getCode())) {
            throw new IllegalArgumentException("活动不在报名状态，无法报名");
        }

        // 检查是否重复报名
        ActivityEnrollment existingEnrollment = enrollmentMapper.selectByActivityIdAndStudentId(
            enrollment.getActivityId(), enrollment.getStudentId());
        if (existingEnrollment != null && 
            !existingEnrollment.getStatus().equals(EnrollmentStatus.CANCELLED.getCode())) {
            throw new IllegalArgumentException("已经报名该活动，无法重复报名");
        }

        // 检查是否已满员
        if (activity.getMaxParticipants() != null && activity.getMaxParticipants() > 0) {
            if (activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
                throw new IllegalArgumentException("活动报名已满，无法报名");
            }
        }

        // 设置报名时间
        enrollment.setEnrollTime(LocalDateTime.now());

        // 判断是否需要审核
        if (activity.getRequireApproval() != null && activity.getRequireApproval() == 1) {
            // 需要审核，状态为待审核
            enrollment.setStatus(EnrollmentStatus.PENDING.getCode());
        } else {
            // 无需审核，直接通过
            enrollment.setStatus(EnrollmentStatus.APPROVED.getCode());
            enrollment.setApprovalTime(LocalDateTime.now());

            // 增加报名人数
            activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
            activityMapper.updateById(activity);
        }

        return enrollmentMapper.insert(enrollment) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approveEnrollment(Long enrollmentId, boolean approved, String rejectReason) {
        ActivityEnrollment enrollment = enrollmentMapper.selectById(enrollmentId);
        if (enrollment == null) {
            throw new IllegalArgumentException("报名记录不存在: " + enrollmentId);
        }

        enrollment.setApprovalTime(LocalDateTime.now());

        if (approved) {
            // 审核通过
            enrollment.setStatus(EnrollmentStatus.APPROVED.getCode());

            // 增加活动报名人数
            Activity activity = activityMapper.selectById(enrollment.getActivityId());
            if (activity != null) {
                activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
                activityMapper.updateById(activity);
            }
        } else {
            // 审核不通过
            enrollment.setStatus(EnrollmentStatus.REJECTED.getCode());
            enrollment.setRejectReason(rejectReason);
        }

        return enrollmentMapper.updateById(enrollment) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelEnrollment(Long enrollmentId, Long studentId) {
        ActivityEnrollment enrollment = enrollmentMapper.selectById(enrollmentId);
        if (enrollment == null) {
            throw new IllegalArgumentException("报名记录不存在: " + enrollmentId);
        }

        // 检查是否本人操作
        if (!enrollment.getStudentId().equals(studentId)) {
            throw new IllegalArgumentException("只能取消自己的报名");
        }

        // 查询活动信息
        Activity activity = activityMapper.selectById(enrollment.getActivityId());
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在: " + enrollment.getActivityId());
        }

        // 检查活动是否已开始
        if (activity.getStatus().equals(ActivityStatus.IN_PROGRESS.getCode()) ||
            activity.getStatus().equals(ActivityStatus.FINISHED.getCode())) {
            throw new IllegalArgumentException("活动已开始，无法取消报名");
        }

        // 如果之前是已通过状态，需要减少报名人数
        boolean wasApproved = enrollment.getStatus().equals(EnrollmentStatus.APPROVED.getCode());

        // 更新报名状态为已取消
        enrollment.setStatus(EnrollmentStatus.CANCELLED.getCode());

        if (wasApproved) {
            activity.setCurrentParticipants(Math.max(0, activity.getCurrentParticipants() - 1));
            activityMapper.updateById(activity);
        }

        return enrollmentMapper.updateById(enrollment) > 0;
    }

    @Override
    public List<ActivityEnrollment> listStudentEnrollments(Long studentId) {
        return enrollmentMapper.selectByStudentId(studentId);
    }

    @Override
    public Page<ActivityEnrollment> listActivityEnrollments(Page<ActivityEnrollment> page, Long activityId) {
        return enrollmentMapper.selectByActivityId(page, activityId);
    }

    @Override
    public Page<ActivityEnrollment> listPendingEnrollments(Page<ActivityEnrollment> page) {
        return enrollmentMapper.selectPending(page);
    }

    @Override
    public int countActivityEnrollments(Long activityId) {
        Integer count = enrollmentMapper.countByActivityId(activityId);
        return count != null ? count : 0;
    }
}
