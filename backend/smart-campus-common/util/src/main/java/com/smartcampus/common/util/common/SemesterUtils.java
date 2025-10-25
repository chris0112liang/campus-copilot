package com.smartcampus.common.util.common;

import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * 学期工具类
 *
 * @author BaSui
 * @date 2025-10-10
 */
public class SemesterUtils {

    /**
     * 学期字典类型
     */
    public static final String DICT_TYPE_SEMESTER = "system_semester_config";

    /**
     * 当前学期字典项
     */
    public static final String DICT_ITEM_CURRENT_SEMESTER = "current_semester";

    private static final Pattern SEMESTER_PATTERN = Pattern.compile("^\\d{4}-[12]$");

    /**
     * 验证学期格式是否有效
     *
     * @param semester 学期字符串，例如 "2025-1"
     * @return 如果格式有效则返回 true，否则返回 false
     */
    public static boolean isValidSemester(String semester) {
        if (semester == null) {
            return false;
        }
        return SEMESTER_PATTERN.matcher(semester).matches();
    }

    /**
     * 根据当前日期计算学期
     *
     * @return 当前学期字符串
     */
    public static String calculateCurrentSemester() {
        LocalDate now = LocalDate.now();
        int year = now.getYear();
        int month = now.getMonthValue();

        // 假设2月到7月是第二学期，8月到次年1月是第一学期
        if (month >= 2 && month <= 7) {
            return year + "-2";
        } else {
            if (month >= 8) {
                return year + "-1";
            } else { // 1月
                return (year - 1) + "-1";
            }
        }
    }
}
