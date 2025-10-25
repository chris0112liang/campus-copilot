package com.smartcampus.edu.controller;

import com.smartcampus.common.core.annotation.OperationLog;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.dto.TrainingProgramDTO;
import com.smartcampus.edu.service.TrainingProgramService;
import com.smartcampus.edu.vo.TrainingProgramDetailVO;
import com.smartcampus.edu.vo.TrainingProgramVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 培养方案控制器
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 培养方案的增删改查、审核、发布等管理功能
 */
@Tag(name = "培养方案管理", description = "培养方案的创建、审核、发布、查询等管理功能")
@RestController
@RequestMapping("/api/training-programs")
@RequiredArgsConstructor
@Validated
public class TrainingProgramController {

    private final TrainingProgramService trainingProgramService;

    /**
     * 创建培养方案
     */
    @Operation(summary = "创建培养方案", description = "创建新的培养方案，包含基本信息和学分要求")
    @PostMapping
    @RequirePermission("edu:training:create")
    @OperationLog(module = "培养方案", description = "创建培养方案", type = "CREATE")
    public ApiResult<Long> createTrainingProgram(@Valid @RequestBody TrainingProgramDTO dto) {
        Long id = trainingProgramService.createTrainingProgram(dto);
        return ApiResult.success(id);
    }

    /**
     * 更新培养方案
     */
    @Operation(summary = "更新培养方案", description = "更新培养方案信息，仅草稿状态可修改")
    @PutMapping("/{id}")
    @RequirePermission("edu:training:update")
    @OperationLog(module = "培养方案", description = "更新培养方案", type = "UPDATE")
    public ApiResult<Void> updateTrainingProgram(
            @Parameter(description = "培养方案ID") @PathVariable Long id,
            @Valid @RequestBody TrainingProgramDTO dto) {
        trainingProgramService.updateTrainingProgram(id, dto);
        return ApiResult.success();
    }

    /**
     * 删除培养方案
     */
    @Operation(summary = "删除培养方案", description = "删除培养方案，仅草稿状态可删除")
    @DeleteMapping("/{id}")
    @RequirePermission("edu:training:delete")
    @OperationLog(module = "培养方案", description = "删除培养方案", type = "DELETE")
    public ApiResult<Void> deleteTrainingProgram(
            @Parameter(description = "培养方案ID") @PathVariable Long id) {
        trainingProgramService.deleteTrainingProgram(id);
        return ApiResult.success();
    }

    /**
     * 批量删除培养方案
     */
    @Operation(summary = "批量删除培养方案", description = "批量删除多个培养方案")
    @DeleteMapping("/batch")
    @RequirePermission("edu:training:delete")
    @OperationLog(module = "培养方案", description = "批量删除培养方案", type = "DELETE")
    public ApiResult<Void> batchDeleteTrainingPrograms(
            @Parameter(description = "培养方案ID列表") @RequestBody List<Long> ids) {
        trainingProgramService.batchDeleteTrainingPrograms(ids);
        return ApiResult.success();
    }

    /**
     * 获取培养方案详情
     */
    @Operation(summary = "获取培养方案详情", description = "获取培养方案的详细信息，包含课程列表")
    @GetMapping("/{id}")
    @RequirePermission("edu:training:query")
    public ApiResult<TrainingProgramDetailVO> getTrainingProgramDetail(
            @Parameter(description = "培养方案ID") @PathVariable Long id) {
        TrainingProgramDetailVO detail = trainingProgramService.getTrainingProgramDetail(id);
        return ApiResult.success(detail);
    }

