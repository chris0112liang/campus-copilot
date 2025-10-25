package com.smartcampus.club.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.club.dto.CheckInDTO;
import com.smartcampus.club.dto.ManualCheckInDTO;
import com.smartcampus.club.entity.ActivityCheckIn;
import com.smartcampus.club.service.ActivityCheckInService;
import com.smartcampus.common.model.dto.response.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 活动签到管理控制器
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 活动签到管理API（生成二维码/签到/学分发放）
 */
@RestController
@RequestMapping("/api/check-ins")
@RequiredArgsConstructor
@Tag(name = "活动签到管理", description = "活动签到、二维码生成、学分发放等相关接口")
public class ActivityCheckInController {

    private final ActivityCheckInService checkInService;

    @PostMapping("/qrcode")
    @PreAuthorize("hasAuthority('checkin:qrcode')")
    @Operation(summary = "生成签到二维码", description = "社团为活动生成签到二维码")
    public ApiResult<String> generateQRCode(
            @Parameter(description = "活动ID") @RequestParam Long activityId) {
        String qrCode = checkInService.generateQRCode(activityId);
        return ApiResult.success(qrCode);
    }

    @PostMapping("/scan")
    @PreAuthorize("hasAuthority('checkin:scan')")
    @Operation(summary = "扫码签到", description = "学生扫码签到")
    public ApiResult<Boolean> checkInByQRCode(@Valid @RequestBody CheckInDTO dto) {
        boolean result = checkInService.checkInByQRCode(
                dto.getQrCode(), dto.getStudentId(), dto.getStudentName(), dto.getCheckInLocation());
        return ApiResult.success(result);
    }

    @PostMapping("/manual")
    @PreAuthorize("hasAuthority('checkin:manual')")
    @Operation(summary = "手动签到", description = "社团手动为学生签到")
    public ApiResult<Boolean> manualCheckIn(@Valid @RequestBody ManualCheckInDTO dto) {
        boolean result = checkInService.manualCheckIn(
                dto.getActivityId(), dto.getStudentId(), dto.getStudentName());
        return ApiResult.success(result);
    }

    @GetMapping("/activity/{activityId}")
    @PreAuthorize("hasAuthority('checkin:query')")
    @Operation(summary = "查询活动签到记录", description = "查询指定活动的签到记录")
    public ApiResult<Page<ActivityCheckIn>> listCheckInRecords(
            @Parameter(description = "活动ID") @PathVariable Long activityId,
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size) {
        Page<ActivityCheckIn> page = new Page<>(current, size);
        Page<ActivityCheckIn> result = checkInService.listCheckInRecords(page, activityId);
        return ApiResult.success(result);
    }

    @GetMapping("/my")
    @PreAuthorize("hasAuthority('checkin:query')")
    @Operation(summary = "查询我的签到记录", description = "查询学生自己的签到记录")
    public ApiResult<List<ActivityCheckIn>> listMyCheckIns(
            @Parameter(description = "学生ID") @RequestParam Long studentId) {
        List<ActivityCheckIn> result = checkInService.listStudentCheckIns(studentId);
        return ApiResult.success(result);
    }

    @GetMapping("/activity/{activityId}/rate")
    @PreAuthorize("hasAuthority('checkin:query')")
    @Operation(summary = "统计活动签到率", description = "统计活动的签到率")
    public ApiResult<Double> calculateCheckInRate(
            @Parameter(description = "活动ID") @PathVariable Long activityId) {
        double rate = checkInService.calculateCheckInRate(activityId);
        return ApiResult.success(rate);
    }

    @PostMapping("/award-credit")
    @PreAuthorize("hasAuthority('checkin:award')")
    @Operation(summary = "发放学分", description = "为单个签到记录发放第二课堂学分")
    public ApiResult<Boolean> awardCredit(
            @Parameter(description = "签到记录ID") @RequestParam Long checkInId) {
        boolean result = checkInService.awardSecondClassCredit(checkInId);
        return ApiResult.success(result);
    }

    @PostMapping("/batch-award")
    @PreAuthorize("hasAuthority('checkin:award')")
    @Operation(summary = "批量发放学分", description = "为活动的所有签到记录批量发放学分")
    public ApiResult<Integer> batchAwardCredits(
            @Parameter(description = "活动ID") @RequestParam Long activityId) {
        int count = checkInService.batchAwardCredits(activityId);
        return ApiResult.success(count);
    }
}
