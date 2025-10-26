package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.edu.enums.AdjustmentStatus;
import com.smartcampus.edu.enums.AdjustmentType;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 调停课记录实体
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 5: 调停课管理
 */
@Data
@TableName("course_adjustment_record")
public class CourseAdjustmentRecord implements Serializable {

    private static final long serialVersionUID = 1L;
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 课程安排ID
     */
    private Long scheduleId;
    
    /**
     * 类型：调课/停课
     */
    private AdjustmentType type;
    
    /**
     * 原开始时间
     */
    private LocalDateTime originalStartTime;
    
    /**
     * 原结束时间
     */
    private LocalDateTime originalEndTime;
    
    /**
     * 新开始时间
     */
    private LocalDateTime newStartTime;
    
    /**
     * 新结束时间
     */
    private LocalDateTime newEndTime;
    
    /**
     * 原教室ID
     */
    private Long originalClassroomId;
    
    /**
     * 新教室ID
     */
    private Long newClassroomId;
    
    /**
     * 调停课原因
     */
    private String reason;
    
    /**
     * 状态
     */
    private AdjustmentStatus status;
    
    /**
     * 申请时间
     */
    private LocalDateTime applyTime;
    
    /**
     * 申请人ID
     */
    private Long applyUserId;
    
    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;
    
    /**
     * 审批人ID
     */
    private Long approvalUserId;
    
    /**
     * 审批意见
     */
    private String approvalComment;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