    /**
     * 分页查询培养方案
     */
    @Operation(summary = "分页查询培养方案", description = "分页查询培养方案列表，支持多条件筛选")
    @GetMapping("/page")
    @RequirePermission("edu:training:query")
    public ApiResult<PageResult<TrainingProgramVO>> getTrainingProgramPage(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "方案名称") @RequestParam(required = false) String name,
            @Parameter(description = "专业ID") @RequestParam(required = false) Long majorId,
            @Parameter(description = "培养层次") @RequestParam(required = false) String educationLevel,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "生效学年") @RequestParam(required = false) String effectiveYear) {
        PageResult<TrainingProgramVO> result = trainingProgramService.getTrainingProgramPage(
                current, size, name, majorId, educationLevel, status, effectiveYear);
        return ApiResult.success(result);
    }

    /**
     * 提交审核
     */
    @Operation(summary = "提交审核", description = "将草稿状态培养方案提交审核")
    @PostMapping("/{id}/submit")
    @RequirePermission("edu:training:submit")
    @OperationLog(module = "培养方案", description = "提交培养方案审核", type = "UPDATE")
    public ApiResult<Void> submitForReview(
            @Parameter(description = "培养方案ID") @PathVariable Long id) {
        trainingProgramService.submitForReview(id);
        return ApiResult.success();
    }

    /**
     * 审核培养方案
     */
    @Operation(summary = "审核培养方案", description = "审核培养方案，通过或驳回")
    @PostMapping("/{id}/review")
    @RequirePermission("edu:training:review")
    @OperationLog(module = "培养方案", description = "审核培养方案", type = "UPDATE")
    public ApiResult<Void> reviewTrainingProgram(
            @Parameter(description = "培养方案ID") @PathVariable Long id,
            @Parameter(description = "审核结果") @RequestParam Boolean approved,
            @Parameter(description = "审核意见") @RequestParam(required = false) String comment) {
        trainingProgramService.reviewTrainingProgram(id, approved, comment);
        return ApiResult.success();
    }

    /**
     * 发布培养方案
     */
    @Operation(summary = "发布培养方案", description = "发布已审核通过的培养方案")
    @PostMapping("/{id}/publish")
    @RequirePermission("edu:training:publish")
    @OperationLog(module = "培养方案", description = "发布培养方案", type = "UPDATE")
    public ApiResult<Void> publishTrainingProgram(
            @Parameter(description = "培养方案ID") @PathVariable Long id) {
        trainingProgramService.publishTrainingProgram(id);
        return ApiResult.success();
    }

    /**
     * 停用培养方案
     */
    @Operation(summary = "停用培养方案", description = "停用已发布的培养方案")
    @PostMapping("/{id}/disable")
    @RequirePermission("edu:training:disable")
    @OperationLog(module = "培养方案", description = "停用培养方案", type = "UPDATE")
    public ApiResult<Void> disableTrainingProgram(
            @Parameter(description = "培养方案ID") @PathVariable Long id) {
        trainingProgramService.disableTrainingProgram(id);
        return ApiResult.success();
    }

    /**
     * 复制培养方案
     */
    @Operation(summary = "复制培养方案", description = "基于现有培养方案创建新版本")
    @PostMapping("/{id}/copy")
    @RequirePermission("edu:training:create")
    @OperationLog(module = "培养方案", description = "复制培养方案", type = "CREATE")
    public ApiResult<Long> copyTrainingProgram(
            @Parameter(description = "原培养方案ID") @PathVariable Long id,
            @Parameter(description = "新方案名称") @RequestParam String newName,
            @Parameter(description = "生效学年") @RequestParam String newEffectiveYear) {
        Long newId = trainingProgramService.copyTrainingProgram(id, newName, newEffectiveYear);
        return ApiResult.success(newId);
    }

    /**
     * 根据专业获取生效的培养方案
     */
    @Operation(summary = "获取专业生效方案", description = "获取指定专业当前生效的培养方案")
    @GetMapping("/effective/{majorId}")
    @RequirePermission("edu:training:query")
    public ApiResult<TrainingProgramVO> getEffectiveProgram(
            @Parameter(description = "专业ID") @PathVariable Long majorId) {
        TrainingProgramVO program = trainingProgramService.getEffectiveProgram(majorId);
        return ApiResult.success(program);
    }

    /**
     * 培养方案统计
     */
    @Operation(summary = "培养方案统计", description = "统计各状态培养方案数量")
    @GetMapping("/statistics")
    @RequirePermission("edu:training:query")
    public ApiResult<Object> getProgramStatistics() {
        Object statistics = trainingProgramService.getProgramStatistics();
        return ApiResult.success(statistics);
    }
}