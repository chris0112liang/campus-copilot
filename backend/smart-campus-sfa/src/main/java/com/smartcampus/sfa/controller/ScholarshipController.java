package com.smartcampus.sfa.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.sfa.dto.ScholarshipCreateDTO;
import com.smartcampus.sfa.dto.ScholarshipQueryDTO;
import com.smartcampus.sfa.dto.ScholarshipUpdateDTO;
import com.smartcampus.sfa.entity.Scholarship;
import com.smartcampus.sfa.service.ScholarshipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.ModelAttribute;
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
 * 奖学金管理Controller
 *
 * @author BaSui
 * @date 2025-10-17
 */
@RestController
@RequestMapping("/api/sfa/scholarships")
@RequiredArgsConstructor
@Tag(name = "奖学金管理", description = "奖学金的创建、查询、更新、启用、禁用、删除等操作")
public class ScholarshipController {

    private final ScholarshipService scholarshipService;

    @PostMapping
    @PreAuthorize("hasAuthority('sfa:scholarship:create')")
    @Operation(summary = "创建奖学金", description = "创建新的奖学金项目")
    public ApiResult<Long> createScholarship(@Valid @RequestBody ScholarshipCreateDTO createDTO) {
        Long scholarshipId = scholarshipService.createScholarship(createDTO);
        return ApiResult.success("创建成功", scholarshipId);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('sfa:scholarship:query')")
    @Operation(summary = "查询奖学金详情", description = "根据ID查询奖学金详细信息")
    public ApiResult<Scholarship> getScholarshipById(
            @Parameter(description = "奖学金ID", required = true) @PathVariable Long id) {
        Scholarship scholarship = scholarshipService.getScholarshipById(id);
        return ApiResult.success(scholarship);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('sfa:scholarship:query')")
    @Operation(summary = "分页查询奖学金", description = "根据条件分页查询奖学金列表")
    public ApiResult<IPage<Scholarship>> pageScholarships(
            @ModelAttribute ScholarshipQueryDTO queryDTO,
            @Parameter(description = "页码", required = true) @RequestParam(defaultValue = "1") int pageNum,
            @Parameter(description = "每页数量", required = true) @RequestParam(defaultValue = "10") int pageSize) {
        IPage<Scholarship> page = scholarshipService.pageScholarships(queryDTO, pageNum, pageSize);
        return ApiResult.success(page);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('sfa:scholarship:update')")
    @Operation(summary = "更新奖学金", description = "更新奖学金信息")
    public ApiResult<Void> updateScholarship(
            @Parameter(description = "奖学金ID", required = true) @PathVariable Long id,
            @Valid @RequestBody ScholarshipUpdateDTO updateDTO) {
        updateDTO.setId(id);
        scholarshipService.updateScholarship(updateDTO);
        return ApiResult.success("更新成功", null);
    }

    @PutMapping("/{id}/enable")
    @PreAuthorize("hasAuthority('sfa:scholarship:update')")
    @Operation(summary = "启用奖学金", description = "将奖学金状态设置为启用")
    public ApiResult<Void> enableScholarship(
            @Parameter(description = "奖学金ID", required = true) @PathVariable Long id) {
        scholarshipService.enableScholarship(id);
        return ApiResult.success("启用成功", null);
    }

    @PutMapping("/{id}/disable")
    @PreAuthorize("hasAuthority('sfa:scholarship:update')")
    @Operation(summary = "禁用奖学金", description = "将奖学金状态设置为禁用")
    public ApiResult<Void> disableScholarship(
            @Parameter(description = "奖学金ID", required = true) @PathVariable Long id) {
        scholarshipService.disableScholarship(id);
        return ApiResult.success("禁用成功", null);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('sfa:scholarship:delete')")
    @Operation(summary = "删除奖学金", description = "删除奖学金（仅当usedQuota为0时可删除）")
    public ApiResult<Void> deleteScholarship(
            @Parameter(description = "奖学金ID", required = true) @PathVariable Long id) {
        scholarshipService.deleteScholarship(id);
        return ApiResult.success("删除成功", null);
    }

    @GetMapping("/enabled")
    @PreAuthorize("hasAuthority('sfa:scholarship:query')")
    @Operation(summary = "查询所有启用的奖学金", description = "查询指定学年学期的所有启用状态的奖学金")
    public ApiResult<List<Scholarship>> listEnabledScholarships(
            @Parameter(description = "学年", required = true) @RequestParam String academicYear,
            @Parameter(description = "学期", required = true) @RequestParam String semester) {
        List<Scholarship> scholarships = scholarshipService.listEnabledScholarships(academicYear, semester);
        return ApiResult.success(scholarships);
    }

    @GetMapping("/{id}/applicable")
    @PreAuthorize("hasAuthority('sfa:scholarship:query')")
    @Operation(summary = "检查奖学金是否可申请", description = "检查奖学金当前是否处于可申请状态")
    public ApiResult<Boolean> checkApplicable(
            @Parameter(description = "奖学金ID", required = true) @PathVariable Long id) {
        Scholarship scholarship = scholarshipService.getScholarshipById(id);
        boolean applicable = scholarshipService.isScholarshipApplicable(scholarship);
        return ApiResult.success(applicable);
    }
}
