package com.smartcampus.edu.service;

import com.smartcampus.edu.dto.CourseAdjustmentDTO;
import com.smartcampus.edu.dto.CourseSuspensionDTO;
import com.smartcampus.edu.entity.CourseAdjustmentRecord;
import com.smartcampus.edu.vo.ConflictCheckResult;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 调停课管理服务接口
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 5: 调停课管理
 */
public interface CourseAdjustmentService {
    
    /**
     * 调课申请
     *
     * @param dto 调课申请DTO
     * @return 调课记录
     */
    CourseAdjustmentRecord applyAdjustment(CourseAdjustmentDTO dto);
    
    /**
     * 停课申请
     *
     * @param dto 停课申请DTO
     * @return 停课记录
     */
    CourseAdjustmentRecord applySuspension(CourseSuspensionDTO dto);
    
    /**
     * 调课审批
     *
     * @param recordId 记录ID
     * @param approved 是否通过
     * @param comment 审批意见
     * @return 更新后的记录
     */
    CourseAdjustmentRecord approveAdjustment(Long recordId, boolean approved, String comment);
    
    /**
     * 停课审批
     *
     * @param recordId 记录ID
     * @param approved 是否通过
     * @param comment 审批意见
     * @return 更新后的记录
     */
    CourseAdjustmentRecord approveSuspension(Long recordId, boolean approved, String comment);
    
    /**
     * 冲突检测
     *
     * @param scheduleId 课程安排ID
     * @param newStartTime 新开始时间
     * @param newEndTime 新结束时间
     * @return 冲突检测结果
     */
    ConflictCheckResult checkConflicts(Long scheduleId, LocalDateTime newStartTime, LocalDateTime newEndTime);
    
    /**
     * 查询调停课记录
     *
     * @param semester 学期
     * @return 记录列表
     */
    List<CourseAdjustmentRecord> queryRecords(String semester);
    
    /**
     * 统计分析
     *
     * @param semester 学期
     * @return 统计信息
     */
    Map<String, Object> getStatistics(String semester);
}
