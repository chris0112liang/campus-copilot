package com.smartcampus.hr.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.hr.BaseTest;
import com.smartcampus.hr.dto.PerformanceEvaluationDTO;
import com.smartcampus.hr.dto.PerformanceKPIDTO;
import com.smartcampus.hr.entity.PerformanceEvaluation;
import com.smartcampus.hr.entity.PerformanceKPI;
import com.smartcampus.hr.mapper.PerformanceEvaluationMapper;
import com.smartcampus.hr.mapper.PerformanceKPIMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 绩效考核服务测试类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("绩效考核服务测试")
class PerformanceServiceImplTest extends BaseTest {

    @Mock
    private PerformanceKPIMapper kpiMapper;

    @Mock
    private PerformanceEvaluationMapper evaluationMapper;

    @InjectMocks
    private PerformanceServiceImpl performanceService;

    private PerformanceKPIDTO testKPIDTO;
    private PerformanceKPI testKPI;
    private PerformanceEvaluationDTO testEvaluationDTO;
    private PerformanceEvaluation testEvaluation;

    @BeforeEach
    @Override
    public void setUp() {
        // 准备KPI测试数据
        testKPIDTO = new PerformanceKPIDTO();
        testKPIDTO.setKpiName("销售业绩");
        testKPIDTO.setDescription("月度销售额");
        testKPIDTO.setWeight(new BigDecimal("40"));
        testKPIDTO.setTargetValue(new BigDecimal("100000"));
        testKPIDTO.setUnitOfMeasure("元");
        testKPIDTO.setEvaluationCycle(0); // 月度
        testKPIDTO.setStatus(1);

        testKPI = new PerformanceKPI();
        testKPI.setId(1L);
        testKPI.setKpiName("销售业绩");
        testKPI.setDescription("月度销售额");
        testKPI.setWeight(new BigDecimal("40"));
        testKPI.setTargetValue(new BigDecimal("100000"));
        testKPI.setUnitOfMeasure("元");
        testKPI.setEvaluationCycle(0);
        testKPI.setStatus(1);

        // 准备考核测试数据
        testEvaluationDTO = new PerformanceEvaluationDTO();
        testEvaluationDTO.setEmployeeId(1L);
        testEvaluationDTO.setEvaluationCycle(0); // 月度
        testEvaluationDTO.setEvaluationYear(2025);
        testEvaluationDTO.setEvaluationPeriod(1); // 1月
        testEvaluationDTO.setEvaluationStatus(0); // 待自评
        testEvaluationDTO.setSupervisorId(2L);

        testEvaluation = new PerformanceEvaluation();
        testEvaluation.setId(1L);
        testEvaluation.setEmployeeId(1L);
        testEvaluationDTO.setEvaluationCycle(0);
        testEvaluation.setEvaluationYear(2025);
        testEvaluation.setEvaluationPeriod(1);
        testEvaluation.setEvaluationStatus(0);
        testEvaluation.setSupervisorId(2L);
    }

    @Test
    @DisplayName("创建KPI - 成功")
    void testCreateKPI_Success() {
        // 准备Mock数据
        doAnswer(invocation -> {
            PerformanceKPI kpi = invocation.getArgument(0);
            kpi.setId(1L);
            return 1;
        }).when(kpiMapper).insert(any(PerformanceKPI.class));

        // 执行测试
        Long id = performanceService.createKPI(testKPIDTO);

        // 验证结果
        assertNotNull(id);
        assertEquals(1L, id);

        // 验证调用
        verify(kpiMapper, times(1)).insert(any(PerformanceKPI.class));
    }

    @Test
    @DisplayName("创建KPI - 权重校验（总和需为100）")
    void testCreateKPI_WeightValidation() {
        // 准备Mock数据 - 已有KPI权重70
        PerformanceKPI existingKPI = new PerformanceKPI();
        existingKPI.setWeight(new BigDecimal("70"));
        List<PerformanceKPI> existingKPIs = new ArrayList<>();
        existingKPIs.add(existingKPI);

        when(kpiMapper.selectList(any())).thenReturn(existingKPIs);

        // 新KPI权重40，总和会超过100
        testKPIDTO.setWeight(new BigDecimal("40"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            performanceService.createKPI(testKPIDTO);
        });

        assertEquals("KPI权重总和不能超过100", exception.getMessage());
        verify(kpiMapper, never()).insert(any(PerformanceKPI.class));
    }

