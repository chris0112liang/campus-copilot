package com.smartcampus.feedback.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工单流转日志实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("feedback_workflow_log")
public class FeedbackWorkflowLog extends BaseEntity {

    /**
     * 反馈类型（leader_mailbox/complaint/supervision）
     */
    @TableField("feedback_type")
    private String feedbackType;

    /**
     * 反馈记录ID
     */
    @TableField("feedback_id")
    private Long feedbackId;

    /**
     * 操作动作（提交/分配/处理/回复/关闭）
     */
    @TableField("action")
    private String action;

    /**
     * 操作人ID
     */
    @TableField("operator_id")
    private Long operatorId;

    /**
     * 操作人姓名
     */
    @TableField("operator_name")
    private String operatorName;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}
