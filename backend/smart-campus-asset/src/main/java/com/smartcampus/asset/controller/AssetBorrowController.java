package com.smartcampus.asset.controller;

import com.smartcampus.asset.dto.BorrowCreateDTO;
import com.smartcampus.asset.entity.AssetBorrow;
import com.smartcampus.asset.service.AssetBorrowService;
import com.smartcampus.common.model.dto.response.ApiResult;

import java.time.LocalDate;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/asset/borrow")
@RequiredArgsConstructor
@Tag(name = "设备借用管理")
public class AssetBorrowController {
    private final AssetBorrowService borrowService;
    
    @PostMapping
    @Operation(summary = "提交借用申请")
    @PreAuthorize("hasAuthority('asset:borrow:create')")
    public ApiResult<Long> createBorrow(@RequestBody BorrowCreateDTO dto) {
        return ApiResult.success(borrowService.createBorrow(dto));
    }
    
    @PostMapping("/{id}/approve")
    @Operation(summary = "审批借用")
    @PreAuthorize("hasAuthority('asset:borrow:approve')")
    public ApiResult<Void> approveBorrow(@PathVariable Long id, @RequestParam(required=false) String remark) {
        borrowService.approveBorrow(id, remark);
        return ApiResult.success();
    }
    
    @PostMapping("/{id}/reject")
    @Operation(summary = "驳回借用")
    @PreAuthorize("hasAuthority('asset:borrow:reject')")
    public ApiResult<Void> rejectBorrow(@PathVariable Long id, @RequestParam String reason) {
        borrowService.rejectBorrow(id, reason);
        return ApiResult.success();
    }
    
    @PostMapping("/{id}/return")
    @Operation(summary = "归还设备")
    @PreAuthorize("hasAuthority('asset:borrow:return')")
    public ApiResult<Void> returnAsset(@PathVariable Long id) {
        borrowService.returnAsset(id);
        return ApiResult.success();
    }
    
    @PostMapping("/{id}/renew")
    @Operation(summary = "续借申请")
    @PreAuthorize("hasAuthority('asset:borrow:renew')")
    public ApiResult<Void> renewBorrow(@PathVariable Long id, @RequestParam LocalDate newReturnDate) {
        borrowService.renewBorrow(id, newReturnDate);
        return ApiResult.success();
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "查询借用详情")
    @PreAuthorize("hasAuthority('asset:borrow:view')")
    public ApiResult<AssetBorrow> getBorrowDetail(@PathVariable Long id) {
        return ApiResult.success(borrowService.getBorrowDetail(id));
    }
    
    @GetMapping
    @Operation(summary = "查询借用列表")
    @PreAuthorize("hasAuthority('asset:borrow:list')")
    public ApiResult<Void> queryBorrows() {
        return ApiResult.success();
    }
    
    @GetMapping("/overdue")
    @Operation(summary = "逾期借用列表")
    @PreAuthorize("hasAuthority('asset:borrow:overdue')")
    public ApiResult<List<AssetBorrow>> getOverdueRecords() {
        return ApiResult.success(borrowService.getOverdueRecords());
    }
}
