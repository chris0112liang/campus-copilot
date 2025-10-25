package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.edu.converter.StudentCreditsConverter;
import com.smartcampus.edu.entity.*;
import com.smartcampus.edu.mapper.*;
import com.smartcampus.edu.service.StudentCreditsCalculationService;
import com.smartcampus.edu.vo.StudentCreditsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 学分计算服务实现
 *
 * 职责：负责学分计算、GPA计算、成绩发布时更新学分
 * 
 * @author BaSui (TDD Green)
 * @date 2025-10-16
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class StudentCreditsCalculationServiceImpl implements StudentCreditsCalculationService {

    private final ScoreMapper scoreMapper;
    private final CourseCategoryMapper categoryMapper;
    private final StudentCreditsMapper creditsMapper;
    private final StudentProfileMapper studentProfileMapper;
    private final StudentCreditsConverter converter; // MapStruct转换器

    @Override
    @Cacheable(value = "eduCredits", key = "'stat:' + #studentId + ':' + #semester")
    @Transactional(rollbackFor = Exception.class)
    public StudentCreditsVO calculateCredits(Long studentId, String semester) {
        log.info("计算学生学分，学生ID：{}，学期：{}", studentId, semester);

        // 查询学生档案信息
        StudentProfile profile = studentProfileMapper.selectByStudentId(studentId);
        Long majorId = profile != null ? profile.getMajorId() : null;

        // 1. 查询学生所有成绩
        LambdaQueryWrapper<Score> scoreQuery = new LambdaQueryWrapper<>();
        scoreQuery.eq(Score::getStudentId, studentId)
                  .le(Score::getSemester, semester) // 截止到指定学期
                  .orderByAsc(Score::getSemester);
        List<Score> scores = scoreMapper.selectList(scoreQuery);

        if (scores.isEmpty()) {
            log.warn("学生暂无成绩记录，学生ID：{}", studentId);
            return converter.createEmptyVO(studentId, semester);
        }

        // 2. 初始化学分统计对象
        StudentCredits credits = new StudentCredits();
        credits.setStudentId(studentId);
        credits.setSemester(semester);

        // 3. 按类别统计学分
        BigDecimal totalCredits = BigDecimal.ZERO;
        BigDecimal requiredCredits = BigDecimal.ZERO;
        BigDecimal electiveCredits = BigDecimal.ZERO;
        BigDecimal publicCredits = BigDecimal.ZERO;
        BigDecimal majorCredits = BigDecimal.ZERO;
        BigDecimal practiceCredits = BigDecimal.ZERO;
        BigDecimal failedCredits = BigDecimal.ZERO;
        BigDecimal retakePassedCredits = BigDecimal.ZERO;
        int failedCourses = 0;

        // GPA计算相关
        BigDecimal totalGradePoints = BigDecimal.ZERO; // 加权GPA用：Σ(GPA×学分)
        BigDecimal totalCreditsForGpa = BigDecimal.ZERO; // 加权GPA用：Σ学分
        BigDecimal sumGpa = BigDecimal.ZERO; // 简单平均GPA用：ΣGPA
        int courseCount = 0; // 简单平均GPA用：课程数

        for (Score score : scores) {
            // 查询课程分类（使用学生专业ID）
            CourseCategory category = categoryMapper.selectByCourseAndMajor(
                    score.getCourseId(), majorId);

            if (category == null) {
                log.warn("课程分类未配置，课程ID：{}", score.getCourseId());
                continue;
            }

            BigDecimal courseCredits = category.getCredits();
            if (courseCredits == null) {
                courseCredits = BigDecimal.ZERO;
            }

            boolean passed = score.getScore() != null && score.getScore().compareTo(new BigDecimal("60")) >= 0;

            // 统计各类学分
            if (passed) {
                totalCredits = totalCredits.add(courseCredits);

                // 按课程类型分类统计
                String categoryType = category.getCategoryType();
                switch (categoryType) {
                    case "PUBLIC_REQUIRED":
                        publicCredits = publicCredits.add(courseCredits);
                        requiredCredits = requiredCredits.add(courseCredits);
                        break;
                    case "MAJOR_REQUIRED":
                        majorCredits = majorCredits.add(courseCredits);
                        requiredCredits = requiredCredits.add(courseCredits);
                        break;
                    case "PUBLIC_ELECTIVE":
                        publicCredits = publicCredits.add(courseCredits);
                        electiveCredits = electiveCredits.add(courseCredits);
                        break;
                    case "MAJOR_ELECTIVE":
                        majorCredits = majorCredits.add(courseCredits);
                        electiveCredits = electiveCredits.add(courseCredits);
                        break;
                    case "PRACTICE":
                        practiceCredits = practiceCredits.add(courseCredits);
                        break;
                }

                // 检查是否为重修通过
                if (score.getIsRetake() != null && score.getIsRetake() == 1) {
                    retakePassedCredits = retakePassedCredits.add(courseCredits);
                }
            } else {
                // 挂科统计
                failedCourses++;
                failedCredits = failedCredits.add(courseCredits);
            }

            // GPA计算（所有课程都参与GPA计算）
            if (score.getScore() != null) {
                BigDecimal gpa = convertScoreToGPA(score.getScore());
                // 加权GPA计算
                totalGradePoints = totalGradePoints.add(courseCredits.multiply(gpa));
                totalCreditsForGpa = totalCreditsForGpa.add(courseCredits);
                // 简单平均GPA计算
                sumGpa = sumGpa.add(gpa);
                courseCount++;
            }
        }

        // 4. 计算简单平均GPA（不考虑学分权重）
        // 公式：简单平均GPA = ΣGPA / 课程数
        BigDecimal avgGpa = BigDecimal.ZERO;
        if (courseCount > 0) {
            avgGpa = sumGpa.divide(BigDecimal.valueOf(courseCount), 2, RoundingMode.HALF_UP);
        }

        // 5. 计算加权GPA（考虑学分权重）✅ 修复占位符算法
        // 公式：加权GPA = Σ(课程GPA × 课程学分) / Σ课程学分
        BigDecimal weightedGpa = BigDecimal.ZERO;
        if (totalCreditsForGpa.compareTo(BigDecimal.ZERO) > 0) {
            weightedGpa = totalGradePoints.divide(totalCreditsForGpa, 2, RoundingMode.HALF_UP);
        }

        // 6. 设置学分统计数据
        credits.setTotalCreditsEarned(totalCredits);
        credits.setRequiredCredits(requiredCredits);
        credits.setElectiveCredits(electiveCredits);
        credits.setPublicCredits(publicCredits);
        credits.setMajorCredits(majorCredits);
        credits.setPracticeCredits(practiceCredits);
        credits.setFailedCredits(failedCredits);
        credits.setRetakePassedCredits(retakePassedCredits);
        credits.setFailedCourses(failedCourses);
        credits.setAvgGpa(avgGpa);
        credits.setWeightedGpa(weightedGpa); // ✅ 真正的加权GPA
        credits.setLastCalculatedTime(LocalDateTime.now());

        // 7. 查询排名（使用学生的专业ID和班级信息）
        if (profile != null) {
            Integer majorRank = creditsMapper.selectMajorRank(studentId, profile.getMajorId(), semester);
            Integer classRank = creditsMapper.selectClassRank(studentId, profile.getClassId(), semester);
            credits.setMajorRank(majorRank);
            credits.setClassRank(classRank);
        }

        // 8. 保存或更新学分统计
        StudentCredits existing = creditsMapper.selectByStudentAndSemester(studentId, semester);
        if (existing != null) {
            credits.setId(existing.getId());
            creditsMapper.updateById(credits);
        } else {
            creditsMapper.insert(credits);
        }

        log.info("学分计算完成，学生ID：{}，总学分：{}，加权GPA：{}", studentId, totalCredits, weightedGpa);

        // 9. 使用MapStruct转换为VO
        return converter.toVO(credits, profile);
    }

    @Override
    @Cacheable(value = "eduCredits", key = "'gpa:' + #studentId + ':' + #semester")
    public BigDecimal calculateGPA(Long studentId, String semester) {
        StudentCreditsVO credits = calculateCredits(studentId, semester);
        return credits.getAvgGpa();
    }

    @Override
    @CacheEvict(value = "eduCredits", allEntries = true) // 清除所有学分缓存
    @Transactional(rollbackFor = Exception.class)
    public void updateCreditsOnScorePublish(Long studentId, String semester) {
        log.info("成绩发布触发学分更新，学生ID：{}，学期：{}", studentId, semester);
        calculateCredits(studentId, semester);
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 成绩转绩点
     */
    private BigDecimal convertScoreToGPA(BigDecimal score) {
        if (score == null) {
            return BigDecimal.ZERO;
        }
        if (score.compareTo(new BigDecimal("90")) >= 0) {
            return new BigDecimal("4.0");
        } else if (score.compareTo(new BigDecimal("80")) >= 0) {
            return new BigDecimal("3.0");
        } else if (score.compareTo(new BigDecimal("70")) >= 0) {
            return new BigDecimal("2.0");
        } else if (score.compareTo(new BigDecimal("60")) >= 0) {
            return new BigDecimal("1.0");
        } else {
            return BigDecimal.ZERO;
        }
    }

    // 注意：createEmptyCredits()和convertToVO()已迁移到StudentCreditsConverter
}
