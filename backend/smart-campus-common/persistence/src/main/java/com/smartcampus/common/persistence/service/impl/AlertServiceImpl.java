package com.smartcampus.common.persistence.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.common.model.entity.monitor.AlertLog;
import com.smartcampus.common.model.entity.monitor.AlertRule;
import com.smartcampus.common.persistence.mapper.AlertLogMapper;
import com.smartcampus.common.persistence.service.AlertRuleService;
import com.smartcampus.common.persistence.service.AlertService;
import com.smartcampus.common.persistence.service.alert.DingTalkAlertService;
import com.smartcampus.common.persistence.service.alert.EmailAlertService;
import com.smartcampus.common.persistence.service.alert.WechatAlertService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 告警服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
public class AlertServiceImpl implements AlertService {

    private final AlertRuleService alertRuleService;
    private final DingTalkAlertService dingTalkAlertService;
    private final WechatAlertService wechatAlertService;
    private final StringRedisTemplate redisTemplate;
    private final AlertLogMapper alertLogMapper;

    @Autowired(required = false)
    private EmailAlertService emailAlertService;

    public AlertServiceImpl(AlertRuleService alertRuleService,
                            DingTalkAlertService dingTalkAlertService,
                            WechatAlertService wechatAlertService,
                            StringRedisTemplate redisTemplate,
                            AlertLogMapper alertLogMapper) {
        this.alertRuleService = alertRuleService;
        this.dingTalkAlertService = dingTalkAlertService;
        this.wechatAlertService = wechatAlertService;
        this.redisTemplate = redisTemplate;
        this.alertLogMapper = alertLogMapper;
    }

    /**
     * 告警频率限制：同一规则5分钟内只告警一次
     */
    private static final Duration ALERT_RATE_LIMIT = Duration.ofMinutes(5);

    @Override
    public boolean checkSlowSqlAlert(Integer executionTime) {
        List<AlertRule> rules = alertRuleService.findByType("SLOW_SQL");
        for (AlertRule rule : rules) {
            if (rule.getEnabled() && executionTime > Integer.parseInt(rule.getThresholdValue())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean checkSlowApiAlert(Integer executionTime) {
        List<AlertRule> rules = alertRuleService.findByType("SLOW_API");
        for (AlertRule rule : rules) {
            if (rule.getEnabled() && executionTime > Integer.parseInt(rule.getThresholdValue())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void sendAlert(Long ruleId, String alertLevel, String alertTitle, String alertContent) {
        try {
            AlertRule rule = alertRuleService.getById(ruleId);
            if (rule == null || !rule.getEnabled()) {
                return;
            }

            // 检查频率限制
            String ruleKey = "alert:rule:" + ruleId;
            if (!shouldSendAlert(ruleKey)) {
                log.debug("告警被频率限制: ruleId={}", ruleId);
                return;
            }

            // 解析告警渠道
            String[] channels = rule.getAlertChannels().split(",");

            // 创建告警日志
            AlertLog alertLog = new AlertLog();
            alertLog.setRuleId(ruleId);
            alertLog.setAlertLevel(alertLevel);
            alertLog.setAlertTitle(alertTitle);
            alertLog.setAlertContent(alertContent);
            alertLog.setAlertChannels(rule.getAlertChannels());
            alertLog.setSendStatus("PENDING");
            alertLog.setCreateTime(LocalDateTime.now());

            boolean success = false;
            StringBuilder errorMsg = new StringBuilder();

            // 发送到各个渠道
            for (String channel : channels) {
                try {
                    switch (channel.trim()) {
                        case "DINGTALK":
                            dingTalkAlertService.send(alertTitle, alertContent);
                            success = true;
                            break;
                        case "EMAIL":
                            if (emailAlertService != null) {
                                emailAlertService.send(alertTitle, alertContent, rule.getRecipients());
                                success = true;
                            } else {
                                log.warn("邮件告警服务未配置");
                            }
                            break;
                        case "WECHAT":
                            wechatAlertService.send(alertTitle, alertContent);
                            success = true;
                            break;
                        default:
                            log.warn("未知的告警渠道: {}", channel);
                    }
                } catch (Exception e) {
                    log.error("发送{}告警失败", channel, e);
                    errorMsg.append(channel).append(":").append(e.getMessage()).append("; ");
                }
            }

            // 更新告警日志状态
            alertLog.setSendStatus(success ? "SUCCESS" : "FAIL");
            alertLog.setSendTime(LocalDateTime.now());
            if (errorMsg.length() > 0) {
                alertLog.setErrorMessage(errorMsg.toString());
            }

            // 保存告警日志（这里简化处理，实际应该有AlertLogService）
            log.info("告警发送{}: {}", success ? "成功" : "失败", alertTitle);

            // 设置频率限制
            if (success) {
                redisTemplate.opsForValue().set(ruleKey, "1", ALERT_RATE_LIMIT.toMinutes(), TimeUnit.MINUTES);
            }
        } catch (Exception e) {
            log.error("发送告警失败", e);
        }
    }

    @Override
    public boolean shouldSendAlert(String ruleKey) {
        String value = redisTemplate.opsForValue().get(ruleKey);
        return value == null;
    }

    @Override
    public boolean checkRecovery(String ruleKey) {
        // 简化实现：检查Redis中的告警状态
        String alertKey = "alert:active:" + ruleKey;
        String value = redisTemplate.opsForValue().get(alertKey);
        return value != null;
    }

    @Override
    public List<AlertLog> findRecentAlerts(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 20; // 默认返回20条
        }
        
        // 查询最近的告警日志，按创建时间倒序
        LambdaQueryWrapper<AlertLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(AlertLog::getCreateTime)
               .last("LIMIT " + limit);
        
        List<AlertLog> alerts = alertLogMapper.selectList(wrapper);
        log.debug("查询到{}条最近告警记录", alerts.size());
        
        return alerts;
    }
}
