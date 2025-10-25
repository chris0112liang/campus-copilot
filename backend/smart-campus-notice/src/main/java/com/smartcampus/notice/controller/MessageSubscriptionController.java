package com.smartcampus.notice.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.notice.dto.MessageSubscriptionDTO;
import com.smartcampus.notice.entity.MessageSubscription;
import com.smartcampus.notice.enums.NoticeType;
import com.smartcampus.notice.service.MessageSubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 消息订阅配置控制器
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Slf4j
@RestController
@RequestMapping("/api/message-subscriptions")
@RequiredArgsConstructor
@Tag(name = "消息订阅管理", description = "消息订阅配置相关接口")
public class MessageSubscriptionController {
    
    private final MessageSubscriptionService subscriptionService;
    
    @PostMapping("/init/{userId}")
    @Operation(summary = "初始化用户订阅配置", description = "为新用户创建默认订阅配置")
    @PreAuthorize("hasAuthority('notice:subscription:init')")
    public ApiResult<Void> initDefaultSubscription(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        subscriptionService.initDefaultSubscription(userId);
        return ApiResult.success();
    }
    
    @PutMapping
    @Operation(summary = "更新订阅配置", description = "更新用户特定类型的订阅配置")
    @PreAuthorize("hasAuthority('notice:subscription:update')")
    public ApiResult<Void> updateSubscription(@RequestBody MessageSubscriptionDTO dto) {
        subscriptionService.updateSubscription(dto);
        return ApiResult.success();
    }
    
    @GetMapping("/user/{userId}")
    @Operation(summary = "查询用户所有订阅配置", description = "获取用户所有通知类型的订阅配置")
    @PreAuthorize("hasAuthority('notice:subscription:query')")
    public ApiResult<List<MessageSubscription>> getUserSubscriptions(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        List<MessageSubscription> subscriptions = subscriptionService.getUserSubscriptions(userId);
        return ApiResult.success(subscriptions);
    }
    
    @GetMapping("/user/{userId}/type/{noticeType}")
    @Operation(summary = "查询特定类型订阅配置", description = "获取用户特定通知类型的订阅配置")
    @PreAuthorize("hasAuthority('notice:subscription:query')")
    public ApiResult<MessageSubscription> getUserSubscription(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "通知类型") @PathVariable NoticeType noticeType) {
        MessageSubscription subscription = subscriptionService.getUserSubscription(userId, noticeType);
        return ApiResult.success(subscription);
    }
    
    @GetMapping("/check/{userId}/type/{noticeType}/channel/{channel}")
    @Operation(summary = "检查是否允许发送", description = "检查用户是否允许接收指定渠道的通知")
    @PreAuthorize("hasAuthority('notice:subscription:check')")
    public ApiResult<Boolean> checkAllowedToSend(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "通知类型") @PathVariable NoticeType noticeType,
            @Parameter(description = "通知渠道(email/sms/push/site)") @PathVariable String channel) {
        boolean allowed = subscriptionService.isAllowedToSend(userId, noticeType, channel);
        return ApiResult.success(allowed);
    }
    
    @PutMapping("/batch/{userId}")
    @Operation(summary = "批量更新订阅配置", description = "批量更新用户多个通知类型的订阅配置")
    @PreAuthorize("hasAuthority('notice:subscription:update')")
    public ApiResult<Void> batchUpdateSubscriptions(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @RequestBody List<MessageSubscriptionDTO> dtos) {
        subscriptionService.batchUpdateSubscriptions(userId, dtos);
        return ApiResult.success();
    }
}
