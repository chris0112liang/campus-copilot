package com.smartcampus.edu.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 学籍状态流转规则枚举
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 定义合法的学籍状态流转路径及其规则
 */
@Getter
@AllArgsConstructor
public enum StatusTransitionRule {
    
    /**
     * 在读 → 休学（需审批）
     */
    ENROLL_TO_LEAVE(1, 2, "在读→休学", true, true, false),
    
    /**
     * 休学 → 在读（复学，需审批）
     */
    LEAVE_TO_ENROLL(2, 1, "休学→在读（复学）", true, true, false),
    
    /**
     * 在读 → 退学（需审批 + 财务清算）
     */
    ENROLL_TO_DROP(1, 3, "在读→退学", true, true, true),
    
    /**
     * 在读 → 毕业（需学分审核 + 自动触发）
     */
    ENROLL_TO_GRADUATE(1, 4, "在读→毕业", true, false, false),
    
    /**
     * 休学 → 退学（需审批）
     */
    LEAVE_TO_DROP(2, 3, "休学→退学", true, true, false),
    
    /**
     * 在读 → 肄业（需审批 + 学分检查）
     */
    ENROLL_TO_COMPLETION(1, 5, "在读→肄业", true, true, false);
    
    /**
     * 原状态
     */
    private final Integer fromStatus;
    
    /**
     * 目标状态
     */
    private final Integer toStatus;
    
    /**
     * 流转描述
     */
    private final String description;
    
    /**
     * 是否需要前置条件检查
     */
    private final boolean needPreconditionCheck;
    
    /**
     * 是否需要审批
     */
    private final boolean needApproval;
    
    /**
     * 是否需要财务清算检查
     */
    private final boolean needFinanceCheck;
    
    /**
     * 根据原状态和目标状态查找流转规则
     *
     * @param fromStatus 原状态
     * @param toStatus   目标状态
     * @return 流转规则，如果不存在返回null
     */
    public static StatusTransitionRule findRule(Integer fromStatus, Integer toStatus) {
        if (fromStatus == null || toStatus == null) {
            return null;
        }
        
        for (StatusTransitionRule rule : values()) {
            if (rule.getFromStatus().equals(fromStatus) 
                && rule.getToStatus().equals(toStatus)) {
                return rule;
            }
        }
        return null;
    }
    
    /**
     * 判断状态流转是否合法
     *
     * @param fromStatus 原状态
     * @param toStatus   目标状态
     * @return true-合法，false-非法
     */
    public static boolean isValidTransition(Integer fromStatus, Integer toStatus) {
        return findRule(fromStatus, toStatus) != null;
    }
    
    /**
     * 获取枚举名称（用于数据库存储）
     *
     * @param fromStatus 原状态
     * @param toStatus   目标状态
     * @return 枚举名称
     */
    public static String getChangeType(Integer fromStatus, Integer toStatus) {
        StatusTransitionRule rule = findRule(fromStatus, toStatus);
        return rule != null ? rule.name() : null;
    }
}
