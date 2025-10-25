package com.smartcampus.notice.service.impl;

import com.smartcampus.notice.dto.SmsRequest;
import com.smartcampus.notice.dto.SmsResponse;
import com.smartcampus.notice.enums.NoticeType;
import com.smartcampus.notice.service.MessageSubscriptionService;
import com.smartcampus.notice.service.SmsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 短信服务包装器（支持订阅过滤）
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 使用构造器注入替代字段注入，提升代码质量（BaSui优化 2025-10-23）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SmsServiceWrapper {

    @Qualifier("noticeSmsService") // 使用Notice模块的阿里云短信服务
    private final SmsService smsService;

    private final MessageSubscriptionService subscriptionService;
    
    // ==================== 🔥 新增：支持订阅过滤的方法 ====================
    
    /**
     * 发送短信（支持订阅过滤）
     *
     * @param userId 用户ID（用于订阅检查，可为null表示系统短信）
     * @param request 短信请求
     * @param noticeType 通知类型（用于订阅检查，可为null表示不检查）
     * @return 发送结果
     */
    public SmsResponse sendSms(Long userId, SmsRequest request, NoticeType noticeType) {
        // 🔥 订阅过滤：检查用户是否允许接收短信
        if (!isAllowedToSendSms(userId, noticeType)) {
            log.info("用户已关闭短信订阅，跳过发送，userId={}, noticeType={}, phone={}", 
                    userId, noticeType, request.getPhoneNumber());
            return SmsResponse.failure("用户已关闭短信订阅", smsService.getProviderName());
        }
        
        // 调用实际的短信服务
        return smsService.sendSms(request);
    }
    
    /**
     * 批量发送短信（支持订阅过滤）
     *
     * @param userIds 用户ID数组
     * @param phoneNumbers 手机号数组
     * @param templateCode 短信模板代码
     * @param noticeType 通知类型
     * @return 实际发送的短信数量
     */
    public int sendBatchSms(Long[] userIds, String[] phoneNumbers, String templateCode, NoticeType noticeType) {
        if (userIds == null || phoneNumbers == null || userIds.length != phoneNumbers.length) {
            log.error("批量发送短信失败：用户ID数组和手机号数组长度不一致");
            return 0;
        }
        
        int successCount = 0;
        for (int i = 0; i < userIds.length; i++) {
            // 🔥 逐个检查订阅权限
            if (isAllowedToSendSms(userIds[i], noticeType)) {
                SmsRequest request = new SmsRequest();
                request.setPhoneNumber(phoneNumbers[i]);
                request.setTemplateCode(templateCode);
                
                try {
                    SmsResponse response = smsService.sendSms(request);
                    if (response.isSuccess()) {
                        successCount++;
                    }
                } catch (Exception e) {
                    log.error("批量发送短信失败，手机号: {}, 错误: {}", phoneNumbers[i], e.getMessage());
                }
            } else {
                log.debug("用户已关闭短信订阅，跳过发送，userId={}, phone={}", userIds[i], phoneNumbers[i]);
            }
        }
        
        log.info("批量短信发送完成，目标数: {}, 实际发送: {}", userIds.length, successCount);
        return successCount;
    }
    
    /**
     * 发送验证码短信（支持订阅过滤）
     *
     * @param userId 用户ID
     * @param phoneNumber 手机号
     * @param code 验证码
     * @param noticeType 通知类型
     * @return 发送结果
     */
    public SmsResponse sendVerificationCode(Long userId, String phoneNumber, String code, NoticeType noticeType) {
        // 🔥 订阅过滤：检查用户是否允许接收短信
        if (!isAllowedToSendSms(userId, noticeType)) {
            log.info("用户已关闭短信订阅，跳过发送验证码，userId={}, phone={}", userId, phoneNumber);
            return SmsResponse.failure("用户已关闭短信订阅", smsService.getProviderName());
        }
        
        // 调用实际的短信服务
        return smsService.sendVerificationCode(phoneNumber, code);
    }
    
    /**
     * 检查是否允许发送短信（订阅过滤核心逻辑）
     *
     * @param userId 用户ID
     * @param noticeType 通知类型
     * @return true-允许发送，false-拒绝发送
     */
    private boolean isAllowedToSendSms(Long userId, NoticeType noticeType) {
        // 1. userId为null，表示系统级短信，不检查订阅
        if (userId == null) {
            log.debug("系统级短信，跳过订阅检查");
            return true;
        }
        
        // 2. noticeType为null，无法判断类型，默认允许发送
        if (noticeType == null) {
            log.debug("通知类型为null，跳过订阅检查");
            return true;
        }
        
        // 3. 调用订阅服务检查
        try {
            return subscriptionService.isAllowedToSend(userId, noticeType, "sms");
        } catch (Exception e) {
            log.error("订阅检查失败，默认允许发送，userId={}, noticeType={}, error={}", 
                    userId, noticeType, e.getMessage());
            // 发生异常时，默认允许发送（避免阻塞业务）
            return true;
        }
    }
    
    // ==================== 代理原有方法（保持兼容） ====================
    
    /**
     * 发送短信（不检查订阅）
     */
    public SmsResponse sendSms(SmsRequest request) {
        return smsService.sendSms(request);
    }
    
    /**
     * 批量发送短信（不检查订阅）
     */
    public List<SmsResponse> sendBatchSms(List<SmsRequest> requests) {
        return smsService.sendBatchSms(requests);
    }
    
    /**
     * 发送验证码短信（不检查订阅）
     */
    public SmsResponse sendVerificationCode(String phoneNumber, String code) {
        return smsService.sendVerificationCode(phoneNumber, code);
    }
    
    /**
     * 获取服务提供商名称
     */
    public String getProviderName() {
        return smsService.getProviderName();
    }
}
