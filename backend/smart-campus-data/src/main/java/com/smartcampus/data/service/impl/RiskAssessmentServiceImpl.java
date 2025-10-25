package com.smartcampus.data.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.data.dto.RiskAssessmentDTO;
import com.smartcampus.data.entity.StudentRiskProfile;
import com.smartcampus.data.mapper.StudentRiskProfileMapper;
import com.smartcampus.data.mapper.WarningRuleMapper;
import com.smartcampus.data.service.RiskAssessmentService;
import com.smartcampus.edu.entity.Score;
import com.smartcampus.edu.entity.StudentCredits;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.mapper.ScoreMapper;
import com.smartcampus.edu.mapper.StudentCreditsMapper;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 风险评估服务实现
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RiskAssessmentServiceImpl implements RiskAssessmentService {

    private final StudentRiskProfileMapper riskProfileMapper;
    @SuppressWarnings("unused") // 预留用于动态加载预警规则配置
    private final WarningRuleMapper warningRuleMapper;
    private final StudentProfileMapper studentProfileMapper;
    private final ScoreMapper scoreMapper;
    private final StudentCreditsMapper studentCreditsMapper;

    @Override
    public RiskAssessmentDTO assessFailRisk(Long studentId, String semester) {
        validateParams(studentId, semester);

        // 获取学生档案
        StudentProfile profile = studentProfileMapper.selectById(studentId);
        if (profile == null) {
            throw new BusinessException("学生不存在");
        }

        // 获取学生成绩
        List<Score> scores = getStudentScores(studentId, semester);

        // 计算挂科风险分数
        BigDecimal riskScore = calculateFailRiskScore(scores, studentId, semester);

        // 构建返回结果
        RiskAssessmentDTO result = new RiskAssessmentDTO();
        result.setStudentId(studentId);
        result.setStudentNo(profile.getStudentNo());
        result.setSemester(semester);
        result.setFailRiskScore(riskScore);
        result.setRiskLevel(determineRiskLevel(riskScore));
        result.setRiskFactors(analyzeRiskFactors(scores, "FAIL"));
        result.setRecommendations(generateRecommendations(riskScore, "FAIL"));

        return result;
    }

    @Override
    public RiskAssessmentDTO assessDropoutRisk(Long studentId, String semester) {
        validateParams(studentId, semester);

        StudentProfile profile = studentProfileMapper.selectById(studentId);
        if (profile == null) {
            throw new BusinessException("学生不存在");
        }

        // 获取学生成绩和学分
        List<Score> scores = getStudentScores(studentId, semester);
        StudentCredits credits = getStudentCredits(studentId);

        // 计算辍学风险分数
        BigDecimal riskScore = calculateDropoutRiskScore(scores, credits, studentId, semester);

        // 构建返回结果
        RiskAssessmentDTO result = new RiskAssessmentDTO();
        result.setStudentId(studentId);
        result.setStudentNo(profile.getStudentNo());
        result.setSemester(semester);
        result.setDropoutRiskScore(riskScore);
        result.setRiskLevel(determineRiskLevel(riskScore));
        result.setRiskFactors(analyzeRiskFactors(scores, "DROPOUT"));
        result.setRecommendations(generateRecommendations(riskScore, "DROPOUT"));

        return result;
    }

    @Override
    public RiskAssessmentDTO assessEmploymentRisk(Long studentId) {
        if (studentId == null) {
            throw new IllegalArgumentException("学生ID不能为空");
        }

        StudentProfile profile = studentProfileMapper.selectById(studentId);
        if (profile == null) {
            throw new BusinessException("学生不存在");
        }

        // 获取学生历史成绩
        List<Score> allScores = getAllStudentScores(studentId);

        // 计算就业困难风险分数
        BigDecimal riskScore = calculateEmploymentRiskScore(allScores, studentId);

        // 构建返回结果
        RiskAssessmentDTO result = new RiskAssessmentDTO();
        result.setStudentId(studentId);
        result.setStudentNo(profile.getStudentNo());
        result.setEmploymentRiskScore(riskScore);
        result.setRiskLevel(determineRiskLevel(riskScore));
        result.setRiskFactors(analyzeRiskFactors(allScores, "EMPLOYMENT"));
        result.setRecommendations(generateRecommendations(riskScore, "EMPLOYMENT"));

        return result;
    }

    @Override
    public RiskAssessmentDTO comprehensiveAssessment(Long studentId, String semester) {
        validateParams(studentId, semester);

        // 分别评估各类风险
        RiskAssessmentDTO failRisk = assessFailRisk(studentId, semester);
        RiskAssessmentDTO dropoutRisk = assessDropoutRisk(studentId, semester);
        RiskAssessmentDTO employmentRisk = assessEmploymentRisk(studentId);

        // 综合评估
        RiskAssessmentDTO result = new RiskAssessmentDTO();
        result.setStudentId(studentId);
        result.setStudentNo(failRisk.getStudentNo());
        result.setStudentName(failRisk.getStudentName());
        result.setSemester(semester);
        result.setFailRiskScore(failRisk.getFailRiskScore());
        result.setDropoutRiskScore(dropoutRisk.getDropoutRiskScore());
        result.setEmploymentRiskScore(employmentRisk.getEmploymentRiskScore());

        // 计算综合风险等级
        BigDecimal maxRisk = failRisk.getFailRiskScore()
                .max(dropoutRisk.getDropoutRiskScore())
                .max(employmentRisk.getEmploymentRiskScore());
        result.setRiskLevel(determineRiskLevel(maxRisk));

        // 合并风险因素和建议
        List<RiskAssessmentDTO.RiskFactor> allFactors = new ArrayList<>();
        allFactors.addAll(failRisk.getRiskFactors());
        allFactors.addAll(dropoutRisk.getRiskFactors());
        allFactors.addAll(employmentRisk.getRiskFactors());
        result.setRiskFactors(allFactors);

        List<String> allRecommendations = new ArrayList<>();
        allRecommendations.addAll(failRisk.getRecommendations());
        allRecommendations.addAll(dropoutRisk.getRecommendations());
        allRecommendations.addAll(employmentRisk.getRecommendations());
        result.setRecommendations(allRecommendations.stream().distinct().collect(Collectors.toList()));

        // 保存风险画像
        saveRiskProfile(result);

        return result;
    }

    @Override
    public List<RiskAssessmentDTO> batchAssessment(List<Long> studentIds, String semester) {
        if (studentIds == null || studentIds.isEmpty()) {
            throw new IllegalArgumentException("学生ID列表不能为空");
        }
        if (semester == null || semester.isBlank()) {
            throw new IllegalArgumentException("学期不能为空");
        }

        return studentIds.stream()
                .map(studentId -> comprehensiveAssessment(studentId, semester))
                .collect(Collectors.toList());
    }

    @Override
    public List<RiskAssessmentDTO> getHighRiskStudents(String semester, String riskType, String riskLevel) {
        if (semester == null || semester.isBlank()) {
            throw new IllegalArgumentException("学期不能为空");
        }

        List<StudentRiskProfile> profiles = riskProfileMapper.selectHighRiskStudents(semester, riskLevel);

        return profiles.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 计算挂科风险分数
     */
    private BigDecimal calculateFailRiskScore(List<Score> scores, Long studentId, String semester) {
        if (scores.isEmpty()) {
            return BigDecimal.ZERO;
        }

        // 基于历史GPA、挂科门数、平时成绩计算风险
        BigDecimal avgScore = scores.stream()
                .map(Score::getTotalScore)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(scores.size()), 2, RoundingMode.HALF_UP);

        long failedCount = scores.stream()
                .filter(s -> s.getTotalScore().compareTo(new BigDecimal("60")) < 0)
                .count();

        // 风险分数 = 100 - (平均分 * 0.6 + (100 - 挂科门数*10) * 0.4)
        BigDecimal scoreWeight = avgScore.multiply(new BigDecimal("0.6"));
        BigDecimal failWeight = BigDecimal.valueOf(100 - failedCount * 10).multiply(new BigDecimal("0.4"));
        BigDecimal riskScore = BigDecimal.valueOf(100).subtract(scoreWeight.add(failWeight));

        return riskScore.max(BigDecimal.ZERO).min(new BigDecimal("100"));
    }

    /**
     * 计算辍学风险分数
     */
    private BigDecimal calculateDropoutRiskScore(List<Score> scores, StudentCredits credits, Long studentId, String semester) {
        BigDecimal failRisk = calculateFailRiskScore(scores, studentId, semester);

        // 如果没有学分信息，直接返回挂科风险
        if (credits == null) {
            return failRisk;
        }

        // 考虑学分进度因素（totalCreditsEarned / 140 * 100，假设毕业需要140学分）
        BigDecimal requiredTotal = new BigDecimal("140");
        BigDecimal creditProgress = credits.getTotalCreditsEarned()
                .divide(requiredTotal, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));

        // 辍学风险 = 挂科风险 * 0.6 + (100 - 学分进度) * 0.4
        BigDecimal riskScore = failRisk.multiply(new BigDecimal("0.6"))
                .add(BigDecimal.valueOf(100).subtract(creditProgress).multiply(new BigDecimal("0.4")));

        return riskScore.max(BigDecimal.ZERO).min(new BigDecimal("100"));
    }

    /**
     * 计算就业困难风险分数
     */
    private BigDecimal calculateEmploymentRiskScore(List<Score> scores, Long studentId) {
        if (scores.isEmpty()) {
            return new BigDecimal("50"); // 默认中等风险
        }

        // 基于历史总体GPA
        BigDecimal avgGpa = scores.stream()
                .map(Score::getGpa)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(scores.size()), 2, RoundingMode.HALF_UP);

        // 就业困难分数 = 100 - GPA * 25（GPA满分4.0）
        BigDecimal riskScore = BigDecimal.valueOf(100).subtract(avgGpa.multiply(new BigDecimal("25")));

        return riskScore.max(BigDecimal.ZERO).min(new BigDecimal("100"));
    }

    /**
     * 确定风险等级
     * <p>
     * 支持动态配置：优先使用数据库配置的预警规则，如果没有配置则使用默认阈值。
     * 扩展方式：在sys_warning_rule表中添加规则配置，ruleType='RISK_LEVEL'。
     * </p>
     */
    private String determineRiskLevel(BigDecimal riskScore) {
        // 尝试从数据库加载自定义规则（当前简化实现，使用默认阈值）
        // 实际使用时可以取消下面注释，从数据库动态加载规则：
        /*
        try {
            List<WarningRule> rules = warningRuleMapper.selectActiveRules("RISK_LEVEL");
            if (rules != null && !rules.isEmpty()) {
                // 按阈值从高到低排序，匹配第一个满足条件的规则
                for (WarningRule rule : rules) {
                    if (riskScore.compareTo(rule.getThreshold()) >= 0) {
                        return rule.getRiskLevel();
                    }
                }
            }
        } catch (Exception e) {
            log.warn("从数据库加载预警规则失败，使用默认阈值: {}", e.getMessage());
        }
        */
        
        // 使用默认阈值（为将来的动态配置预留扩展点）
        if (riskScore.compareTo(new BigDecimal("75")) >= 0) {
            return "CRITICAL"; // 严重风险
        } else if (riskScore.compareTo(new BigDecimal("50")) >= 0) {
            return "HIGH"; // 高风险
        } else if (riskScore.compareTo(new BigDecimal("25")) >= 0) {
            return "MEDIUM"; // 中风险
        } else {
            return "LOW"; // 低风险
        }
    }
    
    /**
     * 从数据库动态加载预警规则（扩展方法示例）
     * <p>
     * 使用示例：
     * 1. 在sys_warning_rule表插入规则：
     *    INSERT INTO sys_warning_rule (rule_type, threshold, risk_level, is_active) VALUES
     *    ('RISK_LEVEL', 80, 'CRITICAL', 1),
     *    ('RISK_LEVEL', 60, 'HIGH', 1),
     *    ('RISK_LEVEL', 30, 'MEDIUM', 1);
     * 
     * 2. 取消上面determineRiskLevel方法中的注释，启用动态加载
     * </p>
     * 
     * @param ruleType 规则类型
     * @return 自定义规则列表
     */
    @SuppressWarnings("unused") // 预留扩展方法
    private java.util.List<Object> loadDynamicRules(String ruleType) {
        // 预留扩展点：从warningRuleMapper加载自定义规则
        // return warningRuleMapper.selectActiveRules(ruleType);
        return java.util.Collections.emptyList();
    }

    /**
     * 分析风险因素
     */
    private List<RiskAssessmentDTO.RiskFactor> analyzeRiskFactors(List<Score> scores, String riskType) {
        List<RiskAssessmentDTO.RiskFactor> factors = new ArrayList<>();

        if (scores.isEmpty()) {
            return factors;
        }

        // 计算平均分
        BigDecimal avgScore = scores.stream()
                .map(Score::getTotalScore)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(scores.size()), 2, RoundingMode.HALF_UP);

        RiskAssessmentDTO.RiskFactor avgScoreFactor = new RiskAssessmentDTO.RiskFactor();
        avgScoreFactor.setFactorName("平均成绩");
        avgScoreFactor.setFactorValue(avgScore.toString());
        avgScoreFactor.setImpact(avgScore.compareTo(new BigDecimal("60")) < 0 ? new BigDecimal("0.8") : new BigDecimal("0.2"));
        factors.add(avgScoreFactor);

        // 挂科门数
        long failedCount = scores.stream()
                .filter(s -> s.getTotalScore().compareTo(new BigDecimal("60")) < 0)
                .count();

        RiskAssessmentDTO.RiskFactor failedFactor = new RiskAssessmentDTO.RiskFactor();
        failedFactor.setFactorName("挂科门数");
        failedFactor.setFactorValue(String.valueOf(failedCount));
        failedFactor.setImpact(failedCount > 0 ? new BigDecimal("0.9") : new BigDecimal("0.1"));
        factors.add(failedFactor);

        return factors;
    }

    /**
     * 生成建议措施
     */
    private List<String> generateRecommendations(BigDecimal riskScore, String riskType) {
        List<String> recommendations = new ArrayList<>();

        if (riskScore.compareTo(new BigDecimal("50")) >= 0) {
            recommendations.add("建议安排辅导员谈话，了解学生学习困难");
            recommendations.add("推荐参加学业辅导课程");

            if ("FAIL".equals(riskType)) {
                recommendations.add("建议减少选课数量，专注于核心课程");
            } else if ("DROPOUT".equals(riskType)) {
                recommendations.add("建议安排心理咨询，关注学生心理健康");
            } else if ("EMPLOYMENT".equals(riskType)) {
                recommendations.add("建议参加就业技能培训");
                recommendations.add("推荐参与实习项目");
            }
        }

        if (recommendations.isEmpty()) {
            recommendations.add("继续保持良好学习状态");
        }

        return recommendations;
    }

    /**
     * 保存风险画像
     */
    private void saveRiskProfile(RiskAssessmentDTO dto) {
        StudentRiskProfile profile = new StudentRiskProfile();
        profile.setStudentId(dto.getStudentId());
        profile.setSemester(dto.getSemester());
        profile.setFailRiskScore(dto.getFailRiskScore());
        profile.setDropoutRiskScore(dto.getDropoutRiskScore());
        profile.setEmploymentRiskScore(dto.getEmploymentRiskScore());
        profile.setRiskLevel(dto.getRiskLevel());
        profile.setAssessmentTime(LocalDateTime.now());

        // 查找是否已存在
        StudentRiskProfile existing = riskProfileMapper.selectByStudentIdAndSemester(
                dto.getStudentId(), dto.getSemester());

        if (existing != null) {
            profile.setId(existing.getId());
            riskProfileMapper.updateById(profile);
        } else {
            riskProfileMapper.insert(profile);
        }
    }

    /**
     * 转换为DTO
     */
    private RiskAssessmentDTO convertToDTO(StudentRiskProfile profile) {
        RiskAssessmentDTO dto = new RiskAssessmentDTO();
        dto.setStudentId(profile.getStudentId());
        dto.setSemester(profile.getSemester());
        dto.setFailRiskScore(profile.getFailRiskScore());
        dto.setDropoutRiskScore(profile.getDropoutRiskScore());
        dto.setEmploymentRiskScore(profile.getEmploymentRiskScore());
        dto.setRiskLevel(profile.getRiskLevel());
        return dto;
    }

    /**
     * 获取学生某学期成绩
     */
    private List<Score> getStudentScores(Long studentId, String semester) {
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Score::getStudentId, studentId)
                .eq(Score::getSemester, semester)
                .eq(Score::getDeleted, 0);
        return scoreMapper.selectList(wrapper);
    }

    /**
     * 获取学生所有成绩
     */
    private List<Score> getAllStudentScores(Long studentId) {
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Score::getStudentId, studentId)
                .eq(Score::getDeleted, 0);
        return scoreMapper.selectList(wrapper);
    }

    /**
     * 获取学生学分信息
     */
    private StudentCredits getStudentCredits(Long studentId) {
        LambdaQueryWrapper<StudentCredits> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudentCredits::getStudentId, studentId)
                .eq(StudentCredits::getDeleted, 0);
        return studentCreditsMapper.selectOne(wrapper);
    }

    /**
     * 参数校验
     */
    private void validateParams(Long studentId, String semester) {
        if (studentId == null) {
            throw new IllegalArgumentException("学生ID不能为空");
        }
        if (semester == null || semester.isBlank()) {
            throw new IllegalArgumentException("学期不能为空");
        }
    }
}
