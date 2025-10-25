package com.smartcampus.notice.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.notice.entity.PushRule;
import com.smartcampus.notice.service.PushRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

/**
 * 推送规则控制器
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Tag(name = "推送规则管理", description = "推送规则CRUD及规则评估功能")
@RestController
@RequestMapping("/api/push-rules")
@RequiredArgsConstructor
public class PushRuleController {

    private final PushRuleService pushRuleService;

    /**
     * 分页查询推送规则
     *
     * @param current 当前页
     * @param size 每页大小
     * @param ruleCode 规则编码（可选）
     * @param ruleName 规则名称（可选）
     * @param status 状态（可选）
     * @return 分页结果
     */
    @Operation(summary = "分页查询推送规则")
    @RequirePermission("notice:rule:query")
    @GetMapping("/page")
    public ApiResult<Page<PushRule>> pageRules(
            @Parameter(description = "当前页", example = "1") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "规则编码") @RequestParam(required = false) String ruleCode,
            @Parameter(description = "规则名称") @RequestParam(required = false) String ruleName,
            @Parameter(description = "状态(0禁用 1启用)") @RequestParam(required = false) Integer status) {

        Page<PushRule> page = new Page<>(current, size);
        Page<PushRule> result = pushRuleService.pageRules(page, ruleCode, ruleName, status);

        return ApiResult.success(result);
    }

    /**
     * 根据ID查询规则详情
     *
     * @param id 规则ID
     * @return 规则详情
     */
    @Operation(summary = "查询规则详情")
    @RequirePermission("notice:rule:query")
    @GetMapping("/{id}")
    public ApiResult<PushRule> getRuleById(
            @Parameter(description = "规则ID", required = true) @PathVariable Long id) {
        return ApiResult.success(pushRuleService.getRuleById(id));
    }

    /**
     * 根据规则编码查询规则
     *
     * @param code 规则编码
     * @return 规则详情
     */
    @Operation(summary = "根据编码查询规则")
    @RequirePermission("notice:rule:query")
    @GetMapping("/code/{code}")
    public ApiResult<PushRule> getRuleByCode(
            @Parameter(description = "规则编码", required = true, example = "STUDENT_IMPORTANT_NOTICE") @PathVariable String code) {
        return ApiResult.success(pushRuleService.getRuleByCode(code));
    }

    /**
     * 创建推送规则
     *
     * @param rule 规则信息
     * @return 创建后的规则
     */
    @Operation(summary = "创建推送规则")
    @RequirePermission("notice:rule:create")
    @PostMapping
    public ApiResult<PushRule> createRule(@RequestBody PushRule rule) {
        return ApiResult.success(pushRuleService.createRule(rule));
    }

    /**
     * 更新推送规则
     *
     * @param id 规则ID
     * @param rule 规则信息
     * @return 更新后的规则
     */
    @Operation(summary = "更新推送规则")
    @RequirePermission("notice:rule:update")
    @PutMapping("/{id}")
    public ApiResult<PushRule> updateRule(
            @Parameter(description = "规则ID", required = true) @PathVariable Long id,
            @RequestBody PushRule rule) {
        return ApiResult.success(pushRuleService.updateRule(id, rule));
    }

    /**
     * 删除推送规则
     *
     * @param id 规则ID
     * @return 删除结果
     */
    @Operation(summary = "删除推送规则")
    @RequirePermission("notice:rule:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> deleteRule(
            @Parameter(description = "规则ID", required = true) @PathVariable Long id) {
        pushRuleService.deleteRule(id);
        return ApiResult.success();
    }

    /**
     * 启用/禁用规则
     *
     * @param id 规则ID
     * @param status 状态（0禁用 1启用）
     * @return 操作结果
     */
    @Operation(summary = "启用/禁用规则")
    @RequirePermission("notice:rule:update")
    @PutMapping("/{id}/status")
    public ApiResult<Void> updateRuleStatus(
            @Parameter(description = "规则ID", required = true) @PathVariable Long id,
            @Parameter(description = "状态(0禁用 1启用)", required = true, example = "1") @RequestParam Integer status) {
        pushRuleService.updateRuleStatus(id, status);
        return ApiResult.success();
    }

    /**
     * 获取所有启用的规则
     *
     * @return 规则列表（按优先级排序）
     */
    @Operation(summary = "获取所有启用的规则")
    @RequirePermission("notice:rule:query")
    @GetMapping("/enabled")
    public ApiResult<List<PushRule>> getEnabledRules() {
        return ApiResult.success(pushRuleService.getEnabledRules());
    }

    /**
     * 评估规则（测试规则条件）
     *
     * @param request 评估请求（包含规则编码和测试上下文）
     * @return 是否匹配
     */
    @Operation(summary = "评估规则（测试）")
    @RequirePermission("notice:rule:query")
    @PostMapping("/evaluate")
    public ApiResult<Boolean> evaluateRule(@RequestBody Map<String, Object> request) {
        String ruleCode = (String) request.get("ruleCode");
        @SuppressWarnings("unchecked")
        Map<String, Object> context = (Map<String, Object>) request.get("context");

        boolean matched = pushRuleService.evaluateRule(ruleCode, context);
        return ApiResult.success(matched);
    }

    /**
     * 查找匹配的规则
     *
     * @param context 上下文数据
     * @return 匹配的规则列表（按优先级排序）
     */
    @Operation(summary = "查找匹配的规则")
    @RequirePermission("notice:rule:query")
    @PostMapping("/match")
    public ApiResult<List<PushRule>> findMatchingRules(@RequestBody Map<String, Object> context) {
        List<PushRule> matchingRules = pushRuleService.findMatchingRules(context);
        return ApiResult.success(matchingRules);
    }
}
