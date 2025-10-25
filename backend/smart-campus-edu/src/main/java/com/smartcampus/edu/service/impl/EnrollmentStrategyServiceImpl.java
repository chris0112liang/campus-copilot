package com.smartcampus.edu.service.impl;

import com.smartcampus.edu.dto.EnrollmentApplicationDTO;
import com.smartcampus.edu.enums.EnrollmentStrategyType;
import com.smartcampus.edu.service.EnrollmentStrategyService;
import com.smartcampus.edu.strategy.EnrollmentStrategy;
import com.smartcampus.edu.strategy.FcfsEnrollmentStrategy;
import com.smartcampus.edu.strategy.LotteryEnrollmentStrategy;
import com.smartcampus.edu.strategy.MixedEnrollmentStrategy;
import com.smartcampus.edu.strategy.PriorityEnrollmentStrategy;
import com.smartcampus.edu.vo.EnrollmentResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 选课策略管理服务实现
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 2: 选课策略配置 - 策略管理和调度实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EnrollmentStrategyServiceImpl implements EnrollmentStrategyService {

    private final PriorityEnrollmentStrategy priorityStrategy;
    private final LotteryEnrollmentStrategy lotteryStrategy;
    private final FcfsEnrollmentStrategy fcfsStrategy;
    private final MixedEnrollmentStrategy mixedStrategy;

    private final Map<EnrollmentStrategyType, EnrollmentStrategy> strategyMap = new HashMap<>();

    @PostConstruct
    public void init() {
        // 初始化策略映射
        strategyMap.put(EnrollmentStrategyType.PRIORITY, priorityStrategy);
        strategyMap.put(EnrollmentStrategyType.LOTTERY, lotteryStrategy);
        strategyMap.put(EnrollmentStrategyType.FCFS, fcfsStrategy);
        strategyMap.put(EnrollmentStrategyType.MIXED, mixedStrategy);
        
        log.info("选课策略服务初始化完成，已注册{}个策略", strategyMap.size());
    }

    @Override
    public EnrollmentResult applyStrategy(EnrollmentStrategyType strategyType,
                                         Long courseId,
                                         Integer capacity,
                                         List<EnrollmentApplicationDTO> applications,
                                         String strategyConfig) {
        log.info("应用选课策略，类型: {}, 课程ID: {}, 容量: {}, 申请人数: {}", 
                strategyType, courseId, capacity, applications.size());

        // 获取对应的策略
        EnrollmentStrategy strategy = strategyMap.get(strategyType);
        if (strategy == null) {
            throw new IllegalArgumentException("不支持的策略类型: " + strategyType);
        }

        // 执行策略
        EnrollmentResult result = strategy.execute(courseId, capacity, applications, strategyConfig);

        log.info("选课策略执行完成，选中: {}人，候补: {}人", 
                result.getSelectedStudents().size(), 
                result.getWaitlistStudents().size());

        return result;
    }
}
