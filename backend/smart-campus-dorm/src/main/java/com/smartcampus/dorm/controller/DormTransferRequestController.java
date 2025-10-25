package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.dorm.dto.ApproveTransferDTO;
import com.smartcampus.dorm.dto.TransferRequestDTO;
import com.smartcampus.dorm.service.DormTransferRequestService;
import com.smartcampus.dorm.vo.DormTransferRequestVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 宿舍调换申请API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍调换申请管理的REST API接口,包括调换申请、审批流程、自动调换执行等
 */
@Tag(name = "宿舍调换管理", description = "宿舍调换申请的提交、审批和执行功能")
@RestController
@RequestMapping("/api/dorm/transfer-requests")
@RequiredArgsConstructor
public class DormTransferRequestController {

    private final DormTransferRequestService transferRequestService;

    @Operation(summary = "提交宿舍调换申请", description = "学生提交宿舍调换申请")
    @RequirePermission("dorm:transfer:create")
    @PostMapping("/submit")
    public ApiResult<Long> submit(@RequestBody TransferRequestDTO dto) {
        Long id = transferRequestService.submit(dto);
        return ApiResult.success(id);
    }

    @Operation(summary = "审批调换申请", description = "审批宿舍调换申请（通过/拒绝），审批通过后自动执行宿舍调换")
    @RequirePermission("dorm:transfer:approve")
    @PostMapping("/approve")
    public ApiResult<Void> approve(@RequestBody ApproveTransferDTO dto) {
        transferRequestService.approve(dto);
        return ApiResult.success();
    }

    @Operation(summary = "取消调换申请", description = "学生取消自己的调换申请（仅待审批状态可取消）")
    @RequirePermission("dorm:transfer:update")
    @PostMapping("/cancel/{requestId}")
    public ApiResult<Void> cancel(
        @Parameter(description = "申请ID", required = true) @PathVariable Long requestId
    ) {
        transferRequestService.cancel(requestId);
        return ApiResult.success();
    }

    @Operation(summary = "删除调换申请", description = "逻辑删除调换申请记录")
    @RequirePermission("dorm:transfer:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(
        @Parameter(description = "申请ID", required = true) @PathVariable Long id
    ) {
        transferRequestService.delete(id);
        return ApiResult.success();
    }

    @Operation(summary = "查询调换申请详情", description = "根据ID查询调换申请详细信息")
    @RequirePermission("dorm:transfer:query")
    @GetMapping("/{id}")
    public ApiResult<DormTransferRequestVO> getDetail(
        @Parameter(description = "申请ID", required = true) @PathVariable Long id
    ) {
        DormTransferRequestVO vo = transferRequestService.getDetail(id);
        return ApiResult.success(vo);
    }

    @Operation(summary = "分页查询调换申请", description = "分页查询调换申请列表，支持按申请学生、申请状态筛选")
    @RequirePermission("dorm:transfer:query")
    @GetMapping("/page")
    public ApiResult<Page<DormTransferRequestVO>> page(
        @Parameter(description = "当前页码", required = true) @RequestParam(defaultValue = "1") Long current,
        @Parameter(description = "每页大小", required = true) @RequestParam(defaultValue = "10") Long size,
        @Parameter(description = "申请学生ID（可选）") @RequestParam(required = false) Long studentId,
        @Parameter(description = "申请状态（可选，0-待审批，1-已通过，2-已拒绝，3-已取消）") @RequestParam(required = false) Integer requestStatus
    ) {
        Page<DormTransferRequestVO> page = transferRequestService.page(current, size, studentId, requestStatus);
        return ApiResult.success(page);
    }
}
