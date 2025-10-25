package com.smartcampus.card.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 一卡通卡片信息实体
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("card_info")
public class CardInfo extends BaseEntity {


    /**
     * 卡号
     */
    @TableField("card_no")
    private String cardNo;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 卡类型：STUDENT学生卡，TEACHER教师卡，STAFF职工卡，TEMP临时卡
     */
    @TableField("card_type")
    private String cardType;

    /**
     * 卡状态：NORMAL正常，LOST挂失，FROZEN冻结，CANCELED注销
     */
    @TableField("card_status")
    private String cardStatus;

    /**
     * 余额
     */
    @TableField("balance")
    private BigDecimal balance;

    /**
     * 押金
     */
    @TableField("deposit")
    private BigDecimal deposit;

    /**
     * 支付密码（加密）
     */
    @TableField("password")
    private String password;

    /**
     * 日消费限额
     */
    @TableField("daily_limit")
    private BigDecimal dailyLimit;

    /**
     * 单笔消费限额
     */
    @TableField("single_limit")
    private BigDecimal singleLimit;

    /**
     * 发卡日期
     */
    @TableField("issue_date")
    private LocalDateTime issueDate;

    /**
     * 过期日期
     */
    @TableField("expire_date")
    private LocalDateTime expireDate;

    /**
     * 最后使用时间
     */
    @TableField("last_use_time")
    private LocalDateTime lastUseTime;

    /**
     * 版本号（乐观锁）
     */
    @Version
    @TableField("version")
    private Integer version;
}

