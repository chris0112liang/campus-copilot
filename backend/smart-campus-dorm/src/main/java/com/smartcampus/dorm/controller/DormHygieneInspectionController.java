package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.dorm.dto.HygieneInspectionDTO;
import com.smartcampus.dorm.dto.RectificationUpdateDTO;
import com.smartcampus.dorm.entity.DormHygieneInspection;
import com.smartcampus.dorm.service.DormHygieneInspectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.format.annotation.DateTimeFormat;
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

import java.time.LocalDate;
import java.util.List;

/**
 * 宿舍卫生检查控制器
 *
 * @author BaSui
 * @date 2025-10-17
 */
@RestController
@RequestMapping("/api/dorm/hygiene")
@RequiredArgsConstructor
@Tag(name = "宿舍卫生检查管理", description = "宿舍卫生检查相关接口")
public class DormHygieneInspectionController {

    private final DormHygieneInspectionService hygieneInspectionService;

    @PostMapping
    @PreAuthorize("hasAuthority('dorm:hygiene:create')")
    @Operation(summary = "创建卫生检查记录")
    public ApiResult<Boolean> createInspection(@RequestBody HygieneInspectionDTO dto) {
        DormHygieneInspection inspection = new DormHygieneInspection();
        BeanUtils.copyProperties(dto, inspection);
        boolean result = hygieneInspectionService.createInspection(inspection);
        return ApiResult.success(result);
    }

    @PutMapping("/{id}/rectification")
    @PreAuthorize("hasAuthority('dorm:hygiene:update')")
    @Operation(summary = "更新整改状态")
    public ApiResult<Boolean> updateRectificationStatus(
            @PathVariable Long id,
            @RequestBody RectificationUpdateDTO dto) {
        boolean result = hygieneInspectionService.updateRectificationStatus(id, dto.getStatus(), dto.getNote());
        return ApiResult.success(result);
    }

    @GetMapping("/room/{roomId}")
    @PreAuthorize("hasAuthority('dorm:hygiene:query')")
    @Operation(summary = "查询房间卫生检查记录")
    public ApiResult<List<DormHygieneInspection>> getRoomInspections(@PathVariable Long roomId) {
        List<DormHygieneInspection> result = hygieneInspectionService.getRoomInspections(roomId);
        return ApiResult.success(result);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAuthority('dorm:hygiene:query')")
    @Operation(summary = "查询待整改记录")
    public ApiResult<Page<DormHygieneInspection>> getPendingRectifications(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<DormHygieneInspection> page = new Page<>(current, size);
        Page<DormHygieneInspection> result = hygieneInspectionService.getPendingRectifications(page);
        return ApiResult.success(result);
    }

    @GetMapping("/date-range")
    @PreAuthorize("hasAuthority('dorm:hygiene:query')")
    @Operation(summary = "查询日期范围内的检查记录")
    public ApiResult<List<DormHygieneInspection>> getInspectionsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<DormHygieneInspection> result = hygieneInspectionService.getInspectionsByDateRange(startDate, endDate);
        return ApiResult.success(result);
    }

    @GetMapping("/room/{roomId}/average-score")
    @PreAuthorize("hasAuthority('dorm:hygiene:query')")
    @Operation(summary = "计算房间平均分数")
    public ApiResult<Double> calculateAverageScore(
            @PathVariable Long roomId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        double result = hygieneInspectionService.calculateAverageScore(roomId, startDate, endDate);
        return ApiResult.success(result);
    }

    @GetMapping("/ranking")
    @PreAuthorize("hasAuthority('dorm:hygiene:query')")
    @Operation(summary = "获取卫生排名")
    public ApiResult<List<Object>> getHygieneRanking(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<Object> result = hygieneInspectionService.getHygieneRanking(startDate, endDate, limit);
        return ApiResult.success(result);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('dorm:hygiene:delete')")
    @Operation(summary = "删除检查记录")
    public ApiResult<Boolean> deleteInspection(@PathVariable Long id) {
        boolean result = hygieneInspectionService.deleteInspection(id);
        return ApiResult.success(result);
    }
}
