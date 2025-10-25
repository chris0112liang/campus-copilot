package com.smartcampus.library.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.library.dto.SeatReserveDTO;
import com.smartcampus.library.service.SeatReservationService;
import com.smartcampus.library.vo.SeatMapVO;
import com.smartcampus.library.vo.SeatReservationVO;
import com.smartcampus.library.vo.SeatStatisticsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

/**
 * 座位预约控制器
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 提供座位预约、签到、签退、实时座位图等API接口
 */
@RestController
@RequestMapping("/api/seats")
@Tag(name = "座位预约", description = "座位预约、签到、签退等接口")
@RequiredArgsConstructor
public class SeatController {

    private final SeatReservationService seatReservationService;

    /**
     * 座位图
     */
    @GetMapping("/map")
    @Operation(summary = "实时座位图", description = "获取阅览室的实时座位状态图")
    public ApiResult<SeatMapVO> getSeatMap(@RequestParam(required = false) Long roomId,
                                           @RequestParam(required = false) String floor) {
        SeatMapVO seatMap = seatReservationService.getSeatMap(roomId, floor);
        return ApiResult.success(seatMap);
    }

    /**
     * 预约座位
     */
    @PostMapping("/reserve")
    @Operation(summary = "预约座位", description = "预约阅览室座位")
    @PreAuthorize("hasAuthority('library:seat:reserve')")
    public ApiResult<Long> reserveSeat(@Validated @RequestBody SeatReserveDTO reserveDTO) {
        Long reservationId = seatReservationService.reserve(reserveDTO);
        return ApiResult.success(reservationId);
    }

    /**
     * 签到
     */
    @PostMapping("/checkin")
    @Operation(summary = "扫码签到", description = "扫描座位二维码进行签到")
    @PreAuthorize("hasAuthority('library:seat:checkin')")
    public ApiResult<Map<String, Object>> checkIn(@RequestParam Long reservationId,
                                                  @RequestParam String qrCode) {
        Map<String, Object> result = seatReservationService.checkIn(reservationId, qrCode);
        return ApiResult.success(result);
    }

    /**
     * 签退
     */
    @PostMapping("/checkout")
    @Operation(summary = "离开签退", description = "离开座位时签退")
    @PreAuthorize("hasAuthority('library:seat:checkout')")
    public ApiResult<Map<String, Object>> checkOut(@RequestParam Long reservationId) {
        Map<String, Object> result = seatReservationService.checkOut(reservationId);
        return ApiResult.success(result);
    }

    /**
     * 暂离
     */
    @PostMapping("/leave")
    @Operation(summary = "临时离开", description = "临时离开座位（保留预约）")
    @PreAuthorize("hasAuthority('library:seat:leave')")
    public ApiResult<Map<String, Object>> temporaryLeave(@RequestParam Long reservationId,
                                                         @RequestParam(defaultValue = "30") Integer minutes) {
        Map<String, Object> result = seatReservationService.temporaryLeave(reservationId, minutes);
        return ApiResult.success(result);
    }

    /**
     * 取消预约
     */
    @DeleteMapping("/reserve/{id}")
    @Operation(summary = "取消预约")
    @PreAuthorize("hasAuthority('library:seat:cancel')")
    public ApiResult<Void> cancelReservation(@PathVariable Long id,
                                            @RequestParam(required = false) String reason) {
        seatReservationService.cancelReservation(id, reason);
        return ApiResult.success();
    }

    /**
     * 我的预约
     */
    @GetMapping("/my-reservations")
    @Operation(summary = "我的预约", description = "查询我的座位预约记录")
    @PreAuthorize("hasAuthority('library:seat:my-reservations')")
    public ApiResult<List<SeatReservationVO>> getMyReservations(@RequestParam Long userId,
                                                                @RequestParam(required = false) String status) {
        List<SeatReservationVO> reservations = seatReservationService.getMyReservations(userId, status);
        return ApiResult.success(reservations);
    }

    /**
     * 使用记录
     */
    @GetMapping("/history")
    @Operation(summary = "使用历史", description = "查询座位使用历史记录")
    @PreAuthorize("hasAuthority('library:seat:history')")
    public ApiResult<Page<SeatReservationVO>> getSeatHistory(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<SeatReservationVO> history = seatReservationService.getSeatHistory(userId, pageNum, pageSize);
        return ApiResult.success(history);
    }

    /**
     * 违约记录
     */
    @GetMapping("/violations")
    @Operation(summary = "违约记录", description = "查询用户的违约记录")
    @PreAuthorize("hasAuthority('library:seat:violations')")
    public ApiResult<List<Map<String, Object>>> getViolations(@RequestParam Long userId) {
        List<Map<String, Object>> violations = seatReservationService.getViolations(userId);
        return ApiResult.success(violations);
    }

    /**
     * 黑名单查询
     */
    @GetMapping("/blacklist")
    @Operation(summary = "黑名单查询", description = "查询座位预约黑名单")
    @PreAuthorize("hasAuthority('library:seat:blacklist')")
    public ApiResult<Page<Map<String, Object>>> getBlacklist(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Map<String, Object>> blacklist = seatReservationService.getBlacklist(pageNum, pageSize);
        return ApiResult.success(blacklist);
    }

    /**
     * 座位统计
     */
    @GetMapping("/statistics")
    @Operation(summary = "使用统计", description = "获取座位使用统计数据")
    @PreAuthorize("hasAuthority('library:seat:statistics')")
    public ApiResult<SeatStatisticsVO> getStatistics(
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) String date) {
        SeatStatisticsVO statistics = seatReservationService.getStatistics(roomId, date);
        return ApiResult.success(statistics);
    }

    /**
     * 阅览室列表
     */
    @GetMapping("/rooms")
    @Operation(summary = "阅览室列表", description = "获取所有阅览室信息")
    public ApiResult<List<Map<String, Object>>> getRooms(
            @RequestParam(required = false) String status) {
        List<Map<String, Object>> rooms = seatReservationService.getRooms(status);
        return ApiResult.success(rooms);
    }

    /**
     * 快速预约（推荐座位）
     */
    @PostMapping("/quick-reserve")
    @Operation(summary = "快速预约", description = "系统自动推荐并预约座位")
    @PreAuthorize("hasAuthority('library:seat:reserve')")
    public ApiResult<Long> quickReserve(@RequestParam Long userId,
                                        @RequestParam(required = false) Long roomId,
                                        @RequestParam String date,
                                        @RequestParam String startTime,
                                        @RequestParam String endTime) {
        Long reservationId = seatReservationService.quickReserve(userId, roomId, date, startTime, endTime);
        return ApiResult.success(reservationId);
    }
}