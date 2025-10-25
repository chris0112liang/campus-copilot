package com.smartcampus.edu.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 毕业审核视图对象
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
public class GraduationAuditVO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学生姓名
     */
    private String studentName;

    /**
     * 学号
     */
    private String studentCode;

    /**
     * 专业名称
     */
    private String majorName;

    /**
     * 审核类型（1-系统自动审核，2-人工复核）
     */
    private Integer auditType;

    /**
     * 审核类型文本
     */
    private String auditTypeText;

    /**
     * 审核结果（0-不通过，1-通过，2-待复核）
     */
    private Integer auditResult;

    /**
     * 审核结果文本
     */
    private String auditResultText;

    /**
     * 审核状态（0-待审核，1-审核中，2-已完成）
     */
    private Integer auditStatus;

    /**
     * 审核检查项
     */
    private List<CheckItem> checkItems;

    /**
     * 审核意见
     */
    private String auditComment;

    /**
     * 改进建议
     */
    private String improvementSuggestions;

    /**
     * 审核人ID
     */
    private Long auditorId;

    /**
     * 审核人姓名
     */
    private String auditorName;

    /**
     * 审核时间
     */
    private LocalDateTime auditTime;

    /**
     * 检查项
     */
    @Data
    public static class CheckItem {
        /**
         * 检查项名称
         */
        private String name;

        /**
         * 检查结果
         */
        private Boolean passed;

        /**
         * 检查详情
         */
        private String detail;
    }
}
