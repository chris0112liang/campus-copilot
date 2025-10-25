package com.smartcampus.feedback.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.feedback.dto.SupervisionReportSubmitDTO;
import com.smartcampus.feedback.entity.SupervisionReport;
import com.smartcampus.feedback.service.SupervisionReportService;
import com.smartcampus.feedback.vo.SupervisionReportVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 纪检举报Controller
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Tag(name = "纪检举报管理")
@RestController
@RequestMapping("/api/feedback/supervision")
@RequiredArgsConstructor
public class SupervisionReportController {

    private final SupervisionReportService supervisionReportService;

    @Operation(summary = "提交纪检举报（公开接口，无需登录，高度敏感）")
    @PostMapping("/submit")
    public ApiResult<Map<String, String>> submit(
            @RequestBody SupervisionReportSubmitDTO dto,
            HttpServletRequest request) {
        String ipAddress = getClientIp(request);
        String queryCode = supervisionReportService.submit(dto, ipAddress);
        
        Map<String, String> result = new HashMap<>();
        result.put("queryCode", queryCode);
        result.put("message", "举报已提交，请妥善保存查询码。我们将严格保密您的信息。");
        
        return ApiResult.success(result);
    }

    @Operation(summary = "根据查询码查询进度（需要纪检权限）")
    @GetMapping("/query/{queryCode}")
    @PreAuthorize("hasAuthority('feedback:supervision:query')")
    public ApiResult<SupervisionReportVO> queryByCode(
            @Parameter(description = "查询码") @PathVariable String queryCode) {
        SupervisionReportVO vo = supervisionReportService.queryByCode(queryCode);
        return ApiResult.success(vo);
    }

    @Operation(summary = "分页查询（纪检部门管理员）")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('feedback:supervision:query')")
    public ApiResult<Page<SupervisionReportVO>> page(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "状态") @RequestParam(required = false) String status,
            @Parameter(description = "类别") @RequestParam(required = false) String category) {
        Page<SupervisionReport> page = new Page<>(current, size);
        Page<SupervisionReportVO> result = supervisionReportService.page(page, status, category);
        return ApiResult.success(result);
    }

    @Operation(summary = "分配调查（纪检部门管理员）")
    @PostMapping("/assign/{id}")
    @PreAuthorize("hasAuthority('feedback:supervision:assign')")
    public ApiResult<Void> assign(
            @Parameter(description = "举报ID") @PathVariable Long id,
            @Parameter(description = "监察人员ID") @RequestParam Long supervisorId) {
        supervisionReportService.assign(id, supervisorId);
        return ApiResult.success();
    }

    @Operation(summary = "关闭（纪检部门管理员）")
    @PostMapping("/close/{id}")
    @PreAuthorize("hasAuthority('feedback:supervision:close')")
    public ApiResult<Void> close(
            @Parameter(description = "举报ID") @PathVariable Long id,
            @Parameter(description = "操作人ID") @RequestParam Long operatorId) {
        supervisionReportService.close(id, operatorId);
        return ApiResult.success();
    }

    @Operation(summary = "统计数量（纪检部门管理员）")
    @GetMapping("/count")
    @PreAuthorize("hasAuthority('feedback:supervision:count')")
    public ApiResult<Map<String, Long>> count(
            @Parameter(description = "状态") @RequestParam(required = false) String status,
            @Parameter(description = "类别") @RequestParam(required = false) String category) {
        Long count = supervisionReportService.count(status, category);
        
        Map<String, Long> result = new HashMap<>();
        result.put("count", count);
        
        return ApiResult.success(result);
    }

    @Operation(summary = "类别统计（纪检部门管理员）")
    @GetMapping("/category-stats")
    @PreAuthorize("hasAuthority('feedback:supervision:count')")
    public ApiResult<Map<String, Long>> getCategoryStats() {
        Map<String, Long> stats = supervisionReportService.getCategoryStats();
        return ApiResult.success(stats);
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 处理多个IP的情况，取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
