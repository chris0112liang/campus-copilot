package com.smartcampus.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 用户组实体类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 用户组实体，用于批量授权场景（如：给"2024级新生"统一分配角色）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_user_group")
public class UserGroup extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 用户组名称
     * 例如：2024级新生、计算机学院教师、辅导员团队
     */
    @TableField("group_name")
    private String groupName;

    /**
     * 用户组编码（唯一）
     * 例如：FRESHMEN_2024、CS_TEACHER、COUNSELOR_TEAM
     */
    @TableField("group_code")
    private String groupCode;

    /**
     * 用户组描述
     */
    @TableField("description")
    private String description;

    /**
     * 用户组类型（可选字段）
     * STUDENT_GROUP - 学生组
     * TEACHER_GROUP - 教师组
     * STAFF_GROUP - 职工组
     * CUSTOM_GROUP - 自定义组
     */
    @TableField("group_type")
    private String groupType;

    /**
     * 所属部门ID（可选，用于限定范围）
     */
    @TableField("department_id")
    private Long departmentId;

    /**
     * 排序字段
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 状态（0-禁用，1-启用）
     */
    @TableField("status")
    private Integer status;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}
