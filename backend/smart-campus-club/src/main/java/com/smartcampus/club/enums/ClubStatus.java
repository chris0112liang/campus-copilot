package com.smartcampus.club.enums;

import lombok.Getter;

/**
 * 社团状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团从申请到注销的完整生命周期状态
 */
@Getter
public enum ClubStatus {

    /**
     * 待审批（社团申请后的初始状态）
     */
    PENDING_APPROVAL(0, "待审批"),

    /**
     * 正常（审批通过，社团正常运营）
     */
    ACTIVE(1, "正常"),

    /**
     * 年审中（社团年审流程中）
     */
    ANNUAL_REVIEW(2, "年审中"),

    /**
     * 已注销（社团注销，不再活动）
     */
    DEACTIVATED(3, "已注销");

    private final Integer code;
    private final String description;

    ClubStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 状态码
     * @return 枚举值
     */
    public static ClubStatus fromCode(Integer code) {
        for (ClubStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("无效的社团状态码: " + code);
    }
}
