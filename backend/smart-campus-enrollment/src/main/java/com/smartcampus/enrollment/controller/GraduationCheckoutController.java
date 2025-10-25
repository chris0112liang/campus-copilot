package com.smartcampus.enrollment.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.enrollment.service.GraduationCheckoutService;
import com.smartcampus.enrollment.vo.ClearanceVO;
import com.smartcampus.enrollment.vo.GraduationCertificateVO;
import com.smartcampus.enrollment.vo.GraduationCheckoutVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * 离校管理Controller
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Tag(name = "离校管理", description = "离校申请、部门清退、毕业证发放")
@RestController
@RequestMapping("/api/enrollment/checkout")
@RequiredArgsConstructor
public class GraduationCheckoutController {

    private final GraduationCheckoutService graduationCheckoutService;

    @Operation(summary = "申请离校", description = "学生申请离校手续办理")
    @PostMapping("/apply")
    @PreAuthorize("hasAuthority('enrollment:checkout:apply')")
    public ApiResult<Long> applyCheckout(
            @Parameter(description = "学生ID") @RequestParam Long studentId) {
        Long checkoutId = graduationCheckoutService.applyCheckout(studentId);
        return ApiResult.success(checkoutId);
    }

    @Operation(summary = "获取待清退列表", description = "部门查看待清退学生列表")
    @GetMapping("/clearance-list")
    @PreAuthorize("hasAuthority('enrollment:checkout:clearance')")
    public ApiResult<List<ClearanceVO>> getClearanceList(
            @Parameter(description = "部门代码（可选）") @RequestParam(required = false) String deptCode,
            @Parameter(description = "状态（可选）0-待清退 1-已清退 2-不通过") @RequestParam(required = false) Integer status) {
        List<ClearanceVO> list = graduationCheckoutService.getClearanceList(deptCode, status);
        return ApiResult.success(list);
    }

    @Operation(summary = "部门确认清退", description = "部门工作人员确认学生清退")
    @PostMapping("/clearance/{dept}")
    @PreAuthorize("hasAuthority('enrollment:checkout:clearance')")
    public ApiResult<Void> confirmClearance(
            @Parameter(description = "部门代码") @PathVariable("dept") String deptCode,
            @Parameter(description = "离校申请ID") @RequestParam Long checkoutId,
            @Parameter(description = "是否通过") @RequestParam Boolean passed,
            @Parameter(description = "原因/备注") @RequestParam(required = false) String reason) {
        graduationCheckoutService.confirmClearance(checkoutId, deptCode, passed, reason);
        return ApiResult.success();
    }

    @Operation(summary = "发放毕业证", description = "所有部门清退完成后发放毕业证")
    @PostMapping("/issue-certificate")
    @PreAuthorize("hasAuthority('enrollment:checkout:certificate')")
    public ApiResult<GraduationCertificateVO> issueCertificate(
            @Parameter(description = "学生ID") @RequestParam Long studentId) {
        GraduationCertificateVO certificate = graduationCheckoutService.issueCertificate(studentId);
        return ApiResult.success(certificate);
    }

    @Operation(summary = "查询毕业证", description = "查询学生毕业证信息")
    @GetMapping("/certificate/{studentId}")
    @PreAuthorize("hasAuthority('enrollment:checkout:certificate')")
    public ApiResult<GraduationCertificateVO> getCertificate(
            @Parameter(description = "学生ID") @PathVariable Long studentId) {
        GraduationCertificateVO certificate = graduationCheckoutService.getCertificate(studentId);
        return ApiResult.success(certificate);
    }

    @Operation(summary = "查询离校申请详情", description = "查询离校申请的详细信息和清退进度")
    @GetMapping("/detail/{checkoutId}")
    @PreAuthorize("hasAuthority('enrollment:checkout:query')")
    public ApiResult<GraduationCheckoutVO> getCheckoutDetail(
            @Parameter(description = "离校申请ID") @PathVariable Long checkoutId) {
        GraduationCheckoutVO detail = graduationCheckoutService.getCheckoutDetail(checkoutId);
        return ApiResult.success(detail);
    }
}
