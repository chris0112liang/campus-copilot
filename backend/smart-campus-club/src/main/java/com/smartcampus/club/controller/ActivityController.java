package com.smartcampus.club.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.club.dto.ActivityApprovalDTO;
import com.smartcampus.club.dto.ActivityCreateDTO;
import com.smartcampus.club.dto.ActivityUpdateDTO;
import com.smartcampus.club.entity.Activity;
import com.smartcampus.club.service.ActivityService;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 活动管理控制器
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 活动发布管理API（创建/审批/取消/信息维护）
 */
@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
@Tag(name = "活动管理", description = "活动发布、审批、取消、信息维护等相关接口")
public class ActivityController {

    private final ActivityService activityService;

    @PostMapping
    @PreAuthorize("hasAuthority('activity:create')")
    @Operation(summary = "创建活动", description = "社团创建活动")
    public ApiResult<Boolean> createActivity(@Valid @RequestBody ActivityCreateDTO dto) {
        Activity activity = new Activity();
        BeanUtils.copyProperties(dto, activity);
        boolean result = activityService.createActivity(activity);
        return ApiResult.success(result);
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('activity:approve')")
    @Operation(summary = "审批活动", description = "管理员审批活动")
    public ApiResult<Boolean> approveActivity(
            @Parameter(description = "活动ID") @PathVariable Long id,
            @Valid @RequestBody ActivityApprovalDTO dto) {
        boolean result = activityService.approveActivity(id, dto.getApproved(), dto.getRejectReason());
        return ApiResult.success(result);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('activity:update')")
    @Operation(summary = "更新活动信息", description = "社团更新活动基本信息")
    public ApiResult<Boolean> updateActivity(
            @Parameter(description = "活动ID") @PathVariable Long id,
            @Valid @RequestBody ActivityUpdateDTO dto) {
        Activity updateData = new Activity();
        BeanUtils.copyProperties(dto, updateData);
        boolean result = activityService.updateActivity(id, updateData);
        return ApiResult.success(result);
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('activity:cancel')")
    @Operation(summary = "取消活动", description = "社团取消活动")
    public ApiResult<Boolean> cancelActivity(
            @Parameter(description = "活动ID") @PathVariable Long id,
            @Parameter(description = "取消原因") @RequestParam(required = false) String reason) {
        boolean result = activityService.cancelActivity(id, reason);
        return ApiResult.success(result);
    }

    @PutMapping("/{id}/end")
    @PreAuthorize("hasAuthority('activity:end')")
    @Operation(summary = "结束活动", description = "社团结束活动")
    public ApiResult<Boolean> endActivity(
            @Parameter(description = "活动ID") @PathVariable Long id) {
        boolean result = activityService.endActivity(id);
        return ApiResult.success(result);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('activity:query')")
    @Operation(summary = "查询活动列表", description = "分页查询活动列表，支持按社团、类型、状态筛选")
    public ApiResult<Page<Activity>> listActivities(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "社团ID") @RequestParam(required = false) Long clubId,
            @Parameter(description = "活动类型") @RequestParam(required = false) Integer activityType,
            @Parameter(description = "活动状态") @RequestParam(required = false) Integer status) {
        Page<Activity> page = new Page<>(current, size);
        Page<Activity> result = activityService.listActivities(page, clubId, activityType, status);
        return ApiResult.success(result);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('activity:query')")
    @Operation(summary = "查询活动详情", description = "根据活动ID查询活动详细信息")
    public ApiResult<Activity> getActivityById(
            @Parameter(description = "活动ID") @PathVariable Long id) {
        Activity activity = activityService.getActivityById(id);
        return ApiResult.success(activity);
    }

    @GetMapping("/club/{clubId}")
    @PreAuthorize("hasAuthority('activity:query')")
    @Operation(summary = "按社团查询活动列表", description = "查询指定社团的活动列表")
    public ApiResult<Page<Activity>> listActivitiesByClub(
            @Parameter(description = "社团ID") @PathVariable Long clubId,
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size) {
        Page<Activity> page = new Page<>(current, size);
        Page<Activity> result = activityService.listActivities(page, clubId, null, null);
        return ApiResult.success(result);
    }

    @GetMapping("/type/{type}")
    @PreAuthorize("hasAuthority('activity:query')")
    @Operation(summary = "按类型查询活动列表", description = "查询指定类型的活动列表")
    public ApiResult<Page<Activity>> listActivitiesByType(
            @Parameter(description = "活动类型") @PathVariable Integer type,
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size) {
        Page<Activity> page = new Page<>(current, size);
        Page<Activity> result = activityService.listActivities(page, null, type, null);
        return ApiResult.success(result);
    }

    @GetMapping("/popular")
    @PreAuthorize("hasAuthority('activity:query')")
    @Operation(summary = "查询热门活动", description = "查询当前报名中的热门活动")
    public ApiResult<Page<Activity>> listPopularActivities(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size) {
        Page<Activity> page = new Page<>(current, size);
        // 查询报名中的活动（状态=1）
        Page<Activity> result = activityService.listActivities(page, null, null, 1);
        return ApiResult.success(result);
    }
}
