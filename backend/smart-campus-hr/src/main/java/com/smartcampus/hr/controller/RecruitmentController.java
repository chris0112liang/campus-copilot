package com.smartcampus.hr.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.hr.dto.JobApplicationDTO;
import com.smartcampus.hr.dto.JobPostingDTO;
import com.smartcampus.hr.entity.JobApplication;
import com.smartcampus.hr.entity.JobPosting;
import com.smartcampus.hr.service.RecruitmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 招聘控制器
 *
 * @author BaSui
 * @date 2025-10-17
 */
@RestController
@RequestMapping("/api/hr/recruitment")
@RequiredArgsConstructor
@Tag(name = "招聘管理", description = "职位发布、简历筛选、面试安排")
public class RecruitmentController {

    private final RecruitmentService recruitmentService;

    @PostMapping("/jobs")
    @Operation(summary = "发布职位")
    public ApiResult<Long> publishJob(@Valid @RequestBody JobPostingDTO dto) {
        return ApiResult.success(recruitmentService.publishJob(dto));
    }

    @PutMapping("/jobs/{id}/close")
    @Operation(summary = "关闭职位")
    public ApiResult<Void> closeJob(@PathVariable Long id) {
        recruitmentService.closeJob(id);
        return ApiResult.success();
    }

    @GetMapping("/jobs/{id}")
    @Operation(summary = "查询职位详情")
    public ApiResult<JobPosting> getJobById(@PathVariable Long id) {
        return ApiResult.success(recruitmentService.getJobById(id));
    }

    @PostMapping("/applications")
    @Operation(summary = "投递简历")
    public ApiResult<Long> submitApplication(@Valid @RequestBody JobApplicationDTO dto) {
        return ApiResult.success(recruitmentService.submitApplication(dto));
    }

    @PutMapping("/applications/{id}/screen")
    @Operation(summary = "筛选简历")
    public ApiResult<Void> screenApplication(
            @PathVariable Long id,
            @RequestParam boolean passed,
            @RequestParam(required = false) String comments) {
        recruitmentService.screenApplication(id, passed, comments);
        return ApiResult.success();
    }

    @GetMapping("/applications")
    @Operation(summary = "分页查询应聘者")
    public ApiResult<Page<JobApplication>> pageApplications(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long jobPostingId) {
        return ApiResult.success(recruitmentService.pageApplications(pageNum, pageSize, jobPostingId));
    }

    @PostMapping("/applications/{id}/interview")
    @Operation(summary = "安排面试")
    public ApiResult<Long> scheduleInterview(
            @PathVariable Long id,
            @RequestParam Integer interviewType,
            @RequestParam LocalDateTime interviewDate,
            @RequestParam String location,
            @RequestParam String interviewer) {
        return ApiResult.success(recruitmentService.scheduleInterview(
                id, interviewType, interviewDate, location, interviewer));
    }

    @PutMapping("/interviews/{id}/evaluate")
    @Operation(summary = "面试评价")
    public ApiResult<Void> evaluateInterview(
            @PathVariable Long id,
            @RequestParam BigDecimal score,
            @RequestParam String comments,
            @RequestParam boolean passed) {
        recruitmentService.evaluateInterview(id, score, comments, passed);
        return ApiResult.success();
    }

    @PostMapping("/applications/{id}/offer")
    @Operation(summary = "发送Offer")
    public ApiResult<Void> sendOffer(@PathVariable Long id) {
        recruitmentService.sendOffer(id);
        return ApiResult.success();
    }

    @PutMapping("/applications/{id}/confirm-offer")
    @Operation(summary = "Offer确认")
    public ApiResult<Void> confirmOffer(
            @PathVariable Long id,
            @RequestParam boolean accepted) {
        recruitmentService.confirmOffer(id, accepted);
        return ApiResult.success();
    }
}
