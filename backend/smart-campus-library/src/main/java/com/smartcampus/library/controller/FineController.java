package com.smartcampus.library.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.library.dto.FinePayDTO;
import com.smartcampus.library.dto.FineQueryDTO;
import com.smartcampus.library.service.FineService;
import com.smartcampus.library.vo.CreditScoreVO;
import com.smartcampus.library.vo.FineStatisticsVO;
import com.smartcampus.library.vo.FineVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

/**
 * 罚款管理控制器
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 提供图书逾期罚款、缴费、信用积分等API接口
 */
@RestController
@RequestMapping("/api/fines")
@Tag(name = "罚款管理", description = "图书逾期罚款、缴费、信用积分等接口")
@RequiredArgsConstructor
public class FineController {

    private final FineService fineService;

    /**
     * 罚款列表
     */
    @GetMapping
    @Operation(summary = "罚款记录", description = "分页查询罚款记录")
    @PreAuthorize("hasAuthority('library:fine:list')")
    public ApiResult<Page<FineVO>> getFines(FineQueryDTO queryDTO) {
        Page<FineVO> fines = fineService.pageFines(queryDTO);
        return ApiResult.success(fines);
    }

    /**
     * 罚款详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "罚款详情", description = "获取罚款详细信息")
    @PreAuthorize("hasAuthority('library:fine:detail')")
    public ApiResult<FineVO> getFineDetail(@PathVariable Long id) {
        FineVO fine = fineService.getFineById(id);
        return ApiResult.success(fine);
    }

    /**
     * 缴纳罚款
     */
    @PostMapping("/{id}/pay")
    @Operation(summary = "在线缴费", description = "在线缴纳图书逾期罚款")
    @PreAuthorize("hasAuthority('library:fine:pay')")
    public ApiResult<Map<String, Object>> payFine(@PathVariable Long id,
                                                  @Validated @RequestBody FinePayDTO payDTO) {
        Map<String, Object> result = fineService.payFine(id, payDTO);
        return ApiResult.success(result);
    }

    /**
     * 罚款统计
     */
    @GetMapping("/statistics")
    @Operation(summary = "罚款统计", description = "获取罚款统计数据")
    @PreAuthorize("hasAuthority('library:fine:statistics')")
    public ApiResult<FineStatisticsVO> getFineStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Long userId) {
        FineStatisticsVO statistics = fineService.getStatistics(startDate, endDate, userId);
        return ApiResult.success(statistics);
    }

    /**
     * 欠费查询
     */
    @GetMapping("/outstanding")
    @Operation(summary = "未缴罚款", description = "查询未缴纳的罚款")
    @PreAuthorize("hasAuthority('library:fine:outstanding')")
    public ApiResult<List<FineVO>> getOutstandingFines(
            @RequestParam(required = false) Long userId) {
        List<FineVO> outstandingFines = fineService.getOutstandingFines(userId);
        return ApiResult.success(outstandingFines);
    }

    /**
     * 信用积分查询
     */
    @GetMapping("/credit")
    @Operation(summary = "信用分查询", description = "查询用户的图书馆信用积分")
    @PreAuthorize("hasAuthority('library:fine:credit')")
    public ApiResult<CreditScoreVO> getCreditScore(@RequestParam Long userId) {
        CreditScoreVO creditScore = fineService.getCreditScore(userId);
        return ApiResult.success(creditScore);
    }

    /**
     * 批量创建罚款（管理员）
     */
    @PostMapping("/batch")
    @Operation(summary = "批量创建罚款", description = "管理员批量创建罚款记录")
    @PreAuthorize("hasAuthority('library:fine:batch-create')")
    public ApiResult<Map<String, Object>> batchCreateFines(
            @Validated @RequestBody List<FineVO> fineList) {
        Map<String, Object> result = fineService.batchCreateFines(fineList);
        return ApiResult.success(result);
    }

    /**
     * 减免罚款
     */
    @PutMapping("/{id}/reduce")
    @Operation(summary = "减免罚款", description = "管理员减免部分或全部罚款")
    @PreAuthorize("hasAuthority('library:fine:reduce')")
    public ApiResult<Void> reduceFine(@PathVariable Long id,
                                      @RequestParam Double reduceAmount,
                                      @RequestParam String reason) {
        fineService.reduceFine(id, reduceAmount, reason);
        return ApiResult.success();
    }

    /**
     * 罚款提醒
     */
    @PostMapping("/remind")
    @Operation(summary = "发送罚款提醒", description = "向用户发送罚款缴纳提醒")
    @PreAuthorize("hasAuthority('library:fine:remind')")
    public ApiResult<Integer> sendFineReminders(
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "7") Integer overdueDays) {
        int count = fineService.sendReminders(userId, overdueDays);
        return ApiResult.success(count);
    }

    /**
     * 导出罚款记录
     */
    @GetMapping("/export")
    @Operation(summary = "导出罚款记录", description = "导出罚款记录Excel")
    @PreAuthorize("hasAuthority('library:fine:export')")
    public ApiResult<String> exportFines(FineQueryDTO queryDTO) {
        String downloadUrl = fineService.exportFines(queryDTO);
        return ApiResult.success(downloadUrl);
    }
}