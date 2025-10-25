package com.smartcampus.library.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.FieldFill;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 罚款实体类
 *
 * @author BaSui
 * @date 2025-01-03
 */
@Data
@TableName("lib_fine")
public class Fine {
    
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 借阅记录ID
     */
    private Long borrowId;
    
    /**
     * 罚款金额
     */
    private BigDecimal amount;
    
    /**
     * 原始罚款金额（减免前）
     */
    private BigDecimal originalAmount;
    
    /**
     * 减免金额
     */
    private BigDecimal reductionAmount;
    
    /**
     * 减免原因
     */
    private String reductionReason;
    
    /**
     * 罚款原因
     */
    private String reason;
    
    /**
     * 状态：0-未缴纳 1-已缴纳 2-已减免
     */
    private Integer status;
    
    /**
     * 支付时间
     */
    private LocalDateTime payTime;
    
    /**
     * 支付方式
     */
    private String paymentMethod;
    
    /**
     * 交易ID
     */
    private String transactionId;
    
    /**
     * 应缴日期
     */
    private LocalDate dueDate;
    
    /**
     * 备注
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
     * 删除标记
     */
    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer deleted;
}
