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
import java.time.LocalDateTime;

/**
 * 电子发票实体类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@TableName("finance_invoice")
public class Invoice implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 发票号码（唯一）
     */
    private String invoiceNo;

    /**
     * 发票代码
     */
    private String invoiceCode;

    /**
     * 关联缴费记录ID
     */
    private Long paymentId;

    /**
     * 关联账单ID
     */
    private Long feeId;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学生姓名
     */
    private String studentName;

    /**
     * 发票金额
     */
    private BigDecimal amount;

    /**
     * 发票类型（1-电子普通发票，2-电子专用发票）
     */
    private Integer invoiceType;

    /**
     * 发票状态（0-未开具，1-已开具，2-已作废）
     */
    private Integer status;

    /**
     * 开票抬头
     */
    private String title;

    /**
     * 纳税人识别号
     */
    private String taxNo;

    /**
     * 开票日期
     */
    private LocalDateTime issueTime;

    /**
     * 发票文件URL
     */
    private String fileUrl;

    /**
     * 作废原因
     */
    private String voidReason;

    /**
     * 作废时间
     */
    private LocalDateTime voidTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
