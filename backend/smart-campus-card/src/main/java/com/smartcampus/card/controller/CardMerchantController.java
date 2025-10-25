package com.smartcampus.card.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.card.dto.MerchantCreateDTO;
import com.smartcampus.card.dto.MerchantQueryDTO;
import com.smartcampus.card.dto.MerchantUpdateDTO;

import com.smartcampus.card.service.AuthorityValidationService;
import com.smartcampus.card.service.CardMerchantService;
import com.smartcampus.card.vo.MerchantStatisticsVO;
import com.smartcampus.card.vo.MerchantVO;
import com.smartcampus.common.model.dto.response.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 商户管理控制器
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 提供商户管理、结算、统计等API接口
 */
@RestController
@RequestMapping("/api/card/merchant")
@Tag(name = "商户管理", description = "商户管理、结算、统计等接口")
@RequiredArgsConstructor
public class CardMerchantController {

    private final CardMerchantService merchantService;
    private final AuthorityValidationService authorityValidationService;

    /**
     * 分页查询商户列表
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询商户列表")
    @PreAuthorize("hasAuthority('card:merchant:list')")
    public ApiResult<Page<MerchantVO>> page(MerchantQueryDTO queryDTO) {
        ensureAuthority("card:merchant:list");
        return ApiResult.success(merchantService.pageMerchant(queryDTO));
    }

    /**
     * 获取商户详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取商户详情")
    @PreAuthorize("hasAuthority('card:merchant:query')")
    public ApiResult<MerchantVO> getById(@PathVariable Long id) {
        ensureAuthority("card:merchant:query");
        return ApiResult.success(merchantService.getMerchantById(id));
    }

    /**
     * 根据商户编号查询
     */
    @GetMapping("/code/{merchantCode}")
    @Operation(summary = "根据商户编号查询")
    @PreAuthorize("hasAuthority('card:merchant:query')")
    public ApiResult<MerchantVO> getByMerchantCode(@PathVariable String merchantCode) {
        ensureAuthority("card:merchant:query");
        return ApiResult.success(merchantService.getByMerchantCode(merchantCode));
    }

    /**
     * 获取所有商户列表
     */
    @GetMapping("/all")
    @Operation(summary = "获取所有商户列表")
    @PreAuthorize("hasAuthority('card:merchant:list')")
    public ApiResult<List<MerchantVO>> getAllMerchants() {
        ensureAuthority("card:merchant:list");
        return ApiResult.success(merchantService.getAllMerchants());
    }

    /**
     * 按类型获取商户列表
     */
    @GetMapping("/type/{type}")
    @Operation(summary = "按类型获取商户列表")
    public ApiResult<List<MerchantVO>> getMerchantsByType(@PathVariable String type) {
        return ApiResult.success(merchantService.getMerchantsByType(type));
    }

    /**
     * 创建商户
     */
    @PostMapping
    @Operation(summary = "创建商户")
    @PreAuthorize("hasAuthority('card:merchant:create')")
    public ApiResult<Long> create(@Validated @RequestBody MerchantCreateDTO createDTO) {
        ensureAuthority("card:merchant:create");
        return ApiResult.success(merchantService.createMerchant(createDTO));
    }

    /**
     * 更新商户信息
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新商户信息")
    @PreAuthorize("hasAuthority('card:merchant:update')")
    public ApiResult<Void> update(@PathVariable Long id,
                                  @Validated @RequestBody MerchantUpdateDTO updateDTO) {
        ensureAuthority("card:merchant:update");
        merchantService.updateMerchant(id, updateDTO);
        return ApiResult.success();
    }

    /**
     * 启用商户
     */
    @PostMapping("/{id}/enable")
    @Operation(summary = "启用商户")
    @PreAuthorize("hasAuthority('card:merchant:enable')")
    public ApiResult<Void> enable(@PathVariable Long id) {
        ensureAuthority("card:merchant:enable");
        merchantService.enableMerchant(id);
        return ApiResult.success();
    }

    /**
     * 停用商户
     */
    @PostMapping("/{id}/disable")
    @Operation(summary = "停用商户")
    @PreAuthorize("hasAuthority('card:merchant:disable')")
    public ApiResult<Void> disable(@PathVariable Long id,
                                   @RequestParam(required = false) String reason) {
        ensureAuthority("card:merchant:disable");
        merchantService.disableMerchant(id, reason);
        return ApiResult.success();
    }

    /**
     * 删除商户
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除商户")
    @PreAuthorize("hasAuthority('card:merchant:delete')")
    public ApiResult<Void> delete(@PathVariable Long id) {
        ensureAuthority("card:merchant:delete");
        merchantService.deleteMerchant(id);
        return ApiResult.success();
    }

    /**
     * 商户结算
     */
    @PostMapping("/{id}/settle")
    @Operation(summary = "商户结算")
    @PreAuthorize("hasAnyAuthority('card:merchant:settle','card:merchant:settlement')")
    public ApiResult<String> settle(@PathVariable Long id,
                                    @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                                    @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        ensureAuthority("card:merchant:settle", "card:merchant:settlement");
        return ApiResult.success(merchantService.settleMerchant(id, startDate, endDate));
    }

