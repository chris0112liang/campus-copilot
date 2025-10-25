package com.smartcampus.edu.strategy;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.smartcampus.edu.dto.EnrollmentApplicationDTO;
import com.smartcampus.edu.vo.EnrollmentResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 优先级选课策略
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 2: 选课策略配置 - 按年级、学分、GPA等条件优先
 */
@Slf4j
@Component
public class PriorityEnrollmentStrategy implements EnrollmentStrategy {

    @Override
    public EnrollmentResult execute(Long courseId, Integer capacity,
                                    List<EnrollmentApplicationDTO> applications,
                                    String strategyConfig) {
        log.info("执行优先级选课策略，课程ID: {}, 容量: {}, 申请人数: {}", 
                courseId, capacity, applications.size());

        // 1. 解析策略配置
        JSONObject config = JSON.parseObject(strategyConfig);
        JSONArray priorityRules = config.getJSONArray("priorityRules");
        
        if (priorityRules == null || priorityRules.isEmpty()) {
            throw new IllegalArgumentException("优先级策略配置错误：priorityRules不能为空");
        }

        // 2. 计算每个申请人的优先级分数
        for (EnrollmentApplicationDTO app : applications) {
            BigDecimal totalScore = BigDecimal.ZERO;
            
            for (int i = 0; i < priorityRules.size(); i++) {
                JSONObject rule = priorityRules.getJSONObject(i);
                String type = rule.getString("type");
                String order = rule.getString("order"); // asc-升序，desc-降序
                Integer weight = rule.getInteger("weight");
                
                BigDecimal score = calculateScore(app, type, order, weight);
                totalScore = totalScore.add(score);
            }
            
            app.setPriorityScore(totalScore);
        }

        // 3. 按优先级分数排序（分数高的优先）
        List<EnrollmentApplicationDTO> sortedApplications = applications.stream()
                .sorted(Comparator.comparing(EnrollmentApplicationDTO::getPriorityScore).reversed())
                .collect(Collectors.toList());

        // 4. 选取前N个（N=capacity）
        EnrollmentResult result = new EnrollmentResult();
        result.setStrategyType("priority");
        result.setWaitlistEnabled(true);

        for (int i = 0; i < sortedApplications.size(); i++) {
            EnrollmentApplicationDTO app = sortedApplications.get(i);
            if (i < capacity) {
                // 选中
                result.addSelectedStudent(app.getStudentId());
            } else {
                // 候补
                result.addWaitlistStudent(app.getStudentId());
            }
        }

        log.info("优先级选课策略执行完成，选中: {}人，候补: {}人", 
                result.getSelectedStudents().size(), 
                result.getWaitlistStudents().size());

        return result;
    }

    /**
     * 计算单项分数
     *
     * @param app    申请信息
     * @param type   类型（grade-年级，credits-学分，gpa-GPA）
     * @param order  排序方式（asc-升序，desc-降序）
     * @param weight 权重
     * @return 分数
     */
    private BigDecimal calculateScore(EnrollmentApplicationDTO app, String type, 
                                     String order, Integer weight) {
        BigDecimal baseScore = BigDecimal.ZERO;
        
        switch (type) {
            case "grade":
                // 年级：入学年份，asc表示年份小的（高年级）优先
                // 2020级 > 2021级 > 2022级 > 2023级 > 2024级
                // 需要转换：年级越低（入学年份越早），分数越高
                if ("asc".equals(order)) {
                    // 2020 -> 分数高， 2024 -> 分数低
                    // 使用 (2025 - grade) 作为基础分
                    baseScore = new BigDecimal(2025 - app.getGrade());
                } else {
                    // desc: 年级越高（入学年份越晚），分数越高
                    baseScore = new BigDecimal(app.getGrade() - 2019);
                }
                break;
                
            case "credits":
                // 学分：已获学分
                if ("asc".equals(order)) {
                    // 学分少的优先：使用 (200 - credits) 作为分数
                    baseScore = new BigDecimal(200 - app.getTotalCredits());
                } else {
                    // 学分多的优先
                    baseScore = new BigDecimal(app.getTotalCredits());
                }
                break;
                
            case "gpa":
                // GPA：平均绩点
                if ("asc".equals(order)) {
                    // GPA低的优先（这种情况很少）
                    baseScore = new BigDecimal("5.0").subtract(app.getGpa());
                } else {
                    // GPA高的优先
                    baseScore = app.getGpa();
                }
                break;
                
            default:
                log.warn("未知的优先级类型: {}", type);
        }
        
        // 应用权重
        return baseScore.multiply(new BigDecimal(weight));
    }
}
