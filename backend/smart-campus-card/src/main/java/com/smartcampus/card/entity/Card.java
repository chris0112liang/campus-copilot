package com.smartcampus.card.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 一卡通实体类
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 存储一卡通基本信息，包括卡号、持卡人、余额、状态等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("campus_card")

public class Card extends BaseEntity {

    /**
     * 卡号（唯一，8位数字）
     */
    @TableField("card_number")
    private String cardNumber;

    /**
     * 持卡人ID（关联用户表）
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 持卡人姓名
     */
    @TableField("holder_name")
    private String holderName;

    /**
     * 持卡人类型（STUDENT-学生，TEACHER-教职工，STAFF-职工，TEMP-临时）
     */
    @TableField("holder_type")
    private String holderType;

    /**
     * 学号/工号
     */
    @TableField("holder_code")
    private String holderCode;

    /**
     * 身份证号（加密存储）
     */
    @TableField("id_card")
    private String idCard;

    /**
     * 手机号（加密存储）
     */
    @TableField("phone")
    private String phone;

    /**
     * 卡片状态（NORMAL-正常，LOST-挂失，FROZEN-冻结，CANCELLED-注销）
     */
    @TableField("status")
    private String status;

    /**
     * 余额（精确到分）
     */
    @TableField("balance")
    private BigDecimal balance;

    /**
     * 最后使用时间
     */
    @TableField("last_use_time")
    private LocalDateTime lastUseTime;

    /**
     * 押金金额
     */
    @TableField("deposit")
    private BigDecimal deposit;

    /**
     * 物理卡号（IC卡物理ID）
     */
    @TableField("physical_number")
    private String physicalNumber;

    /**
     * 密码（加密存储，用于消费时验证）
     */
    @TableField("password")
    private String password;

    /**
     * 日消费限额
     */
    @TableField("daily_limit")
    private BigDecimal dailyLimit;

    /**
     * 单次消费限额
     */
    @TableField("single_limit")
    private BigDecimal singleLimit;

    /**
     * 发卡日期
     */
    @TableField("issue_date")
    private LocalDateTime issueDate;

    /**
     * 有效期开始日期
     */
    @TableField("valid_from")
    private LocalDateTime validFrom;

    /**
     * 有效期结束日期
     */
    @TableField("valid_until")
    private LocalDateTime validUntil;

    /**
     * 最后使用时间
     */
    @TableField("last_used_time")
    private LocalDateTime lastUsedTime;

    /**
     * 版本号（用于乐观锁）
     */
    @TableField("version")
    private Integer version;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}