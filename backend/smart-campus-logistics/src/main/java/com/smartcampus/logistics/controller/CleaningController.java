package com.smartcampus.logistics.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.logistics.dto.CleaningTaskDTO;
import com.smartcampus.logistics.dto.CleaningTaskQueryDTO;
import com.smartcampus.logistics.entity.CleaningTask;
import com.smartcampus.logistics.service.CleaningService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 保洁管理控制器
 *
 * @author BaSui
 * @date 2025-10-19
 */
@RestController
@RequestMapping("/api/logistics/cleaning")
@RequiredArgsConstructor
@Tag(name = "保洁管理", description = "保洁任务分配与质量管理")
public class CleaningController {
    
    private final CleaningService cleaningService;
    
    @PostMapping("/task")
    @Operation(summary = "创建保洁任务")
    public ApiResult<CleaningTask> createTask(@Valid @RequestBody CleaningTaskDTO taskDTO) {
        CleaningTask task = cleaningService.createTask(taskDTO);
        return ApiResult.success(task);
    }
    
    @PutMapping("/task/{id}/assign")
    @Operation(summary = "分配任务")
    public ApiResult<CleaningTask> assignTask(@PathVariable Long id, 
                                               @RequestParam Long assignedTo, 
                                               @RequestParam String assignedName) {
        CleaningTask task = cleaningService.assignTask(id, assignedTo, assignedName);
        return ApiResult.success(task);
    }
    
    @PutMapping("/task/{id}/start")
    @Operation(summary = "开始任务")
    public ApiResult<CleaningTask> startTask(@PathVariable Long id) {
        CleaningTask task = cleaningService.startTask(id);
        return ApiResult.success(task);
    }
    
    @PutMapping("/task/{id}/complete")
    @Operation(summary = "完成任务")
    public ApiResult<CleaningTask> completeTask(@PathVariable Long id,
                                                @RequestBody(required = false) List<String> photos) {
        CleaningTask task = cleaningService.completeTask(id, photos);
        return ApiResult.success(task);
    }
    
    @PutMapping("/task/{id}/evaluate")
    @Operation(summary = "评价任务质量")
    public ApiResult<CleaningTask> evaluateTask(@PathVariable Long id, 
                                                 @RequestParam Integer qualityScore, 
                                                 @RequestParam(required = false) String remark) {
        CleaningTask task = cleaningService.evaluateTask(id, qualityScore, remark);
        return ApiResult.success(task);
    }
    
    @GetMapping("/task")
    @Operation(summary = "查询任务列表")
    public ApiResult<List<CleaningTask>> listTasks(CleaningTaskQueryDTO queryDTO) {
        List<CleaningTask> result = cleaningService.listTasks(queryDTO);
        return ApiResult.success(result);
    }

    @GetMapping("/task/page")
    @Operation(summary = "分页查询任务列表")
    public ApiResult<IPage<CleaningTask>> listTasksPage(@RequestParam(defaultValue = "1") Integer current,
                                                        @RequestParam(defaultValue = "10") Integer size,
                                                        CleaningTaskQueryDTO queryDTO) {
        Page<CleaningTask> page = new Page<>(current, size);
        IPage<CleaningTask> result = cleaningService.listTasks(page, queryDTO);
        return ApiResult.success(result);
    }
    
    @GetMapping("/task/statistics")
    @Operation(summary = "任务统计")
    public ApiResult<Map<String, Object>> getTaskStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Map<String, Object> statistics = cleaningService.getTaskStatistics(startDate, endDate);
        return ApiResult.success(statistics);
    }

    @GetMapping("/task/completion-rate")
    @Operation(summary = "完成率统计")
    public ApiResult<Double> getCompletionRate(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ApiResult.success(cleaningService.calculateCompletionRate(startDate, endDate));
    }

    @GetMapping("/task/average-score")
    @Operation(summary = "平均评分统计")
    public ApiResult<Double> getAverageScore(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ApiResult.success(cleaningService.calculateAverageScore(startDate, endDate));
    }

    @GetMapping("/task/workload-report")
    @Operation(summary = "工作量报表")
    public ApiResult<Map<Long, Map<String, Object>>> getWorkloadReport(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ApiResult.success(cleaningService.generateWorkloadReport(startDate, endDate));
    }
}
