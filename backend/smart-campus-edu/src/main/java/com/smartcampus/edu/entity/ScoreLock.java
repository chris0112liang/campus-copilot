package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 成绩锁定实体
 * 
 * <p>用于防止成绩发布后被随意修改</p>
 * <p>业务规则：</p>
 * <ul>
 *   <li>成绩发布后自动锁定</li>
 *   <li>修改成绩需先申请解锁</li>
 *   <li>仅锁定者本人可解锁</li>
 *   <li>解锁后需要审批流程（未来扩展）</li>
 * </ul>
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Data
@TableName("score_lock")
public class ScoreLock implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 课程ID
     */
    @TableField("course_id")
    private Long courseId;

    /**
     * 学期（如：2025-1）
     */
    @TableField("semester")
    private String semester;

    /**
     * 锁定状态：0-未锁定，1-已锁定
     */
    @TableField("lock_status")
    private Short lockStatus;

    /**
     * 锁定人ID（通常是发布成绩的教师）
     */
    @TableField("locked_by")
    private Long lockedBy;

    /**
     * 锁定时间
     */
    @TableField("locked_time")
    private LocalDateTime lockedTime;

    /**
     * 解锁人ID
     */
    @TableField("unlocked_by")
    private Long unlockedBy;

    /**
     * 解锁时间
     */
    @TableField("unlocked_time")
    private LocalDateTime unlockedTime;

    /**
     * 解锁原因（用于审计）
     */
    @TableField("unlock_reason")
    private String unlockReason;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;
}
