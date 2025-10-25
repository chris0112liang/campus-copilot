package com.smartcampus.finance.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 退费记录实体类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@TableName("finance_refund")
public class Refund implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 退费编号（唯一）
     * 格式: REFUND + 年月日 + 6位序号，如: REFUND20250117000001
     */
    private String refundNo;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学生姓名
     */
    private String studentName;

    /**
     * 学号
     */
    private String studentNo;

    /**
     * 关联账单ID（可选）
     */
    private Long feeId;

    /**
     * 关联账单编号
     */
    private String billNo;

    /**
     * 退费原因（1-退学, 2-休学, 3-转学, 4-多缴费用, 5-奖学金抵扣, 99-其他）
     */
    private Integer refundReason;

    /**
     * 退费金额（元）
     */
    private BigDecimal refundAmount;

    /**
     * 申请说明
     */
    private String applyRemark;

    /**
     * 申请人ID
     */
    private Long applyUserId;

    /**
     * 申请人姓名
     */
    private String applyUserName;

    /**
     * 申请时间
     */
    private LocalDateTime applyTime;

    /**
     * 退费状态（0-待审批, 1-审批通过, 2-审批拒绝, 3-已退费, 4-已取消）
     */
    private Integer refundStatus;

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
    private LocalDateTime approvalTime;

    /**
     * 审批意见
     */
    private String approvalRemark;

    /**
     * 退费执行人ID
     */
    private Long executorId;

    /**
     * 退费执行人姓名
     */
    private String executorName;

    /**
     * 退费完成时间
     */
    private LocalDateTime refundTime;

    /**
     * 预计退费日期
     */
    private LocalDate expectedRefundDate;

    /**
     * 退费方式（1-原路退回, 2-银行转账, 3-现金, 4-其他）
     */
    private Integer refundMethod;

    /**
     * 银行账号
     */
    private String bankAccount;

    /**
     * 开户行
     */
    private String bankName;

    /**
     * 账户名
     */
    private String accountName;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 退费凭证URL
     */
    private String voucherUrl;

    /**
     * 备注说明
     */
    private String remark;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除（0-未删除，1-已删除）
     */
    @TableLogic
    private Integer deleted;
}
