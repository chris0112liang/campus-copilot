package com.smartcampus.finance.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.finance.entity.FinanceAuditLog;
import com.smartcampus.finance.service.FinanceAuditLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 财务审计日志Controller
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Tag(name = "财务审计日志", description = "财务操作审计日志查询、统计、完整性验证")
@RestController
@RequestMapping("/api/finance/audit-logs")
@RequiredArgsConstructor
public class FinanceAuditLogController {

    private final FinanceAuditLogService auditLogService;

    @Operation(summary = "查询审计日志", description = "分页查询财务审计日志")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('finance:audit:query')")
    public ApiResult<Page<FinanceAuditLog>> getAuditLogPage(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "操作类型") @RequestParam(required = false) Integer operationType,
            @Parameter(description = "操作人ID") @RequestParam(required = false) Long operatorId,
            @Parameter(description = "开始时间") @RequestParam(required = false)
                @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false)
                @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        Page<FinanceAuditLog> page = auditLogService.getAuditLogPage(
                current, size, operationType, operatorId, startTime, endTime);
        return ApiResult.success(page);
    }

    @Operation(summary = "查询审计日志详情", description = "根据ID查询审计日志详情")
    @GetMapping("/{logId}")
    @PreAuthorize("hasAuthority('finance:audit:query')")
    public ApiResult<FinanceAuditLog> getAuditLogById(
            @Parameter(description = "日志ID") @PathVariable Long logId) {
        FinanceAuditLog log = auditLogService.getAuditLogById(logId);
        return ApiResult.success(log);
    }

    @Operation(summary = "查询业务审计日志", description = "查询指定业务的所有审计日志")
    @GetMapping("/business")
    @PreAuthorize("hasAuthority('finance:audit:query')")
    public ApiResult<List<FinanceAuditLog>> getAuditLogsByBusiness(
            @Parameter(description = "表名") @RequestParam String tableName,
            @Parameter(description = "业务ID") @RequestParam Long businessId) {
        List<FinanceAuditLog> logs = auditLogService.getAuditLogsByBusiness(tableName, businessId);
        return ApiResult.success(logs);
    }

    @Operation(summary = "操作类型统计", description = "统计各操作类型的数量分布")
    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('finance:audit:query')")
    public ApiResult<Map<String, Long>> getOperationTypeStatistics(
            @Parameter(description = "开始时间") @RequestParam(required = false)
                @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false)
                @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        Map<String, Long> stats = auditLogService.getOperationTypeStatistics(startTime, endTime);
        return ApiResult.success(stats);
    }

    @Operation(summary = "验证日志完整性", description = "验证审计日志是否被篡改")
    @GetMapping("/verify/{logId}")
    @PreAuthorize("hasAuthority('finance:audit:verify')")
    public ApiResult<Boolean> verifyLogIntegrity(
            @Parameter(description = "日志ID") @PathVariable Long logId) {
        boolean isValid = auditLogService.verifyLogIntegrity(logId);
        return ApiResult.success(isValid);
    }

    @Operation(summary = "导出审计日志", description = "按条件导出审计日志")
    @GetMapping("/export")
    @PreAuthorize("hasAuthority('finance:audit:export')")
    public ApiResult<List<FinanceAuditLog>> exportAuditLogs(
            @Parameter(description = "操作类型") @RequestParam(required = false) Integer operationType,
            @Parameter(description = "操作人ID") @RequestParam(required = false) Long operatorId,
            @Parameter(description = "开始时间") @RequestParam(required = false)
                @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false)
                @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        List<FinanceAuditLog> logs = auditLogService.exportAuditLogs(
                operationType, operatorId, startTime, endTime);
        return ApiResult.success(logs);
    }
}
