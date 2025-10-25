package com.smartcampus.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 岗位-角色关联实体类
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 岗位与角色的多对多关联表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_position_role")
public class PositionRole implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 岗位ID
     */
    private Long positionId;

    /**
     * 角色ID
     */
    private Long roleId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
