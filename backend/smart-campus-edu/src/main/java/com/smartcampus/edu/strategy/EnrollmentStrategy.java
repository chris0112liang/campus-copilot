package com.smartcampus.edu.strategy;

import com.smartcampus.edu.dto.EnrollmentApplicationDTO;
import com.smartcampus.edu.vo.EnrollmentResult;

import java.util.List;

/**
 * 选课策略接口
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 2: 选课策略配置 - 策略模式的核心接口
 */
public interface EnrollmentStrategy {

    /**
     * 执行选课策略
     *
     * @param courseId       课程ID
     * @param capacity       课程容量
     * @param applications   申请列表
     * @param strategyConfig 策略配置（JSON格式）
     * @return 选课结果
     */
    EnrollmentResult execute(Long courseId, Integer capacity,
                            List<EnrollmentApplicationDTO> applications,
                            String strategyConfig);
}
