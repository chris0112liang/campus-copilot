package com.smartcampus.card.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.card.dto.AccessAuthDTO;
import com.smartcampus.card.dto.AccessQueryDTO;
import com.smartcampus.card.dto.AccessVerifyDTO;
import com.smartcampus.card.entity.AccessRecord;
import com.smartcampus.card.service.AccessControlService;
import com.smartcampus.card.vo.AccessRecordVO;
import com.smartcampus.card.vo.AccessStatisticsVO;
import com.smartcampus.card.vo.AccessVerifyResultVO;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.util.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 门禁管理控制器
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 提供门禁验证、记录查询、权限管理、实时监控等API接口
 */
@RestController
@RequestMapping("/api/access")
@Tag(name = "门禁管理", description = "门禁验证、记录查询、权限管理等接口")
@RequiredArgsConstructor
public class AccessController {

    private final AccessControlService accessControlService;

    /**
     * 门禁验证（刷卡验证）
     */
    @PostMapping("/verify")
    @Operation(summary = "门禁验证", description = "刷卡验证，返回是否允许通过")
    @PreAuthorize("hasAuthority('card:access:verify')")
    public ApiResult<AccessVerifyResultVO> verify(@Validated @RequestBody AccessVerifyDTO verifyDTO) {
        AccessVerifyResultVO result = accessControlService.verify(verifyDTO);
        return ApiResult.success(result);
    }

    /**
     * 进入记录
     */
    @PostMapping("/in")
    @Operation(summary = "记录进入", description = "记录人员进入")
    @PreAuthorize("hasAuthority('card:access:record')")
    public ApiResult<Long> recordIn(@Validated @RequestBody AccessRecord record) {
        record.setAccessType("IN");
        Long recordId = accessControlService.recordAccess(record);
        return ApiResult.success(recordId);
    }

    /**
     * 离开记录
     */
    @PostMapping("/out")
    @Operation(summary = "记录离开", description = "记录人员离开")
    @PreAuthorize("hasAuthority('card:access:record')")
    public ApiResult<Long> recordOut(@Validated @RequestBody AccessRecord record) {
        record.setAccessType("OUT");
        Long recordId = accessControlService.recordAccess(record);
        return ApiResult.success(recordId);
    }

    /**
     * 门禁记录查询
     */
    @GetMapping("/records")
    @Operation(summary = "查询门禁记录", description = "分页查询门禁进出记录")
    @PreAuthorize("hasAuthority('card:access:list')")
    public ApiResult<Page<AccessRecordVO>> queryRecords(AccessQueryDTO queryDTO) {
        return ApiResult.success(accessControlService.pageAccessRecords(queryDTO));
    }

    /**
     * 实时监控
     */
    @GetMapping("/monitor")
    @Operation(summary = "实时监控", description = "获取实时门禁监控数据")
    @PreAuthorize("hasAuthority('card:access:monitor')")
    public ApiResult<Map<String, Object>> monitor(
            @RequestParam(required = false) Long accessPointId,
            @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> monitorData = accessControlService.getMonitorData(accessPointId, limit);
        return ApiResult.success(monitorData);
    }

    /**
     * 权限设置
     */
    @PutMapping("/permission")
    @Operation(summary = "设置门禁权限", description = "为卡片设置门禁权限")
    @PreAuthorize("hasAuthority('card:access:permission')")
    public ApiResult<Void> setPermission(@Validated @RequestBody AccessAuthDTO authDTO) {
        accessControlService.setPermission(
            authDTO.getCardId(),
            authDTO.getAccessPointIds(),
            authDTO.getValidFrom(),
            authDTO.getValidTo()
        );
        return ApiResult.success();
    }

    /**
     * 批量授权
     */
    @PostMapping("/batch-auth")
    @Operation(summary = "批量授权", description = "批量为多张卡片授权")
    @PreAuthorize("hasAuthority('card:access:batch-auth')")
    public ApiResult<Integer> batchAuth(@Validated @RequestBody List<AccessAuthDTO> authList) {
        int count = accessControlService.batchAuth(authList);
        return ApiResult.success(count);
    }

