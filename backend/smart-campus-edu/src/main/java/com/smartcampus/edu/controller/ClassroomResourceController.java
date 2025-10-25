package com.smartcampus.edu.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.edu.dto.ClassroomEquipmentDTO;
import com.smartcampus.edu.entity.Classroom;
import com.smartcampus.edu.entity.ClassroomEquipment;
import com.smartcampus.edu.enums.EquipmentStatus;
import com.smartcampus.edu.enums.EquipmentType;
import com.smartcampus.edu.service.ClassroomResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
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
import java.util.Map;

/**
 * 教室资源管理控制器
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 6: 教室资源管理增强 - REST API
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/edu/classroom-resource")
@RequiredArgsConstructor
@Tag(name = "教室资源管理", description = "教室设备、容量、占用状态管理")
public class ClassroomResourceController {

    private final ClassroomResourceService resourceService;

    // ==================== 设备管理 ====================

    @Operation(summary = "添加教室设备", description = "为教室添加新设备")
    @PostMapping("/equipment/{classroomId}")
    @PreAuthorize("hasAuthority('edu:classroom:manage')")
    public ApiResult<Void> addEquipment(
            @Parameter(description = "教室ID", required = true)
            @PathVariable Long classroomId,
            @Valid @RequestBody ClassroomEquipmentDTO dto) {
        
        log.info("添加教室设备，教室ID: {}, 设备类型: {}", classroomId, dto.getType());
        
        resourceService.addEquipment(classroomId, dto);
        
    return ApiResult.success("设备添加成功", null);
    }

    @Operation(summary = "更新设备状态", description = "更新教室设备状态")
    @PutMapping("/equipment/{equipmentId}/status")
    @PreAuthorize("hasAuthority('edu:classroom:manage')")
    public ApiResult<Void> updateEquipmentStatus(
            @Parameter(description = "设备ID", required = true)
            @PathVariable Long equipmentId,
            @Parameter(description = "设备状态", required = true)
            @RequestParam EquipmentStatus status) {
        
        log.info("更新设备状态，设备ID: {}, 新状态: {}", equipmentId, status);
        
        resourceService.updateEquipmentStatus(equipmentId, status);
        
    return ApiResult.success("设备状态更新成功", null);
    }

    @Operation(summary = "删除设备", description = "移除教室设备")
    @DeleteMapping("/equipment/{equipmentId}")
    @PreAuthorize("hasAuthority('edu:classroom:manage')")
    public ApiResult<Void> removeEquipment(
            @Parameter(description = "设备ID", required = true)
            @PathVariable Long equipmentId) {
        
        log.info("删除设备，设备ID: {}", equipmentId);
        
        resourceService.removeEquipment(equipmentId);
        
    return ApiResult.success("设备删除成功", null);
    }

    @Operation(summary = "查询教室设备", description = "查询指定教室的所有设备")
    @GetMapping("/equipment/classroom/{classroomId}")
    @PreAuthorize("hasAuthority('edu:classroom:view')")
    public ApiResult<List<ClassroomEquipment>> getEquipments(
            @Parameter(description = "教室ID", required = true)
            @PathVariable Long classroomId) {
        
        log.info("查询教室设备，教室ID: {}", classroomId);
        
        List<ClassroomEquipment> equipments = resourceService.getEquipments(classroomId);
        
        return ApiResult.success(equipments);
    }

    @Operation(summary = "设备统计", description = "统计各类设备数量和状态")
    @GetMapping("/equipment/statistics")
    @PreAuthorize("hasAuthority('edu:classroom:view')")
    public ApiResult<Map<String, Object>> getEquipmentStatistics() {
        
        log.info("查询设备统计");
        
        Map<String, Object> statistics = resourceService.getEquipmentStatistics();
        
        return ApiResult.success(statistics);
    }

    // ==================== 容量管理 ====================

    @Operation(summary = "调整教室容量", description = "动态调整教室容量")
    @PutMapping("/capacity/{classroomId}")
    @PreAuthorize("hasAuthority('edu:classroom:manage')")
    public ApiResult<Void> adjustCapacity(
            @Parameter(description = "教室ID", required = true)
            @PathVariable Long classroomId,
            @Parameter(description = "新容量", required = true)
            @RequestParam Integer newCapacity,
            @Parameter(description = "调整原因", required = true)
            @RequestParam String reason) {
        
        log.info("调整教室容量，教室ID: {}, 新容量: {}", classroomId, newCapacity);
        
        resourceService.adjustCapacity(classroomId, newCapacity, reason);
        
    return ApiResult.success("容量调整成功", null);
    }

    @Operation(summary = "容量预警", description = "查询容量不足的教室")
    @GetMapping("/capacity/warning")
    @PreAuthorize("hasAuthority('edu:classroom:view')")
    public ApiResult<List<Classroom>> checkCapacityWarning(
            @Parameter(description = "最小容量要求", required = true)
            @RequestParam Integer minCapacity) {
        
        log.info("检查容量预警，最小容量: {}", minCapacity);
        
        List<Classroom> classrooms = resourceService.checkCapacityWarning(minCapacity);
        
        return ApiResult.success(classrooms);
    }

    @Operation(summary = "容量历史", description = "查询教室容量变更历史")
    @GetMapping("/capacity/history/{classroomId}")
    @PreAuthorize("hasAuthority('edu:classroom:view')")
    public ApiResult<List<Map<String, Object>>> getCapacityHistory(
            @Parameter(description = "教室ID", required = true)
            @PathVariable Long classroomId) {
        
        log.info("查询容量历史，教室ID: {}", classroomId);
        
        List<Map<String, Object>> history = resourceService.getCapacityHistory(classroomId);
        
        return ApiResult.success(history);
    }

    // ==================== 占用状态 ====================

    @Operation(summary = "更新占用状态", description = "更新教室占用状态")
    @PutMapping("/occupancy/{classroomId}")
    @PreAuthorize("hasAuthority('edu:classroom:manage')")
    public ApiResult<Void> updateOccupancy(
            @Parameter(description = "教室ID", required = true)
            @PathVariable Long classroomId,
            @Parameter(description = "开始时间", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @Parameter(description = "结束时间", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @Parameter(description = "是否占用", required = true)
            @RequestParam Boolean occupied) {
        
        log.info("更新占用状态，教室ID: {}, 占用: {}", classroomId, occupied);
        
        resourceService.updateOccupancy(classroomId, startTime, endTime, occupied);
        
    return ApiResult.success("占用状态更新成功", null);
    }

    @Operation(summary = "查询空闲教室", description = "按时段查询空闲教室")
    @GetMapping("/occupancy/available")
    @PreAuthorize("hasAuthority('edu:classroom:view')")
    public ApiResult<List<Classroom>> findAvailableClassrooms(
            @Parameter(description = "开始时间", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @Parameter(description = "结束时间", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        
        log.info("查询空闲教室，时间段: {} - {}", startTime, endTime);
        
        List<Classroom> available = resourceService.findAvailableClassrooms(startTime, endTime);
        
        return ApiResult.success(available);
    }

    @Operation(summary = "自动释放超时预约", description = "释放已过期的教室占用")
    @PostMapping("/occupancy/auto-release")
    @PreAuthorize("hasAuthority('edu:classroom:manage')")
    public ApiResult<Integer> autoReleaseExpiredOccupancy() {
        
        log.info("执行自动释放超时预约");
        
        int releasedCount = resourceService.autoReleaseExpiredOccupancy();
        
    return ApiResult.success("释放了 " + releasedCount + " 个超时预约", releasedCount);
    }

    // ==================== 使用率统计 ====================

    @Operation(summary = "教室使用率统计", description = "按学期统计教室使用率")
    @GetMapping("/utilization")
    @PreAuthorize("hasAuthority('edu:classroom:view')")
    public ApiResult<Map<String, Object>> calculateUtilization(
            @Parameter(description = "学期", required = true, example = "2024-2025-1")
            @RequestParam String semester) {
        
        log.info("统计使用率，学期: {}", semester);
        
        Map<String, Object> utilization = resourceService.calculateUtilization(semester);
        
        return ApiResult.success(utilization);
    }

    @Operation(summary = "峰值时段分析", description = "分析教室使用高峰时段")
    @GetMapping("/peak-hours")
    @PreAuthorize("hasAuthority('edu:classroom:view')")
    public ApiResult<List<Map<String, Object>>> analyzePeakHours(
            @Parameter(description = "学期", required = true, example = "2024-2025-1")
            @RequestParam String semester) {
        
        log.info("分析峰值时段，学期: {}", semester);
        
        List<Map<String, Object>> peakHours = resourceService.analyzePeakHours(semester);
        
        return ApiResult.success(peakHours);
    }

    @Operation(summary = "设备使用统计", description = "统计各类设备的利用率")
    @GetMapping("/equipment-utilization")
    @PreAuthorize("hasAuthority('edu:classroom:view')")
    public ApiResult<Map<String, Object>> getEquipmentUtilization(
            @Parameter(description = "学期", required = true, example = "2024-2025-1")
            @RequestParam String semester) {
        
        log.info("统计设备使用情况，学期: {}", semester);
        
        Map<String, Object> utilization = resourceService.getEquipmentUtilization(semester);
        
        return ApiResult.success(utilization);
    }

    @Operation(summary = "智能推荐教室", description = "根据要求推荐合适的教室")
    @GetMapping("/recommend")
    @PreAuthorize("hasAuthority('edu:classroom:view')")
    public ApiResult<List<Classroom>> recommendClassrooms(
            @Parameter(description = "要求容量", required = true)
            @RequestParam Integer requiredCapacity,
            @Parameter(description = "要求设备类型列表", required = false)
            @RequestParam(required = false) List<EquipmentType> requiredEquipments) {
        
        log.info("推荐教室，容量要求: {}, 设备要求: {}", requiredCapacity, requiredEquipments);
        
        List<Classroom> recommended = resourceService.recommendClassrooms(requiredCapacity, requiredEquipments);
        
        return ApiResult.success(recommended);
    }
}
