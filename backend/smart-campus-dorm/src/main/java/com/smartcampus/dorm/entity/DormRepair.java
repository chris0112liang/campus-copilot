package com.smartcampus.dorm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 宿舍报修实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 表示宿舍报修记录，包括报修房间、报修学生、问题描述、处理进度、评价等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dorm_repair")
public class DormRepair extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 房间ID
     */
    private Long roomId;

    /**
     * 报修学生ID
     */
    private Long studentId;

    /**
     * 报修标题
     */
    private String title;

    /**
     * 问题描述
     */
    private String description;

    /**
     * 报修类型（电路、水管、家具、网络等）
     */
    private String repairType;

    /**
     * 紧急程度
     */
    private String urgency;

    /**
     * 优先级（1-低，2-中，3-高，4-紧急）
     */
    private Integer priority;

    /**
     * 状态（0-待处理，1-处理中，2-已完成，3-已关闭）
     */
    private Integer status;

    /**
     * 处理人ID
     */
    private Long handlerId;

    /**
     * 开始处理时间
     */
    private LocalDateTime handleTime;

    /**
     * 完成时间
     */
    private LocalDateTime completeTime;

    /**
     * 处理反馈
     */
    private String feedback;

    /**
     * 学生评分（1-5星）
     */
    private Integer rating;
}
