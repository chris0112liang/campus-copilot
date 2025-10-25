package com.smartcampus.edu.controller;

import com.smartcampus.common.core.annotation.OperationLog;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.edu.dto.CourseScheduleDTO;
import com.smartcampus.edu.entity.CourseSchedule;
import com.smartcampus.edu.service.CourseScheduleService;
import com.smartcampus.edu.service.ScheduleConflictChecker;
import com.smartcampus.edu.service.SchedulingStrategyService;
import com.smartcampus.edu.vo.CourseScheduleVO;
import com.smartcampus.edu.vo.ScheduleConflictVO;
import com.smartcampus.edu.vo.ScheduleRecommendationVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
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
import java.util.stream.Collectors;

/**
 * 排课管理Controller
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供排课管理相关接口（创建、更新、删除、冲突检测、智能推荐）
 */
@Tag(name = "排课管理", description = "排课管理相关接口")
@RestController
@RequestMapping("/api/edu/schedule-management")
@RequiredArgsConstructor
public class ScheduleManagementController {

    private final CourseScheduleService courseScheduleService;
    private final ScheduleConflictChecker conflictChecker;
    private final SchedulingStrategyService strategyService;

    /**
     * 根据课程ID查询排课信息
     *
     * @param courseId 课程ID
     * @return 排课列表
     */
    @GetMapping("/course/{courseId}")
    @Operation(summary = "查询课程排课", description = "根据课程ID查询该课程的所有排课安排")
    @RequirePermission("edu:schedule:query")
    public ApiResult<List<CourseScheduleVO>> getByCourseId(
            @Parameter(description = "课程ID", required = true) @PathVariable Long courseId) {
        List<CourseScheduleVO> schedules = courseScheduleService.getByCourseId(courseId);
        return ApiResult.success(schedules);
    }

    /**
     * 创建排课
     *
     * @param dto 排课信息
     * @return 创建结果
     */
    @PostMapping
    @Operation(summary = "创建排课", description = "手动创建课程排课安排（会自动进行冲突检测）")
    @RequirePermission("edu:schedule:create")
    @OperationLog(module = "排课管理", type = "INSERT", description = "创建排课")
    public ApiResult<Void> createSchedule(@Valid @RequestBody CourseScheduleDTO dto) {
        CourseSchedule schedule = new CourseSchedule();
        BeanUtils.copyProperties(dto, schedule);

        // 冲突检测
        conflictChecker.checkAndThrow(schedule);

        // 保存排课
        courseScheduleService.addCourseSchedule(schedule);
        return ApiResult.success();
    }

    /**
     * 更新排课
     *
     * @param id  排课ID
     * @param dto 排课信息
     * @return 更新结果
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新排课", description = "修改排课安排（会自动进行冲突检测）")
    @RequirePermission("edu:schedule:update")
    @OperationLog(module = "排课管理", type = "UPDATE", description = "更新排课")
    public ApiResult<Void> updateSchedule(
            @Parameter(description = "排课ID", required = true) @PathVariable Long id,
            @Valid @RequestBody CourseScheduleDTO dto) {
        CourseSchedule schedule = new CourseSchedule();
        BeanUtils.copyProperties(dto, schedule);
        schedule.setId(id);

        // 冲突检测
        conflictChecker.checkAndThrow(schedule);

        // 更新排课
        courseScheduleService.updateCourseSchedule(schedule);
        return ApiResult.success();
    }

    /**
     * 删除排课
     *
     * @param id 排课ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除排课", description = "删除课程排课安排")
    @RequirePermission("edu:schedule:delete")
    @OperationLog(module = "排课管理", type = "DELETE", description = "删除排课")
    public ApiResult<Void> deleteSchedule(
            @Parameter(description = "排课ID", required = true) @PathVariable Long id) {
        courseScheduleService.deleteCourseSchedule(id);
        return ApiResult.success();
    }

    /**
     * 批量删除排课
     *
     * @param ids 排课ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batch")
    @Operation(summary = "批量删除排课", description = "批量删除课程排课安排")
    @RequirePermission("edu:schedule:delete")
    @OperationLog(module = "排课管理", type = "DELETE", description = "批量删除排课")
    public ApiResult<Void> batchDeleteSchedules(
            @Parameter(description = "排课ID列表", required = true) @RequestBody List<Long> ids) {
        for (Long id : ids) {
            courseScheduleService.deleteCourseSchedule(id);
        }
        return ApiResult.success();
    }

    /**
     * 冲突检测
     *
     * @param dto 待检测的排课信息
     * @return 冲突检测结果
     */
    @PostMapping("/check-conflict")
    @Operation(summary = "冲突检测", description = "检测排课是否存在冲突（教室冲突、教师冲突、学生冲突等）")
    @RequirePermission("edu:schedule:query")
    public ApiResult<ScheduleConflictVO> checkConflict(@Valid @RequestBody CourseScheduleDTO dto) {
        CourseSchedule schedule = new CourseSchedule();
        BeanUtils.copyProperties(dto, schedule);

        ScheduleConflictChecker.ConflictResult result = conflictChecker.checkAllConflicts(schedule);

        ScheduleConflictVO vo = new ScheduleConflictVO(
                result.hasConflict(),
                result.getConflictMessages()
        );

        return ApiResult.success(vo);
    }

