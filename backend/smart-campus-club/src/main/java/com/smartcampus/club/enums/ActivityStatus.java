package com.smartcampus.club.enums;

import lombok.Getter;

/**
 * 活动状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 活动从创建到结束的完整生命周期状态
 */
@Getter
public enum ActivityStatus {

    /**
     * 待审批（活动创建后的初始状态）
     */
    PENDING_APPROVAL(0, "待审批"),

    /**
     * 报名中（审批通过，活动开放报名）
     */
    ENROLLING(1, "报名中"),

    /**
     * 进行中（活动正在进行）
     */
    IN_PROGRESS(2, "进行中"),

    /**
     * 已结束（活动已结束）
     */
    FINISHED(3, "已结束"),

    /**
     * 已取消（活动取消）
     */
    CANCELLED(4, "已取消");

    private final Integer code;
    private final String description;

    ActivityStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 状态码
     * @return 枚举值
     */
    public static ActivityStatus fromCode(Integer code) {
        for (ActivityStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("无效的活动状态码: " + code);
    }

    /**
     * 验证状态码是否有效
     *
     * @param code 状态码
     * @return 是否有效
     */
    public static boolean isValid(Integer code) {
        try {
            fromCode(code);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
