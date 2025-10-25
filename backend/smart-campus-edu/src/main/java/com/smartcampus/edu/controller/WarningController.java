package com.smartcampus.edu.controller;

import com.smartcampus.common.model.dto.response.ApiResult;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.edu.entity.StudentWarning;
import com.smartcampus.edu.entity.WarningHandle;
import com.smartcampus.edu.service.WarningService;
import com.smartcampus.edu.vo.WarningStatisticsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 学业预警Controller
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供预警查询、处理等接口
 */
@Tag(name = "学业预警管理")
@RestController
@RequestMapping("/api/warnings")
@RequiredArgsConstructor
public class WarningController {

    private final WarningService warningService;

    @GetMapping("/my")
    @Operation(summary = "查询我的预警", description = "查询当前登录学生的预警列表")
    @RequirePermission("edu:warning:query")
    public ApiResult<List<StudentWarning>> getMyWarnings() {
        Long userId = getCurrentUserId();
        List<StudentWarning> warnings = warningService.getStudentWarnings(userId);
        return ApiResult.success(warnings);
    }

    @GetMapping("/my/unhandled")
    @Operation(summary = "查询我的未处理预警", description = "查询当前登录学生未处理的预警")
    @RequirePermission("edu:warning:query")
    public ApiResult<List<StudentWarning>> getMyUnhandledWarnings() {
        Long userId = getCurrentUserId();
        List<StudentWarning> warnings = warningService.getUnhandledWarnings(userId);
        return ApiResult.success(warnings);
    }

    @GetMapping("/student/{studentId}")
    @Operation(summary = "查询学生预警", description = "教务端查询指定学生的预警列表")
    @RequirePermission("edu:warning:query")
    public ApiResult<List<StudentWarning>> getStudentWarnings(
            @Parameter(description = "学生ID", required = true)
            @PathVariable Long studentId) {
        List<StudentWarning> warnings = warningService.getStudentWarnings(studentId);
        return ApiResult.success(warnings);
    }

    @PostMapping("/detect/{studentId}")
    @Operation(summary = "手动触发预警检测", description = "教务端手动检测指定学生的预警")
    @RequirePermission("edu:warning:trigger")
    public ApiResult<List<StudentWarning>> detectStudentWarnings(
            @Parameter(description = "学生ID", required = true)
            @PathVariable Long studentId) {
        List<StudentWarning> warnings = warningService.detectStudentWarnings(studentId);
        return ApiResult.success(warnings);
    }

    @PostMapping("/detect/all")
    @Operation(summary = "触发全局预警检测", description = "教务端触发全局预警检测（所有学生）")
    @RequirePermission("edu:warning:trigger")
    public ApiResult<Void> detectAllWarnings() {
        warningService.detectAllWarnings();
        return ApiResult.success();
    }

    @PostMapping("/{warningId}/handle")
    @Operation(summary = "处理预警", description = "辅导员处理预警记录")
    @RequirePermission("edu:warning:eliminate")
    public ApiResult<WarningHandle> handleWarning(
            @Parameter(description = "预警ID", required = true)
            @PathVariable Long warningId,
            @RequestBody WarningHandle handle) {
        WarningHandle result = warningService.handleWarning(warningId, handle);
        return ApiResult.success(result);
    }

    @PostMapping("/{warningId}/resolve")
    @Operation(summary = "解除预警", description = "将预警标记为已解除")
    @RequirePermission("edu:warning:eliminate")
    public ApiResult<Void> resolveWarning(
            @Parameter(description = "预警ID", required = true)
            @PathVariable Long warningId) {
        warningService.resolveWarning(warningId);
        return ApiResult.success();
    }

    @GetMapping("/statistics")
    @Operation(summary = "查询预警统计", description = "教务端查询预警统计数据")
    @RequirePermission("edu:warning:query")
    public ApiResult<WarningStatisticsVO> getStatistics() {
        WarningStatisticsVO stats = warningService.getWarningStatistics();
        return ApiResult.success(stats);
    }

    @GetMapping("/count")
    @Operation(summary = "查询预警数量", description = "按条件统计预警数量")
    @RequirePermission("edu:warning:query")
    public ApiResult<Long> countWarnings(
            @Parameter(description = "预警类型（1-学分，2-GPA，3-挂科，4-考勤，5-毕业）")
            @RequestParam(required = false) Integer warningType,
            @Parameter(description = "预警等级（1-黄色，2-橙色，3-红色）")
            @RequestParam(required = false) Integer warningLevel,
            @Parameter(description = "处理状态（0-待处理，1-处理中，2-已处理，3-已解除）")
            @RequestParam(required = false) Integer status) {
        Long count = warningService.countWarnings(warningType, warningLevel, status);
        return ApiResult.success(count);
    }

    /**
     * 获取当前登录用户ID
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("用户未登录");
        }
        return Long.parseLong(authentication.getName());
    }
}
