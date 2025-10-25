package com.smartcampus.edu.strategy;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.smartcampus.edu.dto.EnrollmentApplicationDTO;
import com.smartcampus.edu.vo.EnrollmentResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 抽签选课策略
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 2: 选课策略配置 - 随机抽签，公平竞争
 */
@Slf4j
@Component
public class LotteryEnrollmentStrategy implements EnrollmentStrategy {

    @Override
    public EnrollmentResult execute(Long courseId, Integer capacity,
                                    List<EnrollmentApplicationDTO> applications,
                                    String strategyConfig) {
        log.info("执行抽签选课策略，课程ID: {}, 容量: {}, 申请人数: {}", 
                courseId, capacity, applications.size());

        // 1. 解析策略配置
        JSONObject config = JSON.parseObject(strategyConfig);
        Double winRate = config.getDouble("winRate");
        if (winRate == null) {
            winRate = 1.0; // 默认中签率100%
        }
        Boolean waitlistEnabled = config.getBoolean("waitlistEnabled");
        if (waitlistEnabled == null) {
            waitlistEnabled = true;
        }

        // 2. 计算实际名额（容量 * 中签率）
        int actualCapacity = (int) Math.ceil(capacity * winRate);
        log.info("实际名额: {} (容量: {} * 中签率: {})", actualCapacity, capacity, winRate);

        // 3. 随机打乱申请列表
        List<EnrollmentApplicationDTO> shuffledApplications = new ArrayList<>(applications);
        Collections.shuffle(shuffledApplications);

        // 4. 抽取前N个（N=actualCapacity）
        EnrollmentResult result = new EnrollmentResult();
        result.setStrategyType("lottery");
        result.setWaitlistEnabled(waitlistEnabled);

        for (int i = 0; i < shuffledApplications.size(); i++) {
            EnrollmentApplicationDTO app = shuffledApplications.get(i);
            if (i < actualCapacity) {
                // 中签
                result.addSelectedStudent(app.getStudentId());
            } else if (waitlistEnabled) {
                // 候补
                result.addWaitlistStudent(app.getStudentId());
            }
        }

        log.info("抽签选课策略执行完成，中签: {}人，候补: {}人", 
                result.getSelectedStudents().size(), 
                result.getWaitlistStudents().size());

        return result;
    }
}
