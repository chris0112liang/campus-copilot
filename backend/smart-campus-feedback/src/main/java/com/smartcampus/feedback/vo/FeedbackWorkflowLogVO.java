package com.smartcampus.feedback.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 工单流转日志VO
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
public class FeedbackWorkflowLogVO {

    /** 主键ID */
    private Long id;

    /** 反馈类型 */
    private String feedbackType;

    /** 反馈ID */
    private Long feedbackId;

    /** 操作动作 */
    private String action;

    /** 操作人ID */
    private Long operatorId;

    /** 操作人姓名 */
    private String operatorName;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;
}
