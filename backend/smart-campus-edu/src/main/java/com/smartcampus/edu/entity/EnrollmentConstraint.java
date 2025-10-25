package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 选课约束配置实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 配置选课的全局约束规则，如学分上限、课程数量上限、是否允许时间冲突等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_enrollment_constraint")
public class EnrollmentConstraint extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 约束名称
     */
    private String constraintName;

    /**
     * 约束类型（1-学分上限，2-课程数量上限，3-时间冲突检测）
     */
    private Integer constraintType;

    /**
     * 适用年级（NULL表示全部年级）
     */
    private Integer grade;

    /**
     * 每学期最多选课学分
     */
    private Integer maxCreditsPerSemester;

    /**
     * 每学期最多选课门数
     */
    private Integer maxCoursesPerSemester;

    /**
     * 是否允许时间冲突（false-不允许，true-允许）
     */
    private Boolean allowTimeConflict;

    /**
     * 是否检查学费缴纳（false-不检查，true-检查）
     */
    private Boolean checkTuitionPayment;

    /**
     * 是否启用
     */
    private Boolean isActive;
}
