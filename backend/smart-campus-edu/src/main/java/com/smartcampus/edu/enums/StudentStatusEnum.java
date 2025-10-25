package com.smartcampus.edu.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 学籍状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 定义学生的学籍状态及其业务含义
 */
@Getter
@AllArgsConstructor
public enum StudentStatusEnum {
    
    /**
     * 在读（正常学习状态）
     */
    ENROLLED(1, "在读", "学生正常在校学习"),
    
    /**
     * 休学（暂停学习，保留学籍）
     */
    LEAVE(2, "休学", "因病或其他原因暂停学习，保留学籍"),
    
    /**
     * 退学（终止学籍）
     */
    DROPOUT(3, "退学", "主动或被动终止学籍，不再保留学籍"),
    
    /**
     * 毕业（达到毕业要求）
     */
    GRADUATED(4, "毕业", "修满学分，达到毕业要求，获得学位"),
    
    /**
     * 肄业（未达毕业要求但修满一定学分）
     */
    COMPLETION(5, "肄业", "修满一定学分但未达到毕业要求，发放肄业证书");
    
    /**
     * 状态码
     */
    private final Integer code;
    
    /**
     * 状态名称
     */
    private final String name;
    
    /**
     * 状态描述
     */
    private final String description;
    
    /**
     * 根据状态码查找枚举
     *
     * @param code 状态码
     * @return 枚举值，未找到返回null
     */
    public static StudentStatusEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (StudentStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
    
    /**
     * 验证状态码是否合法
     *
     * @param code 状态码
     * @return true-合法，false-非法
     */
    public static boolean isValidCode(Integer code) {
        return fromCode(code) != null;
    }
    
    /**
     * 判断状态是否为终态（不可再变更）
     *
     * @return true-终态，false-可变更
     */
    public boolean isTerminalStatus() {
        return this == GRADUATED || this == DROPOUT || this == COMPLETION;
    }
    
    /**
     * 判断状态是否可以申请毕业
     *
     * @return true-可以，false-不可以
     */
    public boolean canApplyForGraduation() {
        return this == ENROLLED;
    }
    
    /**
     * 判断状态是否可以申请肄业
     *
     * @return true-可以，false-不可以
     */
    public boolean canApplyForCompletion() {
        return this == ENROLLED;
    }
}
