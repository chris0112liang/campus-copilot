package com.smartcampus.edu.controller;

import com.smartcampus.common.model.dto.response.ApiResult;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.edu.service.GraduationAuditService;
import com.smartcampus.edu.service.StudentCreditsService;
import com.smartcampus.edu.vo.CreditProgressVO;
import com.smartcampus.edu.vo.GraduationAuditVO;
import com.smartcampus.edu.vo.StudentCreditsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * 学生学分统计控制器
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供学分查询、学分进度、毕业审核等接口
 */
@RestController
@RequestMapping("/api/credits")
@RequiredArgsConstructor
@Tag(name = "学分管理", description = "学分统计、学分进度、GPA查询、毕业审核等接口")
public class StudentCreditsController {

    private final StudentCreditsService creditsService;
    private final GraduationAuditService auditService;

    @GetMapping("/my")
    @Operation(summary = "查询我的学分统计", description = "查询当前登录学生的学分统计信息")
    @RequirePermission("edu:credits:query")
    public ApiResult<StudentCreditsVO> getMyCredits(
            @Parameter(description = "学期（如：2025-1）", required = true)
            @RequestParam String semester) {
        StudentCreditsVO credits = creditsService.getMyCredits(semester);
        return ApiResult.success(credits);
    }

    @GetMapping("/progress")
    @Operation(summary = "查询学分进度", description = "查询学分完成进度，包含各类学分的完成情况")
    @RequirePermission("edu:credits:query")
    public ApiResult<CreditProgressVO> getCreditProgress(
            @Parameter(description = "学期（如：2025-1）", required = true)
            @RequestParam String semester) {
        CreditProgressVO progress = creditsService.getMyCreditProgress(semester);
        return ApiResult.success(progress);
    }

    @GetMapping("/student/{studentId}")
    @Operation(summary = "查询学生学分统计", description = "查询指定学生的学分统计（需要管理员权限）")
    @RequirePermission("edu:credits:query")
    public ApiResult<StudentCreditsVO> getStudentCredits(
            @Parameter(description = "学生ID", required = true)
            @PathVariable Long studentId,
            @Parameter(description = "学期（如：2025-1）", required = true)
            @RequestParam String semester) {
        StudentCreditsVO credits = creditsService.calculateCredits(studentId, semester);
        return ApiResult.success(credits);
    }

    @GetMapping("/gpa")
    @Operation(summary = "查询GPA", description = "查询指定学期的GPA")
    @RequirePermission("edu:credits:query")
    public ApiResult<java.math.BigDecimal> getGPA(
            @Parameter(description = "学生ID", required = true)
            @RequestParam Long studentId,
            @Parameter(description = "学期（如：2025-1）", required = true)
            @RequestParam String semester) {
        java.math.BigDecimal gpa = creditsService.calculateGPA(studentId, semester);
        return ApiResult.success(gpa);
    }

    @GetMapping("/rank/major")
    @Operation(summary = "查询专业排名", description = "查询在专业中的排名")
    @RequirePermission("edu:credits:query")
    public ApiResult<Integer> getMajorRank(
            @Parameter(description = "学生ID", required = true)
            @RequestParam Long studentId,
            @Parameter(description = "学期（如：2025-1）", required = true)
            @RequestParam String semester) {
        Integer rank = creditsService.getRankInMajor(studentId, semester);
        return ApiResult.success(rank);
    }

    @GetMapping("/rank/class")
    @Operation(summary = "查询班级排名", description = "查询在班级中的排名")
    @RequirePermission("edu:credits:query")
    public ApiResult<Integer> getClassRank(
            @Parameter(description = "学生ID", required = true)
            @RequestParam Long studentId,
            @Parameter(description = "学期（如：2025-1）", required = true)
            @RequestParam String semester) {
        Integer rank = creditsService.getRankInClass(studentId, semester);
        return ApiResult.success(rank);
    }

    @PostMapping("/graduation/audit/{studentId}")
    @Operation(summary = "执行毕业审核", description = "对指定学生执行毕业条件审核")
    @RequirePermission("edu:credits:audit")
    public ApiResult<GraduationAuditVO> auditGraduation(
            @Parameter(description = "学生ID", required = true)
            @PathVariable Long studentId) {
        GraduationAuditVO audit = auditService.auditGraduation(studentId);
        return ApiResult.success(audit);
    }

    @GetMapping("/graduation/report")
    @Operation(summary = "查询我的毕业审核报告", description = "查询当前登录学生的最新毕业审核报告")
    @RequirePermission("edu:credits:query")
    public ApiResult<GraduationAuditVO> getMyAuditReport() {
        GraduationAuditVO audit = auditService.getMyAuditReport();
        return ApiResult.success(audit);
    }

    @GetMapping("/graduation/report/{studentId}")
    @Operation(summary = "查询毕业审核报告", description = "查询指定学生的最新毕业审核报告（需要管理员权限）")
    @RequirePermission("edu:credits:query")
    public ApiResult<GraduationAuditVO> getAuditReport(
            @Parameter(description = "学生ID", required = true)
            @PathVariable Long studentId) {
        GraduationAuditVO audit = auditService.getLatestAudit(studentId);
        return ApiResult.success(audit);
    }

    @GetMapping("/graduation/history/{studentId}")
    @Operation(summary = "查询审核历史", description = "查询学生的所有审核记录（需要管理员权限）")
    @RequirePermission("edu:credits:query")
    public ApiResult<List<GraduationAuditVO>> getAuditHistory(
            @Parameter(description = "学生ID", required = true)
            @PathVariable Long studentId) {
        List<GraduationAuditVO> history = auditService.getAuditHistory(studentId);
        return ApiResult.success(history);
    }
}
