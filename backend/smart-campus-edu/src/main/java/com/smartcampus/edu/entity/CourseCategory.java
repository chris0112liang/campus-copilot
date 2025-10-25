package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 课程分类实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 定义课程的分类类型（公共必修、专业必修、选修、实践等）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_course_category")
public class CourseCategory extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 专业ID（NULL表示全专业通用）
     */
    private Long majorId;

    /**
     * 课程类型
     * PUBLIC_REQUIRED - 公共必修
     * MAJOR_REQUIRED - 专业必修
     * PUBLIC_ELECTIVE - 公共选修
     * MAJOR_ELECTIVE - 专业选修
     * PRACTICE - 实践
     */
    private String categoryType;

    /**
     * 是否必修
     */
    private Boolean isRequired;

    /**
     * 学分
     */
    private BigDecimal credits;

    /**
     * 备注
     */
    private String remark;
}
