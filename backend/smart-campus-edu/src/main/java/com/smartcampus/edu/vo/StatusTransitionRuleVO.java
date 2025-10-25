package com.smartcampus.edu.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 状态流转规则VO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 返回给前端的状态流转规则信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatusTransitionRuleVO {

    /**
     * 规则名称（枚举名称）
     */
    private String ruleName;

    /**
     * 原状态（1-在读/2-休学/3-退学/4-毕业）
     */
    private Integer fromStatus;

    /**
     * 原状态名称
     */
    private String fromStatusName;

    /**
     * 目标状态（1-在读/2-休学/3-退学/4-毕业）
     */
    private Integer toStatus;

    /**
     * 目标状态名称
     */
    private String toStatusName;

    /**
     * 流转描述
     */
    private String description;

    /**
     * 是否需要前置条件检查
     */
    private Boolean needPreconditionCheck;

    /**
     * 是否需要审批
     */
    private Boolean needApproval;

    /**
     * 是否需要财务清算检查
     */
    private Boolean needFinanceCheck;
}
