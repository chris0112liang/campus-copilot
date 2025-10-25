package com.smartcampus.enrollment.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.enrollment.dto.FreshmanSubmitDTO;
import com.smartcampus.enrollment.dto.GreenChannelApplicationDTO;
import com.smartcampus.enrollment.service.EnrollmentApplicationService;
import com.smartcampus.enrollment.vo.CheckinProgressVO;
import com.smartcampus.enrollment.vo.DormOptionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 迎新申请Controller
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Tag(name = "迎新申请管理", description = "新生在线迎新、照片上传、宿舍预选、绿色通道申请、报到进度查询")
@RestController
@RequestMapping("/api/enrollment/application")
@RequiredArgsConstructor
public class EnrollmentApplicationController {

    private final EnrollmentApplicationService enrollmentApplicationService;

    @Operation(summary = "提交新生信息", description = "新生在线提交个人信息（在线迎新）")
    @PostMapping("/submit")
    @PreAuthorize("hasAuthority('enrollment:application:submit')")
    public ApiResult<Long> submitFreshmanInfo(@Valid @RequestBody FreshmanSubmitDTO dto) {
        Long freshmanId = enrollmentApplicationService.submitFreshmanInfo(dto);
        return ApiResult.success(freshmanId);
    }

    @Operation(summary = "上传照片", description = "新生上传个人照片")
    @PostMapping("/upload-photo")
    @PreAuthorize("hasAuthority('enrollment:application:upload')")
    public ApiResult<String> uploadPhoto(
            @Parameter(description = "新生ID") @RequestParam Long freshmanId,
            @Parameter(description = "照片文件") @RequestPart("photo") MultipartFile photo) {
        String photoUrl = enrollmentApplicationService.uploadPhoto(freshmanId, photo);
        return ApiResult.success(photoUrl);
    }

    @Operation(summary = "获取可选宿舍列表", description = "根据新生性别获取可选宿舍列表")
    @GetMapping("/dorm-options")
    @PreAuthorize("hasAuthority('enrollment:application:dorm')")
    public ApiResult<List<DormOptionVO>> getDormOptions(
            @Parameter(description = "新生ID") @RequestParam Long freshmanId) {
        List<DormOptionVO> options = enrollmentApplicationService.getDormOptions(freshmanId);
        return ApiResult.success(options);
    }

    @Operation(summary = "预选宿舍", description = "新生预选宿舍床位")
    @PostMapping("/select-dorm")
    @PreAuthorize("hasAuthority('enrollment:application:dorm')")
    public ApiResult<Void> selectDorm(
            @Parameter(description = "新生ID") @RequestParam Long freshmanId,
            @Parameter(description = "宿舍房间ID") @RequestParam Long dormId) {
        enrollmentApplicationService.selectDorm(freshmanId, dormId);
        return ApiResult.success();
    }

    @Operation(summary = "申请绿色通道", description = "困难学生申请绿色通道缓缴学费")
    @PostMapping("/green-channel")
    @PreAuthorize("hasAuthority('enrollment:application:green-channel')")
    public ApiResult<Long> applyGreenChannel(@Valid @RequestBody GreenChannelApplicationDTO dto) {
        Long applicationId = enrollmentApplicationService.applyGreenChannel(dto);
        return ApiResult.success(applicationId);
    }

    @Operation(summary = "查询报到进度", description = "查询新生报到进度（7个步骤）")
    @GetMapping("/checkin-progress")
    @PreAuthorize("hasAuthority('enrollment:application:progress')")
    public ApiResult<CheckinProgressVO> getCheckinProgress(
            @Parameter(description = "新生ID") @RequestParam Long freshmanId) {
        CheckinProgressVO progress = enrollmentApplicationService.getCheckinProgress(freshmanId);
        return ApiResult.success(progress);
    }
}