    /**
     * 黑名单管理
     */
    @PostMapping("/blacklist")
    @Operation(summary = "黑名单管理", description = "添加或移除黑名单")
    @PreAuthorize("hasAuthority('card:access:blacklist')")
    public ApiResult<Void> manageBlacklist(
            @RequestParam Long cardId,
            @RequestParam String action,
            @RequestParam(required = false) String reason) {
        if ("ADD".equals(action)) {
            accessControlService.addToBlacklist(cardId, reason);
        } else if ("REMOVE".equals(action)) {
            accessControlService.removeFromBlacklist(cardId);
        } else {
            return ApiResult.error("无效的操作类型");
        }
        return ApiResult.success();
    }

    /**
     * 白名单管理
     */
    @PostMapping("/whitelist")
    @Operation(summary = "白名单管理", description = "添加或移除白名单")
    @PreAuthorize("hasAuthority('card:access:whitelist')")
    public ApiResult<Void> manageWhitelist(
            @RequestParam String cardNo,
            @RequestParam String action,
            @RequestParam(required = false) String reason) {
        if ("ADD".equals(action)) {
            accessControlService.addToWhitelist(cardNo, reason);
        } else if ("REMOVE".equals(action)) {
            accessControlService.removeFromWhitelist(cardNo);
        } else {
            return ApiResult.error("无效的操作类型");
        }
        return ApiResult.success();
    }

    /**
     * 时间段控制
     */
    @PutMapping("/time-control")
    @Operation(summary = "时间段控制", description = "设置门禁点的开放时间段")
    @PreAuthorize("hasAuthority('card:access:time-control')")
    public ApiResult<Void> setTimeControl(
            @RequestParam Long accessPointId,
            @RequestParam String startTime,
            @RequestParam String endTime,
            @RequestParam(required = false) String weekdays) {
        accessControlService.setTimeControl(accessPointId, startTime, endTime, weekdays);
        return ApiResult.success();
    }

    /**
     * 紧急开门
     */
    @PostMapping("/emergency")
    @Operation(summary = "紧急开门", description = "远程紧急开门")
    @PreAuthorize("hasAuthority('card:access:emergency')")
    public ApiResult<Boolean> emergencyOpen(
            @RequestParam Long accessPointId,
            @RequestParam String reason) {
        // Using the current user ID as the operator ID
        Long operatorId = SecurityUtils.getCurrentUserId();
        if (operatorId == null) {
            operatorId = 1L; // 默认值
        }
        boolean success = accessControlService.emergencyOpen(accessPointId, operatorId, reason);
        return ApiResult.success(success);
    }

    /**
     * 门禁统计
     */
    @GetMapping("/statistics")
    @Operation(summary = "门禁统计", description = "获取门禁使用统计数据")
    @PreAuthorize("hasAuthority('card:access:statistics')")
    public ApiResult<AccessStatisticsVO> statistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Long accessPointId) {
        AccessStatisticsVO statistics = accessControlService.getStatistics(startDate, endDate, accessPointId);
        return ApiResult.success(statistics);
    }

    /**
     * 异常告警
     */
    @GetMapping("/alerts")
    @Operation(summary = "异常告警", description = "获取门禁异常告警列表")
    @PreAuthorize("hasAuthority('card:access:alerts')")
    public ApiResult<List<Map<String, Object>>> getAlerts(
            @RequestParam(defaultValue = "24") Integer hours) {
        List<Map<String, Object>> alerts = accessControlService.getAlerts(hours);
        return ApiResult.success(alerts);
    }

    /**
     * 设备管理
     */
    @GetMapping("/devices")
    @Operation(summary = "设备管理", description = "获取门禁设备列表和状态")
    @PreAuthorize("hasAuthority('card:access:devices')")
    public ApiResult<List<Map<String, Object>>> getDevices(
            @RequestParam(required = false) String status) {
        List<Map<String, Object>> devices = accessControlService.getDevices(status);
        return ApiResult.success(devices);
    }

    /**
     * 在场查询
     */
    @GetMapping("/presence")
    @Operation(summary = "在场查询", description = "查询某区域内的在场人员")
    @PreAuthorize("hasAuthority('card:access:presence')")
    public ApiResult<List<Map<String, Object>>> queryPresence(
            @RequestParam(required = false) Long areaId,
            @RequestParam(required = false) String building) {
        List<Map<String, Object>> presenceList = accessControlService.queryPresence(areaId, building);
        return ApiResult.success(presenceList);
    }
}
