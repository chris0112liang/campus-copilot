package com.smartcampus.monitoring.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Prometheus告警DTO
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
public class PrometheusAlert {

    /**
     * 告警版本
     */
    private String version;

    /**
     * 分组Key
     */
    private String groupKey;

    /**
     * 截断次数
     */
    private Integer truncatedAlerts;

    /**
     * 告警状态（firing/resolved）
     */
    private String status;

    /**
     * 接收器
     */
    private String receiver;

    /**
     * 分组标签
     */
    private Map<String, String> groupLabels;

    /**
     * 通用标签
     */
    private Map<String, String> commonLabels;

    /**
     * 通用注释
     */
    private Map<String, String> commonAnnotations;

    /**
     * 外部URL
     */
    private String externalURL;

    /**
     * 告警列表
     */
    private List<Alert> alerts;

    /**
     * 单个告警
     */
    @Data
    public static class Alert {
        /**
         * 状态
         */
        private String status;

        /**
         * 标签
         */
        private Map<String, String> labels;

        /**
         * 注释
         */
        private Map<String, String> annotations;

        /**
         * 开始时间
         */
        private String startsAt;

        /**
         * 结束时间
         */
        private String endsAt;

        /**
         * 生成器URL
         */
        private String generatorURL;

        /**
         * 指纹
         */
        private String fingerprint;
    }
}
