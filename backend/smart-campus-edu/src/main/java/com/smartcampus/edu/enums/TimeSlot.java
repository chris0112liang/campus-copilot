package com.smartcampus.edu.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 时间段枚举
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 定义一天的上课时间段（5个时段，每个时段2节课）
 */
@Getter
@AllArgsConstructor
public enum TimeSlot {
    
    /**
     * 第1-2节（08:00-09:40）
     */
    SLOT_1(1, "08:00", "09:40", "第1-2节"),
    
    /**
     * 第3-4节（10:00-11:40）
     */
    SLOT_2(2, "10:00", "11:40", "第3-4节"),
    
    /**
     * 第5-6节（14:00-15:40）
     */
    SLOT_3(3, "14:00", "15:40", "第5-6节"),
    
    /**
     * 第7-8节（16:00-17:40）
     */
    SLOT_4(4, "16:00", "17:40", "第7-8节"),
    
    /**
     * 第9-10节（19:00-20:40）- 晚上
     */
    SLOT_5(5, "19:00", "20:40", "第9-10节");
    
    /**
     * 时间段编号（1-5）
     */
    private final Integer code;
    
    /**
     * 开始时间
     */
    private final String startTime;
    
    /**
     * 结束时间
     */
    private final String endTime;
    
    /**
     * 时间段名称
     */
    private final String name;
    
    /**
     * 根据编号查找时间段
     *
     * @param code 时间段编号
     * @return 时间段枚举
     */
    public static TimeSlot fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (TimeSlot slot : values()) {
            if (slot.getCode().equals(code)) {
                return slot;
            }
        }
        return null;
    }
    
    /**
     * 验证时间段编号是否合法
     *
     * @param code 时间段编号
     * @return true-合法，false-非法
     */
    public static boolean isValidCode(Integer code) {
        return fromCode(code) != null;
    }
}
