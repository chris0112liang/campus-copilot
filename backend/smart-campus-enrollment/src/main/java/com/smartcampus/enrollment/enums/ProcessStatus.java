package com.smartcampus.enrollment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 流程状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum ProcessStatus {

    /**
     * 未开始
     */
    NOT_STARTED(0, "未开始"),

    /**
     * 进行中
     */
    IN_PROGRESS(1, "进行中"),

    /**
     * 已完成
     */
    COMPLETED(2, "已完成");

    @EnumValue
    @JsonValue
    private final Integer code;

    private final String desc;

    ProcessStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
