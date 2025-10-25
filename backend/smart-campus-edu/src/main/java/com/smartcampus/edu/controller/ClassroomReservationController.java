package com.smartcampus.edu.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.core.annotation.OperationLog;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.dto.ClassroomReservationDTO;
import com.smartcampus.edu.dto.ReservationApproveDTO;
import com.smartcampus.edu.entity.ClassroomReservation;
import com.smartcampus.edu.service.ClassroomReservationService;
import com.smartcampus.edu.vo.ClassroomReservationVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDate;
import java.util.List;

/**
 * 教室预约Controller
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 教室预约管理API
 */
@Tag(name = "教室预约管理", description = "教室预约申请、审批、查询相关接口")
@RestController
@RequestMapping("/api/edu/classroom-reservations")
@RequiredArgsConstructor
public class ClassroomReservationController {

    private final ClassroomReservationService reservationService;

    /**
     * 创建预约申请
     *
     * @param dto 预约信息
     * @return 预约ID
     */
    @PostMapping
    @Operation(summary = "创建预约申请", description = "提交教室预约申请（待审批）")
    @RequirePermission("edu:reservation:create")
    @OperationLog(module = "教室预约", type = "INSERT", description = "创建预约申请")
    public ApiResult<Long> createReservation(@Valid @RequestBody ClassroomReservationDTO dto) {
        ClassroomReservation reservation = new ClassroomReservation();
        BeanUtils.copyProperties(dto, reservation);

        Long userId = getCurrentUserId();
        Long id = reservationService.createReservation(reservation, userId);

    return ApiResult.success("预约申请已提交，等待审批", id);
    }

    /**
     * 取消预约
     *
     * @param id 预约ID
     * @return 操作结果
     */
    @PostMapping("/{id}/cancel")
    @Operation(summary = "取消预约", description = "申请人取消预约（待审批或已通过的可以取消）")
    @RequirePermission("edu:reservation:update")
    @OperationLog(module = "教室预约", type = "UPDATE", description = "取消预约")
    public ApiResult<Void> cancelReservation(
            @Parameter(description = "预约ID", required = true) @PathVariable Long id) {
        Long userId = getCurrentUserId();
        reservationService.cancelReservation(id, userId);
        return ApiResult.success("预约已取消", null);
    }

    /**
     * 审批预约
     *
     * @param dto 审批信息
     * @return 操作结果
     */
    @PostMapping("/approve")
    @Operation(summary = "审批预约", description = "管理员/教务审批预约申请")
    @RequirePermission("edu:reservation:approve")
    @OperationLog(module = "教室预约", type = "UPDATE", description = "审批预约")
    public ApiResult<Void> approveReservation(@Valid @RequestBody ReservationApproveDTO dto) {
        Long userId = getCurrentUserId();
        reservationService.approveReservation(
                dto.getReservationId(),
                dto.getApproved(),
                userId,
                dto.getApproveRemark()
        );

        String message = dto.getApproved() ? "预约审批通过" : "预约审批已拒绝";
        return ApiResult.success(message, null);
    }

    /**
     * 完成预约
     *
     * @param id 预约ID
     * @param feedback 使用反馈
     * @return 操作结果
     */
    @PostMapping("/{id}/complete")
    @Operation(summary = "完成预约", description = "标记预约为已完成并填写使用反馈")
    @RequirePermission("edu:reservation:update")
    @OperationLog(module = "教室预约", type = "UPDATE", description = "完成预约")
    public ApiResult<Void> completeReservation(
            @Parameter(description = "预约ID", required = true) @PathVariable Long id,
            @Parameter(description = "使用反馈", required = false) @RequestParam(required = false) String feedback) {
        reservationService.completeReservation(id, feedback);
        return ApiResult.success("预约已标记完成", null);
    }

