package com.smartcampus.notice.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.notice.dto.MailConfigSaveDTO;
import com.smartcampus.notice.dto.MailConfigUpdateDTO;
import com.smartcampus.notice.service.MailConfigService;
import com.smartcampus.notice.service.MailService;
import com.smartcampus.notice.vo.MailConfigVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 邮箱配置管理Controller
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Slf4j
@Tag(name = "邮箱配置管理", description = "支持动态多邮箱配置")
@RestController
@RequestMapping("/api/notice/mail-config")
@RequiredArgsConstructor
public class MailConfigController {

    private final MailConfigService mailConfigService;
    private final MailService mailService;

    /**
     * 新增邮箱配置
     */
    @Operation(summary = "新增邮箱配置", description = "添加新的邮箱配置，支持不同业务场景使用不同邮箱")
    @PostMapping
    @PreAuthorize("hasAuthority('notice:mail-config:add')")
    public ApiResult<Long> saveMailConfig(@Valid @RequestBody MailConfigSaveDTO dto) {
        Long configId = mailConfigService.saveMailConfig(dto);
        return ApiResult.success(configId);
    }

    /**
     * 更新邮箱配置
     */
    @Operation(summary = "更新邮箱配置")
    @PutMapping
    @PreAuthorize("hasAuthority('notice:mail-config:update')")
    public ApiResult<Void> updateMailConfig(@Valid @RequestBody MailConfigUpdateDTO dto) {
        mailConfigService.updateMailConfig(dto);
        return ApiResult.success();
    }

    /**
     * 删除邮箱配置
     */
    @Operation(summary = "删除邮箱配置")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('notice:mail-config:delete')")
    public ApiResult<Void> deleteMailConfig(
        @Parameter(description = "配置ID") @PathVariable Long id
    ) {
        mailConfigService.deleteMailConfig(id);
        return ApiResult.success();
    }

    /**
     * 根据ID查询邮箱配置
     */
    @Operation(summary = "查询邮箱配置详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('notice:mail-config:query')")
    public ApiResult<MailConfigVO> getMailConfigById(
        @Parameter(description = "配置ID") @PathVariable Long id
    ) {
        MailConfigVO configVO = mailConfigService.getMailConfigById(id);
        return ApiResult.success(configVO);
    }

    /**
     * 分页查询邮箱配置
     */
    @Operation(summary = "分页查询邮箱配置列表")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('notice:mail-config:query')")
    public ApiResult<Page<MailConfigVO>> pageMailConfigs(
        @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
        @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer pageSize,
        @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword,
        @Parameter(description = "是否启用") @RequestParam(required = false) Boolean enabled
    ) {
        Page<MailConfigVO> page = mailConfigService.pageMailConfigs(pageNum, pageSize, keyword, enabled);
        return ApiResult.success(page);
    }

    /**
     * 启用/禁用邮箱配置
     */
    @Operation(summary = "启用/禁用邮箱配置")
    @PutMapping("/{id}/toggle")
    @PreAuthorize("hasAuthority('notice:mail-config:update')")
    public ApiResult<Void> toggleMailConfigStatus(
        @Parameter(description = "配置ID") @PathVariable Long id,
        @Parameter(description = "是否启用") @RequestParam Boolean enabled
    ) {
        mailConfigService.toggleMailConfigStatus(id, enabled);
        return ApiResult.success();
    }

    /**
     * 测试邮箱配置
     */
    @Operation(summary = "测试邮箱配置", description = "发送测试邮件验证配置是否正确")
    @PostMapping("/{id}/test")
    @PreAuthorize("hasAuthority('notice:mail-config:test')")
    public ApiResult<String> testMailConfig(
        @Parameter(description = "配置ID") @PathVariable Long id,
        @Parameter(description = "测试邮箱地址") @RequestParam String testEmail
    ) {
        log.info("测试邮箱配置: id={}, testEmail={}", id, testEmail);
        
        try {
            // 使用指定配置发送测试邮件
            mailService.sendMailByConfigId(id, testEmail, 
                    "智慧校园系统 - 邮箱配置测试",
                    "这是一封测试邮件，用于验证邮箱配置是否正确。\n\n如果您收到这封邮件，说明邮箱配置成功！\n\n-- 智慧校园系统");
            
            String message = "测试邮件已发送至: " + testEmail;
            log.info("邮箱配置测试成功: {}", message);
            return ApiResult.success(message);
            
        } catch (Exception e) {
            log.error("邮箱配置测试失败: id={}, testEmail={}", id, testEmail, e);
            return ApiResult.error("测试邮件发送失败: " + e.getMessage());
        }
    }
}
