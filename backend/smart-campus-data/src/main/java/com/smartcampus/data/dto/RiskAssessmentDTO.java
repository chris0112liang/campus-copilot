package com.smartcampus.data.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 风险评估DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
public class RiskAssessmentDTO {

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学生姓名
     */
    private String studentName;

    /**
     * 学号
     */
    private String studentNo;

    /**
     * 学期
     */
    private String semester;

    /**
     * 挂科风险分数
     */
    private BigDecimal failRiskScore;

    /**
     * 辍学风险分数
     */
    private BigDecimal dropoutRiskScore;

    /**
     * 就业困难分数
     */
    private BigDecimal employmentRiskScore;

    /**
     * 综合风险等级
     */
    private String riskLevel;

    /**
     * 风险因素列表
     */
    private List<RiskFactor> riskFactors;

    /**
     * 建议措施列表
     */
    private List<String> recommendations;

    @Data
    public static class RiskFactor {
        private String factorName;
        private String factorValue;
        private BigDecimal impact;
    }
}
