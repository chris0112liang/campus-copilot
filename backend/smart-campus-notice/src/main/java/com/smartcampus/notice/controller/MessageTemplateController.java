package com.smartcampus.notice.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.notice.entity.MessageTemplate;
import com.smartcampus.notice.service.MessageTemplateService;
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

import java.util.Map;

/**
 * 消息模板控制器
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Tag(name = "消息模板管理", description = "消息模板CRUD及模板渲染功能")
@RestController
@RequestMapping("/api/message-templates")
@RequiredArgsConstructor
public class MessageTemplateController {

    private final MessageTemplateService messageTemplateService;

    /**
     * 分页查询消息模板
     *
     * @param current 当前页
     * @param size 每页大小
     * @param templateCode 模板编码（可选）
     * @param templateName 模板名称（可选）
     * @param templateType 模板类型（可选）
     * @param status 状态（可选）
     * @return 分页结果
     */
    @Operation(summary = "分页查询消息模板")
    @RequirePermission("notice:template:query")
    @GetMapping("/page")
    public ApiResult<Page<MessageTemplate>> pageTemplates(
            @Parameter(description = "当前页", example = "1") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "模板编码") @RequestParam(required = false) String templateCode,
            @Parameter(description = "模板名称") @RequestParam(required = false) String templateName,
            @Parameter(description = "模板类型") @RequestParam(required = false) String templateType,
            @Parameter(description = "状态(0禁用 1启用)") @RequestParam(required = false) Integer status) {

        Page<MessageTemplate> page = new Page<>(current, size);
        Page<MessageTemplate> result = messageTemplateService.pageTemplates(page, templateCode, templateName, templateType, status);

        return ApiResult.success(result);
    }

    /**
     * 根据ID查询模板详情
     *
     * @param id 模板ID
     * @return 模板详情
     */
    @Operation(summary = "查询模板详情")
    @RequirePermission("notice:template:query")
    @GetMapping("/{id}")
    public ApiResult<MessageTemplate> getTemplateById(
            @Parameter(description = "模板ID", required = true) @PathVariable Long id) {
        return ApiResult.success(messageTemplateService.getTemplateById(id));
    }

    /**
     * 根据模板编码查询模板
     *
     * @param code 模板编码
     * @return 模板详情
     */
    @Operation(summary = "根据编码查询模板")
    @RequirePermission("notice:template:query")
    @GetMapping("/code/{code}")
    public ApiResult<MessageTemplate> getTemplateByCode(
            @Parameter(description = "模板编码", required = true, example = "COURSE_ENROLLMENT_SUCCESS") @PathVariable String code) {
        return ApiResult.success(messageTemplateService.getTemplateByCode(code));
    }

    /**
     * 创建消息模板
     *
     * @param template 模板信息
     * @return 创建后的模板
     */
    @Operation(summary = "创建消息模板")
    @RequirePermission("notice:template:create")
    @PostMapping
    public ApiResult<MessageTemplate> createTemplate(@RequestBody MessageTemplate template) {
        return ApiResult.success(messageTemplateService.createTemplate(template));
    }

    /**
     * 更新消息模板
     *
     * @param id 模板ID
     * @param template 模板信息
     * @return 更新后的模板
     */
    @Operation(summary = "更新消息模板")
    @RequirePermission("notice:template:update")
    @PutMapping("/{id}")
    public ApiResult<MessageTemplate> updateTemplate(
            @Parameter(description = "模板ID", required = true) @PathVariable Long id,
            @RequestBody MessageTemplate template) {
        return ApiResult.success(messageTemplateService.updateTemplate(id, template));
    }

    /**
     * 删除消息模板
     *
     * @param id 模板ID
     * @return 删除结果
     */
    @Operation(summary = "删除消息模板")
    @RequirePermission("notice:template:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> deleteTemplate(
            @Parameter(description = "模板ID", required = true) @PathVariable Long id) {
        messageTemplateService.deleteTemplate(id);
        return ApiResult.success();
    }

    /**
     * 启用/禁用模板
     *
     * @param id 模板ID
     * @param status 状态（0禁用 1启用）
     * @return 操作结果
     */
    @Operation(summary = "启用/禁用模板")
    @RequirePermission("notice:template:update")
    @PutMapping("/{id}/status")
    public ApiResult<Void> updateTemplateStatus(
            @Parameter(description = "模板ID", required = true) @PathVariable Long id,
            @Parameter(description = "状态(0禁用 1启用)", required = true, example = "1") @RequestParam Integer status) {
        messageTemplateService.updateTemplateStatus(id, status);
        return ApiResult.success();
    }

    /**
     * 渲染模板（测试变量替换）
     *
     * @param request 渲染请求（包含模板编码和变量Map）
     * @return 渲染后的标题和内容
     */
    @Operation(summary = "渲染模板（测试变量替换）")
    @RequirePermission("notice:template:query")
    @PostMapping("/render")
    public ApiResult<Map<String, String>> renderTemplate(@RequestBody Map<String, Object> request) {
        String templateCode = (String) request.get("templateCode");
        @SuppressWarnings("unchecked")
        Map<String, Object> variables = (Map<String, Object>) request.get("variables");

        Map<String, String> result = messageTemplateService.renderTemplate(templateCode, variables);
        return ApiResult.success(result);
    }
}
