package com.smartcampus.workflow.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务分配类型枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
@AllArgsConstructor
public enum AssigneeType {

    /**
     * 指定用户
     */
    USER("user", "指定用户"),

    /**
     * 指定角色
     */
    ROLE("role", "指定角色"),

    /**
     * 指定部门
     */
    DEPARTMENT("department", "指定部门"),

    /**
     * 发起人
     */
    STARTER("starter", "发起人"),

    /**
     * 上级领导
     */
    MANAGER("manager", "上级领导"),

    /**
     * 自动分配
     */
    AUTO("auto", "自动分配");

    private final String code;
    private final String description;

    public static AssigneeType fromCode(String code) {
        for (AssigneeType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown assignee type: " + code);
    }
}