    /**
     * 智能推荐排课方案
     *
     * @param courseId 课程ID
     * @param semester 学期
     * @return 推荐方案列表（最多5个）
     */
    @GetMapping("/recommend")
    @Operation(summary = "智能推荐排课", description = "根据课程信息智能推荐合适的排课方案")
    @RequirePermission("edu:schedule:manage")
    public ApiResult<List<ScheduleRecommendationVO>> recommendSchedules(
            @Parameter(description = "课程ID", required = true) @RequestParam Long courseId,
            @Parameter(description = "学期（如：2025-1）", required = true) @RequestParam String semester) {

        List<SchedulingStrategyService.ScheduleRecommendation> recommendations =
                strategyService.recommendSchedules(courseId, semester);

        List<ScheduleRecommendationVO> voList = recommendations.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return ApiResult.success(voList);
    }

    /**
     * 自动排课（选择最优方案）
     *
     * @param courseId 课程ID
     * @param semester 学期
     * @return 自动生成的排课安排
     */
    @PostMapping("/auto-schedule")
    @Operation(summary = "自动排课", description = "根据智能算法自动生成最优排课方案并保存")
    @RequirePermission("edu:schedule:manage")
    @OperationLog(module = "排课管理", type = "INSERT", description = "自动排课")
    public ApiResult<CourseScheduleVO> autoSchedule(
            @Parameter(description = "课程ID", required = true) @RequestParam Long courseId,
            @Parameter(description = "学期（如：2025-1）", required = true) @RequestParam String semester) {

        // 生成最优排课方案
        CourseSchedule schedule = strategyService.autoSchedule(courseId, semester);

        // 保存排课
        courseScheduleService.addCourseSchedule(schedule);

        // 转换为VO返回
        CourseScheduleVO vo = new CourseScheduleVO();
        BeanUtils.copyProperties(schedule, vo);

        return ApiResult.success(vo);
    }

    /**
     * 批量自动排课
     *
     * @param courseIds 课程ID列表
     * @param semester  学期
     * @return 批量排课结果
     */
    @PostMapping("/auto-schedule/batch")
    @Operation(summary = "批量自动排课", description = "为多个课程批量生成并保存最优排课方案")
    @RequirePermission("edu:schedule:manage")
    @OperationLog(module = "排课管理", type = "INSERT", description = "批量自动排课")
    public ApiResult<BatchScheduleResultVO> batchAutoSchedule(
            @Parameter(description = "课程ID列表", required = true) @RequestBody List<Long> courseIds,
            @Parameter(description = "学期（如：2025-1）", required = true) @RequestParam String semester) {

        int successCount = 0;
        int failCount = 0;
        StringBuilder failedCourses = new StringBuilder();

        for (Long courseId : courseIds) {
            try {
                CourseSchedule schedule = strategyService.autoSchedule(courseId, semester);
                courseScheduleService.addCourseSchedule(schedule);
                successCount++;
            } catch (Exception e) {
                failCount++;
                failedCourses.append("课程ID:").append(courseId).append("(").append(e.getMessage()).append("); ");
            }
        }

        BatchScheduleResultVO result = new BatchScheduleResultVO();
        result.setTotalCount(courseIds.size());
        result.setSuccessCount(successCount);
        result.setFailCount(failCount);
        result.setFailedCourses(failedCourses.toString());

        return ApiResult.success(result);
    }

    /**
     * 转换为VO对象
     */
    private ScheduleRecommendationVO convertToVO(SchedulingStrategyService.ScheduleRecommendation recommendation) {
        ScheduleRecommendationVO vo = new ScheduleRecommendationVO();
        vo.setClassroom(ScheduleRecommendationVO.ClassroomInfo.fromEntity(recommendation.getClassroom()));
        vo.setWeekDay(recommendation.getWeekDay());
        vo.setStartWeek(recommendation.getStartWeek());
        vo.setEndWeek(recommendation.getEndWeek());
        vo.setStartTime(recommendation.getStartTime());
        vo.setEndTime(recommendation.getEndTime());
        vo.setScore(recommendation.getScore());
        vo.setReason(recommendation.getReason());
        return vo;
    }

    /**
     * 批量排课结果VO
     */
    public static class BatchScheduleResultVO {
        private Integer totalCount;
        private Integer successCount;
        private Integer failCount;
        private String failedCourses;

        public Integer getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(Integer totalCount) {
            this.totalCount = totalCount;
        }

        public Integer getSuccessCount() {
            return successCount;
        }

        public void setSuccessCount(Integer successCount) {
            this.successCount = successCount;
        }

        public Integer getFailCount() {
            return failCount;
        }

        public void setFailCount(Integer failCount) {
            this.failCount = failCount;
        }

        public String getFailedCourses() {
            return failedCourses;
        }

        public void setFailedCourses(String failedCourses) {
            this.failedCourses = failedCourses;
        }
    }
}
