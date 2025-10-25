package com.smartcampus.data.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 预警规则实体
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 配置学业预警的规则和阈值
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("data_warning_rule")
public class WarningRule extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 规则编码
     */
    private String ruleCode;

    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 预警类型（FAIL-挂科预警，DROPOUT-辍学预警，EMPLOYMENT-就业困难预警）
     */
    private String warningType;

    /**
     * 预警等级（1-黄色，2-橙色，3-红色）
     */
    private Integer warningLevel;

    /**
     * 规则描述
     */
    private String description;

    /**
     * 阈值（不同规则有不同含义，如GPA阈值、挂科数量阈值等）
     */
    private BigDecimal threshold;

    /**
     * 规则条件（JSON格式，存储复杂条件）
     */
    private String conditions;

    /**
     * 权重（用于综合评分）
     */
    private BigDecimal weight;

    /**
     * 是否启用
     */
    private Boolean enabled;

    /**
     * 优先级（数字越小优先级越高）
     */
    private Integer priority;

    /**
     * 适用范围（ALL-所有，MAJOR-专业，CLASS-班级）
     */
    private String scope;

    /**
     * 适用对象ID（专业ID或班级ID）
     */
    private Long scopeId;
}
