package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 学生预警记录实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 记录学生的预警信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_student_warning")
public class StudentWarning extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 预警类型（1-学分，2-GPA，3-挂科，4-考勤，5-毕业）
     */
    private Integer warningType;

    /**
     * 预警等级（1-黄色，2-橙色，3-红色）
     */
    private Integer warningLevel;

    /**
     * 预警原因
     */
    private String warningReason;

    /**
     * 预警详情（JSON格式）
     */
    private String warningContent;

    /**
     * 预警时间
     */
    private LocalDateTime warningTime;

    /**
     * 处理状态（0-待处理，1-处理中，2-已处理，3-已解除）
     */
    private Integer status;

    /**
     * 处理结果
     */
    private String handleResult;

    /**
     * 处理人ID
     */
    private Long handlerId;

    /**
     * 处理时间
     */
    private LocalDateTime handleTime;

    /**
     * 是否已发送通知
     */
    private Boolean notificationSent;

    /**
     * 已发送的通知渠道
     */
    private String notificationChannels;

    /**
     * 通知发送时间
     */
    private LocalDateTime notificationTime;

    /**
     * 学期（如2025-1）
     */
    private String semester;
}
