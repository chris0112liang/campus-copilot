package com.smartcampus.system.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 部门类型枚举
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 定义组织架构的层级类型：学院→系→专业→班级
 */
@Getter
@AllArgsConstructor
public enum DepartmentType {

    /**
     * 学院（一级）
     */
    COLLEGE("COLLEGE", "学院", 1, null),

    /**
     * 系（二级）
     */
    DEPARTMENT("DEPARTMENT", "系", 2, COLLEGE),

    /**
     * 专业（三级）
     */
    MAJOR("MAJOR", "专业", 3, DEPARTMENT),

    /**
     * 班级（四级）
     */
    CLASS("CLASS", "班级", 4, MAJOR),

    /**
     * 行政科室（独立层级，不参与学院层级）
     */
    ADMIN_DEPT("ADMIN_DEPT", "行政科室", 0, null);

    /**
     * 类型编码
     */
    private final String code;

    /**
     * 类型名称
     */
    private final String name;

    /**
     * 层级（1-4，0表示独立层级）
     */
    private final Integer level;

    /**
     * 允许的父级类型
     */
    private final DepartmentType allowedParentType;

    /**
     * 根据编码获取枚举
     *
     * @param code 类型编码
     * @return 部门类型枚举
     */
    public static DepartmentType fromCode(String code) {
        for (DepartmentType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 验证父级类型是否合法
     *
     * @param parentType 父级类型
     * @return true-合法，false-非法
     */
    public boolean isValidParent(DepartmentType parentType) {
        // 根节点（parent_id=0）
        if (parentType == null) {
            return this == COLLEGE || this == ADMIN_DEPT;
        }
        // 行政科室不能有子部门
        if (this == ADMIN_DEPT) {
            return false;
        }
        // 检查是否允许的父级类型
        return this.allowedParentType == parentType;
    }

    /**
     * 获取允许的子级类型
     *
     * @return 子级类型数组
     */
    public DepartmentType[] getAllowedChildTypes() {
        return switch (this) {
            case COLLEGE -> new DepartmentType[]{DEPARTMENT};
            case DEPARTMENT -> new DepartmentType[]{MAJOR};
            case MAJOR -> new DepartmentType[]{CLASS};
            case CLASS, ADMIN_DEPT -> new DepartmentType[]{};
        };
    }
}
