package com.smartcampus.edu.controller;

import com.smartcampus.common.model.dto.response.ApiResult;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.edu.entity.CourseSchedule;
import com.smartcampus.edu.service.CourseScheduleService;
import com.smartcampus.edu.vo.CourseScheduleVO;
import com.smartcampus.edu.vo.WeekScheduleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 课表管理控制器
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供课表查询、管理等接口
 */
@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
@Tag(name = "课表管理", description = "课表查询、周课表、课程时间管理等接口")
public class ScheduleController {

    private final CourseScheduleService scheduleService;

    @GetMapping("/my")
    @Operation(summary = "查询我的课表", description = "查询当前登录用户的课表（学生或教师）")
    @RequirePermission("edu:schedule:query")
    public ApiResult<List<CourseScheduleVO>> getMySchedule(
            @Parameter(description = "学期（如：2025-1）", required = true)
            @RequestParam String semester) {
        List<CourseScheduleVO> schedules = scheduleService.getMySchedule(semester);
        return ApiResult.success(schedules);
    }

    @GetMapping("/week")
    @Operation(summary = "查询周课表", description = "查询指定周次的课表（周视图）")
    @RequirePermission("edu:schedule:query")
    public ApiResult<WeekScheduleVO> getWeekSchedule(
            @Parameter(description = "用户ID", required = true)
            @RequestParam Long userId,
            @Parameter(description = "学期（如：2025-1）", required = true)
            @RequestParam String semester,
            @Parameter(description = "周次（如：1表示第1周）", required = true)
            @RequestParam Integer weekNumber,
            @Parameter(description = "用户类型（student/teacher）", required = true)
            @RequestParam String userType) {
        WeekScheduleVO weekSchedule = scheduleService.getWeekSchedule(userId, semester, weekNumber, userType);
        return ApiResult.success(weekSchedule);
    }

    @GetMapping("/student/{studentId}")
    @Operation(summary = "查询学生课表", description = "查询指定学生的课表")
    @RequirePermission("edu:schedule:query")
    public ApiResult<List<CourseScheduleVO>> getStudentSchedule(
            @Parameter(description = "学生ID", required = true)
            @PathVariable Long studentId,
            @Parameter(description = "学期（如：2025-1）", required = true)
            @RequestParam String semester) {
        List<CourseScheduleVO> schedules = scheduleService.getStudentSchedule(studentId, semester);
        return ApiResult.success(schedules);
    }

    @GetMapping("/teacher/{teacherId}")
    @Operation(summary = "查询教师课表", description = "查询指定教师的课表")
    @RequirePermission("edu:schedule:query")
    public ApiResult<List<CourseScheduleVO>> getTeacherSchedule(
            @Parameter(description = "教师ID", required = true)
            @PathVariable Long teacherId,
            @Parameter(description = "学期（如：2025-1）", required = true)
            @RequestParam String semester) {
        List<CourseScheduleVO> schedules = scheduleService.getTeacherSchedule(teacherId, semester);
        return ApiResult.success(schedules);
    }

    @GetMapping("/classroom/{classroomId}")
    @Operation(summary = "查询教室课表", description = "查询指定教室的使用情况")
    @RequirePermission("edu:schedule:query")
    public ApiResult<List<CourseScheduleVO>> getClassroomSchedule(
            @Parameter(description = "教室ID", required = true)
            @PathVariable Long classroomId,
            @Parameter(description = "学期（如：2025-1）", required = true)
            @RequestParam String semester) {
        List<CourseScheduleVO> schedules = scheduleService.getClassroomSchedule(classroomId, semester);
        return ApiResult.success(schedules);
    }

    @GetMapping("/course/{courseId}")
    @Operation(summary = "查询课程时间", description = "查询指定课程的上课时间安排")
    @RequirePermission("edu:schedule:query")
    public ApiResult<List<CourseScheduleVO>> getByCourseId(
            @Parameter(description = "课程ID", required = true)
            @PathVariable Long courseId) {
        List<CourseScheduleVO> schedules = scheduleService.getByCourseId(courseId);
        return ApiResult.success(schedules);
    }

    @PostMapping
    @Operation(summary = "添加课程时间", description = "为课程添加上课时间安排（需要管理员权限）")
    @RequirePermission("edu:schedule:create")
    public ApiResult<String> addCourseSchedule(
            @Parameter(description = "课程时间信息", required = true)
            @RequestBody CourseSchedule schedule) {
        boolean success = scheduleService.addCourseSchedule(schedule);
    return success ? ApiResult.success("添加成功", null) : ApiResult.error("添加失败");
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新课程时间", description = "更新课程的上课时间安排（需要管理员权限）")
    @RequirePermission("edu:schedule:update")
    public ApiResult<String> updateCourseSchedule(
            @Parameter(description = "课程时间ID", required = true)
            @PathVariable Long id,
            @Parameter(description = "课程时间信息", required = true)
            @RequestBody CourseSchedule schedule) {
        schedule.setId(id);
        boolean success = scheduleService.updateCourseSchedule(schedule);
    return success ? ApiResult.success("更新成功", null) : ApiResult.error("更新失败");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除课程时间", description = "删除课程的上课时间安排（需要管理员权限）")
    @RequirePermission("edu:schedule:delete")
    public ApiResult<String> deleteCourseSchedule(
            @Parameter(description = "课程时间ID", required = true)
            @PathVariable Long id) {
        boolean success = scheduleService.deleteCourseSchedule(id);
    return success ? ApiResult.success("删除成功", null) : ApiResult.error("删除失败");
    }

    @PostMapping("/check-conflict")
    @Operation(summary = "检查时间冲突", description = "检查课程时间是否与已有课程冲突")
    @RequirePermission("edu:schedule:query")
    public ApiResult<Boolean> checkTimeConflict(
            @Parameter(description = "课程时间信息", required = true)
            @RequestBody CourseSchedule schedule) {
        boolean hasConflict = scheduleService.checkTimeConflict(schedule);
        return ApiResult.success(hasConflict);
    }
}
