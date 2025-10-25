package com.smartcampus.card.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 异常检测规则实体类
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 存储一卡通异常检测规则配置
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("card_anomaly_rule")

public class AnomalyRule extends BaseEntity {

    /**
     * 规则编码（唯一）
     */
    @TableField("rule_code")
    private String ruleCode;

    /**
     * 规则名称
     */
    @TableField("rule_name")
    private String ruleName;

    /**
     * 规则类型：FREQUENT-频繁交易，AMOUNT-金额异常，
     * LOCATION-位置异常，TIME-时间异常，BALANCE-余额异常
     */
    @TableField("rule_type")
    private String ruleType;

    /**
     * 规则描述
     */
    @TableField("description")
    private String description;

    /**
     * 触发条件
     */
    @TableField("trigger_condition")
    private String triggerCondition;

    /**
     * 阈值设置JSON
     */
    @TableField("threshold_config")
    private String thresholdConfig;

    /**
     * 时间窗口（分钟）
     */
    @TableField("time_window")
    private Integer timeWindow;

    /**
     * 交易次数阈值
     */
    @TableField("transaction_count_threshold")
    private Integer transactionCountThreshold;

    /**
     * 金额阈值
     */
    @TableField("amount_threshold")
    private BigDecimal amountThreshold;

    /**
     * 告警级别：LOW-低，MEDIUM-中，HIGH-高，CRITICAL-严重
     */
    @TableField("alert_level")
    private String alertLevel;

    /**
     * 是否启用
     */
    @TableField("enabled")
    private Boolean enabled;

    /**
     * 是否自动处理
     */
    @TableField("auto_handle")
    private Boolean autoHandle;

    /**
     * 自动处理动作：FREEZE_CARD-冻结卡片，
     * NOTIFY_USER-通知用户，NOTIFY_ADMIN-通知管理员
     */
    @TableField("auto_handle_action")
    private String autoHandleAction;

    /**
     * 优先级（数值越小优先级越高）
     */
    @TableField("priority")
    private Integer priority;

    /**
     * 生效开始时间
     */
    @TableField("effective_start_time")
    private LocalDateTime effectiveStartTime;

    /**
     * 生效结束时间
     */
    @TableField("effective_end_time")
    private LocalDateTime effectiveEndTime;

    /**
     * 适用卡片类型：ALL-全部，STUDENT-学生，
     * TEACHER-教师，STAFF-职工
     */
    @TableField("applicable_card_type")
    private String applicableCardType;

    /**
     * 触发次数
     */
    @TableField("trigger_count")
    private Integer triggerCount;

    /**
     * 最后触发时间
     */
    @TableField("last_trigger_time")
    private LocalDateTime lastTriggerTime;

    /**
     * 创建人
     */
    @TableField("create_user")
    private String createUser;

    /**
     * 更新人
     */
    @TableField("update_user")
    private String updateUser;
}
