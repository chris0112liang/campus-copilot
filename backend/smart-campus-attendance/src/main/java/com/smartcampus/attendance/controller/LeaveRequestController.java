package com.smartcampus.attendance.controller;

import com.smartcampus.attendance.dto.LeaveRequestCreateDTO;
import com.smartcampus.attendance.service.LeaveRequestService;
import com.smartcampus.attendance.vo.LeaveRequestVO;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.request.PageQuery;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 请假管理接口
 *
 * 艹，这个Controller负责处理请假申请、审批、查询等所有API接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Tag(name = "请假管理", description = "请假申请、审批、取消、查询")
@RestController
@RequestMapping("/api/leave")
@RequiredArgsConstructor
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;

    /**
     * 提交请假申请
     *
     * 艹，学生提交请假申请，系统自动计算请假天数
     *
     * @param dto 请假信息
     * @return 请假申请ID
     */
    @Operation(summary = "提交请假申请", description = "学生提交请假申请，自动计算请假天数")
    @RequirePermission("attendance:leave:create")
    @PostMapping("/create")
    public ApiResult<Long> createLeaveRequest(@Valid @RequestBody LeaveRequestCreateDTO dto) {
        Long leaveId = leaveRequestService.createLeaveRequest(dto);
        return ApiResult.success(leaveId);
    }

    /**
     * 审批请假申请
     *
     * 艹，辅导员/班主任审批学生的请假申请
     *
     * @param id 请假ID
     * @param approved 是否通过
     * @param comment 审批意见
     * @return 操作结果
     */
    @Operation(summary = "审批请假申请", description = "辅导员/班主任审批学生的请假申请")
    @RequirePermission("attendance:leave:approve")
    @PostMapping("/approve/{id}")
    public ApiResult<Void> approveLeaveRequest(
            @Parameter(description = "请假ID") @PathVariable Long id,
            @Parameter(description = "是否通过") @RequestParam Boolean approved,
            @Parameter(description = "审批意见") @RequestParam(required = false) String comment) {
        leaveRequestService.approveLeaveRequest(id, approved, comment);
        return ApiResult.success();
    }

    /**
     * 取消请假申请
     *
     * 艹，学生取消自己的请假申请（只能取消待审批或已通过但未使用的）
     *
     * @param id 请假ID
     * @return 操作结果
     */
    @Operation(summary = "取消请假申请", description = "学生取消自己的请假申请")
    @RequirePermission("attendance:leave:update")
    @PostMapping("/cancel/{id}")
    public ApiResult<Void> cancelLeaveRequest(@PathVariable Long id) {
        leaveRequestService.cancelLeaveRequest(id);
        return ApiResult.success();
    }

    /**
     * 分页查询请假记录（教师端）
     *
     * 艹，教师查看所有学生的请假记录
     *
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @Operation(summary = "分页查询请假记录", description = "教师查询所有学生的请假记录")
    @RequirePermission("attendance:leave:query")
    @GetMapping("/page")
    public ApiResult<PageResult<LeaveRequestVO>> pageQuery(@Valid PageQuery pageQuery) {
        PageResult<LeaveRequestVO> result = leaveRequestService.pageQuery(pageQuery);
        return ApiResult.success(result);
    }

    /**
     * 查询我的请假记录（学生端）
     *
     * 艹，学生查看自己的请假记录
     *
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @Operation(summary = "查询我的请假记录", description = "学生查询自己的请假记录")
    @RequirePermission("attendance:leave:query")
    @GetMapping("/my")
    public ApiResult<PageResult<LeaveRequestVO>> myLeaveRequests(@Valid PageQuery pageQuery) {
        PageResult<LeaveRequestVO> result = leaveRequestService.myLeaveRequests(pageQuery);
        return ApiResult.success(result);
    }

    /**
     * 查询请假详情
     *
     * 艹，查询请假申请的详细信息
     *
     * @param id 请假ID
     * @return 请假详情
     */
    @Operation(summary = "查询请假详情", description = "查询请假申请的详细信息")
    @RequirePermission("attendance:leave:query")
    @GetMapping("/{id}")
    public ApiResult<LeaveRequestVO> getById(@PathVariable Long id) {
        // VO转换已移至Service层
        LeaveRequestVO vo = leaveRequestService.getVOById(id);
        return ApiResult.success(vo);
    }

    /**
     * 删除请假记录
     *
     * 艹，教师删除错误的请假记录
     *
     * @param id 请假ID
     * @return 操作结果
     */
    @Operation(summary = "删除请假记录", description = "教师删除错误的请假记录")
    @RequirePermission("attendance:leave:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        leaveRequestService.removeById(id);
        return ApiResult.success();
    }
}
