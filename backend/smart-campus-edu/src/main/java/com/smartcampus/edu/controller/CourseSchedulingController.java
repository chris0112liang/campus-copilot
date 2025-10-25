package com.smartcampus.edu.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.edu.dto.SchedulingRequestDTO;
import com.smartcampus.edu.dto.SchedulingResultDTO;
import com.smartcampus.edu.service.CourseSchedulingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 智能排课控制器
 *
 * @author BaSui
 * @date 2025-10-18
 * @description 提供智能排课相关的API接口
 */
@Slf4j
@Tag(name = "智能排课管理", description = "基于遗传算法的智能排课功能")
@RestController
@RequestMapping("/api/course-scheduling")
@RequiredArgsConstructor
public class CourseSchedulingController {
    
    private final CourseSchedulingService courseSchedulingService;
    
    /**
     * 一键排课（主接口）
     * 
     * @param request 排课请求
     * @return 排课结果
     */
    @Operation(summary = "一键排课", description = "使用遗传算法自动生成排课方案")
    @PreAuthorize("hasAuthority('edu:scheduling:auto')")
    @PostMapping("/auto-schedule")
    public ApiResult<SchedulingResultDTO> autoSchedule(@RequestBody SchedulingRequestDTO request) {
        log.info("一键排课请求：学期={}，课程数={}", request.getSemester(), request.getCourseIds().size());
        
        SchedulingResultDTO result = courseSchedulingService.autoSchedule(request);
        
        if (result.isSuccess()) {
            return ApiResult.success(result);
        } else {
            return ApiResult.error(result.getErrorMessage());
        }
    }
    
    /**
     * 冲突检测
     * 
     * @param semester 学期
     * @return 冲突列表
     */
    @Operation(summary = "冲突检测", description = "检测指定学期的排课冲突")
    @PreAuthorize("hasAuthority('edu:scheduling:check')")
    @GetMapping("/conflicts")
    public ApiResult<List<String>> detectConflicts(
        @Parameter(description = "学期（如：2025-1）") @RequestParam String semester
    ) {
        log.info("冲突检测：学期={}", semester);
        
        List<String> conflicts = courseSchedulingService.detectConflicts(semester);
        
        return ApiResult.success(conflicts);
    }
    
    /**
     * 排课优化
     * 
     * @param request 优化请求
     * @return 优化结果
     */
    @Operation(summary = "排课优化", description = "优化现有排课方案")
    @PreAuthorize("hasAuthority('edu:scheduling:optimize')")
    @PostMapping("/optimize")
    public ApiResult<SchedulingResultDTO> optimizeSchedule(@RequestBody SchedulingRequestDTO request) {
        log.info("排课优化请求：学期={}", request.getSemester());
        
        // 查询现有排课
        SchedulingResultDTO preview = courseSchedulingService.previewSchedule(request.getSemester());
        
        // 优化排课
        SchedulingResultDTO result = courseSchedulingService.optimizeSchedule(
            preview.getSchedules(), 
            request
        );
        
        if (result.isSuccess()) {
            return ApiResult.success(result);
        } else {
            return ApiResult.error(result.getErrorMessage());
        }
    }
    
    /**
     * 预览排课
     * 
     * @param semester 学期
     * @return 排课预览
     */
    @Operation(summary = "预览排课", description = "查看指定学期的排课情况")
    @PreAuthorize("hasAuthority('edu:scheduling:view')")
    @GetMapping("/preview/{semester}")
    public ApiResult<SchedulingResultDTO> previewSchedule(
        @Parameter(description = "学期（如：2025-1）") @PathVariable String semester
    ) {
        log.info("预览排课：学期={}", semester);
        
        SchedulingResultDTO result = courseSchedulingService.previewSchedule(semester);
        return ApiResult.success(result);
    }
    
    /**
     * 算法调试接口（测试用）
     * 
     * @param request 排课请求
     * @return 算法执行详情
     */
    @Operation(summary = "算法调试", description = "调试遗传算法参数（仅测试环境）")
    @PreAuthorize("hasAuthority('edu:scheduling:debug')")
    @PostMapping("/debug")
    public ApiResult<SchedulingResultDTO> debugAlgorithm(@RequestBody SchedulingRequestDTO request) {
        log.info("算法调试：种群大小={}，迭代次数={}，变异率={}", 
            request.getPopulationSize(), request.getMaxGenerations(), request.getMutationRate());
        
        // 禁止实际写入数据库，仅返回排课结果
        SchedulingResultDTO result = courseSchedulingService.autoSchedule(request);
        
        return ApiResult.success(result);
    }
}
