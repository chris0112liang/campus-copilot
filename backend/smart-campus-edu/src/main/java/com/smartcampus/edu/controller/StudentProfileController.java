package com.smartcampus.edu.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.dto.StudentProfileDTO;
import com.smartcampus.edu.service.StudentProfileService;
import com.smartcampus.edu.vo.StudentProfileVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 学生档案管理控制器
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供学生档案的CRUD、查询、统计等接口
 */
@RestController
@RequestMapping("/api/student-profiles")
@RequiredArgsConstructor
@Tag(name = "学生档案管理", description = "学生档案的增删改查、查询、统计等接口")
public class StudentProfileController {

    private final StudentProfileService profileService;

    @GetMapping("/page")
    @RequirePermission("edu:studentProfile:query")
    @Operation(summary = "分页查询学生档案", description = "支持按专业、年级、状态、关键词筛选")
    public ApiResult<PageResult<StudentProfileVO>> pageQuery(
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "专业ID（可选）")
            @RequestParam(required = false) Long majorId,
            @Parameter(description = "年级（可选）", example = "2024")
            @RequestParam(required = false) Integer grade,
            @Parameter(description = "学籍状态（可选，1-在读，2-休学，3-退学，4-毕业）")
            @RequestParam(required = false) Integer status,
            @Parameter(description = "搜索关键词（学号/身份证，可选）")
            @RequestParam(required = false) String keyword) {

        Page<Object> page = new Page<>(current, size);
        PageResult<StudentProfileVO> result = profileService.pageQuery(page, majorId, grade, status, keyword);
        return ApiResult.success(result);
    }

    @GetMapping("/student/{studentId}")
    @RequirePermission("edu:studentProfile:query")
    @Operation(summary = "根据学生ID查询档案详情", description = "查询指定学生的档案详细信息")
    public ApiResult<StudentProfileVO> getByStudentId(
            @Parameter(description = "学生ID", required = true)
            @PathVariable Long studentId) {
        StudentProfileVO profile = profileService.getByStudentId(studentId);
        return ApiResult.success(profile);
    }

    @GetMapping("/student-no/{studentNo}")
    @RequirePermission("edu:studentProfile:query")
    @Operation(summary = "根据学号查询档案", description = "通过学号查询学生档案")
    public ApiResult<StudentProfileVO> getByStudentNo(
            @Parameter(description = "学号", required = true)
            @PathVariable String studentNo) {
        StudentProfileVO profile = profileService.getByStudentNo(studentNo);
        return ApiResult.success(profile);
    }

    @PostMapping
    @RequirePermission("edu:studentProfile:create")
    @Operation(summary = "创建学生档案", description = "新增一条学生档案记录")
    public ApiResult<StudentProfileVO> create(
            @Valid @RequestBody StudentProfileDTO dto) {
        StudentProfileVO profile = profileService.create(dto);
        return ApiResult.success(profile);
    }

    @PutMapping("/{studentId}")
    @RequirePermission("edu:studentProfile:update")
    @Operation(summary = "更新学生档案", description = "修改指定学生的档案信息")
    public ApiResult<StudentProfileVO> update(
            @Parameter(description = "学生ID", required = true)
            @PathVariable Long studentId,
            @Valid @RequestBody StudentProfileDTO dto) {
        StudentProfileVO profile = profileService.update(studentId, dto);
        return ApiResult.success(profile);
    }

    @DeleteMapping("/{studentId}")
    @RequirePermission("edu:studentProfile:delete")
    @Operation(summary = "删除学生档案", description = "删除指定学生的档案记录")
    public ApiResult<Void> delete(
            @Parameter(description = "学生ID", required = true)
            @PathVariable Long studentId) {
        profileService.delete(studentId);
        return ApiResult.success();
    }

    @DeleteMapping("/batch")
    @RequirePermission("edu:studentProfile:delete")
    @Operation(summary = "批量删除学生档案", description = "批量删除多个学生的档案记录")
    public ApiResult<Void> batchDelete(
            @Parameter(description = "学生ID列表", required = true)
            @RequestBody List<Long> studentIds) {
        profileService.batchDelete(studentIds);
        return ApiResult.success();
    }

    @PutMapping("/{studentId}/status")
    @RequirePermission("edu:studentProfile:update")
    @Operation(summary = "更新学籍状态", description = "修改学生的学籍状态（1-在读，2-休学，3-退学，4-毕业）")
    public ApiResult<Void> updateStatus(
            @Parameter(description = "学生ID", required = true)
            @PathVariable Long studentId,
            @Parameter(description = "学籍状态（1-在读，2-休学，3-退学，4-毕业）", required = true)
            @RequestParam Integer status) {
        profileService.updateStatus(studentId, status);
        return ApiResult.success();
    }

    @GetMapping("/count")
    @RequirePermission("edu:studentProfile:query")
    @Operation(summary = "统计学生数量", description = "按条件统计学生档案数量")
    public ApiResult<Long> count(
            @Parameter(description = "专业ID（可选）")
            @RequestParam(required = false) Long majorId,
            @Parameter(description = "年级（可选）", example = "2024")
            @RequestParam(required = false) Integer grade,
            @Parameter(description = "学籍状态（可选）")
            @RequestParam(required = false) Integer status) {
        long count = profileService.count(majorId, grade, status);
        return ApiResult.success(count);
    }

    @GetMapping("/graduating")
    @RequirePermission("edu:studentProfile:query")
    @Operation(summary = "查询即将毕业的学生", description = "查询当前第4年级、在读状态的学生列表")
    public ApiResult<List<StudentProfileVO>> getGraduatingStudents() {
        List<StudentProfileVO> students = profileService.getGraduatingStudents();
        return ApiResult.success(students);
    }

    @GetMapping("/my")
    @RequirePermission("edu:studentProfile:query")
    @Operation(summary = "查询我的档案", description = "查询当前登录学生的档案信息")
    public ApiResult<StudentProfileVO> getMyProfile() {
        StudentProfileVO profile = profileService.getMyProfile();
        return ApiResult.success(profile);
    }

    @PutMapping("/my")
    @RequirePermission("edu:studentProfile:update")
    @Operation(summary = "更新我的档案", description = "学生更新自己的档案信息（仅限联系方式等）")
    public ApiResult<StudentProfileVO> updateMyProfile(
            @Valid @RequestBody StudentProfileDTO dto) {
        StudentProfileVO profile = profileService.updateMyProfile(dto);
        return ApiResult.success(profile);
    }
}
