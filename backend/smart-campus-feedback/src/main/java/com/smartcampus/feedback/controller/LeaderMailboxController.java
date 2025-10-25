package com.smartcampus.feedback.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.feedback.dto.LeaderMailboxSubmitDTO;
import com.smartcampus.feedback.entity.LeaderMailbox;
import com.smartcampus.feedback.service.LeaderMailboxService;
import com.smartcampus.feedback.vo.LeaderMailboxVO;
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
 * 领导信箱Controller
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Tag(name = "领导信箱管理")
@RestController
@RequestMapping("/api/feedback/leader-mailbox")
@RequiredArgsConstructor
public class LeaderMailboxController {

    private final LeaderMailboxService leaderMailboxService;

    @Operation(summary = "提交领导信箱（公开接口，无需登录）")
    @PostMapping("/submit")
    public ApiResult<Map<String, String>> submit(
            @RequestBody LeaderMailboxSubmitDTO dto,
            HttpServletRequest request) {
        String ipAddress = getClientIp(request);
        String queryCode = leaderMailboxService.submit(dto, ipAddress);
        
        Map<String, String> result = new HashMap<>();
        result.put("queryCode", queryCode);
        result.put("message", "提交成功，请妥善保存查询码");
        
        return ApiResult.success(result);
    }

    @Operation(summary = "根据查询码查询进度（公开接口，无需登录）")
    @GetMapping("/query/{queryCode}")
    public ApiResult<LeaderMailboxVO> queryByCode(
            @Parameter(description = "查询码") @PathVariable String queryCode) {
        LeaderMailboxVO vo = leaderMailboxService.queryByCode(queryCode);
        return ApiResult.success(vo);
    }

    @Operation(summary = "分页查询（管理员）")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('feedback:mailbox:query')")
    public ApiResult<Page<LeaderMailboxVO>> page(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "状态") @RequestParam(required = false) String status,
            @Parameter(description = "类别") @RequestParam(required = false) String category) {
        Page<LeaderMailbox> page = new Page<>(current, size);
        Page<LeaderMailboxVO> result = leaderMailboxService.page(page, status, category);
        return ApiResult.success(result);
    }

    @Operation(summary = "分配处理（管理员）")
    @PostMapping("/assign/{id}")
    @PreAuthorize("hasAuthority('feedback:mailbox:assign')")
    public ApiResult<Void> assign(
            @Parameter(description = "领导信箱ID") @PathVariable Long id,
            @Parameter(description = "部门ID") @RequestParam Long deptId,
            @Parameter(description = "处理人ID") @RequestParam Long userId) {
        leaderMailboxService.assign(id, deptId, userId);
        return ApiResult.success();
    }

    @Operation(summary = "回复（管理员）")
    @PostMapping("/reply/{id}")
    @PreAuthorize("hasAuthority('feedback:mailbox:reply')")
    public ApiResult<Void> reply(
            @Parameter(description = "领导信箱ID") @PathVariable Long id,
            @Parameter(description = "回复内容") @RequestParam String replyContent,
            @Parameter(description = "操作人ID") @RequestParam Long operatorId) {
        leaderMailboxService.reply(id, replyContent, operatorId);
        return ApiResult.success();
    }

    @Operation(summary = "满意度评价（公开接口，凭查询码）")
    @PostMapping("/rate/{queryCode}")
    public ApiResult<Void> rate(
            @Parameter(description = "查询码") @PathVariable String queryCode,
            @Parameter(description = "评分（1-5分）") @RequestParam Integer score) {
        leaderMailboxService.rate(queryCode, score);
        return ApiResult.success();
    }

    @Operation(summary = "关闭（管理员）")
    @PostMapping("/close/{id}")
    @PreAuthorize("hasAuthority('feedback:mailbox:close')")
    public ApiResult<Void> close(
            @Parameter(description = "领导信箱ID") @PathVariable Long id,
            @Parameter(description = "操作人ID") @RequestParam Long operatorId) {
        leaderMailboxService.close(id, operatorId);
        return ApiResult.success();
    }

    @Operation(summary = "统计数量（管理员）")
    @GetMapping("/count")
    @PreAuthorize("hasAuthority('feedback:mailbox:count')")
    public ApiResult<Map<String, Long>> count(
            @Parameter(description = "状态") @RequestParam(required = false) String status) {
        Long count = leaderMailboxService.countByStatus(status);
        
        Map<String, Long> result = new HashMap<>();
        result.put("count", count);
        
        return ApiResult.success(result);
    }

    @Operation(summary = "获取平均评分（管理员）")
    @GetMapping("/avg-rating")
    @PreAuthorize("hasAuthority('feedback:mailbox:count')")
    public ApiResult<Map<String, Double>> getAvgRating(
            @Parameter(description = "类别") @RequestParam(required = false) String category) {
        Double avgRating = leaderMailboxService.getAvgRating(category);
        
        Map<String, Double> result = new HashMap<>();
        result.put("avgRating", avgRating);
        
        return ApiResult.success(result);
    }

    @Operation(summary = "获取超时列表（管理员）")
    @GetMapping("/timeout-list")
    @PreAuthorize("hasAuthority('feedback:mailbox:query')")
    public ApiResult<Page<LeaderMailboxVO>> getTimeoutList(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "超时小时数") @RequestParam(defaultValue = "48") Integer hours) {
        Page<LeaderMailbox> page = new Page<>(current, size);
        Page<LeaderMailboxVO> result = leaderMailboxService.getTimeoutList(page, hours);
        return ApiResult.success(result);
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
