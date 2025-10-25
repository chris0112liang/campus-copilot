package com.smartcampus.data.service;

import com.smartcampus.data.dto.RiskAssessmentDTO;

import java.util.List;

/**
 * 风险评估服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface RiskAssessmentService {

    /**
     * 评估学生的挂科风险
     *
     * @param studentId 学生ID
     * @param semester  学期
     * @return 风险评估结果
     */
    RiskAssessmentDTO assessFailRisk(Long studentId, String semester);

    /**
     * 评估学生的辍学风险
     *
     * @param studentId 学生ID
     * @param semester  学期
     * @return 风险评估结果
     */
    RiskAssessmentDTO assessDropoutRisk(Long studentId, String semester);

    /**
     * 评估学生的就业困难风险
     *
     * @param studentId 学生ID
     * @return 风险评估结果
     */
    RiskAssessmentDTO assessEmploymentRisk(Long studentId);

    /**
     * 综合评估学生风险
     *
     * @param studentId 学生ID
     * @param semester  学期
     * @return 风险评估结果
     */
    RiskAssessmentDTO comprehensiveAssessment(Long studentId, String semester);

    /**
     * 批量评估学生风险
     *
     * @param studentIds 学生ID列表
     * @param semester   学期
     * @return 风险评估结果列表
     */
    List<RiskAssessmentDTO> batchAssessment(List<Long> studentIds, String semester);

    /**
     * 获取高风险学生列表
     *
     * @param semester  学期
     * @param riskType  风险类型（FAIL-挂科，DROPOUT-辍学，EMPLOYMENT-就业）
     * @param riskLevel 风险等级（LOW-低，MEDIUM-中，HIGH-高，CRITICAL-极高）
     * @return 高风险学生列表
     */
    List<RiskAssessmentDTO> getHighRiskStudents(String semester, String riskType, String riskLevel);
}
