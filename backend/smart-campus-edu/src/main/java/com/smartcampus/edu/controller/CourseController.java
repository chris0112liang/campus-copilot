package com.smartcampus.edu.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.annotation.OperationLog;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.dto.CourseDTO;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.service.CourseService;
import com.smartcampus.edu.vo.CourseVO;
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
 * 课程管理API
 *
 * @author BaSui
 * @date 2025-10-08
 */
@Tag(name = "课程管理")
@RestController
@RequestMapping("/api/edu/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @RequirePermission("edu:course:create")
    @OperationLog(module = "课程管理", type = "INSERT", description = "新增课程")
    @PostMapping
    @Operation(summary = "新增课程")
    public ApiResult<Long> add(@Valid @RequestBody CourseDTO courseDTO) {
        Long courseId = courseService.add(courseDTO);
        return ApiResult.success(courseId);
    }

    @RequirePermission("edu:course:delete")
    @OperationLog(module = "课程管理", type = "DELETE", description = "删除课程")
    @DeleteMapping("/{id}")
    @Operation(summary = "删除课程")
    public ApiResult<Void> delete(@PathVariable Long id) {
        courseService.removeById(id);
        return ApiResult.success();
    }

    @RequirePermission("edu:course:update")
    @OperationLog(module = "课程管理", type = "UPDATE", description = "修改课程")
    @PutMapping
    @Operation(summary = "修改课程")
    public ApiResult<Void> modify(@Valid @RequestBody CourseDTO courseDTO) {
        courseService.modify(courseDTO);
        return ApiResult.success();
    }

    @RequirePermission("edu:course:query")
    @GetMapping("/{id}")
    @Operation(summary = "查询课程详情")
    public ApiResult<CourseVO> get(@PathVariable Long id) {
        CourseVO courseVO = courseService.getCourseVoById(id);
        return ApiResult.success(courseVO);
    }

    @RequirePermission("edu:course:query")
    @GetMapping("/page")
    @Operation(summary = "分页查询课程")
    public ApiResult<PageResult<CourseVO>> page(Page<Course> page) {
        PageResult<CourseVO> pageResult = courseService.pageQuery(page);
        return ApiResult.success(pageResult);
    }
}