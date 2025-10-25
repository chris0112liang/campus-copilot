package com.smartcampus.club.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.club.dto.ClubApprovalDTO;
import com.smartcampus.club.dto.ClubCreateDTO;
import com.smartcampus.club.dto.ClubUpdateDTO;
import com.smartcampus.club.entity.Club;
import com.smartcampus.club.service.ClubService;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 社团管理控制器
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团注册管理API（申请/审批/年审/信息维护）
 */
@RestController
@RequestMapping("/api/clubs")
@RequiredArgsConstructor
@Tag(name = "社团管理", description = "社团注册、审批、年审、信息维护等相关接口")
public class ClubController {

    private final ClubService clubService;

    @PostMapping
    @PreAuthorize("hasAuthority('club:create')")
    @Operation(summary = "创建社团申请", description = "学生申请创建社团")
    public ApiResult<Boolean> createClub(@Valid @RequestBody ClubCreateDTO dto) {
        Club club = new Club();
        BeanUtils.copyProperties(dto, club);
        boolean result = clubService.createClub(club);
        return ApiResult.success(result);
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('club:approve')")
    @Operation(summary = "审批社团", description = "管理员审批社团申请")
    public ApiResult<Boolean> approveClub(
            @Parameter(description = "社团ID") @PathVariable Long id,
            @Valid @RequestBody ClubApprovalDTO dto) {
        boolean result = clubService.approveClub(id, dto.getApproved(), dto.getRejectReason());
        return ApiResult.success(result);
    }

    @PutMapping("/{id}/annual-review")
    @PreAuthorize("hasAuthority('club:review')")
    @Operation(summary = "社团年审", description = "管理员对社团进行年度审核")
    public ApiResult<Boolean> annualReview(
            @Parameter(description = "社团ID") @PathVariable Long id,
            @Valid @RequestBody ClubApprovalDTO dto) {
        boolean result = clubService.annualReview(id, dto.getApproved(), dto.getRejectReason());
        return ApiResult.success(result);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('club:update')")
    @Operation(summary = "更新社团信息", description = "社长更新社团基本信息")
    public ApiResult<Boolean> updateClub(
            @Parameter(description = "社团ID") @PathVariable Long id,
            @Valid @RequestBody ClubUpdateDTO dto) {
        Club updateData = new Club();
        BeanUtils.copyProperties(dto, updateData);
        boolean result = clubService.updateClub(id, updateData);
        return ApiResult.success(result);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('club:delete')")
    @Operation(summary = "注销社团", description = "管理员注销社团")
    public ApiResult<Boolean> deactivateClub(
            @Parameter(description = "社团ID") @PathVariable Long id,
            @Parameter(description = "注销原因") @RequestParam(required = false) String reason) {
        boolean result = clubService.deactivateClub(id, reason);
        return ApiResult.success(result);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('club:query')")
    @Operation(summary = "查询社团列表", description = "分页查询社团列表，支持按级别、类型、状态筛选")
    public ApiResult<Page<Club>> listClubs(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "社团级别") @RequestParam(required = false) Integer clubLevel,
            @Parameter(description = "社团类型") @RequestParam(required = false) Integer clubType,
            @Parameter(description = "社团状态") @RequestParam(required = false) Integer status) {
        Page<Club> page = new Page<>(current, size);
        Page<Club> result = clubService.listClubs(page, clubLevel, clubType, status);
        return ApiResult.success(result);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('club:query')")
    @Operation(summary = "查询社团详情", description = "根据社团ID查询社团详细信息")
    public ApiResult<Club> getClubById(
            @Parameter(description = "社团ID") @PathVariable Long id) {
        Club club = clubService.getClubById(id);
        return ApiResult.success(club);
    }
}
