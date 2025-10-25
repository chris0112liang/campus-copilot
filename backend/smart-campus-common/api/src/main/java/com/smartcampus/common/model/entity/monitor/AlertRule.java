package com.smartcampus.common.model.entity.monitor;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 告警规则实体类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 定义系统告警规则
 */
@Data
@TableName("sys_alert_rule")
public class AlertRule {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 规则类型（SLOW_SQL, SLOW_API, ERROR_RATE, HIGH_LOAD）
     */
    private String ruleType;

    /**
     * 阈值（如：1000ms, 80%, 100qps）
     */
    private String thresholdValue;

    /**
     * 条件表达式（SpEL表达式）
     */
    private String conditionExpr;

    /**
     * 告警级别（INFO, WARN, ERROR, CRITICAL）
     */
    private String alertLevel;

    /**
     * 告警渠道（DINGTALK,EMAIL,WECHAT，逗号分隔）
     */
    private String alertChannels;

    /**
     * 接收人列表（JSON数组）
     */
    private String recipients;

    /**
     * 是否启用
     */
    private Boolean enabled;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
