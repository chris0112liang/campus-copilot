package com.smartcampus.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 岗位实体类
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 系统岗位实体，用于管理组织架构中的职位（辅导员、班主任等）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "sys_position", autoResultMap = true)
public class Position extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 岗位名称
     */
    private String name;

    /**
     * 岗位编码（唯一）
     * 例如：COUNSELOR、HEAD_TEACHER
     */
    private String code;

    /**
     * 岗位职责描述
     */
    private String description;

    /**
     * 所属部门ID
     */
    private Long departmentId;

    /**
     * 关联部门对象
     */
    @TableField(exist = false)
    private Department department;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 状态（0-禁用，1-启用）
     */
    private Integer status;
}
