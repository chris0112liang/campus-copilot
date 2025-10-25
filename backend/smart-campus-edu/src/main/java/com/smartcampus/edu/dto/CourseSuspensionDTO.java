package com.smartcampus.edu.dto;

import lombok.Data;

/**
 * 停课申请DTO
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 5: 调停课管理
 */
@Data
public class CourseSuspensionDTO {
    
    /**
     * 课程安排ID
     */
    private Long scheduleId;
    
    /**
     * 停课原因
     */
    private String reason;
    
    /**
     * 申请人ID
     */
    private Long applyUserId;
}
