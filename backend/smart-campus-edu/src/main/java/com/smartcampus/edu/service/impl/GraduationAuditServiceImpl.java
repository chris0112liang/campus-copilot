package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.entity.GraduationAudit;
import com.smartcampus.edu.entity.GraduationRequirement;
import com.smartcampus.edu.entity.StudentCredits;
import com.smartcampus.edu.entity.Score;
import com.smartcampus.edu.entity.CourseCategory;
import com.smartcampus.edu.mapper.GraduationAuditMapper;
import com.smartcampus.edu.mapper.GraduationRequirementMapper;
import com.smartcampus.edu.mapper.StudentCreditsMapper;
import com.smartcampus.edu.mapper.ScoreMapper;
import com.smartcampus.edu.mapper.CourseCategoryMapper;
import com.smartcampus.edu.service.GraduationAuditService;
import com.smartcampus.edu.service.StudentCreditsService;
import com.smartcampus.edu.vo.GraduationAuditVO;
import com.smartcampus.system.service.SemesterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import com.smartcampus.common.util.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 毕业审核服务实现
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class GraduationAuditServiceImpl implements GraduationAuditService {

    private final GraduationAuditMapper auditMapper;
    private final StudentCreditsMapper creditsMapper;
    private final GraduationRequirementMapper requirementMapper;
    private final StudentCreditsService creditsService;
    private final SemesterService semesterService;
    private final ScoreMapper scoreMapper;
    private final CourseCategoryMapper categoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GraduationAuditVO auditGraduation(Long studentId) {
        log.info("执行毕业审核，学生ID：{}", studentId);

        // 1. 计算最新学分统计
        String currentSemester = semesterService.getCurrentSemesterCached(); // 从缓存获取当前学期
        creditsService.calculateCredits(studentId, currentSemester);

        // 2. 查询学分统计
        StudentCredits credits = creditsMapper.selectByStudentAndSemester(studentId, currentSemester);
        if (credits == null) {
            throw new BusinessException("学分统计数据不存在");
        }

        // 3. 查询毕业要求
        GraduationRequirement requirement = requirementMapper.selectByMajorAndYear(1L, 2024);
        if (requirement == null) {
            throw new BusinessException("毕业要求配置不存在");
        }

        // 4. 创建审核记录
        GraduationAudit audit = new GraduationAudit();
        audit.setStudentId(studentId);
        audit.setAuditType(1); // 系统自动审核
        audit.setAuditStatus(1); // 审核中

        // 5. 执行6项检查
        StringBuilder auditComment = new StringBuilder();
        StringBuilder suggestions = new StringBuilder();
        int passedChecks = 0;

        // 检查1：总学分达标
        boolean totalCreditsCheck = credits.getTotalCreditsEarned()
                .compareTo(requirement.getTotalCreditsRequired()) >= 0;
        audit.setTotalCreditsCheck(totalCreditsCheck);
        if (totalCreditsCheck) {
            passedChecks++;
        } else {
            auditComment.append("1. 总学分不足：");
            auditComment.append("已获").append(credits.getTotalCreditsEarned()).append("学分，");
            auditComment.append("要求").append(requirement.getTotalCreditsRequired()).append("学分。\n");
            suggestions.append("建议选修课程补足学分。\n");
        }

        // 检查2：必修学分达标
        boolean requiredCreditsCheck = credits.getRequiredCredits()
                .compareTo(requirement.getRequiredCreditsMin()) >= 0;
        audit.setRequiredCreditsCheck(requiredCreditsCheck);
        if (requiredCreditsCheck) {
            passedChecks++;
        } else {
            auditComment.append("2. 必修学分不足：");
            auditComment.append("已获").append(credits.getRequiredCredits()).append("学分，");
            auditComment.append("要求").append(requirement.getRequiredCreditsMin()).append("学分。\n");
            suggestions.append("建议重修未通过的必修课程。\n");
        }

        // 检查3：选修学分达标
        boolean electiveCreditsCheck = credits.getElectiveCredits()
                .compareTo(requirement.getElectiveCreditsMin()) >= 0;
        audit.setElectiveCreditsCheck(electiveCreditsCheck);
        if (electiveCreditsCheck) {
            passedChecks++;
        } else {
            auditComment.append("3. 选修学分不足：");
            auditComment.append("已获").append(credits.getElectiveCredits()).append("学分，");
            auditComment.append("要求").append(requirement.getElectiveCreditsMin()).append("学分。\n");
            suggestions.append("建议选修更多选修课程。\n");
        }

        // 检查4：GPA达标
        boolean gpaCheck = credits.getAvgGpa().compareTo(requirement.getMinGpa()) >= 0;
        audit.setGpaCheck(gpaCheck);
        if (gpaCheck) {
            passedChecks++;
        } else {
            auditComment.append("4. GPA不达标：");
            auditComment.append("当前GPA为").append(credits.getAvgGpa()).append("，");
            auditComment.append("要求GPA≥").append(requirement.getMinGpa()).append("。\n");
            suggestions.append("建议重修低分课程以提升GPA。\n");
        }

        // 检查5：必修课全部通过（真正检查每门必修课是否及格）✅ 修复占位符算法
        List<String> failedRequiredCourses = new ArrayList<>();
        boolean requiredCoursesCheck = checkAllRequiredCoursesPassed(studentId, currentSemester, failedRequiredCourses);
        audit.setRequiredCoursesCheck(requiredCoursesCheck);
        if (requiredCoursesCheck) {
            passedChecks++;
        } else if (!failedRequiredCourses.isEmpty()) {
            auditComment.append("5. 必修课未全部通过：");
            auditComment.append("未通过课程包括：").append(String.join("、", failedRequiredCourses)).append("。\n");
            suggestions.append("建议尽快重修所有未通过的必修课程。\n");
        }

        // 检查6：无挂科或已重修通过
        boolean failedCoursesCheck = credits.getFailedCourses() == 0 ||
                credits.getRetakePassedCredits().compareTo(credits.getFailedCredits()) >= 0;
        audit.setFailedCoursesCheck(failedCoursesCheck);
        if (failedCoursesCheck) {
            passedChecks++;
        } else {
            auditComment.append("6. 存在未重修的挂科课程：");
            auditComment.append("挂科").append(credits.getFailedCourses()).append("门，");
            auditComment.append("挂科学分").append(credits.getFailedCredits()).append("学分。\n");
            suggestions.append("建议尽快重修所有挂科课程。\n");
        }

        // 6. 汇总审核结果
        boolean allPassed = passedChecks == 6;
        audit.setAuditResult(allPassed ? 1 : 0); // 1-通过，0-不通过
        audit.setAuditStatus(2); // 已完成

        if (allPassed) {
            audit.setAuditComment("恭喜！您已符合毕业条件，所有检查项均通过。");
            audit.setImprovementSuggestions("请继续保持，等待学校统一安排毕业事宜。");
        } else {
            audit.setAuditComment("您的毕业审核未通过，详细原因如下：\n" + auditComment.toString());
            audit.setImprovementSuggestions("改进建议：\n" + suggestions.toString());
        }

        audit.setAuditTime(LocalDateTime.now());

        // 7. 保存审核记录
        auditMapper.insert(audit);

        // 8. 更新学分统计的毕业状态
        credits.setGraduationStatus(allPassed ? 1 : 2);
        credits.setIsEligible(allPassed);
        creditsMapper.updateById(credits);

        log.info("毕业审核完成，学生ID：{}，审核结果：{}", studentId, allPassed ? "通过" : "不通过");

        // 9. 转换为VO并返回
        return convertToVO(audit);
    }

    @Override
    public List<GraduationAuditVO> getAuditHistory(Long studentId) {
        log.info("查询审核历史，学生ID：{}", studentId);
        List<GraduationAudit> audits = auditMapper.selectByStudentId(studentId);
        return audits.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public GraduationAuditVO getLatestAudit(Long studentId) {
        log.info("查询最新审核记录，学生ID：{}", studentId);
        GraduationAudit audit = auditMapper.selectLatestByStudentId(studentId);
        return audit != null ? convertToVO(audit) : null;
    }

    @Override
    public GraduationAuditVO getMyAuditReport() {
        Long studentId = SecurityUtils.getCurrentUserId();
        return getLatestAudit(studentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean manualReview(Long auditId, Long auditorId, boolean passed, String comment) {
        log.info("人工复核，审核ID：{}，审核人ID：{}，是否通过：{}", auditId, auditorId, passed);

        GraduationAudit audit = auditMapper.selectById(auditId);
        if (audit == null) {
            throw new BusinessException("审核记录不存在");
        }

        audit.setAuditType(2); // 人工复核
        audit.setAuditResult(passed ? 1 : 0);
        audit.setAuditComment(comment);
        audit.setAuditorId(auditorId);
        audit.setAuditTime(LocalDateTime.now());

        int rows = auditMapper.updateById(audit);
        return rows > 0;
    }

    /**
     * 检查所有必修课是否通过（真正的实现）
     * 
     * @param studentId 学生ID
     * @param semester 学期
     * @param failedCourses 输出参数：未通过的课程名称列表
     * @return 是否全部通过
     */
    private boolean checkAllRequiredCoursesPassed(Long studentId, String semester, List<String> failedCourses) {
        // 1. 查询学生所有成绩
        LambdaQueryWrapper<Score> scoreQuery = new LambdaQueryWrapper<>();
        scoreQuery.eq(Score::getStudentId, studentId)
                  .le(Score::getSemester, semester);
        List<Score> scores = scoreMapper.selectList(scoreQuery);

        if (scores.isEmpty()) {
            return false; // 没有成绩记录，不符合毕业条件
        }

        // 2. 筛选出必修课成绩（通过CourseCategory判断）
        boolean allPassed = true;
        for (Score score : scores) {
            // 查询课程分类
            LambdaQueryWrapper<CourseCategory> categoryQuery = new LambdaQueryWrapper<>();
            categoryQuery.eq(CourseCategory::getCourseId, score.getCourseId());
            CourseCategory category = categoryMapper.selectOne(categoryQuery);

            if (category == null) {
                continue; // 跳过没有分类信息的课程
            }

            String categoryType = category.getCategoryType();
            // 判断是否为必修课（PUBLIC_REQUIRED 或 MAJOR_REQUIRED）
            boolean isRequired = "PUBLIC_REQUIRED".equals(categoryType) || 
                                "MAJOR_REQUIRED".equals(categoryType);

            if (isRequired) {
                // 检查是否通过（成绩≥60分）
                BigDecimal finalScore = score.getScore();
                if (finalScore == null || finalScore.compareTo(new BigDecimal("60")) < 0) {
                    allPassed = false;
                    // 添加到未通过列表（使用课程ID作为名称，实际应从Course表查询）
                    failedCourses.add("课程ID:" + score.getCourseId());
                }
            }
        }

        return allPassed;
    }

    /**
     * 转换为VO
     *
     * @param audit 审核记录
     * @return 审核VO
     */
    private GraduationAuditVO convertToVO(GraduationAudit audit) {
        GraduationAuditVO vo = new GraduationAuditVO();
        BeanUtils.copyProperties(audit, vo);


        // 审核类型文本
        vo.setAuditTypeText(audit.getAuditType() == 1 ? "系统自动审核" : "人工复核");

        // 审核结果文本
        switch (audit.getAuditResult()) {
            case 0:
                vo.setAuditResultText("不通过");
                break;
            case 1:
                vo.setAuditResultText("通过");
                break;
            case 2:
                vo.setAuditResultText("待复核");
                break;
        }

        // 检查项列表
        List<GraduationAuditVO.CheckItem> checkItems = new ArrayList<>();
        checkItems.add(createCheckItem("总学分检查", audit.getTotalCreditsCheck(), ""));
        checkItems.add(createCheckItem("必修学分检查", audit.getRequiredCreditsCheck(), ""));
        checkItems.add(createCheckItem("选修学分检查", audit.getElectiveCreditsCheck(), ""));
        checkItems.add(createCheckItem("GPA检查", audit.getGpaCheck(), ""));
        checkItems.add(createCheckItem("必修课检查", audit.getRequiredCoursesCheck(), ""));
        checkItems.add(createCheckItem("挂科检查", audit.getFailedCoursesCheck(), ""));
        vo.setCheckItems(checkItems);

        return vo;
    }

    /**
     * 创建检查项
     *
     * @param name   名称
     * @param passed 是否通过
     * @param detail 详情
     * @return 检查项
     */
    private GraduationAuditVO.CheckItem createCheckItem(String name, Boolean passed, String detail) {
        GraduationAuditVO.CheckItem item = new GraduationAuditVO.CheckItem();
        item.setName(name);
        item.setPassed(passed != null && passed);
        item.setDetail(detail);
        return item;
    }


}
