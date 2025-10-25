package com.smartcampus.edu.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.entity.*;
import com.smartcampus.edu.mapper.*;
import com.smartcampus.edu.service.StudentCreditsService;
import com.smartcampus.edu.service.WarningService;
import com.smartcampus.edu.vo.StudentCreditsVO;
import com.smartcampus.edu.vo.WarningStatisticsVO;
import com.smartcampus.edu.event.WarningCreatedEvent;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学业预警服务实现
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WarningServiceImpl implements WarningService {

    private final StudentWarningMapper studentWarningMapper;
    private final WarningRuleMapper warningRuleMapper;
    private final WarningHandleMapper warningHandleMapper;
    private final StudentProfileMapper studentProfileMapper;
    private final StudentCreditsService studentCreditsService;
    private final GraduationRequirementMapper graduationRequirementMapper;
    private final UserMapper userMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public void detectAllWarnings() {
        log.info("开始执行全局预警检测");

        // 查询所有在读学生
        LambdaQueryWrapper<StudentProfile> query = new LambdaQueryWrapper<>();
        query.eq(StudentProfile::getStatus, 1); // 在读状态
        List<StudentProfile> profiles = studentProfileMapper.selectList(query);

        int detectedCount = 0;
        int warningCount = 0;

        for (StudentProfile profile : profiles) {
            try {
                List<StudentWarning> warnings = detectStudentWarnings(profile.getStudentId());
                detectedCount++;
                warningCount += warnings.size();
            } catch (Exception e) {
                log.error("学生预警检测失败，学生ID: {}, 错误: {}", profile.getStudentId(), e.getMessage());
            }
        }

        log.info("全局预警检测完成，检测学生数: {}, 触发预警数: {}", detectedCount, warningCount);
    }

    @Override
    @Transactional
    public List<StudentWarning> detectStudentWarnings(Long studentId) {
        log.info("检测学生预警，学生ID: {}", studentId);

        List<StudentWarning> warnings = new ArrayList<>();

        // 检测学分预警
        StudentWarning creditWarning = checkCreditWarning(studentId);
        if (creditWarning != null) {
            warnings.add(creditWarning);
        }

        // 检测GPA预警
        StudentWarning gpaWarning = checkGPAWarning(studentId);
        if (gpaWarning != null) {
            warnings.add(gpaWarning);
        }

        // 检测挂科预警
        StudentWarning failureWarning = checkFailureWarning(studentId);
        if (failureWarning != null) {
            warnings.add(failureWarning);
        }

        return warnings;
    }

    @Override
    @Transactional
    public StudentWarning checkCreditWarning(Long studentId) {
        log.debug("检测学分预警，学生ID: {}", studentId);

        // 获取当前学期
        String currentSemester = getCurrentSemester();

        // 查询学生学分统计
        StudentCreditsVO creditsVO = studentCreditsService.calculateCredits(studentId, currentSemester);
        StudentProfile profile = studentProfileMapper.selectByStudentId(studentId);

        if (profile == null || creditsVO == null) {
            return null;
        }

        // 查询毕业要求
        GraduationRequirement requirement = graduationRequirementMapper.selectByMajorAndYear(
                profile.getMajorId(), profile.getEnrollmentYear());

        if (requirement == null) {
            return null;
        }

        // 计算学分完成率
        // 计算总学期数（真实算法）✅ 修复占位符算法
        int totalSemesters = calculateTotalSemesters(profile.getEnrollmentYear());

        BigDecimal expectedCredits = requirement.getTotalCreditsRequired()
                .divide(BigDecimal.valueOf(8), 2, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(totalSemesters));

        BigDecimal progressRate = creditsVO.getTotalCreditsEarned()
                .divide(expectedCredits, 4, RoundingMode.HALF_UP);

        // 查询学分预警规则（按优先级降序）
        List<WarningRule> rules = warningRuleMapper.selectActiveRules(1); // 类型1=学分预警

        for (WarningRule rule : rules) {
            if (matchRule(progressRate, rule)) {
                // 检查是否已存在相同类型和等级的未处理预警
                if (hasUnhandledWarning(studentId, 1, rule.getWarningLevel())) {
                    log.debug("学生已存在相同类型预警，跳过创建");
                    continue;
                }

                // 创建预警记录
                StudentWarning warning = new StudentWarning();
                warning.setStudentId(studentId);
                warning.setWarningType(1); // 学分预警
                warning.setWarningLevel(rule.getWarningLevel());
                warning.setWarningReason(buildWarningReason(rule, progressRate, creditsVO, expectedCredits));
                warning.setWarningTime(LocalDateTime.now());
                warning.setStatus(0); // 待处理
                warning.setSemester(getCurrentSemester());

                // 保存预警详情
                Map<String, Object> content = new HashMap<>();
                content.put("earned", creditsVO.getTotalCreditsEarned());
                content.put("required", expectedCredits);
                content.put("progressRate", progressRate.multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP));
                warning.setWarningContent(JSON.toJSONString(content));

                studentWarningMapper.insert(warning);

                // 发送通知
                sendWarningNotification(warning);

                log.info("触发学分预警，学生ID: {}, 等级: {}, 完成率: {}%", 
                        studentId, rule.getWarningLevel(), progressRate.multiply(BigDecimal.valueOf(100)));

                return warning;
            }
        }

        return null;
    }

    @Override
    @Transactional
    public StudentWarning checkGPAWarning(Long studentId) {
        log.debug("检测GPA预警，学生ID: {}", studentId);

        // 获取当前学期
        String currentSemester = getCurrentSemester();

        // 查询学生学分统计
        StudentCreditsVO creditsVO = studentCreditsService.calculateCredits(studentId, currentSemester);
        if (creditsVO == null) {
            return null;
        }

        // 查询GPA预警规则
        List<WarningRule> rules = warningRuleMapper.selectActiveRules(2); // 类型2=GPA预警

        for (WarningRule rule : rules) {
            JSONObject config = JSON.parseObject(rule.getConditionConfig());
            BigDecimal threshold = config.getBigDecimal("gpa");

            if (creditsVO.getAvgGpa().compareTo(threshold) < 0) {
                // 检查是否已存在相同预警
                if (hasUnhandledWarning(studentId, 2, rule.getWarningLevel())) {
                    continue;
                }

                // 创建预警记录
                StudentWarning warning = new StudentWarning();
                warning.setStudentId(studentId);
                warning.setWarningType(2); // GPA预警
                warning.setWarningLevel(rule.getWarningLevel());
                warning.setWarningReason(String.format("平均GPA %.2f，低于 %.2f",
                        creditsVO.getAvgGpa(), threshold));
                warning.setWarningTime(LocalDateTime.now());
                warning.setStatus(0);
                warning.setSemester(getCurrentSemester());

                Map<String, Object> content = new HashMap<>();
                content.put("gpa", creditsVO.getAvgGpa());
                content.put("threshold", threshold);
                warning.setWarningContent(JSON.toJSONString(content));

                studentWarningMapper.insert(warning);
                sendWarningNotification(warning);

                log.info("触发GPA预警，学生ID: {}, 等级: {}, GPA: {}",
                        studentId, rule.getWarningLevel(), creditsVO.getAvgGpa());

                return warning;
            }
        }

        return null;
    }

    @Override
    @Transactional
    public StudentWarning checkFailureWarning(Long studentId) {
        log.debug("检测挂科预警，学生ID: {}", studentId);

        // 获取当前学期
        String currentSemester = getCurrentSemester();

        // 查询学生学分统计
        StudentCreditsVO creditsVO = studentCreditsService.calculateCredits(studentId, currentSemester);

        if (creditsVO == null) {
            return null;
        }

        // 计算挂科门数（真实统计）✅ 修复占位符算法
        int failedCount = creditsVO.getFailedCourses(); // 直接使用学分统计中的挂科门数

        if (failedCount == 0) {
            return null;
        }

        // 查询挂科预警规则
        List<WarningRule> rules = warningRuleMapper.selectActiveRules(3); // 类型3=挂科预警

        for (WarningRule rule : rules) {
            JSONObject config = JSON.parseObject(rule.getConditionConfig());
            Integer threshold = config.getInteger("totalFailedCount");

            if (threshold != null && failedCount >= threshold) {
                // 检查是否已存在相同预警
                if (hasUnhandledWarning(studentId, 3, rule.getWarningLevel())) {
                    continue;
                }

                // 创建预警记录
                StudentWarning warning = new StudentWarning();
                warning.setStudentId(studentId);
                warning.setWarningType(3); // 挂科预警
                warning.setWarningLevel(rule.getWarningLevel());
                warning.setWarningReason(String.format("累计挂科 %d 门课程", failedCount));
                warning.setWarningTime(LocalDateTime.now());
                warning.setStatus(0);
                warning.setSemester(getCurrentSemester());

                Map<String, Object> content = new HashMap<>();
                content.put("count", failedCount);
                content.put("failedCredits", creditsVO.getFailedCredits());
                warning.setWarningContent(JSON.toJSONString(content));

                studentWarningMapper.insert(warning);
                sendWarningNotification(warning);

                log.info("触发挂科预警，学生ID: {}, 等级: {}, 挂科门数: {}", 
                        studentId, rule.getWarningLevel(), failedCount);

                return warning;
            }
        }

        return null;
    }

    @Override
    public List<StudentWarning> getStudentWarnings(Long studentId) {
        return studentWarningMapper.selectByStudentId(studentId);
    }

    @Override
    public List<StudentWarning> getUnhandledWarnings(Long studentId) {
        return studentWarningMapper.selectUnhandledByStudentId(studentId);
    }

    @Override
    @Transactional
    public WarningHandle handleWarning(Long warningId, WarningHandle handle) {
        log.info("处理预警，预警ID: {}", warningId);

        // 查询预警记录
        StudentWarning warning = studentWarningMapper.selectById(warningId);
        if (warning == null) {
            throw new BusinessException("预警记录不存在");
        }

        // 更新预警状态
        warning.setStatus(1); // 处理中
        warning.setHandlerId(handle.getHandlerId());
        warning.setHandleTime(LocalDateTime.now());
        studentWarningMapper.updateById(warning);

        // 保存处理记录
        handle.setWarningId(warningId);
        handle.setHandleTime(LocalDateTime.now());
        warningHandleMapper.insert(handle);

        log.info("预警处理记录已保存，预警ID: {}", warningId);

        return handle;
    }

    @Override
    @Transactional
    public void resolveWarning(Long warningId) {
        log.info("解除预警，预警ID: {}", warningId);

        StudentWarning warning = studentWarningMapper.selectById(warningId);
        if (warning == null) {
            throw new BusinessException("预警记录不存在");
        }

        warning.setStatus(3); // 已解除
        studentWarningMapper.updateById(warning);
    }

    @Override
    public void sendWarningNotification(StudentWarning warning) {
        log.info("发送预警通知，学生ID: {}, 预警类型: {}, 等级: {}", 
                warning.getStudentId(), warning.getWarningType(), warning.getWarningLevel());

        try {
            // 查询学生用户信息
            User student = userMapper.selectById(warning.getStudentId());
            if (student == null) {
                log.warn("未找到学生用户信息，学生ID: {}", warning.getStudentId());
                return;
            }

            // 构建消息标题和内容 (由事件监听器处理)
            eventPublisher.publishEvent(new WarningCreatedEvent(this, warning));

        } catch (Exception e) {
            log.error("发送预警通知失败，学生ID: {}, 错误: {}", warning.getStudentId(), e.getMessage(), e);
            // 发送失败不影响预警创建流程，仅记录日志
        }
    }



    @Override
    public WarningStatisticsVO getWarningStatistics() {
        WarningStatisticsVO stats = new WarningStatisticsVO();

        // 总预警数
        stats.setTotalWarnings(studentWarningMapper.selectCount(null));

        // 待处理预警数
        stats.setPendingWarnings(countWarnings(null, null, 0));

        // 按等级统计
        stats.setYellowWarnings(countWarnings(null, 1, null));
        stats.setOrangeWarnings(countWarnings(null, 2, null));
        stats.setRedWarnings(countWarnings(null, 3, null));

        // 按类型统计
        stats.setCreditWarnings(countWarnings(1, null, null));
        stats.setGpaWarnings(countWarnings(2, null, null));
        stats.setFailureWarnings(countWarnings(3, null, null));
        stats.setAttendanceWarnings(countWarnings(4, null, null));
        stats.setGraduationWarnings(countWarnings(5, null, null));

        return stats;
    }

    @Override
    public Long countWarnings(Integer warningType, Integer warningLevel, Integer status) {
        return studentWarningMapper.countByCondition(warningType, warningLevel, status);
    }

    /**
     * 匹配规则
     */
    private boolean matchRule(BigDecimal value, WarningRule rule) {
        JSONObject config = JSON.parseObject(rule.getConditionConfig());
        BigDecimal threshold = config.getBigDecimal("progressRate");
        String operator = config.getString("operator");

        if (threshold == null) {
            return false;
        }

        return "<".equals(operator) && value.compareTo(threshold) < 0;
    }

    /**
     * 构建预警原因
     */
    private String buildWarningReason(WarningRule rule, BigDecimal progressRate,
                                      StudentCreditsVO creditsVO, BigDecimal expectedCredits) {
        String template = rule.getNotificationTemplate();
        if (template == null) {
            return String.format("学分完成率%.2f%%", progressRate.multiply(BigDecimal.valueOf(100)));
        }

        return template
                .replace("{earned}", creditsVO.getTotalCreditsEarned().toString())
                .replace("{required}", expectedCredits.setScale(1, RoundingMode.HALF_UP).toString())
                .replace("{progressRate}", progressRate.multiply(BigDecimal.valueOf(100))
                        .setScale(2, RoundingMode.HALF_UP).toString());
    }

    /**
     * 检查是否已存在未处理的相同预警
     */
    private boolean hasUnhandledWarning(Long studentId, Integer warningType, Integer warningLevel) {
        LambdaQueryWrapper<StudentWarning> query = new LambdaQueryWrapper<>();
        query.eq(StudentWarning::getStudentId, studentId)
             .eq(StudentWarning::getWarningType, warningType)
             .eq(StudentWarning::getWarningLevel, warningLevel)
             .in(StudentWarning::getStatus, 0, 1); // 待处理或处理中
        return studentWarningMapper.selectCount(query) > 0;
    }

    /**
     * 计算总学期数（基于入学年份）✅ 新增方法
     * 
     * 算法：
     * 1. 假设入学时间为入学年份的9月1日（秋季入学）
     * 2. 使用学期编号算法计算从入学到现在的学期数
     * 
     * @param enrollmentYear 入学年份
     * @return 总学期数
     */
    private int calculateTotalSemesters(Integer enrollmentYear) {
        if (enrollmentYear == null) {
            return 1; // 默认返回1个学期
        }
        
        // 假设入学时间为入学年份的9月1日
        int enrollmentSemesterCode = enrollmentYear * 2 + 1; // 秋季学期
        
        // 计算当前学期编号
        int currentYear = java.time.Year.now().getValue();
        int currentMonth = java.time.LocalDate.now().getMonthValue();
        int currentSemesterCode;
        
        if (currentMonth >= 2 && currentMonth <= 6) {
            // 春季学期
            currentSemesterCode = currentYear * 2;
        } else if (currentMonth >= 9 && currentMonth <= 12) {
            // 秋季学期
            currentSemesterCode = currentYear * 2 + 1;
        } else {
            // 1月算作上一年的秋季学期
            currentSemesterCode = (currentYear - 1) * 2 + 1;
        }
        
        // 学期数 = 编号差 + 1
        return Math.max(1, currentSemesterCode - enrollmentSemesterCode + 1);
    }

    /**
     * 获取当前学期
     */
    private String getCurrentSemester() {
        int year = java.time.Year.now().getValue();
        int month = java.time.LocalDate.now().getMonthValue();
        if (month >= 2 && month <= 7) {
            return year + "-2";
        } else {
            return year + "-1";
        }
    }
}
