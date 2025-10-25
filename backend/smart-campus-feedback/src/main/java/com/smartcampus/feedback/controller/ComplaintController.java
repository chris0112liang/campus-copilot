package com.smartcampus.feedback.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.feedback.dto.ComplaintSubmitDTO;
import com.smartcampus.feedback.entity.Complaint;
import com.smartcampus.feedback.service.ComplaintService;
import com.smartcampus.feedback.vo.ComplaintVO;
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
 * 投诉建议Controller
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Tag(name = "投诉建议管理")
@RestController
@RequestMapping("/api/feedback/complaint")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;

    @Operation(summary = "提交投诉/建议（公开接口，无需登录）")
    @PostMapping("/submit")
    public ApiResult<Map<String, String>> submit(
            @RequestBody ComplaintSubmitDTO dto,
            HttpServletRequest request) {
        String ipAddress = getClientIp(request);
        String queryCode = complaintService.submit(dto, ipAddress);
        
        Map<String, String> result = new HashMap<>();
        result.put("queryCode", queryCode);
        result.put("message", "提交成功，请妥善保存查询码");
        
        return ApiResult.success(result);
    }

    @Operation(summary = "根据查询码查询进度（公开接口，无需登录）")
    @GetMapping("/query/{queryCode}")
    public ApiResult<ComplaintVO> queryByCode(
            @Parameter(description = "查询码") @PathVariable String queryCode) {
        ComplaintVO vo = complaintService.queryByCode(queryCode);
        return ApiResult.success(vo);
    }

    @Operation(summary = "分页查询（管理员）")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('feedback:complaint:query')")
    public ApiResult<Page<ComplaintVO>> page(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "类型（投诉/建议）") @RequestParam(required = false) String type,
            @Parameter(description = "状态") @RequestParam(required = false) String status) {
        Page<Complaint> page = new Page<>(current, size);
        Page<ComplaintVO> result = complaintService.page(page, type, status);
        return ApiResult.success(result);
    }

    @Operation(summary = "分配处理（管理员）")
    @PostMapping("/assign/{id}")
    @PreAuthorize("hasAuthority('feedback:complaint:assign')")
    public ApiResult<Void> assign(
            @Parameter(description = "投诉建议ID") @PathVariable Long id,
            @Parameter(description = "部门ID") @RequestParam Long deptId) {
        complaintService.assign(id, deptId);
        return ApiResult.success();
    }

    @Operation(summary = "处理完成（管理员）")
    @PostMapping("/handle/{id}")
    @PreAuthorize("hasAuthority('feedback:complaint:handle')")
    public ApiResult<Void> handle(
            @Parameter(description = "投诉建议ID") @PathVariable Long id,
            @Parameter(description = "处理结果") @RequestParam String handleResult,
            @Parameter(description = "处理人ID") @RequestParam Long operatorId) {
        complaintService.handle(id, handleResult, operatorId);
        return ApiResult.success();
    }

    @Operation(summary = "关闭（管理员）")
    @PostMapping("/close/{id}")
    @PreAuthorize("hasAuthority('feedback:complaint:close')")
    public ApiResult<Void> close(
            @Parameter(description = "投诉建议ID") @PathVariable Long id,
            @Parameter(description = "操作人ID") @RequestParam Long operatorId) {
        complaintService.close(id, operatorId);
        return ApiResult.success();
    }

    @Operation(summary = "统计数量（管理员）")
    @GetMapping("/count")
    @PreAuthorize("hasAuthority('feedback:complaint:count')")
    public ApiResult<Map<String, Long>> count(
            @Parameter(description = "类型（投诉/建议）") @RequestParam(required = false) String type,
            @Parameter(description = "状态") @RequestParam(required = false) String status) {
        Long count = complaintService.count(type, status);
        
        Map<String, Long> result = new HashMap<>();
        result.put("count", count);
        
        return ApiResult.success(result);
    }

    @Operation(summary = "类别统计（管理员）")
    @GetMapping("/category-stats")
    @PreAuthorize("hasAuthority('feedback:complaint:count')")
    public ApiResult<Map<String, Long>> getCategoryStats(
            @Parameter(description = "类型（投诉/建议）") @RequestParam(required = false) String type) {
        Map<String, Long> stats = complaintService.getCategoryStats(type);
        return ApiResult.success(stats);
    }

    @Operation(summary = "趋势分析（管理员）")
    @GetMapping("/trend")
    @PreAuthorize("hasAuthority('feedback:complaint:count')")
    public ApiResult<Map<String, Long>> getTrend(
            @Parameter(description = "类型（投诉/建议）") @RequestParam(required = false) String type,
            @Parameter(description = "天数") @RequestParam(defaultValue = "7") Integer days) {
        Map<String, Long> trend = complaintService.getTrend(type, days);
        return ApiResult.success(trend);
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
