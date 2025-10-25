package com.smartcampus.system.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户组-角色关联实体类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 用户组与角色的多对多关联表，用于批量授权
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_user_group_role")
public class UserGroupRole implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户组ID
     */
    @TableField("user_group_id")
    private Long userGroupId;

    /**
     * 角色ID
     */
    @TableField("role_id")
    private Long roleId;

    /**
     * 分配时间
     */
    @TableField(value = "assign_time", fill = FieldFill.INSERT)
    private LocalDateTime assignTime;

    /**
     * 创建者
     */
    @TableField(value = "create_by", fill = FieldFill.INSERT)
    private String createBy;
}
