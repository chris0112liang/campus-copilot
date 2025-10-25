package com.smartcampus.notice.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.notice.dto.SmsRequest;
import com.smartcampus.notice.dto.SmsResponse;
import com.smartcampus.notice.factory.SmsServiceFactory;
import com.smartcampus.notice.service.SmsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 短信服务控制器
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Slf4j
@RestController
@RequestMapping("/api/sms")
@RequiredArgsConstructor
@Tag(name = "短信服务", description = "短信发送相关接口（支持阿里云/腾讯云）")
public class SmsController {
    
    private final SmsServiceFactory smsServiceFactory;
    
    @PostMapping("/send")
    @Operation(summary = "发送单条短信", description = "使用默认短信服务商发送单条短信")
    @PreAuthorize("hasAuthority('notice:sms:send')")
    public ApiResult<SmsResponse> sendSms(@RequestBody SmsRequest request) {
        SmsService smsService = smsServiceFactory.getDefaultSmsService();
        SmsResponse response = smsService.sendSms(request);
        return ApiResult.success(response);
    }
    
    @PostMapping("/send/batch")
    @Operation(summary = "批量发送短信", description = "批量发送短信到多个手机号")
    @PreAuthorize("hasAuthority('notice:sms:send')")
    public ApiResult<List<SmsResponse>> sendBatchSms(@RequestBody List<SmsRequest> requests) {
        SmsService smsService = smsServiceFactory.getDefaultSmsService();
        List<SmsResponse> responses = smsService.sendBatchSms(requests);
        return ApiResult.success(responses);
    }
    
    @PostMapping("/send/verification")
    @Operation(summary = "发送验证码短信", description = "发送验证码短信（使用预设模板）")
    @PreAuthorize("hasAuthority('notice:sms:send')")
    public ApiResult<SmsResponse> sendVerificationCode(
            @Parameter(description = "手机号") @RequestParam String phoneNumber,
            @Parameter(description = "验证码") @RequestParam String code) {
        SmsService smsService = smsServiceFactory.getDefaultSmsService();
        SmsResponse response = smsService.sendVerificationCode(phoneNumber, code);
        return ApiResult.success(response);
    }
    
    @PostMapping("/send/{provider}")
    @Operation(summary = "使用指定服务商发送短信", description = "指定短信服务提供商（aliyun/tencent）发送短信")
    @PreAuthorize("hasAuthority('notice:sms:send')")
    public ApiResult<SmsResponse> sendSmsWithProvider(
            @Parameter(description = "服务商(aliyun/tencent)") @PathVariable String provider,
            @RequestBody SmsRequest request) {
        SmsService smsService = smsServiceFactory.getSmsService(provider);
        SmsResponse response = smsService.sendSms(request);
        return ApiResult.success(response);
    }
}
