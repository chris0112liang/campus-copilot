package com.smartcampus.workflow.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * SLA状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
@AllArgsConstructor
public enum SlaStatus {

    /**
     * 正常
     */
    NORMAL("normal", "正常"),

    /**
     * 预警
     */
    WARNING("warning", "预警"),

    /**
     * 超时
     */
    TIMEOUT("timeout", "超时");

    private final String code;
    private final String description;

    public static SlaStatus fromCode(String code) {
        for (SlaStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown SLA status: " + code);
    }
}
