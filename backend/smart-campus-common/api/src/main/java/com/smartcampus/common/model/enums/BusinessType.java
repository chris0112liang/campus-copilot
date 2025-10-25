package com.smartcampus.common.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 业务类型枚举
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 定义文件上传的业务类型
 */
@Getter
@AllArgsConstructor
public enum BusinessType {

    /**
     * 用户头像
     */
    AVATAR("AVATAR", "用户头像"),

    /**
     * 报修图片
     */
    REPAIR("REPAIR", "报修图片"),

    /**
     * 作业文件
     */
    HOMEWORK("HOMEWORK", "作业文件"),

    /**
     * 文档资料
     */
    DOCUMENT("DOCUMENT", "文档资料"),

    /**
     * 其他
     */
    OTHER("OTHER", "其他");

    /**
     * 业务类型代码
     */
    private final String code;

    /**
     * 业务类型描述
     */
    private final String description;

    /**
     * 根据代码获取枚举
     */
    public static BusinessType fromCode(String code) {
        for (BusinessType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return OTHER;
    }
}
