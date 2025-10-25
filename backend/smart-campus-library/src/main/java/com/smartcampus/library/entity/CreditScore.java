package com.smartcampus.library.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.FieldFill;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 信用积分实体类
 *
 * @author BaSui
 * @date 2025-10-15
 */
@Data
@TableName("lib_credit_score")
public class CreditScore {
    
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 当前积分（0-100）
     */
    private Integer score;
    
    /**
     * 信用等级：EXCELLENT-优秀(90-100)，GOOD-良好(70-89)，NORMAL-一般(50-69)，POOR-较差(30-49)，BAD-差(0-29)
     */
    private String level;
    
    /**
     * 总借阅次数
     */
    private Integer totalBorrowCount;
    
    /**
     * 按时归还次数
     */
    private Integer onTimeReturnCount;
    
    /**
     * 逾期次数
     */
    private Integer overdueCount;
    
    /**
     * 违约次数（逾期超过30天）
     */
    private Integer violationCount;
    
    /**
     * 是否黑名单（0-否 1-是）
     */
    private Integer isBlacklisted;
    
    /**
     * 黑名单原因
     */
    private String blacklistReason;
    
    /**
     * 黑名单解除时间
     */
    private LocalDateTime blacklistReleaseTime;
    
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
