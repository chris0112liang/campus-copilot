package com.smartcampus.edu.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.edu.dto.TeacherDTO;
import com.smartcampus.edu.dto.TeacherQueryDTO;
import com.smartcampus.edu.service.TeacherService;
import com.smartcampus.edu.vo.TeacherVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

/**
 * 教师管理Controller
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 教师信息管理接口，包括教师的CRUD操作、工号生成、信息查询等功能
 */
@Tag(name = "教师管理", description = "教师信息管理相关接口")
@RestController
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
@Validated
public class TeacherController {

    private final TeacherService teacherService;

    @Operation(summary = "分页查询教师列表", description = "支持按工号、院系、职称、状态、关键词等条件查询")
    @RequirePermission("edu:teacher:query")
    @GetMapping
    public ApiResult<Page<TeacherVO>> getTeachers(
            @Parameter(description = "当前页码", example = "1") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量", example = "10") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "查询条件") @ModelAttribute TeacherQueryDTO queryDTO) {
        Page<TeacherVO> page = new Page<>(current, size);
        Page<TeacherVO> result = teacherService.getTeachers(page, queryDTO);
        return ApiResult.success(result);
    }

    @Operation(summary = "查询教师详情", description = "根据教师ID查询详细信息")
    @RequirePermission("edu:teacher:query")
    @GetMapping("/{id}")
    public ApiResult<TeacherVO> getTeacherById(
            @Parameter(description = "教师ID", required = true) @PathVariable Long id) {
        TeacherVO teacher = teacherService.getTeacherById(id);
        return ApiResult.success(teacher);
    }

    @Operation(summary = "根据工号查询教师", description = "根据教师工号查询详细信息")
    @RequirePermission("edu:teacher:query")
    @GetMapping("/no/{teacherNo}")
    public ApiResult<TeacherVO> getTeacherByNo(
            @Parameter(description = "教师工号", required = true) @PathVariable String teacherNo) {
        TeacherVO teacher = teacherService.getTeacherByNo(teacherNo);
        return ApiResult.success(teacher);
    }

    @Operation(summary = "根据用户ID查询教师", description = "根据关联的用户ID查询教师信息")
    @RequirePermission("edu:teacher:query")
    @GetMapping("/user/{userId}")
    public ApiResult<TeacherVO> getTeacherByUserId(
            @Parameter(description = "用户ID", required = true) @PathVariable Long userId) {
        TeacherVO teacher = teacherService.getTeacherByUserId(userId);
        return ApiResult.success(teacher);
    }

    @Operation(summary = "创建教师信息", description = "新增教师信息记录")
    @RequirePermission("edu:teacher:create")
    @PostMapping
    public ApiResult<Void> createTeacher(@Valid @RequestBody TeacherDTO teacherDTO) {
        boolean success = teacherService.createTeacher(teacherDTO);
        return success ? ApiResult.success() : ApiResult.error("创建教师信息失败");
    }

    @Operation(summary = "更新教师信息", description = "修改教师信息")
    @RequirePermission("edu:teacher:update")
    @PutMapping("/{id}")
    public ApiResult<Void> updateTeacher(
            @Parameter(description = "教师ID", required = true) @PathVariable Long id,
            @Valid @RequestBody TeacherDTO teacherDTO) {
        boolean success = teacherService.updateTeacher(id, teacherDTO);
        return success ? ApiResult.success() : ApiResult.error("更新教师信息失败");
    }

    @Operation(summary = "删除教师信息", description = "根据ID删除教师信息")
    @RequirePermission("edu:teacher:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> deleteTeacher(
            @Parameter(description = "教师ID", required = true) @PathVariable Long id) {
        boolean success = teacherService.deleteTeacher(id);
        return success ? ApiResult.success() : ApiResult.error("删除教师信息失败");
    }

    @Operation(summary = "批量删除教师信息", description = "根据ID列表批量删除教师信息")
    @RequirePermission("edu:teacher:delete")
    @DeleteMapping("/batch")
    public ApiResult<Void> deleteTeachers(@RequestBody List<Long> ids) {
        boolean success = teacherService.deleteTeachers(ids);
        return success ? ApiResult.success() : ApiResult.error("批量删除教师信息失败");
    }

    @Operation(summary = "生成教师工号", description = "根据院系自动生成教师工号")
    @RequirePermission("edu:teacher:create")
    @GetMapping("/generate-no")
    public ApiResult<String> generateTeacherNo(
            @Parameter(description = "所属院系", required = true) @RequestParam String department) {
        String teacherNo = teacherService.generateTeacherNo(department);
        return ApiResult.success(teacherNo);
    }

    @Operation(summary = "查询所有教师", description = "查询所有在职教师的简要信息")
    @RequirePermission("edu:teacher:query")
    @GetMapping("/all")
    public ApiResult<List<TeacherVO>> getAllTeachers() {
        List<TeacherVO> teachers = teacherService.getAllTeachers();
        return ApiResult.success(teachers);
    }

    @Operation(summary = "按院系统计教师数量", description = "统计各院系的教师数量")
    @RequirePermission("edu:teacher:query")
    @GetMapping("/statistics/by-department")
    public ApiResult<List<Object>> countTeachersByDepartment() {
        List<Object> statistics = teacherService.countTeachersByDepartment();
        return ApiResult.success(statistics);
    }
}
