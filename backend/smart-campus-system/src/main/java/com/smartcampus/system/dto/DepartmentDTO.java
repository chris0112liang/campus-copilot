package com.smartcampus.system.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 部门数据传输对象
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 部门创建和更新的入参对象
 */
@Data
public class DepartmentDTO {

    /**
     * 部门名称
     */
    @NotBlank(message = "部门名称不能为空")
    private String name;

    /**
     * 部门编码
     */
    private String code;

    /**
     * 父部门ID（0表示根节点）
     */
    @NotNull(message = "父部门不能为空")
    private Long parentId;

    /**
     * 部门类型（COLLEGE-学院，DEPARTMENT-系，MAJOR-专业，CLASS-班级，ADMIN_DEPT-行政科室）
     */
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
     * 部门描述
     */
    private String description;

    /**
     * 排序字段
     */
    private Integer sortOrder;
}