    /**
     * 默认日结算
     */
    @PostMapping("/{id}/settlement")
    @Operation(summary = "商户日结算")
    @PreAuthorize("hasAnyAuthority('card:merchant:settle','card:merchant:settlement')")
    public ApiResult<String> settlement(@PathVariable Long id) {
        ensureAuthority("card:merchant:settle", "card:merchant:settlement");
        LocalDate today = LocalDate.now();
        return ApiResult.success(merchantService.settleMerchant(id, today, today));
    }

    /**
     * 批量结算
     */
    @PostMapping("/settle/batch")
    @Operation(summary = "批量结算")
    @PreAuthorize("hasAuthority('card:merchant:settleBatch')")
    public ApiResult<Integer> batchSettle(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        ensureAuthority("card:merchant:settleBatch");
        return ApiResult.success(merchantService.batchSettle(date));
    }

    /**
     * 商户交易统计
     */
    @GetMapping("/{id}/statistics")
    @Operation(summary = "商户交易统计")
    @PreAuthorize("hasAuthority('card:merchant:statistics')")
    public ApiResult<MerchantStatisticsVO> statistics(@PathVariable Long id,
                                                      @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                                                      @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        ensureAuthority("card:merchant:statistics");
        return ApiResult.success(merchantService.getMerchantStatistics(id, startDate, endDate));
    }

    /**
     * 商户统计汇总（默认参数）
     */
    @GetMapping("/statistics")
    @Operation(summary = "商户统计汇总")
    @PreAuthorize("hasAuthority('card:merchant:statistics')")
    public ApiResult<MerchantStatisticsVO> statisticsSummary(
            @RequestParam(name = "id", required = false, defaultValue = "1") Long id,
            @RequestParam(name = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(name = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        ensureAuthority("card:merchant:statistics");
        LocalDate start = startDate != null ? startDate : LocalDate.now();
        LocalDate end = endDate != null ? endDate : LocalDate.now();
        return ApiResult.success(merchantService.getMerchantStatistics(id, start, end));
    }

    /**
     * 商户营业额排行
     */
    @GetMapping("/ranking")
    @Operation(summary = "商户营业额排行")
    @PreAuthorize("hasAuthority('card:merchant:ranking')")
    public ApiResult<List<MerchantStatisticsVO>> ranking(
            @RequestParam(defaultValue = "MONTHLY") String period,
            @RequestParam(defaultValue = "10") Integer limit) {
        ensureAuthority("card:merchant:ranking");
        return ApiResult.success(merchantService.getMerchantRanking(period, limit));
    }

    /**
     * 绑定终端设备
     */
    @PostMapping("/{id}/terminal/bind")
    @Operation(summary = "绑定终端设备")
    @PreAuthorize("hasAuthority('card:merchant:bindTerminal')")
    public ApiResult<Void> bindTerminal(@PathVariable Long id,
                                        @RequestParam String terminalId,
                                        @RequestParam(required = false) String location) {
        ensureAuthority("card:merchant:bindTerminal");
        merchantService.bindTerminal(id, terminalId, location);
        return ApiResult.success();
    }

    /**
     * 设置商户结算费率
     */
    @PostMapping("/{id}/rate")
    @Operation(summary = "设置商户结算费率")
    @PreAuthorize("hasAuthority('card:merchant:setRate')")
    public ApiResult<Void> setSettlementRate(@PathVariable Long id,
                                             @RequestParam BigDecimal rate) {
        ensureAuthority("card:merchant:setRate");
        merchantService.setSettlementRate(id, rate);
        return ApiResult.success();
    }

    /**
     * 解绑终端设备
     */
    @PostMapping("/{id}/terminal/unbind")
    @Operation(summary = "解绑终端设备")
    @PreAuthorize("hasAuthority('card:merchant:unbindTerminal')")
    public ApiResult<Void> unbindTerminal(@PathVariable Long id,
                                          @RequestParam String terminalId) {
        ensureAuthority("card:merchant:unbindTerminal");
        merchantService.unbindTerminal(id, terminalId);
        return ApiResult.success();
    }

    /**
     * 导出商户列表
     */
    @GetMapping("/export")
    @Operation(summary = "导出商户列表")
    @PreAuthorize("hasAuthority('card:merchant:export')")
    public ApiResult<String> export(MerchantQueryDTO queryDTO) {
        ensureAuthority("card:merchant:export");
        return ApiResult.success(merchantService.exportMerchants(queryDTO));
    }

    /**
     * 权限兜底校验，复用统一的校验服务。
     *
     * @param authorities 目标权限（满足任意一个即可）
     */
    private void ensureAuthority(String... authorities) {
        authorityValidationService.ensureAuthority(authorities);
    }
}

