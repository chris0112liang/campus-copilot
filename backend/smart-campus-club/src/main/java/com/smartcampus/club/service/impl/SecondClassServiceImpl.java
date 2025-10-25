package com.smartcampus.club.service.impl;

import com.smartcampus.club.dto.CertificateDTO;
import com.smartcampus.club.entity.Activity;
import com.smartcampus.club.entity.ActivityCheckIn;
import com.smartcampus.club.entity.SecondClassRecord;
import com.smartcampus.club.mapper.ActivityCheckInMapper;
import com.smartcampus.club.mapper.ActivityMapper;
import com.smartcampus.club.mapper.SecondClassRecordMapper;
import com.smartcampus.club.service.CertificateService;
import com.smartcampus.club.service.SecondClassService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

/**
 * 第二课堂服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 第二课堂成绩单服务实现（TDD开发）
 */
@Service
@RequiredArgsConstructor
public class SecondClassServiceImpl implements SecondClassService {

    private final SecondClassRecordMapper recordMapper;
    private final ActivityCheckInMapper checkInMapper;
    private final ActivityMapper activityMapper;
    private final CertificateService certificateService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean recordCredit(Long studentId, Long activityId, Long checkInId) {
        // 查询活动信息
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在: " + activityId);
        }

        // 检查是否已记录
        SecondClassRecord existingRecord = recordMapper.selectByStudentIdAndActivityId(studentId, activityId);
        if (existingRecord != null) {
            throw new IllegalArgumentException("该活动学分已记录，无法重复记录");
        }

        // 创建学分记录
        SecondClassRecord record = new SecondClassRecord();
        record.setStudentId(studentId);
        record.setActivityId(activityId);
        record.setActivityName(activity.getActivityName());
        record.setActivityType(activity.getActivityType());
        record.setCredit(activity.getSecondClassCredit());
        record.setEarnedTime(LocalDateTime.now());

        // 获取当前学年学期
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1; // Calendar月份从0开始
        
        record.setAcademicYear(year);
        // 简单判断学期：3-8月为第2学期，9-2月为第1学期
        if (month >= 3 && month <= 8) {
            record.setSemester(2);
        } else {
            record.setSemester(1);
        }

        boolean result = recordMapper.insert(record) > 0;

        // 更新签到记录的学分发放状态
        if (checkInId != null) {
            ActivityCheckIn checkIn = checkInMapper.selectById(checkInId);
            if (checkIn != null) {
                checkIn.setCreditAwarded(1);
                checkInMapper.updateById(checkIn);
            }
        }

        return result;
    }

    @Override
    public int getTotalCredit(Long studentId) {
        Integer total = recordMapper.sumCreditByStudentId(studentId);
        return total != null ? total : 0;
    }

    @Override
    public int getCreditBySemester(Long studentId, Integer academicYear, Integer semester) {
        Integer credit = recordMapper.sumCreditByStudentIdAndSemester(studentId, academicYear, semester);
        return credit != null ? credit : 0;
    }

    @Override
    public int getCreditByActivityType(Long studentId, Integer activityType) {
        Integer credit = recordMapper.sumCreditByStudentIdAndActivityType(studentId, activityType);
        return credit != null ? credit : 0;
    }

    @Override
    public List<SecondClassRecord> getCreditDetails(Long studentId) {
        return recordMapper.selectByStudentId(studentId);
    }

    @Override
    public boolean generateCertificate(Long studentId, Integer requiredCredit) {
        int totalCredit = getTotalCredit(studentId);
        
        if (totalCredit < requiredCredit) {
            throw new IllegalArgumentException("学分不足，无法生成证书。当前学分: " + totalCredit + ", 要求学分: " + requiredCredit);
        }

        // 调用证书生成服务生成PDF证书
        CertificateDTO certificate = certificateService.generateSecondClassCertificate(
            studentId, 
            totalCredit, 
            requiredCredit
        );

        return certificate != null && certificate.getStatus() == 1;
    }

    @Override
    public List<Map<String, Object>> getRankings(Integer limit) {
        return recordMapper.selectTopStudents(limit);
    }

    @Override
    public int getParticipationStatistics(Long studentId) {
        Integer count = recordMapper.countActivitiesByStudentId(studentId);
        return count != null ? count : 0;
    }

    @Override
    public List<Map<String, Object>> getLowCreditWarningStudents(Integer minCredit) {
        return recordMapper.selectStudentsWithLowCredit(minCredit);
    }

    @Override
    public List<Map<String, Object>> getCreditStatisticsByType(Long studentId) {
        return recordMapper.selectCreditStatisticsByType(studentId);
    }
}
