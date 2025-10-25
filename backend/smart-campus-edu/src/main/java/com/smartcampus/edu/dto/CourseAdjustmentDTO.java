package com.smartcampus.edu.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 调课申请DTO
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 5: 调停课管理
 */
@Data
public class CourseAdjustmentDTO {
    
    /**
     * 课程安排ID
     */
    private Long scheduleId;
    
    /**
     * 新开始时间
     */
    private LocalDateTime newStartTime;
    
    /**
     * 新结束时间
     */
    private LocalDateTime newEndTime;
    
    /**
     * 新教室ID
     */
    private Long newClassroomId;
    
    /**
     * 调课原因
     */
    private String reason;
    
    /**
     * 申请人ID
     */
    private Long applyUserId;
}
