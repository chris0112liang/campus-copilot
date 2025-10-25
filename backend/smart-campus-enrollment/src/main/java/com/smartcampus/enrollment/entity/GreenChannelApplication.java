package com.smartcampus.enrollment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import com.smartcampus.enrollment.enums.GreenChannelStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 绿色通道申请实体
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 困难学生缓缴学费申请，提供绿色通道支持
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("green_channel_application")
public class GreenChannelApplication extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 新生ID（可为空，老生申请时为空）
     */
    private Long freshmanId;

    /**
     * 学年（如：2024-2025）
     */
    private String academicYear;

    /**
     * 学期 (1-第一学期 2-第二学期)
     */
    private Integer semester;

    /**
     * 申请原因
     */
    private String applicationReason;

    /**
     * 家庭情况说明
     */
    private String familySituation;

    /**
     * 缓缴金额
     */
    private BigDecimal deferAmount;

    /**
     * 缓缴截止日期
     */
    private LocalDate deferDeadline;

    /**
     * 实际缴费金额
     */
    private BigDecimal actualPayAmount;

    /**
     * 实际缴费时间
     */
    private LocalDateTime actualPayTime;

    /**
     * 是否已缴清
     */
    private Boolean isPaid;

    /**
     * 状态
     */
    private GreenChannelStatus status;

    /**
     * 审批人ID
     */
    private Long approverId;

    /**
     * 审批人姓名
     */
    private String approverName;

    /**
     * 审批时间
     */
    private LocalDateTime approveTime;

    /**
     * 审批意见
     */
    private String approveComment;
}
