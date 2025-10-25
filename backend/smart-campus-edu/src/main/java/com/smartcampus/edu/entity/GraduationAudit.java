package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 毕业审核记录实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 记录学生的毕业审核结果和详细的检查项
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_graduation_audit")
public class GraduationAudit extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 审核类型（1-系统自动审核，2-人工复核）
     */
    private Integer auditType;

    /**
     * 审核结果（0-不通过，1-通过，2-待复核）
     */
    private Integer auditResult;

    /**
     * 审核状态（0-待审核，1-审核中，2-已完成）
     */
    private Integer auditStatus;

    /**
     * 总学分检查结果
     */
    private Boolean totalCreditsCheck;

    /**
     * 必修学分检查结果
     */
    private Boolean requiredCreditsCheck;

    /**
     * 选修学分检查结果
     */
    private Boolean electiveCreditsCheck;

    /**
     * GPA检查结果
     */
    private Boolean gpaCheck;

    /**
     * 必修课检查结果
     */
    private Boolean requiredCoursesCheck;

    /**
     * 挂科检查结果
     */
    private Boolean failedCoursesCheck;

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
     * 备注
     */
    private String remark;
}
