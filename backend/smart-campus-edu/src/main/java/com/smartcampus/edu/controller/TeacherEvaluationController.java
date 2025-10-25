package com.smartcampus.edu.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.edu.dto.TeacherEvaluationDTO;
import com.smartcampus.edu.service.TeacherEvaluationService;
import com.smartcampus.edu.vo.TeacherEvaluationVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * 教师评价Controller
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 教师评价管理接口，包括评价提交、查询、统计等功能
 */
@Tag(name = "教师评价管理", description = "教师评价相关接口")
@RestController
@RequestMapping("/api/teachers/evaluation")
@RequiredArgsConstructor
public class TeacherEvaluationController {

    private final TeacherEvaluationService evaluationService;

    @Operation(summary = "学生提交教师评价", description = "学生对教师的课程教学进行评价")
    @RequirePermission("edu:evaluation:create")
    @PostMapping("/submit")
    public ApiResult<Void> submitEvaluation(
            @Valid @RequestBody TeacherEvaluationDTO evaluationDTO,
            @Parameter(description = "学生ID", required = true) @RequestParam Long studentId) {
        boolean success = evaluationService.submitEvaluation(evaluationDTO, studentId);
        return success ? ApiResult.success() : ApiResult.error("提交评价失败");
    }

    @Operation(summary = "分页查询教师评价列表", description = "查询教师的评价记录")
    @RequirePermission("edu:evaluation:query")
    @GetMapping
    public ApiResult<Page<TeacherEvaluationVO>> getEvaluations(
            @Parameter(description = "当前页码", example = "1") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量", example = "10") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "教师ID") @RequestParam(required = false) Long teacherId,
            @Parameter(description = "课程ID") @RequestParam(required = false) Long courseId,
            @Parameter(description = "学期") @RequestParam(required = false) String semester) {
        Page<TeacherEvaluationVO> page = new Page<>(current, size);
        Page<TeacherEvaluationVO> result = evaluationService.getEvaluations(page, teacherId, courseId, semester);
        return ApiResult.success(result);
    }

    @Operation(summary = "查询教师平均评分", description = "统计教师在指定学期的平均评分")
    @RequirePermission("edu:evaluation:query")
    @GetMapping("/average-score")
    public ApiResult<Map<String, Object>> getAverageScore(
            @Parameter(description = "教师ID", required = true) @RequestParam Long teacherId,
            @Parameter(description = "学期") @RequestParam(required = false) String semester) {
        Map<String, Object> averageScore = evaluationService.getAverageScore(teacherId, semester);
        return ApiResult.success(averageScore);
    }

    @Operation(summary = "查询教师评价汇总", description = "查询教师的评价汇总信息")
    @RequirePermission("edu:evaluation:query")
    @GetMapping("/summary/{teacherId}")
    public ApiResult<Map<String, Object>> getEvaluationSummary(
            @Parameter(description = "教师ID", required = true) @PathVariable Long teacherId) {
        Map<String, Object> summary = evaluationService.getEvaluationSummary(teacherId);
        return ApiResult.success(summary);
    }

    @Operation(summary = "删除评价", description = "管理员删除评价记录")
    @RequirePermission("edu:evaluation:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> deleteEvaluation(
            @Parameter(description = "评价ID", required = true) @PathVariable Long id) {
        boolean success = evaluationService.deleteEvaluation(id);
        return success ? ApiResult.success() : ApiResult.error("删除评价失败");
    }

    @Operation(summary = "检查是否已评价", description = "检查学生是否已对课程进行评价")
    @RequirePermission("edu:evaluation:query")
    @GetMapping("/has-evaluated")
    public ApiResult<Boolean> hasEvaluated(
            @Parameter(description = "学生ID", required = true) @RequestParam Long studentId,
            @Parameter(description = "课程ID", required = true) @RequestParam Long courseId,
            @Parameter(description = "学期", required = true) @RequestParam String semester) {
        boolean hasEvaluated = evaluationService.hasEvaluated(studentId, courseId, semester);
        return ApiResult.success(hasEvaluated);
    }
}
