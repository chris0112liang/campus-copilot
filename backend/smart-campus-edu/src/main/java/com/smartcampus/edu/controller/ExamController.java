package com.smartcampus.edu.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.core.annotation.OperationLog;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.dto.ExamDTO;
import com.smartcampus.edu.entity.Exam;
import com.smartcampus.edu.service.ExamService;
import com.smartcampus.edu.vo.ExamVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;


/**
 * 考试管理API
 *
 * @author BaSui
 * @date 2025-10-08
 */
@Tag(name = "考试管理")
@RestController
@RequestMapping("/api/edu/exams")
public class ExamController {

    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    @RequirePermission("edu:exam:create")
    @OperationLog(module = "考试管理", type = "INSERT", description = "新增考试安排")
    @PostMapping
    @Operation(summary = "新增考试安排")
    public ApiResult<Long> add(@Valid @RequestBody ExamDTO examDTO) {
        Long examId = examService.add(examDTO);
        return ApiResult.success(examId);
    }

    @RequirePermission("edu:exam:delete")
    @OperationLog(module = "考试管理", type = "DELETE", description = "删除考试安排")
    @DeleteMapping("/{id}")
    @Operation(summary = "删除考试安排")
    public ApiResult<Void> delete(@PathVariable Long id) {
        examService.removeById(id);
        return ApiResult.success();
    }

    @RequirePermission("edu:exam:update")
    @OperationLog(module = "考试管理", type = "UPDATE", description = "修改考试安排")
    @PutMapping
    @Operation(summary = "修改考试安排")
    public ApiResult<Void> modify(@Valid @RequestBody ExamDTO examDTO) {
        examService.modify(examDTO);
        return ApiResult.success();
    }

    @RequirePermission("edu:exam:query")
    @GetMapping("/{id}")
    @Operation(summary = "查询考试详情")
    public ApiResult<ExamVO> get(@PathVariable Long id) {
        ExamVO examVO = examService.getExamVoById(id);
        return ApiResult.success(examVO);
    }

    @RequirePermission("edu:exam:query")
    @GetMapping("/page")
    @Operation(summary = "分页查询考试")
    public ApiResult<PageResult<ExamVO>> page(Page<Exam> page) {
        PageResult<ExamVO> pageResult = examService.pageQuery(page);
        return ApiResult.success(pageResult);
    }
}