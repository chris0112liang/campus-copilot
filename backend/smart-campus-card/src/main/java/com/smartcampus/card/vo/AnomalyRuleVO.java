package com.smartcampus.card.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 异常检测规则VO
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 一卡通异常检测规则视图对象
 */
@Data
@Schema(description = "异常检测规则视图对象")

public class AnomalyRuleVO {

    @Schema(description = "规则ID")
    private Long id;

    @Schema(description = "规则编码")
    private String ruleCode;

    @Schema(description = "规则名称")
    private String ruleName;

    @Schema(description = "规则类型：FREQUENT-频繁交易，AMOUNT-金额异常，LOCATION-位置异常，TIME-时间异常，BALANCE-余额异常")
    private String ruleType;

    @Schema(description = "规则描述")
    private String description;

    @Schema(description = "触发条件")
    private String triggerCondition;

    @Schema(description = "阈值设置JSON")
    private String thresholdConfig;

    @Schema(description = "时间窗口（分钟）")
    private Integer timeWindow;

    @Schema(description = "交易次数阈值")
    private Integer transactionCountThreshold;

    @Schema(description = "金额阈值")
    private BigDecimal amountThreshold;

    @Schema(description = "告警级别：LOW-低，MEDIUM-中，HIGH-高，CRITICAL-严重")
    private String alertLevel;

    @Schema(description = "是否启用")
    private Boolean enabled = true;

    @Schema(description = "是否自动处理")
    private Boolean autoHandle = false;

    @Schema(description = "自动处理动作：FREEZE_CARD-冻结卡片，NOTIFY_USER-通知用户，NOTIFY_ADMIN-通知管理员")
    private String autoHandleAction;

    @Schema(description = "优先级（数值越小优先级越高）")
    private Integer priority = 100;

    @Schema(description = "生效开始时间")
    private LocalDateTime effectiveStartTime;

    @Schema(description = "生效结束时间")
    private LocalDateTime effectiveEndTime;

    @Schema(description = "适用卡片类型：ALL-全部，STUDENT-学生，TEACHER-教师，STAFF-职工")
    private String applicableCardType = "ALL";

    @Schema(description = "触发次数")
    private Integer triggerCount = 0;

    @Schema(description = "最后触发时间")
    private LocalDateTime lastTriggerTime;

    @Schema(description = "创建人")
    private String createUser;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新人")
    private String updateUser;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}