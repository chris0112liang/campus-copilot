package com.smartcampus.edu.algorithm;

import com.smartcampus.edu.dto.SchedulingConstraintDTO;
import lombok.extern.slf4j.Slf4j;

/**
 * 约束配置解析器
 * 
 * @author BaSui
 * @date 2025-10-20
 * @description 解析简单格式的约束配置字符串，如 "NO_CONFLICT,MIN_GAP=7"
 */
@Slf4j
public class ConstraintParser {

    /**
     * 解析约束配置字符串
     * 
     * @param constraintStr 约束配置字符串，格式：
     *                      - NO_CONFLICT：无冲突（基础约束）
     *                      - MIN_GAP=7：考试最小间隔天数
     *                      - EQUIPMENT_MATCH：启用设备匹配
     *                      - SMART_INVIGILATION=2：智能监考分配（每天最多次数）
     *                      - TEACHER_PREFERENCE=0.8：教师偏好权重
     *                      - 多个约束用逗号分隔
     * @return 约束配置DTO
     * @throws IllegalArgumentException 无效格式时抛出异常
     */
    public static SchedulingConstraintDTO parse(String constraintStr) {
        SchedulingConstraintDTO dto = new SchedulingConstraintDTO();
        
        // 处理null或空字符串
        if (constraintStr == null || constraintStr.trim().isEmpty()) {
            return dto; // 返回默认配置
        }
        
        // 分割多个约束
        String[] constraints = constraintStr.split(",");
        
        for (String constraint : constraints) {
            parseConstraint(constraint.trim(), dto);
        }
        
        return dto;
    }
    
    /**
     * 解析单个约束
     */
    private static void parseConstraint(String constraint, SchedulingConstraintDTO dto) {
        if (constraint.isEmpty()) {
            return;
        }
        
        // 处理带参数的约束（格式：KEY=VALUE）
        if (constraint.contains("=")) {
            String[] parts = constraint.split("=");
            if (parts.length != 2) {
                throw new IllegalArgumentException("无效的约束格式: " + constraint);
            }
            
            String key = parts[0].trim();
            String value = parts[1].trim();
            
            switch (key) {
                case "MIN_GAP":
                    parseMinGap(value, dto);
                    break;
                case "SMART_INVIGILATION":
                    parseSmartInvigilation(value, dto);
                    break;
                case "TEACHER_PREFERENCE":
                    parseTeacherPreference(value, dto);
                    break;
                default:
                    throw new IllegalArgumentException("未知的约束类型: " + key);
            }
        } else {
            // 处理无参数的约束
            switch (constraint) {
                case "NO_CONFLICT":
                    // NO_CONFLICT是基础约束，不需要特殊设置
                    break;
                case "EQUIPMENT_MATCH":
                    dto.setEnableEquipmentMatching(true);
                    break;
                default:
                    throw new IllegalArgumentException("未知的约束类型: " + constraint);
            }
        }
    }
    
    /**
     * 解析考试最小间隔约束
     */
    private static void parseMinGap(String value, SchedulingConstraintDTO dto) {
        try {
            int days = Integer.parseInt(value);
            if (days < 0) {
                throw new IllegalArgumentException("MIN_GAP天数不能为负数: " + days);
            }
            dto.setEnableExamContinuity(true);
            dto.setMinDaysBetweenExams(days);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("MIN_GAP值必须是数字: " + value, e);
        }
    }
    
    /**
     * 解析智能监考分配约束
     */
    private static void parseSmartInvigilation(String value, SchedulingConstraintDTO dto) {
        try {
            int maxTimes = Integer.parseInt(value);
            if (maxTimes <= 0) {
                throw new IllegalArgumentException("SMART_INVIGILATION次数必须>0: " + maxTimes);
            }
            dto.setEnableSmartInvigilatorAssignment(true);
            dto.setMaxInvigilationsPerDay(maxTimes);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("SMART_INVIGILATION值必须是数字: " + value, e);
        }
    }
    
    /**
     * 解析教师偏好权重约束
     */
    private static void parseTeacherPreference(String value, SchedulingConstraintDTO dto) {
        try {
            double weight = Double.parseDouble(value);
            if (weight < 0.0 || weight > 1.0) {
                throw new IllegalArgumentException("TEACHER_PREFERENCE权重必须在0.0-1.0之间: " + weight);
            }
            dto.setEnableTeacherPreference(true);
            dto.setTeacherPreferenceWeight(weight);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("TEACHER_PREFERENCE值必须是浮点数: " + value, e);
        }
    }
}
