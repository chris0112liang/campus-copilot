package com.smartcampus.edu.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.annotation.OperationLog;
import com.smartcampus.common.core.annotation.RateLimit;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.dto.ApproveDTO;
import com.smartcampus.edu.dto.EnrollDTO;
import com.smartcampus.edu.dto.WithdrawDTO;
import com.smartcampus.edu.entity.Enrollment;
import com.smartcampus.edu.service.EnrollmentService;
import com.smartcampus.edu.vo.EnrollmentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 选课管理API
 *
 * @author BaSui
 * @date 2025-10-08
 */
@Tag(name = "选课管理")
@RestController
@RequestMapping("/api/edu/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @RequirePermission("edu:enrollment:enroll")
    @RateLimit(count = 10, time = 60, limitType = RateLimit.LimitType.USER) // 每个用户60秒内最多选课10次
    @OperationLog(module = "选课管理", type = "INSERT", description = "学生选课")
    @PostMapping("/enroll")
    @Operation(summary = "学生选课")
    public ApiResult<Void> enroll(@Valid @RequestBody EnrollDTO enrollDTO) {
        enrollmentService.enroll(enrollDTO);
        return ApiResult.success();
    }

    @RequirePermission("edu:enrollment:withdraw")
    @OperationLog(module = "选课管理", type = "DELETE", description = "学生退课")
    @PostMapping("/withdraw")
    @Operation(summary = "学生退课")
    public ApiResult<Void> withdraw(@Valid @RequestBody WithdrawDTO withdrawDTO) {
        enrollmentService.withdraw(withdrawDTO);
        return ApiResult.success();
    }

    @RequirePermission("edu:enrollment:approve")
    @OperationLog(module = "选课管理", type = "UPDATE", description = "教务审核选课")
    @PostMapping("/approve")
    @Operation(summary = "教务审核选课")
    public ApiResult<Void> approve(@Valid @RequestBody ApproveDTO approveDTO) {
        enrollmentService.approve(approveDTO);
        return ApiResult.success();
    }

    @RequirePermission("edu:enrollment:query")
    @GetMapping("/my")
    @Operation(summary = "查询我的选课")
    public ApiResult<PageResult<EnrollmentVO>> getMyEnrollments(Page<Enrollment> page) {
        PageResult<EnrollmentVO> pageResult = enrollmentService.getMyEnrollments(page);
        return ApiResult.success(pageResult);
    }

    @RequirePermission("edu:enrollment:query")
    @GetMapping("/page")
    @Operation(summary = "分页查询选课记录")
    public ApiResult<PageResult<EnrollmentVO>> page(Page<Enrollment> page) {
        PageResult<EnrollmentVO> pageResult = enrollmentService.pageQuery(page);
        return ApiResult.success(pageResult);
    }
}