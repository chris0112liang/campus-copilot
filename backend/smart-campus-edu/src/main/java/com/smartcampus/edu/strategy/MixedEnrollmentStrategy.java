package com.smartcampus.edu.strategy;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.smartcampus.edu.dto.EnrollmentApplicationDTO;
import com.smartcampus.edu.vo.EnrollmentResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 混合选课策略
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 2: 选课策略配置 - 分阶段使用不同策略
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MixedEnrollmentStrategy implements EnrollmentStrategy {

    private final PriorityEnrollmentStrategy priorityStrategy;
    private final LotteryEnrollmentStrategy lotteryStrategy;
    private final FcfsEnrollmentStrategy fcfsStrategy;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Override
    public EnrollmentResult execute(Long courseId, Integer capacity,
                                    List<EnrollmentApplicationDTO> applications,
                                    String strategyConfig) {
        log.info("执行混合选课策略，课程ID: {}, 容量: {}, 申请人数: {}", 
                courseId, capacity, applications.size());

        // 1. 解析策略配置
        JSONObject config = JSON.parseObject(strategyConfig);
        JSONArray phases = config.getJSONArray("phases");
        
        if (phases == null || phases.isEmpty()) {
            throw new IllegalArgumentException("混合策略配置错误：phases不能为空");
        }

        // 2. 确定当前所在阶段
        LocalDateTime now = LocalDateTime.now();
        JSONObject currentPhaseConfig = null;
        
        for (int i = 0; i < phases.size(); i++) {
            JSONObject phase = phases.getJSONObject(i);
            LocalDateTime startTime = LocalDateTime.parse(phase.getString("startTime"), FORMATTER);
            LocalDateTime endTime = LocalDateTime.parse(phase.getString("endTime"), FORMATTER);
            
            if (now.isAfter(startTime) && now.isBefore(endTime)) {
                currentPhaseConfig = phase;
                log.info("当前在第{}阶段，策略: {}", i + 1, phase.getString("strategy"));
                break;
            }
        }

        if (currentPhaseConfig == null) {
            throw new RuntimeException("当前时间不在任何选课阶段内");
        }

        // 3. 根据当前阶段的策略类型，调用对应的策略
        String strategyType = currentPhaseConfig.getString("strategy");
        String phaseStrategyConfig = currentPhaseConfig.getString("strategyConfig");
        if (phaseStrategyConfig == null) {
            phaseStrategyConfig = "{}";
        }

        EnrollmentResult result;
        switch (strategyType) {
            case "priority":
                result = priorityStrategy.execute(courseId, capacity, applications, phaseStrategyConfig);
                break;
            case "lottery":
                result = lotteryStrategy.execute(courseId, capacity, applications, phaseStrategyConfig);
                break;
            case "fcfs":
                result = fcfsStrategy.execute(courseId, capacity, applications, phaseStrategyConfig);
                break;
            default:
                throw new IllegalArgumentException("未知的策略类型: " + strategyType);
        }

        // 4. 设置当前阶段信息
        result.setCurrentPhase(strategyType);
        result.setStrategyType("mixed");

        log.info("混合策略执行完成，当前阶段: {}, 选中: {}人，候补: {}人", 
                strategyType,
                result.getSelectedStudents().size(), 
                result.getWaitlistStudents().size());

        return result;
    }
}
