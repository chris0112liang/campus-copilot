package com.smartcampus.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 部门实体类
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 系统部门实体,用于数据权限控制和部门管理
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_department")
public class Department extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 部门编码
     */
    @TableField("dept_code")
    private String code;

    /**
     * 部门名称
     */
    @TableField("dept_name")
    private String name;

    /**
     * 父部门ID（0表示根节点）
     */
    private Long parentId;

    /**
     * 部门类型（COLLEGE-学院，DEPARTMENT-系，MAJOR-专业，CLASS-班级，ADMIN_DEPT-行政科室）
     */
    @TableField("dept_type")
    private String type;

    /**
     * 部门负责人ID
     */
    private Long leaderId;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 部门地址
     */
    private String address;

    /**
     * 排序字段
     */
    @TableField("sort")
    private Integer sortOrder;

    /**
     * 状态（0-禁用，1-启用）
     */
    private Integer status;
}
