package com.smartcampus.data.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.data.dto.RiskAssessmentDTO;
import com.smartcampus.data.service.RiskAssessmentService;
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
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 风险评估控制器
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Tag(name = "风险评估", description = "学业预警与风险评估API")
@RestController
@RequestMapping("/data/risk-assessment")
@RequiredArgsConstructor
public class RiskAssessmentController {

    private final RiskAssessmentService riskAssessmentService;

    @Operation(summary = "评估挂科风险", description = "根据学生历史成绩评估挂科风险")
    @GetMapping("/fail-risk/{studentId}")
    public ApiResult<RiskAssessmentDTO> assessFailRisk(
            @Parameter(description = "学生ID") @PathVariable Long studentId,
            @Parameter(description = "学期，如2025-1") @RequestParam String semester) {
        RiskAssessmentDTO result = riskAssessmentService.assessFailRisk(studentId, semester);
        return ApiResult.success(result);
    }

    @Operation(summary = "评估辍学风险", description = "根据学生综合表现评估辍学风险")
    @GetMapping("/dropout-risk/{studentId}")
    public ApiResult<RiskAssessmentDTO> assessDropoutRisk(
            @Parameter(description = "学生ID") @PathVariable Long studentId,
            @Parameter(description = "学期，如2025-1") @RequestParam String semester) {
        RiskAssessmentDTO result = riskAssessmentService.assessDropoutRisk(studentId, semester);
        return ApiResult.success(result);
    }

    @Operation(summary = "评估就业困难风险", description = "根据学生学业表现评估就业困难风险")
    @GetMapping("/employment-risk/{studentId}")
    public ApiResult<RiskAssessmentDTO> assessEmploymentRisk(
            @Parameter(description = "学生ID") @PathVariable Long studentId) {
        RiskAssessmentDTO result = riskAssessmentService.assessEmploymentRisk(studentId);
        return ApiResult.success(result);
    }

    @Operation(summary = "综合风险评估", description = "全面评估学生的各类风险")
    @GetMapping("/comprehensive/{studentId}")
    public ApiResult<RiskAssessmentDTO> comprehensiveAssessment(
            @Parameter(description = "学生ID") @PathVariable Long studentId,
            @Parameter(description = "学期，如2025-1") @RequestParam String semester) {
        RiskAssessmentDTO result = riskAssessmentService.comprehensiveAssessment(studentId, semester);
        return ApiResult.success(result);
    }

    @Operation(summary = "批量风险评估", description = "批量评估多个学生的风险")
    @PostMapping("/batch")
    public ApiResult<List<RiskAssessmentDTO>> batchAssessment(
            @Parameter(description = "学生ID列表") @RequestBody List<Long> studentIds,
            @Parameter(description = "学期，如2025-1") @RequestParam String semester) {
        List<RiskAssessmentDTO> results = riskAssessmentService.batchAssessment(studentIds, semester);
        return ApiResult.success(results);
    }

    @Operation(summary = "获取高风险学生列表", description = "查询指定条件的高风险学生")
    @GetMapping("/high-risk-students")
    public ApiResult<List<RiskAssessmentDTO>> getHighRiskStudents(
            @Parameter(description = "学期，如2025-1") @RequestParam String semester,
            @Parameter(description = "风险类型：FAIL-挂科，DROPOUT-辍学，EMPLOYMENT-就业") @RequestParam String riskType,
            @Parameter(description = "风险等级：LOW-低，MEDIUM-中，HIGH-高，CRITICAL-极高") @RequestParam String riskLevel) {
        List<RiskAssessmentDTO> results = riskAssessmentService.getHighRiskStudents(semester, riskType, riskLevel);
        return ApiResult.success(results);
    }
}
