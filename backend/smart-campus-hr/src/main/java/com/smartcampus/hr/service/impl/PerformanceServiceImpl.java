package com.smartcampus.hr.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.hr.dto.PerformanceEvaluationDTO;
import com.smartcampus.hr.dto.PerformanceKPIDTO;
import com.smartcampus.hr.entity.PerformanceEvaluation;
import com.smartcampus.hr.entity.PerformanceKPI;
import com.smartcampus.hr.mapper.PerformanceEvaluationMapper;
import com.smartcampus.hr.mapper.PerformanceKPIMapper;
import com.smartcampus.hr.service.PerformanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 绩效考核服务实现
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PerformanceServiceImpl implements PerformanceService {

    private final PerformanceKPIMapper kpiMapper;
    private final PerformanceEvaluationMapper evaluationMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createKPI(PerformanceKPIDTO dto) {
        // 查询同周期的KPI
        LambdaQueryWrapper<PerformanceKPI> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PerformanceKPI::getEvaluationCycle, dto.getEvaluationCycle());
        wrapper.eq(PerformanceKPI::getStatus, 1); // 启用状态
        List<PerformanceKPI> existingKPIs = kpiMapper.selectList(wrapper);

        // 计算权重总和
        BigDecimal totalWeight = existingKPIs.stream()
                .map(PerformanceKPI::getWeight)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 校验权重总和
        BigDecimal newTotalWeight = totalWeight.add(dto.getWeight());
        if (newTotalWeight.compareTo(new BigDecimal("100")) > 0) {
            throw new BusinessException("KPI权重总和不能超过100");
        }

        // 创建KPI
        PerformanceKPI kpi = new PerformanceKPI();
        BeanUtils.copyProperties(dto, kpi);
        kpiMapper.insert(kpi);

        return kpi.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteKPI(Long id) {
        // 查询KPI
        PerformanceKPI kpi = kpiMapper.selectById(id);
        if (kpi == null) {
            throw new BusinessException("KPI不存在");
        }

        // 删除KPI
        kpiMapper.deleteById(id);
    }

    @Override
    public List<PerformanceKPI> listKPIs(Integer evaluationCycle) {
        LambdaQueryWrapper<PerformanceKPI> wrapper = new LambdaQueryWrapper<>();
        if (evaluationCycle != null) {
            wrapper.eq(PerformanceKPI::getEvaluationCycle, evaluationCycle);
        }
        wrapper.eq(PerformanceKPI::getStatus, 1); // 启用状态
        return kpiMapper.selectList(wrapper);
    }

    @Override
    public void validateKPIWeights(Integer evaluationCycle) {
        // 查询同周期的KPI
        LambdaQueryWrapper<PerformanceKPI> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PerformanceKPI::getEvaluationCycle, evaluationCycle);
        wrapper.eq(PerformanceKPI::getStatus, 1);
        List<PerformanceKPI> kpis = kpiMapper.selectList(wrapper);

        // 计算权重总和
        BigDecimal totalWeight = kpis.stream()
                .map(PerformanceKPI::getWeight)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 校验权重总和必须等于100
        if (totalWeight.compareTo(new BigDecimal("100")) != 0) {
            throw new BusinessException("KPI权重总和必须等于100");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createEvaluation(PerformanceEvaluationDTO dto) {
        // 创建考核
        PerformanceEvaluation evaluation = new PerformanceEvaluation();
        BeanUtils.copyProperties(dto, evaluation);
        evaluation.setEvaluationStatus(0); // 待自评

        evaluationMapper.insert(evaluation);

        return evaluation.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void selfEvaluate(Long evaluationId, BigDecimal selfScore) {
        // 查询考核
        PerformanceEvaluation evaluation = evaluationMapper.selectById(evaluationId);
        if (evaluation == null) {
            throw new BusinessException("考核记录不存在");
        }

        // 校验状态
        if (evaluation.getEvaluationStatus() != 0) {
            throw new BusinessException("考核状态不正确");
        }

        // 更新自评分
        evaluation.setSelfScore(selfScore);
        evaluation.setEvaluationStatus(1); // 待上级评分
        evaluationMapper.updateById(evaluation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void supervisorEvaluate(Long evaluationId, BigDecimal supervisorScore, String comments) {
        // 查询考核
        PerformanceEvaluation evaluation = evaluationMapper.selectById(evaluationId);
        if (evaluation == null) {
            throw new BusinessException("考核记录不存在");
        }

        // 校验状态
        if (evaluation.getEvaluationStatus() != 1) {
            throw new BusinessException("考核状态不正确");
        }

        // 更新上级评分
        evaluation.setSupervisorScore(supervisorScore);
        evaluation.setComments(comments);

        // 计算最终得分（自评40% + 上级60%）
        BigDecimal selfWeight = new BigDecimal("0.4");
        BigDecimal supervisorWeight = new BigDecimal("0.6");
        BigDecimal finalScore = evaluation.getSelfScore().multiply(selfWeight)
                .add(supervisorScore.multiply(supervisorWeight))
                .setScale(2, RoundingMode.HALF_UP);

        evaluation.setFinalScore(finalScore);
        evaluation.setEvaluationStatus(2); // 已完成

        evaluationMapper.updateById(evaluation);
    }

    @Override
    public BigDecimal calculateFinalScore(Long evaluationId) {
        // 查询考核
        PerformanceEvaluation evaluation = evaluationMapper.selectById(evaluationId);
        if (evaluation == null) {
            throw new BusinessException("考核记录不存在");
        }

        // 计算最终得分（自评40% + 上级60%）
        BigDecimal selfWeight = new BigDecimal("0.4");
        BigDecimal supervisorWeight = new BigDecimal("0.6");
        BigDecimal finalScore = evaluation.getSelfScore().multiply(selfWeight)
                .add(evaluation.getSupervisorScore().multiply(supervisorWeight))
                .setScale(2, RoundingMode.HALF_UP);

        return finalScore;
    }

    @Override
    public List<PerformanceEvaluation> getEmployeeEvaluationHistory(Long employeeId) {
        LambdaQueryWrapper<PerformanceEvaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PerformanceEvaluation::getEmployeeId, employeeId);
        wrapper.orderByDesc(PerformanceEvaluation::getEvaluationYear);
        wrapper.orderByDesc(PerformanceEvaluation::getEvaluationPeriod);
        return evaluationMapper.selectList(wrapper);
    }

    @Override
    public List<Map<String, Object>> getDepartmentStatistics(Integer year, Integer period) {
        return evaluationMapper.selectDepartmentStatistics(year, period);
    }

    @Override
    public List<Map<String, Object>> getEmployeeRanking(Integer year, Integer period) {
        return evaluationMapper.selectEmployeeRanking(year, period);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitAppeal(Long evaluationId, String appealReason) {
        // 查询考核
        PerformanceEvaluation evaluation = evaluationMapper.selectById(evaluationId);
        if (evaluation == null) {
            throw new BusinessException("考核记录不存在");
        }

        // 校验状态
        if (evaluation.getEvaluationStatus() != 2) {
            throw new BusinessException("只能对已完成的考核提出申诉");
        }

        // 记录申诉信息（在comments字段追加）
        // 说明：当前使用comments字段记录申诉，简单快速
        // 扩展方案：如需完整申诉流程（审批/驳回/历史记录），可创建独立的申诉表
        // CREATE TABLE hr_performance_appeal (
        //   id BIGINT PRIMARY KEY,
        //   evaluation_id BIGINT COMMENT '考核ID',
        //   appeal_reason TEXT COMMENT '申诉原因',
        //   appeal_status VARCHAR(20) COMMENT '申诉状态：PENDING/APPROVED/REJECTED',
        //   handler_id BIGINT COMMENT '处理人ID',
        //   handle_result TEXT COMMENT '处理结果',
        //   create_time DATETIME,
        //   update_time DATETIME
        // );
        String currentComments = evaluation.getComments() != null ? evaluation.getComments() : "";
        evaluation.setComments(currentComments + "\n【申诉记录-" + LocalDateTime.now() + "】\n申诉原因：" + appealReason);
        evaluationMapper.updateById(evaluation);
        
        log.info("绩效申诉已记录：evaluationId={}", evaluationId);
    }
}
