package com.smartcampus.edu.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.edu.dto.MajorChangeApprovalDTO;
import com.smartcampus.edu.dto.MajorChangeRequestDTO;
import com.smartcampus.edu.entity.MajorChangeRecord;
import com.smartcampus.edu.service.MajorChangeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 转专业管理Controller
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 转专业申请与审批接口
 */
@Tag(name = "转专业管理", description = "转专业申请与审批")
@RestController
@RequestMapping("/api/major-changes")
@RequiredArgsConstructor
public class MajorChangeController {

    private final MajorChangeService majorChangeService;

    @Operation(summary = "申请转专业", description = "学生提交转专业申请")
    @PostMapping
    @PreAuthorize("hasAuthority('edu:major-change:apply')")
    public ApiResult<MajorChangeRecord> requestMajorChange(@Valid @RequestBody MajorChangeRequestDTO dto) {
        MajorChangeRecord record = new MajorChangeRecord();
        BeanUtils.copyProperties(dto, record);
        
        MajorChangeRecord result = majorChangeService.requestMajorChange(record);
        return ApiResult.success(result);
    }

    @Operation(summary = "审批转专业", description = "教务人员审批转专业申请")
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('edu:major-change:approve')")
    public ApiResult<Void> approveMajorChange(
            @Parameter(description = "记录ID", required = true) @PathVariable Long id,
            @Valid @RequestBody MajorChangeApprovalDTO dto) {
        majorChangeService.approveMajorChange(id, dto.getApprovalStatus(), dto.getApprovalComment());
        return ApiResult.success();
    }

    @Operation(summary = "查询学生转专业记录", description = "查询指定学生的转专业记录")
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAuthority('edu:major-change:query')")
    public ApiResult<List<MajorChangeRecord>> getRecordsByStudentId(
            @Parameter(description = "学生ID", required = true) @PathVariable Long studentId) {
        List<MajorChangeRecord> records = majorChangeService.getRecordsByStudentId(studentId);
        return ApiResult.success(records);
    }

    @Operation(summary = "查询待审批记录", description = "查询所有待审批的转专业记录")
    @GetMapping("/pending")
    @PreAuthorize("hasAuthority('edu:major-change:query')")
    public ApiResult<List<MajorChangeRecord>> getPendingApprovals() {
        List<MajorChangeRecord> records = majorChangeService.getPendingApprovals();
        return ApiResult.success(records);
    }

    @Operation(summary = "查询我的转专业记录", description = "查询当前登录学生的转专业记录")
    @GetMapping("/my")
    @PreAuthorize("hasAuthority('edu:major-change:my')")
    public ApiResult<List<MajorChangeRecord>> getMyRecords() {
        Long currentUserId = com.smartcampus.common.util.security.SecurityUtils.getCurrentUserId();
        // 注意：这里假设studentId = userId，实际应该查询StudentProfile获取
        List<MajorChangeRecord> records = majorChangeService.getRecordsByStudentId(currentUserId);
        return ApiResult.success(records);
    }
}
