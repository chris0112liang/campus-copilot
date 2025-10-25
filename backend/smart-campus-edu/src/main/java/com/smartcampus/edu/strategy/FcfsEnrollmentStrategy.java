package com.smartcampus.edu.strategy;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.smartcampus.edu.dto.EnrollmentApplicationDTO;
import com.smartcampus.edu.vo.EnrollmentResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 先到先得选课策略
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 2: 选课策略配置 - FCFS (First Come First Served)
 */
@Slf4j
@Component
public class FcfsEnrollmentStrategy implements EnrollmentStrategy {

    @Override
    public EnrollmentResult execute(Long courseId, Integer capacity,
                                    List<EnrollmentApplicationDTO> applications,
                                    String strategyConfig) {
        log.info("执行先到先得选课策略，课程ID: {}, 容量: {}, 申请人数: {}", 
                courseId, capacity, applications.size());

        // 1. 解析策略配置
        JSONObject config = JSON.parseObject(strategyConfig);
        Boolean waitlistEnabled = config.getBoolean("waitlistEnabled");
        if (waitlistEnabled == null) {
            waitlistEnabled = true;
        }

        // 2. 按申请时间排序（早的在前）
        List<EnrollmentApplicationDTO> sortedApplications = applications.stream()
                .sorted(Comparator.comparing(EnrollmentApplicationDTO::getApplyTime))
                .collect(Collectors.toList());

        // 3. 选取前N个（N=capacity）
        EnrollmentResult result = new EnrollmentResult();
        result.setStrategyType("fcfs");
        result.setWaitlistEnabled(waitlistEnabled);

        for (int i = 0; i < sortedApplications.size(); i++) {
            EnrollmentApplicationDTO app = sortedApplications.get(i);
            if (i < capacity) {
                // 选中
                result.addSelectedStudent(app.getStudentId());
            } else if (waitlistEnabled) {
                // 候补
                result.addWaitlistStudent(app.getStudentId());
            }
        }

        log.info("先到先得策略执行完成，选中: {}人，候补: {}人", 
                result.getSelectedStudents().size(), 
                result.getWaitlistStudents().size());

        return result;
    }
}