    /**
     * 分页查询预约记录
     *
     * @param page 页码
     * @param size 每页大小
     * @param classroomId 教室ID
     * @param status 状态
     * @param applyBy 申请人ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 预约分页列表
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询预约记录", description = "支持按教室、状态、申请人、日期范围查询")
    @RequirePermission("edu:reservation:query")
    public ApiResult<PageResult<ClassroomReservationVO>> getReservationPage(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "教室ID", required = false) @RequestParam(required = false) Long classroomId,
            @Parameter(description = "状态（0-待审批，1-已通过，2-已拒绝，3-已取消，4-已完成）", required = false) @RequestParam(required = false) Integer status,
            @Parameter(description = "申请人ID", required = false) @RequestParam(required = false) Long applyBy,
            @Parameter(description = "开始日期", required = false) @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "结束日期", required = false) @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        Page<ClassroomReservation> pageParam = new Page<>(page, size);
        Page<ClassroomReservationVO> result = reservationService.getReservationPage(
                pageParam, classroomId, status, applyBy, startDate, endDate
        );

        PageResult<ClassroomReservationVO> pageResult = PageResult.<ClassroomReservationVO>builder()
                .total(result.getTotal())
                .records(result.getRecords())
                .build();

        return ApiResult.success(pageResult);
    }

    /**
     * 查询预约详情
     *
     * @param id 预约ID
     * @return 预约详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询预约详情", description = "根据ID查询预约详细信息")
    @RequirePermission("edu:reservation:query")
    public ApiResult<ClassroomReservationVO> getReservationById(
            @Parameter(description = "预约ID", required = true) @PathVariable Long id) {
        ClassroomReservationVO vo = reservationService.getReservationById(id);
        return ApiResult.success(vo);
    }

    /**
     * 查询我的预约记录
     *
     * @param status 状态
     * @return 我的预约列表
     */
    @GetMapping("/my")
    @Operation(summary = "查询我的预约记录", description = "查询当前登录用户的预约记录")
    @RequirePermission("edu:reservation:query")
    public ApiResult<List<ClassroomReservationVO>> getMyReservations(
            @Parameter(description = "状态（可选）", required = false) @RequestParam(required = false) Integer status) {
        Long userId = getCurrentUserId();
        List<ClassroomReservationVO> reservations = reservationService.getMyReservations(userId, status);
        return ApiResult.success(reservations);
    }

    /**
     * 查询待审批预约列表
     *
     * @return 待审批预约列表
     */
    @GetMapping("/pending")
    @Operation(summary = "查询待审批预约列表", description = "查询所有待审批的预约申请（管理员使用）")
    @RequirePermission("edu:reservation:query")
    public ApiResult<List<ClassroomReservationVO>> getPendingReservations() {
        List<ClassroomReservationVO> reservations = reservationService.getPendingReservations();
        return ApiResult.success(reservations);
    }

    /**
     * 检查预约冲突
     *
     * @param classroomId 教室ID
     * @param reservationDate 预约日期
     * @param periodStart 开始节次
     * @param periodEnd 结束节次
     * @return 是否存在冲突
     */
    @GetMapping("/check-conflict")
    @Operation(summary = "检查预约冲突", description = "检查指定时间段是否已被预约")
    @RequirePermission("edu:reservation:query")
    public ApiResult<Boolean> checkConflict(
            @Parameter(description = "教室ID", required = true) @RequestParam Long classroomId,
            @Parameter(description = "预约日期", required = true) @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate reservationDate,
            @Parameter(description = "开始节次", required = true) @RequestParam Integer periodStart,
            @Parameter(description = "结束节次", required = true) @RequestParam Integer periodEnd
    ) {
        boolean hasConflict = reservationService.checkReservationConflict(
                classroomId, reservationDate, periodStart, periodEnd, null
        );
        return ApiResult.success(hasConflict);
    }

    /**
     * 查询教室已预约时段
     *
     * @param classroomId 教室ID
     * @param reservationDate 预约日期
     * @return 已预约时段列表
     */
    @GetMapping("/reserved-periods")
    @Operation(summary = "查询教室已预约时段", description = "查询教室在指定日期的所有已预约时段")
    @RequirePermission("edu:reservation:query")
    public ApiResult<List<ClassroomReservation>> getReservedPeriods(
            @Parameter(description = "教室ID", required = true) @RequestParam Long classroomId,
            @Parameter(description = "预约日期", required = true) @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate reservationDate
    ) {
        List<ClassroomReservation> periods = reservationService.getReservedPeriods(classroomId, reservationDate);
        return ApiResult.success(periods);
    }

    /**
     * 删除预约记录
     *
     * @param id 预约ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除预约记录", description = "删除预约记录（管理员使用）")
    @RequirePermission("edu:reservation:delete")
    @OperationLog(module = "教室预约", type = "DELETE", description = "删除预约记录")
    public ApiResult<Void> deleteReservation(
            @Parameter(description = "预约ID", required = true) @PathVariable Long id) {
        reservationService.deleteReservation(id);
        return ApiResult.success("预约记录已删除", null);
    }

    /**
     * 获取当前登录用户ID
     *
     * @return 用户ID
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("用户未登录");
        }
        return Long.parseLong(authentication.getName());
    }
}
