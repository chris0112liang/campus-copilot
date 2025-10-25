package com.smartcampus.feedback.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 投诉建议实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("complaint")
public class Complaint extends BaseEntity {

    /**
     * 查询码（唯一，用于匿名查询进度）
     */
    @TableField("query_code")
    private String queryCode;

    /**
     * 类型（投诉/建议）
     */
    @TableField("type")
    private String type;

    /**
     * 类别
     */
    @TableField("category")
    private String category;

    /**
     * 标题
     */
    @TableField("title")
    private String title;

    /**
     * 内容
     */
    @TableField("content")
    private String content;

    /**
     * 提交人姓名（可选）
     */
    @TableField("submitter_name")
    private String submitterName;

    /**
     * 提交人联系方式（可选）
     */
    @TableField("submitter_contact")
    private String submitterContact;

    /**
     * 是否匿名
     */
    @TableField("is_anonymous")
    private Boolean isAnonymous;

    /**
     * 状态（待处理/处理中/已处理/已关闭）
     */
    @TableField("status")
    private String status;

    /**
     * 分配部门ID
     */
    @TableField("assigned_dept_id")
    private Long assignedDeptId;

    /**
     * 分配用户ID
     */
    @TableField("assigned_user_id")
    private Long assignedUserId;

    /**
     * 处理结果
     */
    @TableField("handle_result")
    private String handleResult;

    /**
     * IP地址
     */
    @TableField("ip_address")
    private String ipAddress;
}
