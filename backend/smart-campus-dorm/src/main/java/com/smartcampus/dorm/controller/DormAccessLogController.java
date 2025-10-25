package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.dorm.dto.AccessLogDTO;
import com.smartcampus.dorm.service.DormAccessLogService;
import com.smartcampus.dorm.vo.DormAccessLogVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 宿舍门禁记录API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍门禁记录管理的REST API接口,包括门禁记录查询、统计分析等
 */
@Tag(name = "宿舍门禁管理", description = "宿舍门禁记录的查询、统计和分析功能")
@RestController
@RequestMapping("/api/dorm/access-logs")
@RequiredArgsConstructor
public class DormAccessLogController {

    private final DormAccessLogService accessLogService;

    @Operation(summary = "新增门禁记录", description = "创建新的门禁进出记录")
    @RequirePermission("dorm:access:create")
    @PostMapping
    public ApiResult<Long> add(@RequestBody AccessLogDTO dto) {
        Long id = accessLogService.add(dto);
        return ApiResult.success(id);
    }

    @Operation(summary = "分页查询门禁记录", description = "分页查询门禁记录，支持按用户、楼栋、进出类型、验证结果、时间范围筛选")
    @RequirePermission("dorm:access:query")
    @GetMapping("/page")
    public ApiResult<Page<DormAccessLogVO>> page(
        @Parameter(description = "当前页码", required = true) @RequestParam(defaultValue = "1") Long current,
        @Parameter(description = "每页大小", required = true) @RequestParam(defaultValue = "10") Long size,
        @Parameter(description = "用户ID（可选）") @RequestParam(required = false) Long userId,
        @Parameter(description = "楼栋ID（可选）") @RequestParam(required = false) Long buildingId,
        @Parameter(description = "进出类型（可选，1-进入，2-离开）") @RequestParam(required = false) Integer accessType,
        @Parameter(description = "验证结果（可选，1-成功，2-失败）") @RequestParam(required = false) Integer accessResult,
        @Parameter(description = "开始时间（可选）") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
        @Parameter(description = "结束时间（可选）") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime
    ) {
        Page<DormAccessLogVO> page = accessLogService.page(current, size, userId, buildingId,
            accessType, accessResult, startTime, endTime);
        return ApiResult.success(page);
    }

    @Operation(summary = "查询用户今日进出记录", description = "查询指定用户今日的所有进出记录")
    @RequirePermission("dorm:access:query")
    @GetMapping("/today/{userId}")
    public ApiResult<List<DormAccessLogVO>> getTodayAccessLogs(
        @Parameter(description = "用户ID", required = true) @PathVariable Long userId
    ) {
        List<DormAccessLogVO> logs = accessLogService.getTodayAccessLogs(userId);
        return ApiResult.success(logs);
    }

    @Operation(summary = "统计楼栋今日进出人数", description = "统计指定楼栋今日的进入人数、离开人数和当前在宿舍人数")
    @RequirePermission("dorm:access:query")
    @GetMapping("/count/today/{buildingId}")
    public ApiResult<Map<String, Long>> countTodayAccess(
        @Parameter(description = "楼栋ID", required = true) @PathVariable Long buildingId
    ) {
        Map<String, Long> count = accessLogService.countTodayAccess(buildingId);
        return ApiResult.success(count);
    }
}
