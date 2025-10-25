package com.smartcampus.card.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.card.dto.TransactionQueryDTO;
import com.smartcampus.card.dto.ConsumeDTO;
import com.smartcampus.card.service.CardTransactionService;
import com.smartcampus.card.vo.TransactionStatisticsVO;
import com.smartcampus.card.vo.TransactionVO;
import com.smartcampus.common.model.dto.response.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * 交易记录控制器
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 提供交易记录查询、消费、退款、对账等API接口
 */
@RestController
@RequestMapping("/api/card/transaction")
@Tag(name = "交易管理", description = "交易记录查询、消费、退款、对账等接口")
@RequiredArgsConstructor
public class CardTransactionController {

    private final CardTransactionService transactionService;

    /**
     * 分页查询交易记录
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询交易记录")
    @PreAuthorize("hasAuthority('card:transaction:list')")
    public ApiResult<Page<TransactionVO>> page(TransactionQueryDTO queryDTO) {
        return ApiResult.success(transactionService.pageTransaction(queryDTO));
    }

    /**
     * 获取交易详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取交易详情")
    @PreAuthorize("hasAuthority('card:transaction:query')")
    public ApiResult<TransactionVO> getById(@PathVariable Long id) {
        return ApiResult.success(transactionService.getTransactionById(id));
    }

    /**
     * 根据交易单号查询
     */
    @GetMapping("/no/{transactionNo}")
    @Operation(summary = "根据交易单号查询")
    @PreAuthorize("hasAuthority('card:transaction:query')")
    public ApiResult<TransactionVO> getByTransactionNo(@PathVariable String transactionNo) {
        return ApiResult.success(transactionService.getByTransactionNo(transactionNo));
    }

    /**
     * 消费（POS刷卡）
     */
    @PostMapping("/consume")
    @Operation(summary = "消费")
    @PreAuthorize("hasAuthority('card:transaction:consume')")
    public ApiResult<String> consume(@Validated @RequestBody ConsumeDTO consumeDTO) {
        return ApiResult.success(transactionService.consume(consumeDTO));
    }

    /**
     * 消费（扫码支付）
     */
    @PostMapping("/consume/qrcode")
    @Operation(summary = "扫码消费")
    @PreAuthorize("hasAuthority('card:transaction:consume')")
    public ApiResult<String> consumeByQrCode(@RequestParam String cardNumber,
                                             @RequestParam String qrCode) {
        return ApiResult.success(transactionService.consumeByQrCode(cardNumber, qrCode));
    }

    /**
     * 退款
     */
    @PostMapping("/{id}/refund")
    @Operation(summary = "退款")
    @PreAuthorize("hasAuthority('card:transaction:refund')")
    public ApiResult<String> refund(@PathVariable Long id,
                                    @RequestParam(required = false) String reason) {
        return ApiResult.success(transactionService.refund(id, reason));
    }

    /**
     * 撤销交易
     */
    @PostMapping("/{id}/reverse")
    @Operation(summary = "撤销交易")
    @PreAuthorize("hasAuthority('card:transaction:reverse')")
    public ApiResult<Void> reverse(@PathVariable Long id,
                                   @RequestParam(required = false) String reason) {
        transactionService.reverse(id, reason);
        return ApiResult.success();
    }

    /**
     * 查询个人交易记录
     */
    @GetMapping("/my")
    @Operation(summary = "查询个人交易记录")
    public ApiResult<Page<TransactionVO>> myTransactions(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return ApiResult.success(transactionService.getMyTransactions(pageNum, pageSize, type, startDate, endDate));
    }

    /**
     * 查询今日消费统计
     */
    @GetMapping("/statistics/today")
    @Operation(summary = "今日消费统计")
    @PreAuthorize("hasAuthority('card:transaction:statistics')")
    public ApiResult<TransactionStatisticsVO> todayStatistics() {
        return ApiResult.success(transactionService.getTodayStatistics());
    }

    /**
     * 查询消费排行榜
     */
    @GetMapping("/ranking")
    @Operation(summary = "消费排行榜")
    @PreAuthorize("hasAuthority('card:transaction:ranking')")
    public ApiResult<List<TransactionVO>> ranking(
            @RequestParam(defaultValue = "DAILY") String period,
            @RequestParam(defaultValue = "10") Integer limit) {
        return ApiResult.success(transactionService.getConsumptionRanking(period, limit));
    }

    /**
     * 对账
     */
    @PostMapping("/reconcile")
    @Operation(summary = "对账")
    @PreAuthorize("hasAuthority('card:transaction:reconcile')")
    public ApiResult<Integer> reconcile(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            @RequestParam(required = false) Long merchantId) {
        return ApiResult.success(transactionService.reconcile(date, merchantId));
    }

    /**
     * 生成对账单
     */
    @GetMapping("/statement")
    @Operation(summary = "生成对账单")
    @PreAuthorize("hasAuthority('card:transaction:statement')")
    public ApiResult<String> generateStatement(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) Long merchantId) {
        return ApiResult.success(transactionService.generateStatement(startDate, endDate, merchantId));
    }

    /**
     * 导出交易记录
     */
    @GetMapping("/export")
    @Operation(summary = "导出交易记录")
    @PreAuthorize("hasAuthority('card:transaction:export')")
    public ApiResult<String> export(TransactionQueryDTO queryDTO) {
        return ApiResult.success(transactionService.exportTransactions(queryDTO));
    }
}
