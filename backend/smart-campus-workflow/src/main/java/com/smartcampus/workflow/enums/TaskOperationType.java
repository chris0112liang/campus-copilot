package com.smartcampus.workflow.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务操作类型枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
@AllArgsConstructor
public enum TaskOperationType {

    /**
     * 完成任务
     */
    COMPLETE("complete", "完成任务"),

    /**
     * 加签 - 向前加签（当前任务完成后，新任务才开始）
     */
    ADD_SIGN_BEFORE("add_sign_before", "向前加签"),

    /**
     * 加签 - 向后加签（新任务完成后，当前任务才能完成）
     */
    ADD_SIGN_AFTER("add_sign_after", "向后加签"),

    /**
     * 加签 - 并行加签（新任务和当前任务并行处理）
     */
    ADD_SIGN_PARALLEL("add_sign_parallel", "并行加签"),

    /**
     * 会签 - 需要所有人同意
     */
    COUNTERSIGN_ALL("countersign_all", "会签（全部同意）"),

    /**
     * 会签 - 只需要一人同意
     */
    COUNTERSIGN_ANY("countersign_any", "会签（一人同意）"),

    /**
     * 会签 - 按比例同意（如50%、2/3等）
     */
    COUNTERSIGN_PERCENTAGE("countersign_percentage", "会签（按比例）"),

    /**
     * 驳回
     */
    REJECT("reject", "驳回"),

    /**
     * 委派
     */
    DELEGATE("delegate", "委派"),

    /**
     * 转办
     */
    TRANSFER("transfer", "转办");

    private final String code;
    private final String description;

    public static TaskOperationType fromCode(String code) {
        for (TaskOperationType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown task operation type: " + code);
    }
}
