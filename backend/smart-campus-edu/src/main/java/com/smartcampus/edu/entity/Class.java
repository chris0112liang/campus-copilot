package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 班级实体类
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 班级基本信息实体,包含班级名称、编码、专业、年级、班主任、学生人数等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_class")
public class Class extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 班级名称（如：计算机2021级1班）
     */
    private String className;

    /**
     * 班级编码（唯一标识，如：CS2021-01）
     */
    private String classCode;

    /**
     * 所属专业ID（外键关联edu_major）
     */
    private Long majorId;

    /**
     * 年级（如：2021、2022）
     */
    private Integer grade;

    /**
     * 班主任ID（外键关联sys_user）
     */
    private Long advisorId;

    /**
     * 学生人数（实时统计）
     */
    private Integer studentCount;

    /**
     * 班级容量上限
     */
    private Integer maxCapacity;

    /**
     * 固定教室（如：教学楼A-301）
     */
    private String classroom;

    /**
     * 状态（1-正常，0-停用）
     */
    private Integer status;

    /**
     * 排序号（数字越小越靠前）
     */
    private Integer sortOrder;

    /**
     * 备注信息
     */
    private String remark;
}
