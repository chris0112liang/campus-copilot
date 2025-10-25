package com.smartcampus.sfa.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.sfa.dto.ScholarshipApplicationCreateDTO;
import com.smartcampus.sfa.dto.ScholarshipApplicationQueryDTO;
import com.smartcampus.sfa.entity.ScholarshipApplication;
import com.smartcampus.sfa.service.ScholarshipApplicationService;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 奖学金申请Controller
 *
 * @author BaSui
 * @date 2025-10-17
 */
@RestController
@RequestMapping("/api/sfa/applications")
@RequiredArgsConstructor
@Tag(name = "奖学金申请管理", description = "学生提交申请、查询申请、取消申请等操作")
public class ScholarshipApplicationController {

    private final ScholarshipApplicationService applicationService;

    @PostMapping
    @PreAuthorize("hasAuthority('sfa:application:submit')")
    @Operation(summary = "学生提交申请", description = "学生提交奖学金申请")
    public ApiResult<Long> submitApplication(@Valid @RequestBody ScholarshipApplicationCreateDTO createDTO) {
        Long applicationId = applicationService.submitApplication(createDTO);
        return ApiResult.success("提交申请成功", applicationId);
    }

    @GetMapping("/my")
    @PreAuthorize("hasAuthority('sfa:application:query')")
    @Operation(summary = "查询我的申请记录", description = "学生查询自己的奖学金申请记录")
    public ApiResult<List<ScholarshipApplication>> getMyApplications(
            @Parameter(description = "学生ID", required = true) @RequestParam Long studentId,
            @Parameter(description = "学年") @RequestParam(required = false) String academicYear,
            @Parameter(description = "学期") @RequestParam(required = false) String semester) {
        List<ScholarshipApplication> applications = applicationService.getMyApplications(studentId, academicYear, semester);
        return ApiResult.success(applications);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('sfa:application:query')")
    @Operation(summary = "分页查询申请记录", description = "管理员分页查询所有奖学金申请记录")
    public ApiResult<IPage<ScholarshipApplication>> pageApplications(
            @ModelAttribute ScholarshipApplicationQueryDTO queryDTO,
            @Parameter(description = "页码", required = true) @RequestParam(defaultValue = "1") int pageNum,
            @Parameter(description = "每页数量", required = true) @RequestParam(defaultValue = "10") int pageSize) {
        IPage<ScholarshipApplication> page = applicationService.pageApplications(queryDTO, pageNum, pageSize);
        return ApiResult.success(page);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('sfa:application:query')")
    @Operation(summary = "查询申请详情", description = "根据ID查询奖学金申请详细信息")
    public ApiResult<ScholarshipApplication> getApplicationById(
            @Parameter(description = "申请ID", required = true) @PathVariable Long id) {
        ScholarshipApplication application = applicationService.getApplicationById(id);
        return ApiResult.success(application);
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('sfa:application:cancel')")
    @Operation(summary = "取消申请", description = "学生取消自己的奖学金申请（仅待审核状态可取消）")
    public ApiResult<Void> cancelApplication(
            @Parameter(description = "申请ID", required = true) @PathVariable Long id,
            @Parameter(description = "学生ID（权限验证）", required = true) @RequestParam Long studentId) {
        applicationService.cancelApplication(id, studentId);
        return ApiResult.success("取消申请成功", null);
    }
}
