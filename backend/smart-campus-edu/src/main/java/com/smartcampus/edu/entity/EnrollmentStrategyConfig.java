package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 选课策略配置实体
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 2: 选课策略配置 - 存储选课策略的配置信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_enrollment_strategy_config")
public class EnrollmentStrategyConfig extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 课程ID（为NULL表示全局默认策略）
     */
    private Long courseId;

    /**
     * 策略类型（priority-优先级，lottery-抽签，fcfs-先到先得，mixed-混合）
     */
    private String strategyType;

    /**
     * 策略配置（JSON格式，存储策略特定的配置参数）
     * 
     * 优先级策略示例：
     * {
     *   "priorityRules": [
     *     {"type": "grade", "order": "desc", "weight": 3},
     *     {"type": "credits", "order": "asc", "weight": 2},
     *     {"type": "gpa", "order": "desc", "weight": 1}
     *   ]
     * }
     * 
     * 抽签策略示例：
     * {
     *   "winRate": 0.8,
     *   "waitlistEnabled": true
     * }
     * 
     * 混合策略示例：
     * {
     *   "phases": [
     *     {"strategy": "priority", "startTime": "2025-10-20 08:00:00", "endTime": "2025-10-22 18:00:00"},
     *     {"strategy": "lottery", "startTime": "2025-10-22 18:00:01", "endTime": "2025-10-24 18:00:00"},
     *     {"strategy": "fcfs", "startTime": "2025-10-24 18:00:01", "endTime": "2025-10-31 23:59:59"}
     *   ]
     * }
     */
    private String strategyConfig;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 是否启用
     */
    private Boolean enabled;

    /**
     * 备注
     */
    private String remark;
}
