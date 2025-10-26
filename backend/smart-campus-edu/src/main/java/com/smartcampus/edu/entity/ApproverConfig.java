package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 审批人配置实体类
 *
 * @author BaSui
 * @date 2025-10-23
 * @description 定义审批人的审批级别和权限范围，用于成绩修改审批流程
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("edu_approver_config")
public class ApproverConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 审批人用户ID
     */
    private Long userId;

    /**
     * 审批级别
     * 1 = 系主任（一级审批）
     * 2 = 教务处（二级审批）
     */
    private Integer approvalLevel;

    /**
     * 权限范围类型
     * DEPARTMENT = 按部门审批
     * MAJOR = 按专业审批
     * ALL = 全部权限
     */
    private String scopeType;

    /**
     * 范围值
     * - scopeType=DEPARTMENT时，存储部门ID
     * - scopeType=MAJOR时，存储专业ID
     * - scopeType=ALL时，为NULL
     */
    private String scopeValue;

    /**
     * 是否启用
     * 0 = 禁用
     * 1 = 启用
     */
    private Integer isActive;

    /**
     * 创建人ID
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdTime;

    /**
     * 更新人ID
     */
    private Long updatedBy;

    /**
     * 更新时间
     */
    private LocalDateTime updatedTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 权限范围类型枚举
     */
    public enum ScopeType {
        /**
         * 按部门审批
         */
        DEPARTMENT,

        /**
         * 按专业审批
         */
        MAJOR,

        /**
         * 全部权限
         */
        ALL
    }
}
