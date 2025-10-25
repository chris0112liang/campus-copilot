package com.smartcampus.finance.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.finance.dto.RefundApprovalDTO;
import com.smartcampus.finance.dto.RefundRequestDTO;
import com.smartcampus.finance.entity.Refund;
import com.smartcampus.finance.service.RefundService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDate;
import java.util.List;

/**
 * 退费管理Controller
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Tag(name = "退费管理", description = "退费申请、审批、执行、查询")
@RestController
@RequestMapping("/api/finance/refunds")
@RequiredArgsConstructor
public class RefundController {

    private final RefundService refundService;

    @Operation(summary = "申请退费", description = "学生或管理员申请退费")
    @PostMapping("/apply")
    @PreAuthorize("hasAuthority('finance:refund:apply')")
    public ApiResult<Refund> applyRefund(@Valid @RequestBody RefundRequestDTO request) {
        Refund refund = refundService.applyRefund(request);
        return ApiResult.success(refund);
    }

    @Operation(summary = "审批退费", description = "财务主管审批退费申请")
    @PostMapping("/approve")
    @PreAuthorize("hasAuthority('finance:refund:approve')")
    public ApiResult<Boolean> approveRefund(@Valid @RequestBody RefundApprovalDTO approval) {
        boolean result = refundService.approveRefund(approval);
        return ApiResult.success(result);
    }

    @Operation(summary = "执行退费", description = "财务出纳执行退费操作")
    @PostMapping("/execute/{refundId}")
    @PreAuthorize("hasAuthority('finance:refund:execute')")
    public ApiResult<Boolean> executeRefund(
            @Parameter(description = "退费单ID") @PathVariable Long refundId,
            @Parameter(description = "执行人ID") @RequestParam Long executorId,
            @Parameter(description = "执行人姓名") @RequestParam String executorName) {
        boolean result = refundService.executeRefund(refundId, executorId, executorName);
        return ApiResult.success(result);
    }

    @Operation(summary = "查询退费列表", description = "分页查询退费记录")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('finance:refund:query')")
    public ApiResult<Page<Refund>> getRefundPage(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "学生ID") @RequestParam(required = false) Long studentId,
            @Parameter(description = "退费状态") @RequestParam(required = false) Integer refundStatus,
            @Parameter(description = "开始日期") @RequestParam(required = false) 
                @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate) {
        Page<Refund> page = refundService.getRefundPage(current, size, studentId, refundStatus, startDate);
        return ApiResult.success(page);
    }

    @Operation(summary = "查询退费详情", description = "根据ID查询退费详情")
    @GetMapping("/{refundId}")
    @PreAuthorize("hasAuthority('finance:refund:query')")
    public ApiResult<Refund> getRefundById(
            @Parameter(description = "退费单ID") @PathVariable Long refundId) {
        Refund refund = refundService.getRefundById(refundId);
        return ApiResult.success(refund);
    }

    @Operation(summary = "查询学生退费记录", description = "查询指定学生的所有退费记录")
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAuthority('finance:refund:query')")
    public ApiResult<List<Refund>> getRefundsByStudentId(
            @Parameter(description = "学生ID") @PathVariable Long studentId) {
        List<Refund> refunds = refundService.getRefundsByStudentId(studentId);
        return ApiResult.success(refunds);
    }
}
