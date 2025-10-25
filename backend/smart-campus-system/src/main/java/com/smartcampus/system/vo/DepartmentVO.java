package com.smartcampus.system.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 部门视图对象
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 部门展示对象
 */
@Data
public class DepartmentVO {

    /**
     * 部门ID
     */
    private Long id;

    /**
     * 部门名称
     */
    private String name;

    /**
     * 部门编码
     */
    private String code;

    /**
     * 父部门ID
     */
    private Long parentId;

    /**
     * 父部门名称
     */
    private String parentName;

    /**
     * 部门类型（COLLEGE-学院，DEPARTMENT-系，MAJOR-专业，CLASS-班级，ADMIN_DEPT-行政科室）
     */
    private String type;

    /**
     * 部门类型描述
     */
    private String typeText;

    /**
     * 部门负责人ID
     */
    private Long leaderId;

    /**
     * 部门负责人姓名
     */
    private String leaderName;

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
     * 部门描述
     */
    private String description;

    /**
     * 状态（0-禁用，1-启用）
     */
    private Integer status;

    /**
     * 状态描述
     */
    private String statusText;

    /**
     * 排序字段
     */
    private Integer sortOrder;

    /**
     * 子部门数量
     */
    private Integer childCount;

    /**
     * 用户数量
     */
    private Integer userCount;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}