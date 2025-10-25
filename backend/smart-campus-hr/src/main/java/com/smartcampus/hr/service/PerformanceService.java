package com.smartcampus.hr.service;

import com.smartcampus.hr.dto.PerformanceEvaluationDTO;
import com.smartcampus.hr.dto.PerformanceKPIDTO;
import com.smartcampus.hr.entity.PerformanceEvaluation;
import com.smartcampus.hr.entity.PerformanceKPI;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 绩效考核服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface PerformanceService {

    /**
     * 创建KPI
     */
    Long createKPI(PerformanceKPIDTO dto);

    /**
     * 删除KPI
     */
    void deleteKPI(Long id);

    /**
     * 查询KPI列表
     */
    List<PerformanceKPI> listKPIs(Integer evaluationCycle);

    /**
     * 验证KPI权重总和
     */
    void validateKPIWeights(Integer evaluationCycle);

    /**
     * 创建考核
     */
    Long createEvaluation(PerformanceEvaluationDTO dto);

    /**
     * 员工自评
     */
    void selfEvaluate(Long evaluationId, BigDecimal selfScore);

    /**
     * 上级评分
     */
    void supervisorEvaluate(Long evaluationId, BigDecimal supervisorScore, String comments);

    /**
     * 计算最终得分
     */
    BigDecimal calculateFinalScore(Long evaluationId);

    /**
     * 查询员工考核历史
     */
    List<PerformanceEvaluation> getEmployeeEvaluationHistory(Long employeeId);

    /**
     * 查询部门绩效统计
     */
    List<Map<String, Object>> getDepartmentStatistics(Integer year, Integer period);

    /**
     * 查询员工排名
     */
    List<Map<String, Object>> getEmployeeRanking(Integer year, Integer period);

    /**
     * 考核申诉
     */
    void submitAppeal(Long evaluationId, String appealReason);
}
