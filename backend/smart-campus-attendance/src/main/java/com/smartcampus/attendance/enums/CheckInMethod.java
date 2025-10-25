package com.smartcampus.attendance.enums;

/**
 * 签到方式枚举
 *
 * @author BaSui
 * @date 2025-10-09
 */
public enum CheckInMethod {

    /**
     * 签到码
     */
    SIGN_CODE("签到码"),

    /**
     * GPS定位
     */
    GPS("GPS定位"),

    /**
     * 人脸识别
     */
    FACE("人脸识别"),

    /**
     * 手动点名
     */
    MANUAL("手动点名");

    private final String description;

    CheckInMethod(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
