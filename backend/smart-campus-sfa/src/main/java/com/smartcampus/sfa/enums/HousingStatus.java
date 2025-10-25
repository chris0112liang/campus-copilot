package com.smartcampus.sfa.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 住房状况枚举
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Getter
public enum HousingStatus {
    /**
     * 无房产
     */
    NO_HOUSE("NO_HOUSE", "无房产", 10),

    /**
     * 危房
     */
    DILAPIDATED("DILAPIDATED", "危房", 8),

    /**
     * 租房
     */
    RENTED("RENTED", "租房", 5),

    /**
     * 自有住房
     */
    OWNED("OWNED", "自有住房", 0);

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;
    private final Integer score;

    HousingStatus(String code, String description, Integer score) {
        this.code = code;
        this.description = description;
        this.score = score;
    }

    /**
     * 根据代码获取住房状况
     *
     * @param code 代码
     * @return 住房状况
     */
    public static HousingStatus fromCode(String code) {
        for (HousingStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return OWNED;
    }
}
