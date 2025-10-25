package com.smartcampus.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.common.persistence.service.OperationLogService;
import com.smartcampus.common.model.vo.OperationLogVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 操作日志控制器
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供操作日志查询接口
 */
@Tag(name = "操作日志管理", description = "系统操作日志查询接口")
@RestController
@RequestMapping("/api/logs/operation")
@RequiredArgsConstructor
public class OperationLogController {

    private final OperationLogService operationLogService;

    /**
     * 分页查询操作日志
     */
    @com.smartcampus.common.core.annotation.OperationLog(module = "操作日志", type = "QUERY", description = "分页查询操作日志")
    @RequirePermission("system:log:query")
    @GetMapping
    @Operation(summary = "分页查询操作日志", description = "支持按模块、操作人、状态筛选")
    public ApiResult<PageResult<OperationLogVO>> pageQuery(
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "操作模块")
            @RequestParam(required = false) String module,
            @Parameter(description = "操作人")
            @RequestParam(required = false) String operator,
            @Parameter(description = "执行状态（SUCCESS/FAIL）")
            @RequestParam(required = false) String status) {
        
        Page<com.smartcampus.common.model.entity.monitor.OperationLog> page = new Page<>(pageNum, pageSize);
        PageResult<OperationLogVO> result = operationLogService.pageQuery(page, module, operator, status);
        return ApiResult.success(result);
    }

    /**
     * 根据ID查询操作日志详情
     */
    @com.smartcampus.common.core.annotation.OperationLog(module = "操作日志", type = "QUERY", description = "查询操作日志详情")
    @RequirePermission("system:log:query")
    @GetMapping("/{id}")
    @Operation(summary = "查询操作日志详情", description = "根据日志ID查询详细信息")
    public ApiResult<com.smartcampus.common.model.entity.monitor.OperationLog> getById(
            @Parameter(description = "日志ID", required = true)
            @PathVariable Long id) {
        
        com.smartcampus.common.model.entity.monitor.OperationLog log = operationLogService.getById(id);
        return ApiResult.success(log);
    }
}
