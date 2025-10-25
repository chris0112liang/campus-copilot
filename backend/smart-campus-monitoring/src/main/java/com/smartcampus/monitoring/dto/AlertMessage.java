package com.smartcampus.monitoring.dto;

import com.smartcampus.monitoring.enums.AlertLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 告警消息DTO
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertMessage {

    /**
     * 告警标题
     */
    private String title;

    /**
     * 告警内容
     */
    private String content;

    /**
     * 告警级别
     */
    private AlertLevel level;

    /**
     * 是否@所有人
     */
    @Builder.Default
    private boolean atAll = false;

    /**
     * @指定手机号列表
     */
    private String[] atMobiles;

    /**
     * 告警时间
     */
    @Builder.Default
    private LocalDateTime alertTime = LocalDateTime.now();

    /**
     * 告警来源（服务名称）
     */
    private String source;

    /**
     * 告警指标名称
     */
    private String metricName;

    /**
     * 告警阈值
     */
    private String threshold;

    /**
     * 当前值
     */
    private String currentValue;
}
