package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 预警处理记录实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 记录预警的处理过程
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_warning_handle")
public class WarningHandle extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 预警记录ID
     */
    private Long warningId;

    /**
     * 处理类型（1-辅导员谈话，2-家长通知，3-学业辅导，4-心理疏导，5-其他）
     */
    private Integer handleType;

    /**
     * 处理内容
     */
    private String handleContent;

    /**
     * 处理人ID
     */
    private Long handlerId;

    /**
     * 处理人姓名
     */
    private String handlerName;

    /**
     * 处理时间
     */
    private LocalDateTime handleTime;

    /**
     * 附件URL
     */
    private String attachment;

    /**
     * 是否需要后续跟踪
     */
    private Boolean followUpRequired;

    /**
     * 后续跟踪内容
     */
    private String followUpContent;
}
