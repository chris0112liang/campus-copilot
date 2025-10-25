package com.smartcampus.club.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.club.entity.Activity;
import com.smartcampus.club.entity.ActivityCheckIn;
import com.smartcampus.club.entity.ActivityEnrollment;
import com.smartcampus.club.enums.EnrollmentStatus;
import com.smartcampus.club.mapper.ActivityCheckInMapper;
import com.smartcampus.club.mapper.ActivityEnrollmentMapper;
import com.smartcampus.club.mapper.ActivityMapper;
import com.smartcampus.club.service.ActivityCheckInService;
import com.smartcampus.club.service.SecondClassService;
import com.smartcampus.club.util.QRCodeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 活动签到服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 活动签到管理服务实现（TDD开发）
 */
@Service
@RequiredArgsConstructor
public class ActivityCheckInServiceImpl implements ActivityCheckInService {

    private final ActivityCheckInMapper checkInMapper;
    private final ActivityMapper activityMapper;
    private final ActivityEnrollmentMapper enrollmentMapper;
    private final SecondClassService secondClassService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String generateQRCode(Long activityId) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在: " + activityId);
        }

        // 生成唯一签到码
        String qrCode = QRCodeUtil.generateCheckInCode(activityId);

        // 保存签到码到活动表（可选，用于验证）
        activity.setQrCode(qrCode);
        activityMapper.updateById(activity);

        return qrCode;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean checkInByQRCode(String qrCode, Long studentId, String studentName, String checkInLocation) {
        // 验证二维码格式
        if (!QRCodeUtil.isValidCheckInCode(qrCode)) {
            throw new IllegalArgumentException("二维码格式无效");
        }

        // 提取活动ID
        Long activityId = QRCodeUtil.extractActivityId(qrCode);

        // 查询活动信息
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在: " + activityId);
        }

        // 验证二维码是否匹配
        if (!qrCode.equals(activity.getQrCode())) {
            throw new IllegalArgumentException("二维码无效或已过期");
        }

        // 查询报名记录
        ActivityEnrollment enrollment = enrollmentMapper.selectByActivityIdAndStudentId(activityId, studentId);
        if (enrollment == null) {
            throw new IllegalArgumentException("未报名该活动，无法签到");
        }

        // 检查报名状态
        if (!enrollment.getStatus().equals(EnrollmentStatus.APPROVED.getCode())) {
            throw new IllegalArgumentException("报名未通过审核，无法签到");
        }

        // 检查是否已签到
        ActivityCheckIn existingCheckIn = checkInMapper.selectByEnrollmentId(enrollment.getId());
        if (existingCheckIn != null) {
            throw new IllegalArgumentException("已经签到过，无需重复签到");
        }

        // 创建签到记录
        ActivityCheckIn checkIn = new ActivityCheckIn();
        checkIn.setActivityId(activityId);
        checkIn.setEnrollmentId(enrollment.getId());
        checkIn.setStudentId(studentId);
        checkIn.setStudentName(studentName);
        checkIn.setCheckInTime(LocalDateTime.now());
        checkIn.setCheckInLocation(checkInLocation);
        checkIn.setCheckInType(1); // 二维码签到
        checkIn.setQrCode(qrCode);
        checkIn.setCreditAwarded(0);

        return checkInMapper.insert(checkIn) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean manualCheckIn(Long activityId, Long studentId, String studentName) {
        // 查询活动信息
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在: " + activityId);
        }

        // 查询报名记录
        ActivityEnrollment enrollment = enrollmentMapper.selectByActivityIdAndStudentId(activityId, studentId);
        if (enrollment == null) {
            throw new IllegalArgumentException("未报名该活动，无法签到");
        }

        // 检查是否已签到
        ActivityCheckIn existingCheckIn = checkInMapper.selectByEnrollmentId(enrollment.getId());
        if (existingCheckIn != null) {
            throw new IllegalArgumentException("已经签到过，无需重复签到");
        }

        // 创建签到记录
        ActivityCheckIn checkIn = new ActivityCheckIn();
        checkIn.setActivityId(activityId);
        checkIn.setEnrollmentId(enrollment.getId());
        checkIn.setStudentId(studentId);
        checkIn.setStudentName(studentName);
        checkIn.setCheckInTime(LocalDateTime.now());
        checkIn.setCheckInType(2); // 手动签到
        checkIn.setCreditAwarded(0);

        return checkInMapper.insert(checkIn) > 0;
    }

    @Override
    public Page<ActivityCheckIn> listCheckInRecords(Page<ActivityCheckIn> page, Long activityId) {
        return checkInMapper.selectByActivityId(page, activityId);
    }

    @Override
    public List<ActivityCheckIn> listStudentCheckIns(Long studentId) {
        return checkInMapper.selectByStudentId(studentId);
    }

    @Override
    public double calculateCheckInRate(Long activityId) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在: " + activityId);
        }

        Integer totalParticipants = activity.getCurrentParticipants();
        if (totalParticipants == null || totalParticipants == 0) {
            return 0.0;
        }

        Integer checkInCount = checkInMapper.countByActivityId(activityId);
        if (checkInCount == null) {
            checkInCount = 0;
        }

        return (double) checkInCount / totalParticipants;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean awardSecondClassCredit(Long checkInId) {
        ActivityCheckIn checkIn = checkInMapper.selectById(checkInId);
        if (checkIn == null) {
            throw new IllegalArgumentException("签到记录不存在: " + checkInId);
        }

        if (checkIn.getCreditAwarded() != null && checkIn.getCreditAwarded() == 1) {
            throw new IllegalArgumentException("学分已发放，无法重复发放");
        }

        // 查询活动信息获取学分
        Activity activity = activityMapper.selectById(checkIn.getActivityId());
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在: " + checkIn.getActivityId());
        }

        // 调用第二课堂成绩单服务记录学分
        boolean recordSuccess = secondClassService.recordCredit(
            checkIn.getStudentId(), 
            checkIn.getActivityId(), 
            checkIn.getId()
        );

        if (!recordSuccess) {
            throw new IllegalStateException("学分记录失败");
        }

        // 标记学分已发放（已在 SecondClassService 中更新）
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchAwardCredits(Long activityId) {
        // 查询活动信息
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在: " + activityId);
        }

        // 查询所有签到记录
        List<ActivityCheckIn> checkIns = checkInMapper.selectByActivityId(activityId);

        int count = 0;
        for (ActivityCheckIn checkIn : checkIns) {
            if (checkIn.getCreditAwarded() == null || checkIn.getCreditAwarded() == 0) {
                try {
                    // 调用第二课堂服务记录学分
                    secondClassService.recordCredit(
                        checkIn.getStudentId(), 
                        checkIn.getActivityId(), 
                        checkIn.getId()
                    );
                    count++;
                } catch (Exception e) {
                    // 记录日志但继续处理其他记录
                    // 可能该学生已经有学分记录
                }
            }
        }

        return count;
    }
}
