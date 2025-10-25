package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 预警规则配置实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 定义预警触发条件和通知方式
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_warning_rule")
public class WarningRule extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 规则类型（1-学分预警，2-GPA预警，3-挂科预警，4-考勤预警，5-毕业预警）
     */
    private Integer ruleType;

    /**
     * 预警等级（1-黄色，2-橙色，3-红色）
     */
    private Integer warningLevel;

    /**
     * 触发条件配置（JSON格式）
     */
    private String conditionConfig;

    /**
     * 是否发送通知
     */
    private Boolean notificationEnabled;

    /**
     * 通知渠道（JSON数组）
     */
    private String notificationChannels;

    /**
     * 通知模板
     */
    private String notificationTemplate;

    /**
     * 是否启用
     */
    private Boolean isActive;

    /**
     * 优先级（1-10，数字越大优先级越高）
     */
    private Integer priority;
}
