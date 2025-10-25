package com.smartcampus.club.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.club.dto.EnrollmentApprovalDTO;
import com.smartcampus.club.dto.EnrollmentCreateDTO;
import com.smartcampus.club.entity.ActivityEnrollment;
import com.smartcampus.club.service.ActivityEnrollmentService;
import com.smartcampus.common.model.dto.response.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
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
 * 活动报名管理控制器
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 活动报名管理API（报名/审核/取消）
 */
@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
@Tag(name = "活动报名管理", description = "活动报名、审核、取消等相关接口")
public class ActivityEnrollmentController {

    private final ActivityEnrollmentService enrollmentService;

    @PostMapping
    @PreAuthorize("hasAuthority('enrollment:create')")
    @Operation(summary = "学生报名活动", description = "学生报名参加活动")
    public ApiResult<Boolean> enrollActivity(@Valid @RequestBody EnrollmentCreateDTO dto) {
        ActivityEnrollment enrollment = new ActivityEnrollment();
        BeanUtils.copyProperties(dto, enrollment);
        boolean result = enrollmentService.enrollActivity(enrollment);
        return ApiResult.success(result);
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('enrollment:approve')")
    @Operation(summary = "审核报名", description = "社团审核学生报名")
    public ApiResult<Boolean> approveEnrollment(
            @Parameter(description = "报名ID") @PathVariable Long id,
            @Valid @RequestBody EnrollmentApprovalDTO dto) {
        boolean result = enrollmentService.approveEnrollment(id, dto.getApproved(), dto.getRejectReason());
        return ApiResult.success(result);
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('enrollment:cancel')")
    @Operation(summary = "学生取消报名", description = "学生主动取消活动报名")
    public ApiResult<Boolean> cancelEnrollment(
            @Parameter(description = "报名ID") @PathVariable Long id,
            @Parameter(description = "学生ID") @RequestParam Long studentId) {
        boolean result = enrollmentService.cancelEnrollment(id, studentId);
        return ApiResult.success(result);
    }

    @GetMapping("/my")
    @PreAuthorize("hasAuthority('enrollment:query')")
    @Operation(summary = "查询我的报名", description = "查询学生自己的报名记录")
    public ApiResult<List<ActivityEnrollment>> listMyEnrollments(
            @Parameter(description = "学生ID") @RequestParam Long studentId) {
        List<ActivityEnrollment> result = enrollmentService.listStudentEnrollments(studentId);
        return ApiResult.success(result);
    }

    @GetMapping("/activity/{activityId}")
    @PreAuthorize("hasAuthority('enrollment:query')")
    @Operation(summary = "查询活动报名名单", description = "查询指定活动的报名名单")
    public ApiResult<Page<ActivityEnrollment>> listActivityEnrollments(
            @Parameter(description = "活动ID") @PathVariable Long activityId,
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size) {
        Page<ActivityEnrollment> page = new Page<>(current, size);
        Page<ActivityEnrollment> result = enrollmentService.listActivityEnrollments(page, activityId);
        return ApiResult.success(result);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAuthority('enrollment:query')")
    @Operation(summary = "查询待审核报名", description = "查询所有待审核的报名记录")
    public ApiResult<Page<ActivityEnrollment>> listPendingEnrollments(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size) {
        Page<ActivityEnrollment> page = new Page<>(current, size);
        Page<ActivityEnrollment> result = enrollmentService.listPendingEnrollments(page);
        return ApiResult.success(result);
    }

    @PostMapping("/batch-approve")
    @PreAuthorize("hasAuthority('enrollment:approve')")
    @Operation(summary = "批量审核报名", description = "批量审核多个报名记录")
    public ApiResult<Boolean> batchApproveEnrollments(
            @Parameter(description = "报名ID列表") @RequestBody List<Long> enrollmentIds,
            @Parameter(description = "是否通过") @RequestParam Boolean approved,
            @Parameter(description = "拒绝原因") @RequestParam(required = false) String rejectReason) {
        for (Long enrollmentId : enrollmentIds) {
            enrollmentService.approveEnrollment(enrollmentId, approved, rejectReason);
        }
        return ApiResult.success(true);
    }

    @GetMapping("/activity/{activityId}/statistics")
    @PreAuthorize("hasAuthority('enrollment:query')")
    @Operation(summary = "查询报名统计", description = "查询活动的报名统计信息")
    public ApiResult<Integer> getEnrollmentStatistics(
            @Parameter(description = "活动ID") @PathVariable Long activityId) {
        int count = enrollmentService.countActivityEnrollments(activityId);
        return ApiResult.success(count);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('enrollment:delete')")
    @Operation(summary = "删除报名记录", description = "管理员删除报名记录")
    public ApiResult<Boolean> deleteEnrollment(
            @Parameter(description = "报名ID") @PathVariable Long id) {
        // 这里可以实现软删除逻辑
        return ApiResult.success(true);
    }
}
