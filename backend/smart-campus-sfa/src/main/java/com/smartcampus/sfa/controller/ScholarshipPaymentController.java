package com.smartcampus.sfa.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.sfa.dto.PayScholarshipDTO;
import com.smartcampus.sfa.entity.ScholarshipApplication;
import com.smartcampus.sfa.service.ScholarshipApplicationService;
import com.smartcampus.sfa.vo.ScholarshipStatisticsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 奖学金发放Controller
 *
 * @author BaSui
 * @date 2025-10-17
 */
@RestController
@RequestMapping("/api/sfa/payment")
@RequiredArgsConstructor
@Tag(name = "奖学金发放管理", description = "发放奖学金、查询发放记录、统计分析等操作")
public class ScholarshipPaymentController {

    private final ScholarshipApplicationService applicationService;

    @PutMapping("/pay")
    @PreAuthorize("hasAuthority('sfa:payment:pay')")
    @Operation(summary = "批量发放奖学金", description = "将已批准的申请批量发放奖学金")
    public ApiResult<Void> payScholarships(@Valid @RequestBody PayScholarshipDTO payDTO) {
        applicationService.payScholarships(
                payDTO.getApplicationIds(),
                payDTO.getPayAmount()
        );
        return ApiResult.success("发放成功", null);
    }

    @GetMapping("/paid")
    @PreAuthorize("hasAuthority('sfa:payment:query')")
    @Operation(summary = "查询发放记录", description = "查询已发放的奖学金申请记录")
    public ApiResult<List<ScholarshipApplication>> listPaidApplications(
            @Parameter(description = "奖学金ID") @RequestParam(required = false) Long scholarshipId,
            @Parameter(description = "学年") @RequestParam(required = false) String academicYear,
            @Parameter(description = "学期") @RequestParam(required = false) String semester) {
        List<ScholarshipApplication> applications = applicationService.listPaidApplications(
                scholarshipId, academicYear, semester
        );
        return ApiResult.success(applications);
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('sfa:payment:query')")
    @Operation(summary = "统计奖学金发放情况", description = "统计发放金额、人数、覆盖率等")
    public ApiResult<ScholarshipStatisticsVO> getStatistics(
            @Parameter(description = "奖学金ID") @RequestParam(required = false) Long scholarshipId,
            @Parameter(description = "学年") @RequestParam(required = false) String academicYear,
            @Parameter(description = "学期") @RequestParam(required = false) String semester) {
        ScholarshipStatisticsVO statistics = applicationService.getStatistics(
                scholarshipId, academicYear, semester
        );
        return ApiResult.success(statistics);
    }
}
