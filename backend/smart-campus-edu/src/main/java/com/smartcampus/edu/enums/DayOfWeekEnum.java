package com.smartcampus.edu.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 星期枚举
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 定义工作日（周一至周五）
 */
@Getter
@AllArgsConstructor
public enum DayOfWeekEnum {
    
    /**
     * 星期一
     */
    MONDAY(1, "星期一"),
    
    /**
     * 星期二
     */
    TUESDAY(2, "星期二"),
    
    /**
     * 星期三
     */
    WEDNESDAY(3, "星期三"),
    
    /**
     * 星期四
     */
    THURSDAY(4, "星期四"),
    
    /**
     * 星期五
     */
    FRIDAY(5, "星期五");
    
    /**
     * 星期编号（1-5）
     */
    private final Integer code;
    
    /**
     * 星期名称
     */
    private final String name;
    
    /**
     * 根据编号查找星期
     *
     * @param code 星期编号
     * @return 星期枚举
     */
    public static DayOfWeekEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (DayOfWeekEnum day : values()) {
            if (day.getCode().equals(code)) {
                return day;
            }
        }
        return null;
    }
    
    /**
     * 验证星期编号是否合法
     *
     * @param code 星期编号
     * @return true-合法，false-非法
     */
    public static boolean isValidCode(Integer code) {
        return code != null && code >= 1 && code <= 5;
    }
}
