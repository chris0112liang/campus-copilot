package com.smartcampus.edu.service.impl;

import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.mapper.StudentCreditsMapper;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import com.smartcampus.edu.service.StudentCreditsRankingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * 排名统计服务实现
 *
 * 职责：负责专业排名、班级排名统计
 * 
 * @author BaSui (TDD Green)
 * @date 2025-10-16
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class StudentCreditsRankingServiceImpl implements StudentCreditsRankingService {

    private final StudentCreditsMapper creditsMapper;
    private final StudentProfileMapper studentProfileMapper;

    @Override
    @Cacheable(value = "eduCredits", key = "'rank:major:' + #studentId + ':' + #semester")
    public Integer getRankInMajor(Long studentId, String semester) {
        log.info("查询专业排名，学生ID：{}，学期：{}", studentId, semester);

        // 获取学生专业ID后查询排名
        StudentProfile profile = studentProfileMapper.selectByStudentId(studentId);
        if (profile == null || profile.getMajorId() == null) {
            log.warn("学生档案不存在或专业未设置，学生ID：{}", studentId);
            return null;
        }

        // 检查是否有学分记录
        if (creditsMapper.selectByStudentAndSemester(studentId, semester) == null) {
            log.warn("学生无学分记录，学生ID：{}，学期：{}", studentId, semester);
            return null;
        }

        Integer rank = creditsMapper.selectMajorRank(studentId, profile.getMajorId(), semester);
        log.info("专业排名查询完成，学生ID：{}，排名：{}", studentId, rank);
        return rank;
    }

    @Override
    @Cacheable(value = "eduCredits", key = "'rank:class:' + #studentId + ':' + #semester")
    public Integer getRankInClass(Long studentId, String semester) {
        log.info("查询班级排名，学生ID：{}，学期：{}", studentId, semester);

        // 获取学生班级信息后查询排名
        StudentProfile profile = studentProfileMapper.selectByStudentId(studentId);
        if (profile == null || profile.getClassId() == null) {
            log.warn("学生档案不存在或班级未设置，学生ID：{}", studentId);
            return null;
        }

        // 检查是否有学分记录
        if (creditsMapper.selectByStudentAndSemester(studentId, semester) == null) {
            log.warn("学生无学分记录，学生ID：{}，学期：{}", studentId, semester);
            return null;
        }

        Integer rank = creditsMapper.selectClassRank(studentId, profile.getClassId(), semester);
        log.info("班级排名查询完成，学生ID：{}，排名：{}", studentId, rank);
        return rank;
    }
}
