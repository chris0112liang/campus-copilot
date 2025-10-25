package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.dorm.dto.BlacklistDTO;
import com.smartcampus.dorm.service.DormVisitorBlacklistService;
import com.smartcampus.dorm.vo.DormVisitorBlacklistVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
 * 访客黑名单Controller
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 访客黑名单管理接口，提供CRUD、状态管理、黑名单检查等功能
 */
@Slf4j
@RestController
@RequestMapping("/api/dorm/blacklist")
@RequiredArgsConstructor
@Tag(name = "访客黑名单管理", description = "访客黑名单的增删改查、启用禁用、黑名单检查等功能")
public class DormVisitorBlacklistController {

    private final DormVisitorBlacklistService blacklistService;

    /**
     * 添加访客到黑名单
     */
    @Operation(summary = "添加黑名单", description = "将访客添加到黑名单，需提供身份证号、姓名、拉黑原因等信息")
    @RequirePermission("dorm:blacklist:create")
    @PostMapping
    public ApiResult<Long> add(@RequestBody BlacklistDTO dto) {
        log.info("添加访客到黑名单: {}", dto);
        Long id = blacklistService.add(dto);
        return ApiResult.success(id);
    }

    /**
     * 移除黑名单（逻辑删除）
     */
    @Operation(summary = "移除黑名单", description = "从黑名单中移除访客（逻辑删除）")
    @RequirePermission("dorm:blacklist:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(
            @Parameter(description = "黑名单ID", required = true)
            @PathVariable Long id) {
        log.info("移除黑名单，ID: {}", id);
        blacklistService.delete(id);
        return ApiResult.success();
    }

    /**
     * 更新黑名单信息
     */
    @Operation(summary = "更新黑名单", description = "更新黑名单信息，如拉黑原因、到期日期等")
    @RequirePermission("dorm:blacklist:update")
    @PutMapping
    public ApiResult<Void> update(@RequestBody BlacklistDTO dto) {
        log.info("更新黑名单信息: {}", dto);
        blacklistService.update(dto);
        return ApiResult.success();
    }

    /**
     * 查询黑名单详情
     */
    @Operation(summary = "查询黑名单详情", description = "根据黑名单ID查询详细信息")
    @RequirePermission("dorm:blacklist:query")
    @GetMapping("/{id}")
    public ApiResult<DormVisitorBlacklistVO> getDetail(
            @Parameter(description = "黑名单ID", required = true)
            @PathVariable Long id) {
        log.info("查询黑名单详情，ID: {}", id);
        DormVisitorBlacklistVO vo = blacklistService.getDetail(id);
        return ApiResult.success(vo);
    }

    /**
     * 分页查询黑名单列表
     */
    @Operation(summary = "分页查询黑名单列表", description = "支持按访客姓名、身份证号、黑名单状态筛选")
    @RequirePermission("dorm:blacklist:query")
    @GetMapping
    public ApiResult<Page<DormVisitorBlacklistVO>> page(
            @Parameter(description = "当前页码", example = "1")
            @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "访客姓名（可选，支持模糊查询）")
            @RequestParam(required = false) String visitorName,
            @Parameter(description = "身份证号（可选，精确查询）")
            @RequestParam(required = false) String idCard,
            @Parameter(description = "黑名单状态（可选）：1-启用，2-禁用")
            @RequestParam(required = false) Integer blacklistStatus) {
        log.info("分页查询黑名单列表: current={}, size={}, visitorName={}, idCard={}, status={}",
                 current, size, visitorName, idCard, blacklistStatus);
        Page<DormVisitorBlacklistVO> page = blacklistService.page(current, size, visitorName, idCard, blacklistStatus);
        return ApiResult.success(page);
    }

    /**
     * 启用黑名单
     */
    @Operation(summary = "启用黑名单", description = "启用指定的黑名单记录")
    @RequirePermission("dorm:blacklist:update")
    @PutMapping("/{id}/enable")
    public ApiResult<Void> enable(
            @Parameter(description = "黑名单ID", required = true)
            @PathVariable Long id) {
        log.info("启用黑名单，ID: {}", id);
        blacklistService.enable(id);
        return ApiResult.success();
    }

    /**
     * 禁用黑名单
     */
    @Operation(summary = "禁用黑名单", description = "禁用指定的黑名单记录")
    @RequirePermission("dorm:blacklist:update")
    @PutMapping("/{id}/disable")
    public ApiResult<Void> disable(
            @Parameter(description = "黑名单ID", required = true)
            @PathVariable Long id) {
        log.info("禁用黑名单，ID: {}", id);
        blacklistService.disable(id);
        return ApiResult.success();
    }

    /**
     * 检查访客是否在黑名单中
     */
    @Operation(summary = "检查黑名单", description = "检查访客是否在黑名单中（按身份证号或手机号）")
    @RequirePermission("dorm:blacklist:query")
    @GetMapping("/check")
    public ApiResult<Boolean> check(
            @Parameter(description = "身份证号（可选）")
            @RequestParam(required = false) String idCard,
            @Parameter(description = "手机号（可选）")
            @RequestParam(required = false) String phone) {
        log.info("检查访客是否在黑名单中: idCard={}, phone={}", idCard, phone);
        boolean inBlacklist = blacklistService.isInBlacklist(idCard, phone);
        return ApiResult.success(inBlacklist);
    }
}
