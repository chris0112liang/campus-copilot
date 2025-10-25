package com.smartcampus.edu.controller;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.core.annotation.OperationLog;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.edu.dto.ExamSchedulingRequestDTO;
import com.smartcampus.edu.dto.ExamSchedulingResultDTO;
import com.smartcampus.edu.service.ExamSchedulingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
 * 智能排考API
 *
 * @author BaSui
 * @date 2025-10-18
 * @description 基于遗传算法的智能排考接口，自动生成考试排期
 */
@Tag(name = "智能排考管理")
@RestController
@RequestMapping("/api/edu/exam-scheduling")
@RequiredArgsConstructor
public class ExamSchedulingController {

    private final ExamSchedulingService examSchedulingService;

    /**
     * 一键智能排考
     *
     * @param request 排考请求参数
     * @return 排考结果
     * @author BaSui
     * @date 2025-10-18
     */
    @RequirePermission("edu:exam:schedule")
    @OperationLog(module = "智能排考", type = "INSERT", description = "一键智能排考")
    @PostMapping("/auto-schedule")
    @Operation(summary = "一键智能排考", description = "使用遗传算法自动生成考试排期，避免学生/教室/监考冲突")
    public ApiResult<ExamSchedulingResultDTO> autoSchedule(@Valid @RequestBody ExamSchedulingRequestDTO request) {
        ExamSchedulingResultDTO result = examSchedulingService.autoSchedule(request);
        return ApiResult.success(result);
    }

    /**
     * 检测排考冲突
     *
     * @param semester 学期
     * @return 冲突列表
     * @author BaSui
     * @date 2025-10-18
     */
    @RequirePermission("edu:exam:query")
    @GetMapping("/conflicts")
    @Operation(summary = "检测排考冲突", description = "检测指定学期的学生/教室/监考时间冲突")
    public ApiResult<List<String>> detectConflicts(@RequestParam String semester) {
        List<String> conflicts = examSchedulingService.detectConflicts(semester);
        return ApiResult.success(conflicts);
    }

    /**
     * 预览排考方案
     *
     * @param semester 学期
     * @return 排考结果
     * @author BaSui
     * @date 2025-10-18
     */
    @RequirePermission("edu:exam:query")
    @GetMapping("/preview/{semester}")
    @Operation(summary = "预览排考方案", description = "查看指定学期的排考情况及冲突统计")
    public ApiResult<ExamSchedulingResultDTO> previewSchedule(@PathVariable String semester) {
        ExamSchedulingResultDTO result = examSchedulingService.previewSchedule(semester);
        return ApiResult.success(result);
    }

    /**
     * 优化排考方案
     *
     * @param request 优化请求参数
     * @return 优化后的结果
     * @author BaSui
     * @date 2025-10-18
     */
    @RequirePermission("edu:exam:update")
    @OperationLog(module = "智能排考", type = "UPDATE", description = "优化排考方案")
    @PostMapping("/optimize")
    @Operation(summary = "优化排考方案", description = "对现有排考方案进行智能优化，提升适应度")
    public ApiResult<ExamSchedulingResultDTO> optimizeSchedule(@Valid @RequestBody ExamSchedulingRequestDTO request) {
        // 查询现有排考方案
        ExamSchedulingResultDTO preview = examSchedulingService.previewSchedule(request.getSemester());
        
        if (preview.getSchedules().isEmpty()) {
            return ApiResult.error("未找到排考记录，无法优化");
        }
        
        // 优化现有方案
        ExamSchedulingResultDTO result = examSchedulingService.optimizeSchedule(
                preview.getSchedules(), request);
        return ApiResult.success(result);
    }
}
