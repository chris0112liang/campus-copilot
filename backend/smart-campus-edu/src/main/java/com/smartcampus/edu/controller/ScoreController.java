package com.smartcampus.edu.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.annotation.DataScope;
import com.smartcampus.common.core.annotation.OperationLog;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.dto.PublishScoreDTO;
import com.smartcampus.edu.dto.ScoreDTO;
import com.smartcampus.edu.dto.ScoreStatisticsDTO;
import com.smartcampus.edu.entity.Score;
import com.smartcampus.edu.service.ScoreService;
import com.smartcampus.edu.vo.ScoreVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 成绩管理API
 *
 * @author BaSui
 * @date 2025-10-08
 */
@Tag(name = "成绩管理")
@RestController
@RequestMapping("/api/edu/scores")
public class ScoreController {

    private final ScoreService scoreService;

    public ScoreController(ScoreService scoreService) {
        this.scoreService = scoreService;
    }

    @RequirePermission("edu:score:create")
    @OperationLog(module = "成绩管理", type = "INSERT", description = "批量录入成绩")
    @PostMapping("/batch")
    @Operation(summary = "批量录入成绩")
    public ApiResult<Void> batchSaveScores(@Valid @RequestBody List<ScoreDTO> scoreDTOList) {
        scoreService.batchSaveScores(scoreDTOList);
        return ApiResult.success();
    }

    @RequirePermission("edu:score:publish")
    @OperationLog(module = "成绩管理", type = "UPDATE", description = "发布成绩")
    @PostMapping("/publish")
    @Operation(summary = "发布成绩")
    public ApiResult<Void> publishScores(@Valid @RequestBody PublishScoreDTO publishScoreDTO) {
        scoreService.publishScores(publishScoreDTO);
        return ApiResult.success();
    }

    @RequirePermission("edu:score:query")
    @GetMapping("/my")
    @Operation(summary = "查询我的成绩")
    public ApiResult<PageResult<ScoreVO>> getMyScores(Page<Score> page) {
        PageResult<ScoreVO> pageResult = scoreService.getMyScores(page);
        return ApiResult.success(pageResult);
    }

    @DataScope(userField = "teacher_id", value = DataScope.DataScopeType.SELF)
    @RequirePermission("edu:score:query")
    @GetMapping("/page")
    @Operation(summary = "分页查询成绩（仅查看本人授课的成绩）")
    public ApiResult<PageResult<ScoreVO>> page(Page<Score> page) {
        PageResult<ScoreVO> pageResult = scoreService.pageQuery(page);
        return ApiResult.success(pageResult);
    }

    @RequirePermission("edu:score:statistics")
    @OperationLog(module = "成绩管理", type = "QUERY", description = "查询课程成绩统计")
    @GetMapping("/statistics/course/{courseId}")
    @Operation(summary = "课程成绩统计", description = "获取指定课程的成绩统计数据（平均分、及格率、分数分布等）")
    public ApiResult<ScoreStatisticsDTO> getCourseStatistics(
            @Parameter(description = "课程ID", required = true)
            @PathVariable Long courseId) {
        ScoreStatisticsDTO statistics = scoreService.getCourseStatistics(courseId);
        return ApiResult.success(statistics);
    }

    @RequirePermission("edu:score:statistics")
    @OperationLog(module = "成绩管理", type = "QUERY", description = "查询学期成绩统计")
    @GetMapping("/statistics/semester/{semester}")
    @Operation(summary = "学期成绩统计", description = "获取指定学期所有课程的成绩统计汇总")
    public ApiResult<List<ScoreStatisticsDTO>> getSemesterStatistics(
            @Parameter(description = "学期（如2025-1）", required = true, example = "2025-1")
            @PathVariable String semester) {
        List<ScoreStatisticsDTO> statisticsList = scoreService.getSemesterStatistics(semester);
        return ApiResult.success(statisticsList);
    }
}