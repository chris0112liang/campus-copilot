package com.smartcampus.club.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 社团报销实体类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团报销记录，包括报销类型、金额、发票、审批状态等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("club_expense")
public class ClubExpense extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 社团ID
     */
    private Long clubId;

    /**
     * 活动ID（可选，关联到具体活动）
     */
    private Long activityId;

    /**
     * 报销类型（活动经费/办公用品/其他）
     */
    private String expenseType;

    /**
     * 报销金额
     */
    private BigDecimal amount;

    /**
     * 报销说明
     */
    private String description;

    /**
     * 发票图片URL（多个用逗号分隔）
     */
    private String invoiceUrls;

    /**
     * 申请人ID
     */
    private Long applicantId;

    /**
     * 申请人姓名
     */
    private String applicantName;

    /**
     * 状态（0-待审批，1-已通过，2-已拒绝，3-已支付）
     */
    private Integer status;

    /**
     * 申请时间
     */
    private LocalDateTime applyTime;

    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;

    /**
     * 支付时间
     */
    private LocalDateTime paymentTime;

    /**
     * 拒绝原因
     */
    private String rejectReason;

    /**
     * 备注
     */
    private String remark;
}
