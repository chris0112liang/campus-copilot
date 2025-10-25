package com.smartcampus.edu.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 选课策略类型枚举
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 2: 选课策略配置 - 策略类型定义
 */
@Getter
@AllArgsConstructor
public enum EnrollmentStrategyType {

    /**
     * 优先级选课（按年级、学分、GPA优先）
     */
    PRIORITY("priority", "优先级选课"),

    /**
     * 抽签选课（随机分配，公平竞争）
     */
    LOTTERY("lottery", "抽签选课"),

    /**
     * 先到先得（FCFS，先选先得）
     */
    FCFS("fcfs", "先到先得"),

    /**
     * 混合策略（分阶段使用不同策略）
     */
    MIXED("mixed", "混合策略");

    /**
     * 策略代码
     */
    private final String code;

    /**
     * 策略名称
     */
    private final String name;

    /**
     * 根据代码获取策略类型
     *
     * @param code 策略代码
     * @return 策略类型
     */
    public static EnrollmentStrategyType fromCode(String code) {
        for (EnrollmentStrategyType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
