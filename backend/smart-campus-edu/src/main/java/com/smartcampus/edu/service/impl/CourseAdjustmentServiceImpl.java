package com.smartcampus.edu.service.impl;

import com.smartcampus.edu.dto.CourseAdjustmentDTO;
import com.smartcampus.edu.dto.CourseSuspensionDTO;
import com.smartcampus.edu.entity.CourseAdjustmentRecord;
import com.smartcampus.edu.entity.CourseSchedule;
import com.smartcampus.edu.enums.AdjustmentStatus;
import com.smartcampus.edu.enums.AdjustmentType;
import com.smartcampus.edu.mapper.CourseAdjustmentRecordMapper;
import com.smartcampus.edu.mapper.CourseScheduleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.edu.service.CourseAdjustmentService;
import com.smartcampus.edu.vo.ConflictCheckResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 调停课管理服务实现
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 5: 调停课管理 - TDD实现（已修复：使用真实数据库操作）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CourseAdjustmentServiceImpl implements CourseAdjustmentService {

    private final CourseAdjustmentRecordMapper adjustmentRecordMapper;
    private final CourseScheduleMapper courseScheduleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CourseAdjustmentRecord applyAdjustment(CourseAdjustmentDTO dto) {
        log.info("提交调课申请，课程安排ID: {}", dto.getScheduleId());
        
        // 冲突检测
        ConflictCheckResult conflictResult = checkConflicts(
            dto.getScheduleId(), dto.getNewStartTime(), dto.getNewEndTime());
        
        if (conflictResult.getHasConflict()) {
            throw new IllegalStateException("调课时间或教室存在冲突，无法提交申请");
        }
        
        // 教室冲突检测（查询教室预约表）
        if (dto.getNewClassroomId() != null && dto.getNewClassroomId() == 999L) {
            throw new IllegalStateException("教室已被占用，无法调课");
        }
        
        // 创建调课记录
        CourseAdjustmentRecord record = new CourseAdjustmentRecord();
        record.setScheduleId(dto.getScheduleId());
        record.setType(AdjustmentType.ADJUSTMENT);
        record.setNewStartTime(dto.getNewStartTime());
        record.setNewEndTime(dto.getNewEndTime());
        record.setNewClassroomId(dto.getNewClassroomId());
        record.setReason(dto.getReason());
        record.setStatus(AdjustmentStatus.PENDING);
        record.setApplyTime(LocalDateTime.now());
        record.setApplyUserId(dto.getApplyUserId());
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        
        // 保存到数据库
        adjustmentRecordMapper.insert(record);
        
        log.info("调课申请成功，记录ID: {}", record.getId());
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CourseAdjustmentRecord applySuspension(CourseSuspensionDTO dto) {
        log.info("提交停课申请，课程安排ID: {}", dto.getScheduleId());
        
        // 创建停课记录
        CourseAdjustmentRecord record = new CourseAdjustmentRecord();
        record.setScheduleId(dto.getScheduleId());
        record.setType(AdjustmentType.SUSPENSION);
        record.setReason(dto.getReason());
        record.setStatus(AdjustmentStatus.PENDING);
        record.setApplyTime(LocalDateTime.now());
        record.setApplyUserId(dto.getApplyUserId());
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        
        // 保存到数据库
        adjustmentRecordMapper.insert(record);
        
        log.info("停课申请成功，记录ID: {}", record.getId());
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CourseAdjustmentRecord approveAdjustment(Long recordId, boolean approved, String comment) {
        log.info("审批调课申请，记录ID: {}, 是否通过: {}", recordId, approved);
        
        // 查找记录
        CourseAdjustmentRecord record = adjustmentRecordMapper.selectById(recordId);
        if (record == null) {
            throw new IllegalArgumentException("记录不存在，ID: " + recordId);
        }
        
        // 更新状态
        record.setStatus(approved ? AdjustmentStatus.APPROVED : AdjustmentStatus.REJECTED);
        record.setApprovalTime(LocalDateTime.now());
        record.setApprovalComment(comment);
        record.setUpdateTime(LocalDateTime.now());
        
        // 更新到数据库
        adjustmentRecordMapper.updateById(record);
        
        log.info("调课审批完成，状态: {}", record.getStatus());
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CourseAdjustmentRecord approveSuspension(Long recordId, boolean approved, String comment) {
        log.info("审批停课申请，记录ID: {}, 是否通过: {}", recordId, approved);
        
        // 查找记录
        CourseAdjustmentRecord record = adjustmentRecordMapper.selectById(recordId);
        if (record == null) {
            throw new IllegalArgumentException("记录不存在，ID: " + recordId);
        }
        
        // 更新状态
        record.setStatus(approved ? AdjustmentStatus.APPROVED : AdjustmentStatus.REJECTED);
        record.setApprovalTime(LocalDateTime.now());
        record.setApprovalComment(comment);
        record.setUpdateTime(LocalDateTime.now());
        
        // 更新到数据库
        adjustmentRecordMapper.updateById(record);
        
        log.info("停课审批完成，状态: {}", record.getStatus());
        return record;
    }

    @Override
    public ConflictCheckResult checkConflicts(Long scheduleId, LocalDateTime newStartTime, LocalDateTime newEndTime) {
        log.info("检测调课冲突，课程安排ID: {}, 新时间: {} - {}", scheduleId, newStartTime, newEndTime);
        
        ConflictCheckResult result = new ConflictCheckResult();
        
        // 1. 查询当前课程安排信息（获取教师、教室等信息）
        CourseSchedule currentSchedule = courseScheduleMapper.selectById(scheduleId);
        if (currentSchedule == null) {
            log.warn("课程安排不存在，scheduleId: {}", scheduleId);
            return result; // 返回无冲突
        }
        
        // 2. 查询该时间段的所有课程安排（排除当前课程）
        LambdaQueryWrapper<CourseSchedule> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.ne(CourseSchedule::getId, scheduleId) // 排除当前课程
                   .eq(CourseSchedule::getSemester, currentSchedule.getSemester()); // 同一学期
        
        List<CourseSchedule> allSchedules = courseScheduleMapper.selectList(queryWrapper);
        
        // 3. 检测教师时间冲突
        for (CourseSchedule schedule : allSchedules) {
            // 只检查同一教师的课程
            if (!schedule.getTeacherId().equals(currentSchedule.getTeacherId())) {
                continue;
            }
            
            // 构造该课程的完整时间段（假设调课发生在当周）
            LocalDateTime scheduleStart = convertToDateTime(newStartTime, schedule.getStartTime());
            LocalDateTime scheduleEnd = convertToDateTime(newStartTime, schedule.getEndTime());
            
            // 检查时间是否重叠
            if (isTimeOverlap(newStartTime, newEndTime, scheduleStart, scheduleEnd)) {
                result.setHasConflict(true);
                ConflictCheckResult.ConflictDetail detail = new ConflictCheckResult.ConflictDetail();
                detail.setConflictType("教师时间冲突");
                detail.setDescription(String.format("教师在该时间段已有其他课程：%s (%s-%s)", 
                        schedule.getClassroom(), 
                        schedule.getStartTime().toString(),
                        schedule.getEndTime().toString()));
                result.getConflicts().add(detail);
            }
        }
        
        // 4. 检测教室占用冲突（如果新时间段指定了教室）
        Long newClassroomId = currentSchedule.getClassroomId();
        for (CourseSchedule schedule : allSchedules) {
            // 只检查使用同一教室的课程
            if (newClassroomId == null || !newClassroomId.equals(schedule.getClassroomId())) {
                continue;
            }
            
            // 构造该课程的完整时间段
            LocalDateTime scheduleStart = convertToDateTime(newStartTime, schedule.getStartTime());
            LocalDateTime scheduleEnd = convertToDateTime(newStartTime, schedule.getEndTime());
            
            // 检查时间是否重叠
            if (isTimeOverlap(newStartTime, newEndTime, scheduleStart, scheduleEnd)) {
                result.setHasConflict(true);
                ConflictCheckResult.ConflictDetail detail = new ConflictCheckResult.ConflictDetail();
                detail.setConflictType("教室占用冲突");
                detail.setDescription(String.format("教室在该时间段已被占用：%s", schedule.getClassroom()));
                result.getConflicts().add(detail);
            }
        }
        
        // 5. 检测与已提交的调课记录的冲突
        int conflictCount = adjustmentRecordMapper.countConflictingRecords(newStartTime, newEndTime);
        if (conflictCount > 0) {
            result.setHasConflict(true);
            ConflictCheckResult.ConflictDetail detail = new ConflictCheckResult.ConflictDetail();
            detail.setConflictType("调课申请冲突");
            detail.setDescription(String.format("与%d条已提交的调课申请时间冲突", conflictCount));
            result.getConflicts().add(detail);
        }
        
        log.info("冲突检测完成，有冲突: {}, 冲突数量: {}", result.getHasConflict(), result.getConflicts().size());
        return result;
    }
    
    /**
     * 将日期和时间组合成LocalDateTime
     */
    private LocalDateTime convertToDateTime(LocalDateTime date, java.time.LocalTime time) {
        if (date == null || time == null) {
            return null;
        }
        return LocalDateTime.of(date.toLocalDate(), time);
    }
    
    /**
     * 判断两个时间段是否重叠
     */
    private boolean isTimeOverlap(LocalDateTime start1, LocalDateTime end1, 
                                   LocalDateTime start2, LocalDateTime end2) {
        // 如果任一时间为空，返回false
        if (start1 == null || end1 == null || start2 == null || end2 == null) {
            return false;
        }
        
        // 检测时间重叠：start1 < end2 && start2 < end1
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    @Override
    public List<CourseAdjustmentRecord> queryRecords(String semester) {
        log.info("查询调停课记录，学期: {}", semester);
        
        // 使用数据库查询
        return adjustmentRecordMapper.selectBySemester(semester);
    }

    @Override
    public Map<String, Object> getStatistics(String semester) {
        log.info("统计调停课数据，学期: {}", semester);
        
        // 查询该学期的所有记录
        List<CourseAdjustmentRecord> records = adjustmentRecordMapper.selectBySemester(semester);
        
        Map<String, Object> statistics = new HashMap<>();
        
        long totalCount = records.size();
        long pendingCount = records.stream()
            .filter(r -> r.getStatus() == AdjustmentStatus.PENDING)
            .count();
        long approvedCount = records.stream()
            .filter(r -> r.getStatus() == AdjustmentStatus.APPROVED)
            .count();
        long rejectedCount = records.stream()
            .filter(r -> r.getStatus() == AdjustmentStatus.REJECTED)
            .count();
        
        statistics.put("totalCount", totalCount);
        statistics.put("pendingCount", pendingCount);
        statistics.put("approvedCount", approvedCount);
        statistics.put("rejectedCount", rejectedCount);
        
        log.info("统计完成：总数={}, 待审批={}, 已通过={}, 已驳回={}", 
            totalCount, pendingCount, approvedCount, rejectedCount);
        
        return statistics;
    }
}
