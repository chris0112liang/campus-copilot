package com.smartcampus.edu.service;

import com.smartcampus.edu.dto.EnrollmentApplicationDTO;
import com.smartcampus.edu.enums.EnrollmentStrategyType;
import com.smartcampus.edu.vo.EnrollmentResult;

import java.util.List;

/**
 * 选课策略管理服务接口
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 2: 选课策略配置 - 策略管理和调度
 */
public interface EnrollmentStrategyService {

    /**
     * 应用选课策略
     *
     * @param strategyType   策略类型
     * @param courseId       课程ID
     * @param capacity       课程容量
     * @param applications   申请列表
     * @param strategyConfig 策略配置（JSON格式）
     * @return 选课结果
     */
    EnrollmentResult applyStrategy(EnrollmentStrategyType strategyType,
                                   Long courseId,
                                   Integer capacity,
                                   List<EnrollmentApplicationDTO> applications,
                                   String strategyConfig);
}
