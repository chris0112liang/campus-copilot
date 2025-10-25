package com.smartcampus.library.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.library.dto.BorrowDTO;
import com.smartcampus.library.dto.BorrowQueryDTO;
import com.smartcampus.library.dto.ReturnDTO;
import com.smartcampus.library.service.BorrowService;
import com.smartcampus.library.vo.BorrowRecordVO;
import com.smartcampus.library.vo.BorrowStatisticsVO;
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
 * 借阅管理控制器
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 提供图书借阅、归还、续借、预约等API接口
 */
@RestController
@RequestMapping("/api/borrow")
@Tag(name = "借阅管理", description = "图书借阅、归还、续借、预约等接口")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;

    /**
     * 借书
     */
    @PostMapping
    @Operation(summary = "借出图书", description = "办理图书借阅手续")
    @PreAuthorize("hasAuthority('library:borrow:borrow')")
    public ApiResult<Long> borrowBook(@Validated @RequestBody BorrowDTO borrowDTO) {
        Long recordId = borrowService.borrowBook(borrowDTO);
        return ApiResult.success(recordId);
    }

    /**
     * 还书
     */
    @PostMapping("/return")
    @Operation(summary = "归还图书", description = "办理图书归还手续")
    @PreAuthorize("hasAuthority('library:borrow:return')")
    public ApiResult<Map<String, Object>> returnBook(@Validated @RequestBody ReturnDTO returnDTO) {
        Map<String, Object> result = borrowService.returnBook(returnDTO);
        return ApiResult.success(result);
    }

    /**
     * 续借
     */
    @PostMapping("/renew")
    @Operation(summary = "续借图书", description = "办理图书续借手续")
    @PreAuthorize("hasAuthority('library:borrow:renew')")
    public ApiResult<Map<String, Object>> renewBook(@RequestParam Long borrowId,
                                                    @RequestParam(defaultValue = "30") Integer days) {
        Map<String, Object> result = borrowService.renewBook(borrowId, days);
        return ApiResult.success(result);
    }

    /**
     * 预约图书
     */
    @PostMapping("/reserve")
    @Operation(summary = "预约图书", description = "预约已借出的图书")
    @PreAuthorize("hasAuthority('library:borrow:reserve')")
    public ApiResult<Long> reserveBook(@RequestParam Long bookId,
                                       @RequestParam Long userId) {
        Long reserveId = borrowService.reserveBook(bookId, userId);
        return ApiResult.success(reserveId);
    }

    /**
     * 取消预约
     */
    @DeleteMapping("/reserve/{id}")
    @Operation(summary = "取消预约")
    @PreAuthorize("hasAuthority('library:borrow:cancel-reserve')")
    public ApiResult<Void> cancelReservation(@PathVariable Long id) {
        borrowService.cancelReservation(id);
        return ApiResult.success();
    }

    /**
     * 借阅记录
     */
    @GetMapping("/records")
    @Operation(summary = "借阅历史", description = "查询用户的借阅历史记录")
    @PreAuthorize("hasAuthority('library:borrow:records')")
    public ApiResult<Page<BorrowRecordVO>> getBorrowRecords(BorrowQueryDTO queryDTO) {
        Page<BorrowRecordVO> records = borrowService.getBorrowRecords(queryDTO);
        return ApiResult.success(records);
    }

    /**
     * 当前借阅
     */
    @GetMapping("/current")
    @Operation(summary = "在借图书", description = "查询用户当前在借的图书")
    @PreAuthorize("hasAuthority('library:borrow:current')")
    public ApiResult<List<BorrowRecordVO>> getCurrentBorrows(@RequestParam Long userId) {
        List<BorrowRecordVO> currentBorrows = borrowService.getCurrentBorrows(userId);
        return ApiResult.success(currentBorrows);
    }

    /**
     * 借阅详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "借阅详情")
    @PreAuthorize("hasAuthority('library:borrow:detail')")
    public ApiResult<BorrowRecordVO> getBorrowDetail(@PathVariable Long id) {
        BorrowRecordVO detail = borrowService.getBorrowDetail(id);
        return ApiResult.success(detail);
    }

    /**
     * 预约队列
     */
    @GetMapping("/queue/{bookId}")
    @Operation(summary = "预约排队", description = "查看图书的预约队列")
    public ApiResult<List<Map<String, Object>>> getReservationQueue(@PathVariable Long bookId) {
        List<Map<String, Object>> queue = borrowService.getReservationQueue(bookId);
        return ApiResult.success(queue);
    }

    /**
     * 借阅排行
     */
    @GetMapping("/ranking")
    @Operation(summary = "借阅排行", description = "获取图书借阅排行榜")
    public ApiResult<List<Map<String, Object>>> getBorrowRanking(
            @RequestParam(defaultValue = "MONTH") String period,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<Map<String, Object>> ranking = borrowService.getBorrowRanking(period, limit);
        return ApiResult.success(ranking);
    }

    /**
     * 到期提醒
     */
    @GetMapping("/due-soon")
    @Operation(summary = "即将到期", description = "获取即将到期的借阅记录")
    @PreAuthorize("hasAuthority('library:borrow:due-soon')")
    public ApiResult<List<BorrowRecordVO>> getDueSoonBooks(
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "7") Integer days) {
        List<BorrowRecordVO> dueSoonBooks = borrowService.getDueSoonBooks(userId, days);
        return ApiResult.success(dueSoonBooks);
    }

    /**
     * 借阅统计
     */
    @GetMapping("/statistics")
    @Operation(summary = "借阅分析", description = "获取借阅统计分析数据")
    @PreAuthorize("hasAuthority('library:borrow:statistics')")
    public ApiResult<BorrowStatisticsVO> getBorrowStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        BorrowStatisticsVO statistics = borrowService.getBorrowStatistics(startDate, endDate);
        return ApiResult.success(statistics);
    }

    /**
     * 借阅证信息
     */
    @GetMapping("/card")
    @Operation(summary = "借阅证信息", description = "获取用户的借阅证信息")
    @PreAuthorize("hasAuthority('library:borrow:card')")
    public ApiResult<Map<String, Object>> getBorrowCard(@RequestParam Long userId) {
        Map<String, Object> cardInfo = borrowService.getBorrowCard(userId);
        return ApiResult.success(cardInfo);
    }

    /**
     * 借阅规则
     */
    @GetMapping("/rules")
    @Operation(summary = "借阅规则", description = "获取图书馆的借阅规则")
    public ApiResult<Map<String, Object>> getBorrowRules() {
        Map<String, Object> rules = borrowService.getBorrowRules();
        return ApiResult.success(rules);
    }

    /**
     * 批量借书
     */
    @PostMapping("/batch")
    @Operation(summary = "批量借阅", description = "批量办理借书手续")
    @PreAuthorize("hasAuthority('library:borrow:batch')")
    public ApiResult<Map<String, Object>> batchBorrow(@Validated @RequestBody List<BorrowDTO> borrowList) {
        Map<String, Object> result = borrowService.batchBorrow(borrowList);
        return ApiResult.success(result);
    }
}