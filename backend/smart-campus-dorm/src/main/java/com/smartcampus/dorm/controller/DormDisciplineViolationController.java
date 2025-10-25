package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.dorm.dto.DisciplineViolationDTO;
import com.smartcampus.dorm.dto.ViolationHandleDTO;
import com.smartcampus.dorm.entity.DormDisciplineViolation;
import com.smartcampus.dorm.service.DormDisciplineViolationService;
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

import java.time.LocalDateTime;
import java.util.List;

/**
 * 宿舍违纪记录控制器
 *
 * @author BaSui
 * @date 2025-10-17
 */
@RestController
@RequestMapping("/api/dorm/violations")
@RequiredArgsConstructor
@Tag(name = "宿舍违纪记录管理", description = "宿舍违纪记录相关接口")
public class DormDisciplineViolationController {

    private final DormDisciplineViolationService violationService;

    @PostMapping
    @PreAuthorize("hasAuthority('dorm:violation:create')")
    @Operation(summary = "创建违纪记录")
    public ApiResult<Boolean> createViolation(@RequestBody DisciplineViolationDTO dto) {
        DormDisciplineViolation violation = new DormDisciplineViolation();
        BeanUtils.copyProperties(dto, violation);
        violation.setStatus(0);
        boolean result = violationService.createViolation(violation);
        return ApiResult.success(result);
    }

    @PutMapping("/{id}/handle")
    @PreAuthorize("hasAuthority('dorm:violation:update')")
    @Operation(summary = "处理违纪记录")
    public ApiResult<Boolean> handleViolation(
            @PathVariable Long id,
            @RequestBody ViolationHandleDTO dto) {
        boolean result = violationService.updateHandleStatus(
                id, dto.getStatus(), dto.getHandleNote(), dto.getHandlerId(), dto.getHandlerName());
        return ApiResult.success(result);
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAuthority('dorm:violation:query')")
    @Operation(summary = "查询学生违纪记录")
    public ApiResult<List<DormDisciplineViolation>> getStudentViolations(@PathVariable Long studentId) {
        List<DormDisciplineViolation> result = violationService.getStudentViolations(studentId);
        return ApiResult.success(result);
    }

    @GetMapping("/room/{roomId}")
    @PreAuthorize("hasAuthority('dorm:violation:query')")
    @Operation(summary = "查询房间违纪记录")
    public ApiResult<List<DormDisciplineViolation>> getRoomViolations(@PathVariable Long roomId) {
        List<DormDisciplineViolation> result = violationService.getRoomViolations(roomId);
        return ApiResult.success(result);
    }

    @GetMapping("/type/{type}")
    @PreAuthorize("hasAuthority('dorm:violation:query')")
    @Operation(summary = "按类型查询违纪记录")
    public ApiResult<Page<DormDisciplineViolation>> getViolationsByType(
            @PathVariable Integer type,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<DormDisciplineViolation> page = new Page<>(current, size);
        Page<DormDisciplineViolation> result = violationService.getViolationsByType(page, type);
        return ApiResult.success(result);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAuthority('dorm:violation:query')")
    @Operation(summary = "查询待处理违纪记录")
    public ApiResult<Page<DormDisciplineViolation>> getPendingViolations(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<DormDisciplineViolation> page = new Page<>(current, size);
        Page<DormDisciplineViolation> result = violationService.getPendingViolations(page);
        return ApiResult.success(result);
    }

    @GetMapping("/student/{studentId}/count")
    @PreAuthorize("hasAuthority('dorm:violation:query')")
    @Operation(summary = "统计学生违纪次数")
    public ApiResult<Integer> countStudentViolations(
            @PathVariable Long studentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        int result = violationService.countStudentViolations(studentId, startTime, endTime);
        return ApiResult.success(result);
    }

    @GetMapping("/frequent-violators")
    @PreAuthorize("hasAuthority('dorm:violation:query')")
    @Operation(summary = "查询高频违纪学生")
    public ApiResult<List<Object>> getFrequentViolators(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<Object> result = violationService.getFrequentViolators(startTime, endTime, limit);
        return ApiResult.success(result);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('dorm:violation:delete')")
    @Operation(summary = "删除违纪记录")
    public ApiResult<Boolean> deleteViolation(@PathVariable Long id) {
        boolean result = violationService.deleteViolation(id);
        return ApiResult.success(result);
    }
}
