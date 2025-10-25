package com.smartcampus.card.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.card.dto.RechargeQueryDTO;
import com.smartcampus.card.dto.OnlineRechargeDTO;
import com.smartcampus.card.service.CardRechargeService;
import com.smartcampus.card.vo.RechargeStatisticsVO;
import com.smartcampus.card.vo.RechargeVO;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 充值管理控制器
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 提供充值记录查询、在线充值、充值统计等API接口
 */
@RestController
@RequestMapping("/api/card/recharge")
@Tag(name = "充值管理", description = "充值记录查询、在线充值、充值统计等接口")
@RequiredArgsConstructor
public class CardRechargeController {

    private final CardRechargeService rechargeService;

    /**
     * 分页查询充值记录
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询充值记录")
    @PreAuthorize("hasAuthority('card:recharge:list')")
    public ApiResult<Page<RechargeVO>> page(RechargeQueryDTO queryDTO) {
        return ApiResult.success(rechargeService.pageRecharge(queryDTO));
    }

    /**
     * 获取充值详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取充值详情")
    @PreAuthorize("hasAuthority('card:recharge:query')")
    public ApiResult<RechargeVO> getById(@PathVariable Long id) {
        return ApiResult.success(rechargeService.getRechargeById(id));
    }

    /**
     * 根据充值单号查询
     */
    @GetMapping("/no/{rechargeNo}")
    @Operation(summary = "根据充值单号查询")
    @PreAuthorize("hasAuthority('card:recharge:query')")
    public ApiResult<RechargeVO> getByRechargeNo(@PathVariable String rechargeNo) {
        return ApiResult.success(rechargeService.getByRechargeNo(rechargeNo));
    }

    /**
     * 在线充值（支付宝）
     */
    @PostMapping("/online/alipay")
    @Operation(summary = "支付宝充值")
    public ApiResult<Map<String, String>> rechargeByAlipay(@Validated @RequestBody OnlineRechargeDTO rechargeDTO) {
        return ApiResult.success(rechargeService.rechargeByAlipay(rechargeDTO));
    }

    /**
     * 在线充值（微信）
     */
    @PostMapping("/online/wechat")
    @Operation(summary = "微信充值")
    public ApiResult<Map<String, String>> rechargeByWechat(@Validated @RequestBody OnlineRechargeDTO rechargeDTO) {
        return ApiResult.success(rechargeService.rechargeByWechat(rechargeDTO));
    }

    /**
     * 支付回调（支付宝）
     */
    @PostMapping("/callback/alipay")
    @Operation(summary = "支付宝支付回调")
    public String alipayCallback(@RequestParam Map<String, String> params) {
        return rechargeService.handleAlipayCallback(params);
    }

    /**
     * 支付回调（微信）
     */
    @PostMapping("/callback/wechat")
    @Operation(summary = "微信支付回调")
    public Map<String, String> wechatCallback(@RequestBody Map<String, Object> params) {
        return rechargeService.handleWechatCallback(params);
    }

    /**
     * 查询充值状态
     */
    @GetMapping("/status/{rechargeNo}")
    @Operation(summary = "查询充值状态")
    public ApiResult<String> getRechargeStatus(@PathVariable String rechargeNo) {
        return ApiResult.success(rechargeService.getRechargeStatus(rechargeNo));
    }

    /**
     * 批量充值
     */
    @PostMapping("/batch")
    @Operation(summary = "批量充值")
    @PreAuthorize("hasAuthority('card:recharge:batch')")
    public ApiResult<Integer> batchRecharge(@RequestParam String fileId,
                                           @RequestParam BigDecimal amount,
                                           @RequestParam(required = false) String remark) {
        return ApiResult.success(rechargeService.batchRecharge(fileId, amount, remark));
    }

    /**
     * 充值退款
     */
    @PostMapping("/{id}/refund")
    @Operation(summary = "充值退款")
    @PreAuthorize("hasAuthority('card:recharge:refund')")
    public ApiResult<String> refund(@PathVariable Long id,
                                    @RequestParam(required = false) String reason) {
        return ApiResult.success(rechargeService.refund(id, reason));
    }

    /**
     * 查询个人充值记录
     */
    @GetMapping("/my")
    @Operation(summary = "查询个人充值记录")
    public ApiResult<Page<RechargeVO>> myRecharges(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return ApiResult.success(rechargeService.getMyRecharges(pageNum, pageSize, startDate, endDate));
    }

    /**
     * 充值统计
     */
    @GetMapping("/statistics")
    @Operation(summary = "充值统计")
    @PreAuthorize("hasAuthority('card:recharge:statistics')")
    public ApiResult<RechargeStatisticsVO> statistics(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return ApiResult.success(rechargeService.getStatistics(startDate, endDate));
    }

    /**
     * 充值排行榜
     */
    @GetMapping("/ranking")
    @Operation(summary = "充值排行榜")
    @PreAuthorize("hasAuthority('card:recharge:ranking')")
    public ApiResult<List<RechargeVO>> ranking(
            @RequestParam(defaultValue = "MONTHLY") String period,
            @RequestParam(defaultValue = "10") Integer limit) {
        return ApiResult.success(rechargeService.getRechargeRanking(period, limit));
    }

    /**
     * 充值赠送规则列表
     */
    @GetMapping("/bonus/rules")
    @Operation(summary = "充值赠送规则")
    public ApiResult<List<Map<String, Object>>> getBonusRules() {
        return ApiResult.success(rechargeService.getBonusRules());
    }

    /**
     * 设置充值赠送规则
     */
    @PostMapping("/bonus/rules")
    @Operation(summary = "设置充值赠送规则")
    @PreAuthorize("hasAuthority('card:recharge:setBonusRule')")
    public ApiResult<Void> setBonusRules(@RequestBody List<Map<String, Object>> rules) {
        rechargeService.setBonusRules(rules);
        return ApiResult.success();
    }

    /**
     * 导出充值记录
     */
    @GetMapping("/export")
    @Operation(summary = "导出充值记录")
    @PreAuthorize("hasAuthority('card:recharge:export')")
    public ApiResult<String> export(RechargeQueryDTO queryDTO) {
        return ApiResult.success(rechargeService.exportRecharges(queryDTO));
    }
}
