package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 专业信息实体
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 专业管理模块核心实体，包含专业基本信息、学制、学分要求等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_major")
public class Major extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 专业编码（唯一）
     */
    private String majorCode;

    /**
     * 专业名称
     */
    private String majorName;

    /**
     * 所属院系ID（关联sys_department.id）
     */
    private Long departmentId;

    /**
     * 所属院系名称（冗余字段，方便显示）
     */
    private String faculty;

    /**
     * 学位类型（本科/专科/硕士/博士）
     */
    private String degreeType;

    /**
     * 学制（年）
     */
    private Integer duration;

    /**
     * 专业简介
     */
    private String description;

    /**
     * 年度招生计划
     */
    private Integer enrollmentPlan;

    /**
     * 总学分要求
     */
    private Integer totalCredits;

    /**
     * 必修学分
     */
    private Integer requiredCredits;

    /**
     * 选修学分
     */
    private Integer electiveCredits;

    /**
     * 状态（1-启用，0-停用）
     */
    private Integer status;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 备注
     */
    private String remark;
}
