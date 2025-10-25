package com.smartcampus.card.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.card.dto.CardCreateDTO;
import com.smartcampus.card.dto.CardQueryDTO;
import com.smartcampus.card.dto.CardRechargeDTO;
import com.smartcampus.card.service.CardService;
import com.smartcampus.card.vo.CardStatisticsVO;
import com.smartcampus.card.vo.CardVO;
import com.smartcampus.common.model.dto.response.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

/**
 * 一卡通管理控制器
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 提供一卡通的发卡、挂失、充值、查询等API接口
 */
@RestController
@RequestMapping("/api/card")
@Tag(name = "一卡通管理", description = "一卡通的发卡、挂失、充值、查询等接口")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    /**
     * 分页查询一卡通列表
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询一卡通列表")
    @PreAuthorize("hasAuthority('card:card:list')")
    public ApiResult<Page<CardVO>> page(CardQueryDTO queryDTO) {
        return ApiResult.success(cardService.pageCard(queryDTO));
    }

    /**
     * 获取一卡通详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取一卡通详情")
    @PreAuthorize("hasAuthority('card:card:query')")
    public ApiResult<CardVO> getById(@PathVariable Long id) {
        return ApiResult.success(cardService.getCardById(id));
    }

    /**
     * 根据卡号查询
     */
    @GetMapping("/number/{cardNumber}")
    @Operation(summary = "根据卡号查询")
    @PreAuthorize("hasAuthority('card:card:query')")
    public ApiResult<CardVO> getByCardNumber(@PathVariable String cardNumber) {
        return ApiResult.success(cardService.getCardByNumber(cardNumber));
    }

    /**
     * 发卡（创建新卡）
     */
    @PostMapping("/issue")
    @Operation(summary = "发卡")
    @PreAuthorize("hasAuthority('card:card:issue')")
    public ApiResult<Long> issueCard(@RequestBody CardCreateDTO createDTO) {
        return ApiResult.success(cardService.issueCard(createDTO));
    }

    /**
     * 挂失
     */
    @PostMapping("/{id}/loss")
    @Operation(summary = "挂失")
    @PreAuthorize("hasAuthority('card:card:loss')")
    public ApiResult<Void> reportLoss(@PathVariable Long id,
                                      @RequestParam(required = false) String reason) {
        cardService.reportLoss(id, reason);
        return ApiResult.success();
    }

    /**
     * 解挂
     */
    @PostMapping("/{id}/unloss")
    @Operation(summary = "解挂")
    @PreAuthorize("hasAuthority('card:card:unloss')")
    public ApiResult<Void> cancelLoss(@PathVariable Long id) {
        cardService.cancelLoss(id);
        return ApiResult.success();
    }

    /**
     * 冻结
     */
    @PostMapping("/{id}/freeze")
    @Operation(summary = "冻结")
    @PreAuthorize("hasAuthority('card:card:freeze')")
    public ApiResult<Void> freeze(@PathVariable Long id,
                                  @RequestParam(required = false) String reason) {
        cardService.freeze(id, reason);
        return ApiResult.success();
    }

    /**
     * 解冻
     */
    @PostMapping("/{id}/unfreeze")
    @Operation(summary = "解冻")
    @PreAuthorize("hasAuthority('card:card:unfreeze')")
    public ApiResult<Void> unfreeze(@PathVariable Long id) {
        cardService.unfreeze(id);
        return ApiResult.success();
    }

    /**
     * 注销
     */
    @PostMapping("/{id}/cancel")
    @Operation(summary = "注销")
    @PreAuthorize("hasAuthority('card:card:cancel')")
    public ApiResult<Void> cancel(@PathVariable Long id,
                                  @RequestParam(required = false) String reason) {
        cardService.cancel(id, reason);
        return ApiResult.success();
    }

    /**
     * 补卡
     */
    @PostMapping("/{id}/replace")
    @Operation(summary = "补卡")
    @PreAuthorize("hasAuthority('card:card:replace')")
    public ApiResult<Long> replaceCard(@PathVariable Long id,
                                       @RequestParam String newCardNumber) {
        return ApiResult.success(cardService.replaceCard(id, newCardNumber));
    }

    /**
     * 充值
     */
    @PostMapping("/{id}/recharge")
    @Operation(summary = "充值")
    @PreAuthorize("hasAuthority('card:card:recharge')")
    public ApiResult<String> recharge(@PathVariable Long id,
                                      @RequestBody CardRechargeDTO rechargeDTO) {
        return ApiResult.success(cardService.recharge(id, rechargeDTO));
    }

    /**
     * 查询余额
     */
    @GetMapping("/{id}/balance")
    @Operation(summary = "查询余额")
    @PreAuthorize("hasAuthority('card:card:balance')")
    public ApiResult<BigDecimal> getBalance(@PathVariable Long id) {
        return ApiResult.success(cardService.getBalance(id));
    }

    /**
     * 修改密码
     */
    @PostMapping("/{id}/password")
    @Operation(summary = "修改密码")
    @PreAuthorize("hasAuthority('card:card:password')")
    public ApiResult<Void> changePassword(@PathVariable Long id,
                                         @RequestParam String oldPassword,
                                         @RequestParam String newPassword) {
        cardService.changePassword(id, oldPassword, newPassword);
        return ApiResult.success();
    }

    /**
     * 重置密码
     */
    @PostMapping("/{id}/password/reset")
    @Operation(summary = "重置密码")
    @PreAuthorize("hasAuthority('card:card:resetPassword')")
    public ApiResult<Void> resetPassword(@PathVariable Long id) {
        cardService.resetPassword(id);
        return ApiResult.success();
    }

    /**
     * 设置消费限额
     */
    @PostMapping("/{id}/limit")
    @Operation(summary = "设置消费限额")
    @PreAuthorize("hasAuthority('card:card:setLimit')")
    public ApiResult<Void> setLimit(@PathVariable Long id,
                                   @RequestParam(required = false) BigDecimal dailyLimit,
                                   @RequestParam(required = false) BigDecimal singleLimit) {
        cardService.setLimit(id, dailyLimit, singleLimit);
        return ApiResult.success();
    }

    /**
     * 批量导入
     */
    @PostMapping("/import")
    @Operation(summary = "批量导入")
    @PreAuthorize("hasAuthority('card:card:import')")
    public ApiResult<Integer> importCards(@RequestParam String fileId) {
        return ApiResult.success(cardService.importCards(fileId));
    }

    /**
     * 导出
     */
    @GetMapping("/export")
    @Operation(summary = "导出")
    @PreAuthorize("hasAuthority('card:card:export')")
    public ApiResult<String> exportCards(CardQueryDTO queryDTO) {
        return ApiResult.success(cardService.exportCards(queryDTO));
    }

    /**
     * 统计信息
     */
    @GetMapping("/statistics")
    @Operation(summary = "统计信息")
    @PreAuthorize("hasAuthority('card:card:statistics')")
    public ApiResult<CardStatisticsVO> statistics() {
        return ApiResult.success(cardService.getStatistics());
    }
}
