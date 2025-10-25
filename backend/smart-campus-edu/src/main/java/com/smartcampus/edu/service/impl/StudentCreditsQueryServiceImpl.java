package com.smartcampus.edu.service.impl;

import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.edu.entity.GraduationRequirement;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.mapper.GraduationRequirementMapper;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import com.smartcampus.edu.service.StudentCreditsCalculationService;
import com.smartcampus.edu.service.StudentCreditsQueryService;
import com.smartcampus.edu.vo.CreditProgressVO;
import com.smartcampus.edu.vo.StudentCreditsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 学分查询服务实现
 *
 * 职责：负责学分进度查询、我的学分查询
 * 
 * @author BaSui (TDD Green)
 * @date 2025-10-16
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class StudentCreditsQueryServiceImpl implements StudentCreditsQueryService {

    private final StudentCreditsCalculationService calculationService;
    private final StudentProfileMapper studentProfileMapper;
    private final GraduationRequirementMapper requirementMapper;

    @Override
    @Cacheable(value = "eduCredits", key = "'progress:' + #studentId + ':' + #semester")
    public CreditProgressVO getCreditProgress(Long studentId, String semester) {
        log.info("查询学分进度，学生ID：{}，学期：{}", studentId, semester);

        // 1. 计算学分统计
        StudentCreditsVO creditsVO = calculationService.calculateCredits(studentId, semester);

        // 2. 查询学生档案和毕业要求
        StudentProfile profile = studentProfileMapper.selectByStudentId(studentId);
        GraduationRequirement requirement = null;
        if (profile != null) {
            requirement = requirementMapper.selectByMajorAndYear(
                    profile.getMajorId(), profile.getEnrollmentYear());
        }

        // 3. 构建学分进度VO
        CreditProgressVO progressVO = new CreditProgressVO();
        progressVO.setStudentId(studentId);
        progressVO.setStudentName(creditsVO.getStudentName());
        progressVO.setCurrentSemester(semester);

        // 根据毕业要求计算各项进度
        if (requirement != null) {
            // 总学分要求
            CreditProgressVO.CreditItem totalItem = new CreditProgressVO.CreditItem();
            totalItem.setEarned(creditsVO.getTotalCreditsEarned());
            totalItem.setRequired(requirement.getTotalCreditsRequired());
            totalItem.setCompletionRate(calculateCompletionRate(totalItem.getEarned(), totalItem.getRequired()));
            totalItem.setIsMet(totalItem.getEarned().compareTo(totalItem.getRequired()) >= 0);
            totalItem.setGap(totalItem.getRequired().subtract(totalItem.getEarned()));
            progressVO.setTotalCredits(totalItem);

            // 必修学分要求
            if (requirement.getRequiredCreditsMin() != null) {
                CreditProgressVO.CreditItem requiredItem = new CreditProgressVO.CreditItem();
                requiredItem.setEarned(creditsVO.getRequiredCredits());
                requiredItem.setRequired(requirement.getRequiredCreditsMin());
                requiredItem.setCompletionRate(calculateCompletionRate(requiredItem.getEarned(), requiredItem.getRequired()));
                requiredItem.setIsMet(requiredItem.getEarned().compareTo(requiredItem.getRequired()) >= 0);
                requiredItem.setGap(requiredItem.getRequired().subtract(requiredItem.getEarned()));
                progressVO.setRequiredCredits(requiredItem);
            }

            // 选修学分要求
            if (requirement.getElectiveCreditsMin() != null) {
                CreditProgressVO.CreditItem electiveItem = new CreditProgressVO.CreditItem();
                electiveItem.setEarned(creditsVO.getElectiveCredits());
                electiveItem.setRequired(requirement.getElectiveCreditsMin());
                electiveItem.setCompletionRate(calculateCompletionRate(electiveItem.getEarned(), electiveItem.getRequired()));
                electiveItem.setIsMet(electiveItem.getEarned().compareTo(electiveItem.getRequired()) >= 0);
                electiveItem.setGap(electiveItem.getRequired().subtract(electiveItem.getEarned()));
                progressVO.setElectiveCredits(electiveItem);
            }

            // GPA信息
            CreditProgressVO.GpaInfo gpaInfo = new CreditProgressVO.GpaInfo();
            gpaInfo.setAvgGpa(creditsVO.getAvgGpa());
            gpaInfo.setWeightedGpa(creditsVO.getWeightedGpa());
            gpaInfo.setMinGpaRequired(requirement.getMinGpa());
            gpaInfo.setIsMet(gpaInfo.getAvgGpa().compareTo(gpaInfo.getMinGpaRequired()) >= 0);
            progressVO.setGpaInfo(gpaInfo);
        } else {
            // 未找到毕业要求，使用默认值
            CreditProgressVO.CreditItem totalItem = new CreditProgressVO.CreditItem();
            totalItem.setEarned(creditsVO.getTotalCreditsEarned());
            totalItem.setRequired(new BigDecimal("150")); // 默认值
            totalItem.setCompletionRate(calculateCompletionRate(totalItem.getEarned(), totalItem.getRequired()));
            totalItem.setIsMet(totalItem.getEarned().compareTo(totalItem.getRequired()) >= 0);
            totalItem.setGap(totalItem.getRequired().subtract(totalItem.getEarned()));
            progressVO.setTotalCredits(totalItem);

            CreditProgressVO.GpaInfo gpaInfo = new CreditProgressVO.GpaInfo();
            gpaInfo.setAvgGpa(creditsVO.getAvgGpa());
            gpaInfo.setWeightedGpa(creditsVO.getWeightedGpa());
            gpaInfo.setMinGpaRequired(new BigDecimal("2.0")); // 默认值
            gpaInfo.setIsMet(gpaInfo.getAvgGpa().compareTo(gpaInfo.getMinGpaRequired()) >= 0);
            progressVO.setGpaInfo(gpaInfo);
        }

        // 挂科信息
        CreditProgressVO.FailInfo failInfo = new CreditProgressVO.FailInfo();
        failInfo.setFailedCourses(creditsVO.getFailedCourses());
        failInfo.setFailedCredits(creditsVO.getFailedCredits());
        failInfo.setRetakePassedCredits(creditsVO.getRetakePassedCredits());
        failInfo.setUnretakeCredits(creditsVO.getFailedCredits().subtract(creditsVO.getRetakePassedCredits()));
        progressVO.setFailInfo(failInfo);

        // 排名信息
        CreditProgressVO.RankInfo rankInfo = new CreditProgressVO.RankInfo();
        rankInfo.setMajorRank(creditsVO.getMajorRank());
        rankInfo.setClassRank(creditsVO.getClassRank());
        progressVO.setRankInfo(rankInfo);

        return progressVO;
    }

    @Override
    public StudentCreditsVO getMyCredits(String semester) {
        Long studentId = SecurityUtils.getCurrentUserId();
        return calculationService.calculateCredits(studentId, semester);
    }

    @Override
    public CreditProgressVO getMyCreditProgress(String semester) {
        Long studentId = SecurityUtils.getCurrentUserId();
        return getCreditProgress(studentId, semester);
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 计算完成率
     */
    private BigDecimal calculateCompletionRate(BigDecimal earned, BigDecimal required) {
        if (required.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return earned.divide(required, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
