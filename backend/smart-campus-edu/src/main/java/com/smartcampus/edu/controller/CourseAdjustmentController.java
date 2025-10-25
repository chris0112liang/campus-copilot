package com.smartcampus.edu.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.edu.dto.CourseAdjustmentDTO;
import com.smartcampus.edu.dto.CourseSuspensionDTO;
import com.smartcampus.edu.entity.CourseAdjustmentRecord;
import com.smartcampus.edu.service.CourseAdjustmentService;
import com.smartcampus.edu.vo.ConflictCheckResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 调停课管理控制器
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 5: 调停课管理 - REST API
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/edu/course-adjustment")
@RequiredArgsConstructor
@Tag(name = "调停课管理", description = "调课、停课申请与审批")
public class CourseAdjustmentController {

    private final CourseAdjustmentService adjustmentService;

    @Operation(summary = "调课申请", description = "教师发起调课申请")
    @PostMapping("/apply-adjustment")
    @PreAuthorize("hasAuthority('edu:adjustment:apply')")
    public ApiResult<CourseAdjustmentRecord> applyAdjustment(
            @Valid @RequestBody CourseAdjustmentDTO dto) {
        
        log.info("接收调课申请，课程安排ID: {}", dto.getScheduleId());
        
        CourseAdjustmentRecord record = adjustmentService.applyAdjustment(dto);
        
    return ApiResult.success("调课申请提交成功", record);
    }

    @Operation(summary = "停课申请", description = "教师发起停课申请")
    @PostMapping("/apply-suspension")
    @PreAuthorize("hasAuthority('edu:adjustment:apply')")
    public ApiResult<CourseAdjustmentRecord> applySuspension(
            @Valid @RequestBody CourseSuspensionDTO dto) {
        
        log.info("接收停课申请，课程安排ID: {}", dto.getScheduleId());
        
        CourseAdjustmentRecord record = adjustmentService.applySuspension(dto);
        
    return ApiResult.success("停课申请提交成功", record);
    }

    @Operation(summary = "调课审批", description = "教务处审批调课申请")
    @PutMapping("/approve-adjustment/{recordId}")
    @PreAuthorize("hasAuthority('edu:adjustment:approve')")
    public ApiResult<CourseAdjustmentRecord> approveAdjustment(
            @Parameter(description = "记录ID", required = true)
            @PathVariable Long recordId,
            @Parameter(description = "是否通过", required = true)
            @RequestParam Boolean approved,
            @Parameter(description = "审批意见")
            @RequestParam(required = false) String comment) {
        
        log.info("审批调课申请，记录ID: {}, 是否通过: {}", recordId, approved);
        
        CourseAdjustmentRecord record = adjustmentService.approveAdjustment(recordId, approved, comment);
        
    return ApiResult.success(approved ? "调课审批通过" : "调课审批驳回", record);
    }

    @Operation(summary = "停课审批", description = "教务处审批停课申请")
    @PutMapping("/approve-suspension/{recordId}")
    @PreAuthorize("hasAuthority('edu:adjustment:approve')")
    public ApiResult<CourseAdjustmentRecord> approveSuspension(
            @Parameter(description = "记录ID", required = true)
            @PathVariable Long recordId,
            @Parameter(description = "是否通过", required = true)
            @RequestParam Boolean approved,
            @Parameter(description = "审批意见")
            @RequestParam(required = false) String comment) {
        
        log.info("审批停课申请，记录ID: {}, 是否通过: {}", recordId, approved);
        
        CourseAdjustmentRecord record = adjustmentService.approveSuspension(recordId, approved, comment);
        
    return ApiResult.success(approved ? "停课审批通过" : "停课审批驳回", record);
    }

    @Operation(summary = "冲突检测", description = "检测调课时间和教室冲突")
    @GetMapping("/check-conflicts")
    @PreAuthorize("hasAuthority('edu:adjustment:view')")
    public ApiResult<ConflictCheckResult> checkConflicts(
            @Parameter(description = "课程安排ID", required = true)
            @RequestParam Long scheduleId,
            @Parameter(description = "新开始时间", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime newStartTime,
            @Parameter(description = "新结束时间", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime newEndTime) {
        
        log.info("检测调课冲突，课程安排ID: {}", scheduleId);
        
        ConflictCheckResult result = adjustmentService.checkConflicts(scheduleId, newStartTime, newEndTime);
        
        return ApiResult.success(result);
    }

    @Operation(summary = "查询调停课记录", description = "按学期查询调停课记录")
    @GetMapping("/records")
    @PreAuthorize("hasAuthority('edu:adjustment:view')")
    public ApiResult<List<CourseAdjustmentRecord>> queryRecords(
            @Parameter(description = "学期", required = true, example = "2024-2025-1")
            @RequestParam String semester) {
        
        log.info("查询调停课记录，学期: {}", semester);
        
        List<CourseAdjustmentRecord> records = adjustmentService.queryRecords(semester);
        
        return ApiResult.success(records);
    }

    @Operation(summary = "调停课统计", description = "统计调停课频率和原因")
    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('edu:adjustment:view')")
    public ApiResult<Map<String, Object>> getStatistics(
            @Parameter(description = "学期", required = true, example = "2024-2025-1")
            @RequestParam String semester) {
        
        log.info("统计调停课数据，学期: {}", semester);
        
        Map<String, Object> statistics = adjustmentService.getStatistics(semester);
        
        return ApiResult.success(statistics);
    }
}
