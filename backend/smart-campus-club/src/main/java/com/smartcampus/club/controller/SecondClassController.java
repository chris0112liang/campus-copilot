package com.smartcampus.club.controller;

import com.smartcampus.club.entity.SecondClassRecord;
import com.smartcampus.club.service.SecondClassService;
import com.smartcampus.common.model.dto.response.ApiResult;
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

import java.util.List;
import java.util.Map;

/**
 * 第二课堂管理控制器
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 第二课堂成绩单API（学分统计/排名/证书生成）
 */
@RestController
@RequestMapping("/api/second-class")
@RequiredArgsConstructor
@Tag(name = "第二课堂管理", description = "第二课堂学分统计、排名、证书生成等相关接口")
public class SecondClassController {

    private final SecondClassService secondClassService;

    @GetMapping("/credit/{studentId}")
    @PreAuthorize("hasAuthority('secondclass:query')")
    @Operation(summary = "查询学生总学分", description = "查询学生的第二课堂总学分")
    public ApiResult<Integer> getTotalCredit(
            @Parameter(description = "学生ID") @PathVariable Long studentId) {
        int totalCredit = secondClassService.getTotalCredit(studentId);
        return ApiResult.success(totalCredit);
    }

    @GetMapping("/credit/{studentId}/details")
    @PreAuthorize("hasAuthority('secondclass:query')")
    @Operation(summary = "查询学分详情", description = "查询学生的学分获得详情")
    public ApiResult<List<SecondClassRecord>> getCreditDetails(
            @Parameter(description = "学生ID") @PathVariable Long studentId) {
        List<SecondClassRecord> result = secondClassService.getCreditDetails(studentId);
        return ApiResult.success(result);
    }

    @GetMapping("/credit/{studentId}/semester")
    @PreAuthorize("hasAuthority('secondclass:query')")
    @Operation(summary = "按学期查询学分", description = "查询学生指定学年学期的学分")
    public ApiResult<Integer> getCreditBySemester(
            @Parameter(description = "学生ID") @PathVariable Long studentId,
            @Parameter(description = "学年") @RequestParam Integer academicYear,
            @Parameter(description = "学期") @RequestParam Integer semester) {
        int credit = secondClassService.getCreditBySemester(studentId, academicYear, semester);
        return ApiResult.success(credit);
    }

    @GetMapping("/credit/{studentId}/type")
    @PreAuthorize("hasAuthority('secondclass:query')")
    @Operation(summary = "按类型查询学分", description = "查询学生指定活动类型的学分")
    public ApiResult<Integer> getCreditByType(
            @Parameter(description = "学生ID") @PathVariable Long studentId,
            @Parameter(description = "活动类型") @RequestParam Integer activityType) {
        int credit = secondClassService.getCreditByActivityType(studentId, activityType);
        return ApiResult.success(credit);
    }

    @GetMapping("/credit/{studentId}/statistics")
    @PreAuthorize("hasAuthority('secondclass:query')")
    @Operation(summary = "查询学分统计", description = "按类型统计学生的学分分布")
    public ApiResult<List<Map<String, Object>>> getCreditStatistics(
            @Parameter(description = "学生ID") @PathVariable Long studentId) {
        List<Map<String, Object>> result = secondClassService.getCreditStatisticsByType(studentId);
        return ApiResult.success(result);
    }

    @PostMapping("/certificate/{studentId}")
    @PreAuthorize("hasAuthority('secondclass:certificate')")
    @Operation(summary = "生成证书", description = "为达标学生生成第二课堂证书")
    public ApiResult<Boolean> generateCertificate(
            @Parameter(description = "学生ID") @PathVariable Long studentId,
            @Parameter(description = "要求学分") @RequestParam(defaultValue = "8") Integer requiredCredit) {
        boolean result = secondClassService.generateCertificate(studentId, requiredCredit);
        return ApiResult.success(result);
    }

    @GetMapping("/rankings")
    @PreAuthorize("hasAuthority('secondclass:query')")
    @Operation(summary = "查询学分排名", description = "查询学生学分排名榜")
    public ApiResult<List<Map<String, Object>>> getRankings(
            @Parameter(description = "返回数量") @RequestParam(defaultValue = "10") Integer limit) {
        List<Map<String, Object>> result = secondClassService.getRankings(limit);
        return ApiResult.success(result);
    }

    @GetMapping("/warnings")
    @PreAuthorize("hasAuthority('secondclass:query')")
    @Operation(summary = "低学分预警", description = "查询学分低于要求的学生名单")
    public ApiResult<List<Map<String, Object>>> getWarnings(
            @Parameter(description = "最低学分要求") @RequestParam(defaultValue = "5") Integer minCredit) {
        List<Map<String, Object>> result = secondClassService.getLowCreditWarningStudents(minCredit);
        return ApiResult.success(result);
    }

    @GetMapping("/participation/{studentId}")
    @PreAuthorize("hasAuthority('secondclass:query')")
    @Operation(summary = "查询活动参与度", description = "查询学生参与活动的数量")
    public ApiResult<Integer> getParticipation(
            @Parameter(description = "学生ID") @PathVariable Long studentId) {
        int count = secondClassService.getParticipationStatistics(studentId);
        return ApiResult.success(count);
    }
}
