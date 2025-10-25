package com.smartcampus.sfa.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.sfa.dto.PublicizeDTO;
import com.smartcampus.sfa.dto.ReviewDTO;
import com.smartcampus.sfa.service.ScholarshipApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 奖学金评审Controller
 *
 * @author BaSui
 * @date 2025-10-17
 */
@RestController
@RequestMapping("/api/sfa/review")
@RequiredArgsConstructor
@Tag(name = "奖学金评审管理", description = "初审、复审、公示、批准等操作")
public class ScholarshipReviewController {

    private final ScholarshipApplicationService applicationService;

    @PutMapping("/first")
    @PreAuthorize("hasAuthority('sfa:review:first')")
    @Operation(summary = "初审", description = "对奖学金申请进行初审（通过或驳回）")
    public ApiResult<Void> firstReview(@Valid @RequestBody ReviewDTO reviewDTO) {
        applicationService.firstReview(
                reviewDTO.getApplicationId(),
                reviewDTO.getApproved(),
                reviewDTO.getReviewerId(),
                reviewDTO.getReviewerName(),
                reviewDTO.getComment()
        );
        return ApiResult.success("初审完成", null);
    }

    @PutMapping("/second")
    @PreAuthorize("hasAuthority('sfa:review:second')")
    @Operation(summary = "复审", description = "对奖学金申请进行复审（通过或驳回）")
    public ApiResult<Void> secondReview(@Valid @RequestBody ReviewDTO reviewDTO) {
        applicationService.secondReview(
                reviewDTO.getApplicationId(),
                reviewDTO.getApproved(),
                reviewDTO.getReviewerId(),
                reviewDTO.getReviewerName(),
                reviewDTO.getComment()
        );
        return ApiResult.success("复审完成", null);
    }

    @PutMapping("/publicize")
    @PreAuthorize("hasAuthority('sfa:review:publicize')")
    @Operation(summary = "批量开始公示", description = "将复审通过的申请进行批量公示")
    public ApiResult<Void> startPublicize(@Valid @RequestBody PublicizeDTO publicizeDTO) {
        applicationService.startPublicize(
                publicizeDTO.getApplicationIds(),
                publicizeDTO.getStartTime(),
                publicizeDTO.getEndTime()
        );
        return ApiResult.success("开始公示", null);
    }

    @PutMapping("/approve/{id}")
    @PreAuthorize("hasAuthority('sfa:review:approve')")
    @Operation(summary = "批准申请", description = "公示期结束后批准申请")
    public ApiResult<Void> approveApplication(
            @Parameter(description = "申请ID", required = true) @PathVariable Long id) {
        applicationService.approveApplication(id);
        return ApiResult.success("批准申请", null);
    }
}
