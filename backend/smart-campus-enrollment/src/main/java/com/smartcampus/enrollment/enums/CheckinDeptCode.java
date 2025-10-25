package com.smartcampus.enrollment.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 报到部门代码枚举
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Getter
@AllArgsConstructor
public enum CheckinDeptCode {

    /**
     * 财务处
     */
    FINANCE("FINANCE", "财务处", 1),

    /**
     * 宿管中心
     */
    DORM("DORM", "宿管中心", 2),

    /**
     * 教务处
     */
    EDUCATION("EDUCATION", "教务处", 3),

    /**
     * 图书馆
     */
    LIBRARY("LIBRARY", "图书馆", 4),

    /**
     * 一卡通中心
     */
    CARD("CARD", "一卡通中心", 5),

    /**
     * 照片采集点
     */
    PHOTO("PHOTO", "照片采集点", 6),

    /**
     * 完成报到
     */
    COMPLETION("COMPLETION", "完成报到", 7);

    /**
     * 部门代码
     */
    private final String code;

    /**
     * 部门名称
     */
    private final String name;

    /**
     * 步骤顺序
     */
    private final Integer order;

    /**
     * 根据代码获取枚举
     */
    public static CheckinDeptCode fromCode(String code) {
        for (CheckinDeptCode dept : values()) {
            if (dept.getCode().equals(code)) {
                return dept;
            }
        }
        throw new IllegalArgumentException("Invalid dept code: " + code);
    }
}