    @Test
    @DisplayName("删除KPI - 成功")
    void testDeleteKPI_Success() {
        // 准备Mock数据
        when(kpiMapper.selectById(1L)).thenReturn(testKPI);
        when(kpiMapper.deleteById(1L)).thenReturn(1);

        // 执行测试
        assertDoesNotThrow(() -> performanceService.deleteKPI(1L));

        // 验证调用
        verify(kpiMapper, times(1)).selectById(1L);
        verify(kpiMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("创建考核 - 成功")
    void testCreateEvaluation_Success() {
        // 准备Mock数据
        doAnswer(invocation -> {
            PerformanceEvaluation evaluation = invocation.getArgument(0);
            evaluation.setId(1L);
            return 1;
        }).when(evaluationMapper).insert(any(PerformanceEvaluation.class));

        // 执行测试
        Long id = performanceService.createEvaluation(testEvaluationDTO);

        // 验证结果
        assertNotNull(id);
        assertEquals(1L, id);

        // 验证调用
        verify(evaluationMapper, times(1)).insert(any(PerformanceEvaluation.class));
    }

    @Test
    @DisplayName("员工自评 - 成功")
    void testSelfEvaluate_Success() {
        // 准备Mock数据
        testEvaluation.setEvaluationStatus(0); // 待自评
        when(evaluationMapper.selectById(1L)).thenReturn(testEvaluation);
        doReturn(1).when(evaluationMapper).updateById(any(PerformanceEvaluation.class));

        // 执行测试
        BigDecimal selfScore = new BigDecimal("85");
        assertDoesNotThrow(() -> performanceService.selfEvaluate(1L, selfScore));

        // 验证调用
        verify(evaluationMapper, times(1)).selectById(1L);
        verify(evaluationMapper, times(1)).updateById(any(PerformanceEvaluation.class));
    }

    @Test
    @DisplayName("上级评分 - 成功")
    void testSupervisorEvaluate_Success() {
        // 准备Mock数据
        testEvaluation.setEvaluationStatus(1); // 待上级评分
        testEvaluation.setSelfScore(new BigDecimal("85"));
        when(evaluationMapper.selectById(1L)).thenReturn(testEvaluation);
        doReturn(1).when(evaluationMapper).updateById(any(PerformanceEvaluation.class));

        // 执行测试
        BigDecimal supervisorScore = new BigDecimal("90");
        assertDoesNotThrow(() -> performanceService.supervisorEvaluate(1L, supervisorScore, "表现优秀"));

        // 验证调用
        verify(evaluationMapper, times(1)).selectById(1L);
        verify(evaluationMapper, times(1)).updateById(any(PerformanceEvaluation.class));
    }

    @Test
    @DisplayName("计算最终得分 - 权重计算")
    void testCalculateFinalScore_WeightedAverage() {
        // 准备Mock数据
        testEvaluation.setSelfScore(new BigDecimal("85"));
        testEvaluation.setSupervisorScore(new BigDecimal("90"));
        when(evaluationMapper.selectById(1L)).thenReturn(testEvaluation);

        // 执行测试（自评40% + 上级60%）
        BigDecimal finalScore = performanceService.calculateFinalScore(1L);

        // 验证结果：85 * 0.4 + 90 * 0.6 = 34 + 54 = 88
        assertNotNull(finalScore);
        assertEquals(new BigDecimal("88.00"), finalScore);

        // 验证调用
        verify(evaluationMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("查询员工考核历史 - 成功")
    void testGetEmployeeEvaluationHistory_Success() {
        // 准备Mock数据
        List<PerformanceEvaluation> evaluations = new ArrayList<>();
        evaluations.add(testEvaluation);
        when(evaluationMapper.selectList(any())).thenReturn(evaluations);

        // 执行测试
        List<PerformanceEvaluation> result = performanceService.getEmployeeEvaluationHistory(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());

        // 验证调用
        verify(evaluationMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("查询部门绩效统计 - 成功")
    void testGetDepartmentStatistics_Success() {
        // 准备Mock数据
        List<Map<String, Object>> statistics = new ArrayList<>();
        when(evaluationMapper.selectDepartmentStatistics(2025, 1)).thenReturn(statistics);

        // 执行测试
        List<Map<String, Object>> result = performanceService.getDepartmentStatistics(2025, 1);

        // 验证结果
        assertNotNull(result);

        // 验证调用
        verify(evaluationMapper, times(1)).selectDepartmentStatistics(2025, 1);
    }

    @Test
    @DisplayName("查询员工排名 - 成功")
    void testGetEmployeeRanking_Success() {
        // 准备Mock数据
        List<Map<String, Object>> ranking = new ArrayList<>();
        when(evaluationMapper.selectEmployeeRanking(2025, 1)).thenReturn(ranking);

        // 执行测试
        List<Map<String, Object>> result = performanceService.getEmployeeRanking(2025, 1);

        // 验证结果
        assertNotNull(result);

        // 验证调用
        verify(evaluationMapper, times(1)).selectEmployeeRanking(2025, 1);
    }

    @Test
    @DisplayName("考核申诉 - 提交")
    void testSubmitAppeal_Success() {
        // 准备Mock数据
        testEvaluation.setEvaluationStatus(2); // 已完成
        when(evaluationMapper.selectById(1L)).thenReturn(testEvaluation);
        doReturn(1).when(evaluationMapper).updateById(any(PerformanceEvaluation.class));

        // 执行测试
        assertDoesNotThrow(() -> performanceService.submitAppeal(1L, "对评分有异议"));

        // 验证调用
        verify(evaluationMapper, times(1)).selectById(1L);
        verify(evaluationMapper, times(1)).updateById(any(PerformanceEvaluation.class));
    }

    @Test
    @DisplayName("验证KPI权重总和 - 失败（超过100）")
    void testValidateKPIWeights_ExceedsLimit() {
        // 准备Mock数据 - KPI权重总和110
        PerformanceKPI kpi1 = new PerformanceKPI();
        kpi1.setWeight(new BigDecimal("60"));
        PerformanceKPI kpi2 = new PerformanceKPI();
        kpi2.setWeight(new BigDecimal("50"));

        List<PerformanceKPI> kpis = new ArrayList<>();
        kpis.add(kpi1);
        kpis.add(kpi2);

        when(kpiMapper.selectList(any())).thenReturn(kpis);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            performanceService.validateKPIWeights(0);
        });

        assertEquals("KPI权重总和必须等于100", exception.getMessage());
    }
}
