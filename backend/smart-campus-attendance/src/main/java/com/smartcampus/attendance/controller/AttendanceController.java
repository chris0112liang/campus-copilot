package com.smartcampus.attendance.controller;

import com.smartcampus.attendance.dto.AttendanceQueryDTO;
import com.smartcampus.attendance.dto.CheckInDTO;
import com.smartcampus.attendance.service.AttendanceService;
import com.smartcampus.attendance.vo.AttendanceVO;
import com.smartcampus.attendance.vo.AttendanceStatisticsVO;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 考勤管理接口
 *
 * 艹，这个Controller负责处理考勤相关的所有API接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Tag(name = "考勤管理", description = "考勤签到、记录查询、手动录入")
@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    /**
     * 学生签到
     *
     * 艹，学生输入签到码进行签到，验证签到码、判断迟到、记录考勤
     *
     * @param dto 签到信息
     * @return 签到结果
     */
    @Operation(summary = "学生签到", description = "学生输入签到码进行课程签到")
    @RequirePermission("attendance:record:create")
    @PostMapping("/check-in")
    public ApiResult<Void> checkIn(@Valid @RequestBody CheckInDTO dto) {
        attendanceService.checkIn(dto);
        return ApiResult.success();
    }

    /**
     * 分页查询考勤记录（教师端）
     *
     * 艹，教师查看课程的考勤记录，可以按课程、学生、状态、日期范围筛选
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @Operation(summary = "分页查询考勤记录", description = "教师查询考勤记录，支持多条件筛选")
    @RequirePermission("attendance:record:query")
    @GetMapping("/page")
    public ApiResult<PageResult<AttendanceVO>> pageQuery(@Valid AttendanceQueryDTO queryDTO) {
        PageResult<AttendanceVO> result = attendanceService.pageQuery(queryDTO);
        return ApiResult.success(result);
    }

    /**
     * 查询我的考勤记录（学生端）
     *
     * 艹，学生查看自己的考勤记录
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @Operation(summary = "查询我的考勤记录", description = "学生查询自己的考勤记录")
    @RequirePermission("attendance:record:query")
    @GetMapping("/my")
    public ApiResult<PageResult<AttendanceVO>> myAttendance(@Valid AttendanceQueryDTO queryDTO) {
        PageResult<AttendanceVO> result = attendanceService.myAttendance(queryDTO);
        return ApiResult.success(result);
    }

    /**
     * 教师手动录入考勤
     *
     * 艹，教师手动点名录入考勤，比如旷课、补签等
     *
     * @param courseId 课程ID
     * @param studentId 学生ID
     * @param status 考勤状态（PRESENT/LATE/ABSENT/LEAVE）
     * @param attendanceDate 考勤日期
     * @param remark 备注
     * @return 操作结果
     */
    @Operation(summary = "教师手动录入考勤", description = "教师手动点名录入考勤（旷课、补签等）")
    @RequirePermission("attendance:record:create")
    @PostMapping("/manual")
    public ApiResult<Void> manualRecord(
            @Parameter(description = "课程ID") @RequestParam Long courseId,
            @Parameter(description = "学生ID") @RequestParam Long studentId,
            @Parameter(description = "考勤日期") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate attendanceDate,
            @Parameter(description = "考勤状态") @RequestParam String status,
            @Parameter(description = "备注") @RequestParam(required = false) String remark) {
        attendanceService.manualRecord(courseId, studentId, attendanceDate, status, remark);
        return ApiResult.success();
    }

    /**
     * 删除考勤记录
     *
     * 艹，教师删除错误的考勤记录
     *
     * @param id 考勤记录ID
     * @return 操作结果
     */
    @Operation(summary = "删除考勤记录", description = "教师删除错误的考勤记录")
    @RequirePermission("attendance:record:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        attendanceService.removeById(id);
        return ApiResult.success();
    }

    /**
     * 更新考勤记录状态
     *
     * 艹，教师修改考勤记录的状态，比如把旷课改成请假
     *
     * @param id 考勤记录ID
     * @param status 新的考勤状态
     * @param remark 备注
     * @return 操作结果
     */
    @Operation(summary = "更新考勤记录状态", description = "教师修改考勤记录状态（旷课改请假等）")
    @RequirePermission("attendance:record:update")
    @PutMapping("/{id}")
    public ApiResult<Void> updateStatus(
            @PathVariable Long id,
            @Parameter(description = "考勤状态") @RequestParam String status,
            @Parameter(description = "备注") @RequestParam(required = false) String remark) {
        attendanceService.updateAttendanceStatus(id, status, remark);
        return ApiResult.success();
    }

    /**
     * 查询考勤统计
     *
     * 艹，统计学生或课程的考勤数据，包括出勤率、迟到率、旷课率等
     *
     * @param studentId 学生ID（可选）
     * @param courseId 课程ID（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 统计结果
     */
    @Operation(summary = "查询考勤统计", description = "统计考勤数据（出勤率、迟到率、旷课率）")
    @RequirePermission("attendance:record:query")
    @GetMapping("/statistics")
    public ApiResult<AttendanceStatisticsVO> getStatistics(
            @Parameter(description = "学生ID") @RequestParam(required = false) Long studentId,
            @Parameter(description = "课程ID") @RequestParam(required = false) Long courseId,
            @Parameter(description = "开始日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        AttendanceStatisticsVO result = attendanceService.getStatistics(studentId, courseId, startDate, endDate);
        return ApiResult.success(result);
    }
}
