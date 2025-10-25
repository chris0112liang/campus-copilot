package com.smartcampus.feedback.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 领导信箱实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("leader_mailbox")
public class LeaderMailbox extends BaseEntity {

    /**
     * 查询码（唯一，用于匿名查询进度）
     */
    @TableField("query_code")
    private String queryCode;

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
     * 类别（教学/管理/后勤/其他）
     */
    @TableField("category")
    private String category;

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
     * 状态（待处理/处理中/已回复/已关闭）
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
     * 回复内容
     */
    @TableField("reply_content")
    private String replyContent;

    /**
     * 回复时间
     */
    @TableField("reply_at")
    private LocalDateTime replyAt;

    /**
     * 满意度评分（1-5分）
     */
    @TableField("satisfaction_score")
    private Integer satisfactionScore;

    /**
     * IP地址
     */
    @TableField("ip_address")
    private String ipAddress;
}
