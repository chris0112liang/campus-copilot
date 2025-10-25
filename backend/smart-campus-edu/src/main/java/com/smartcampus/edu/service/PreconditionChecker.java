package com.smartcampus.edu.service;

import com.smartcampus.edu.enums.StatusTransitionRule;

/**
 * 前置条件检查器接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 状态流转前置条件检查策略接口
 */
public interface PreconditionChecker {

    /**
     * 检查前置条件
     *
     * @param studentId 学生ID
     * @param rule      流转规则
     * @return 检查结果（通过返回null，失败返回错误信息）
     */
    String check(Long studentId, StatusTransitionRule rule);

    /**
     * 判断是否支持该规则的检查
     *
     * @param rule 流转规则
     * @return true-支持，false-不支持
     */
    boolean supports(StatusTransitionRule rule);
}
