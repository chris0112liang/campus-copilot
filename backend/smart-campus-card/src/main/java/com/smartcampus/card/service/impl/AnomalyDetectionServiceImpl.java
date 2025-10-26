package com.smartcampus.card.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.smartcampus.card.entity.*;
import com.smartcampus.card.mapper.*;
import com.smartcampus.card.service.AnomalyDetectionService;
import com.smartcampus.card.vo.AnomalyAlertVO;
import com.smartcampus.card.vo.AnomalyReportVO;
import com.smartcampus.card.vo.AnomalyRuleVO;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import org.apache.commons.lang3.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 异常检测服务实现类
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 提供一卡通交易异常检测和告警功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnomalyDetectionServiceImpl implements AnomalyDetectionService {

    private final CardTransactionMapper transactionMapper;
    private final CardMapper cardMapper;
    private final AnomalyAlertMapper anomalyAlertMapper;
    private final AnomalyRuleMapper anomalyRuleMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    // Redis Key前缀
    private static final String REDIS_KEY_TRANSACTION = "card:anomaly:transaction:";
    private static final String REDIS_KEY_RISK_SCORE = "card:anomaly:risk:";
    
    // 默认阈值配置
    private static final int DEFAULT_FREQUENT_THRESHOLD = 5; // 5分钟内交易5次
    private static final int DEFAULT_FREQUENT_WINDOW = 5; // 5分钟时间窗口
    private static final BigDecimal DEFAULT_LARGE_AMOUNT = new BigDecimal("500"); // 500元
    private static final int MIDNIGHT_START_HOUR = 23; // 深夜开始时间
    private static final int MIDNIGHT_END_HOUR = 6; // 深夜结束时间

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<AnomalyAlertVO> detectTransaction(CardTransaction transaction) {
        log.info("开始实时检测交易异常，交易号：{}", transaction.getTransactionNo());
        
        List<AnomalyAlertVO> alerts = new ArrayList<>();

        AnomalyRule frequentRule = getActiveRuleByType("FREQUENT");
        AnomalyRule amountRule = getActiveRuleByType("AMOUNT");

        // 1. 检测频繁交易
        if (detectFrequentTransactions(transaction.getCardId(),
                DEFAULT_FREQUENT_WINDOW, DEFAULT_FREQUENT_THRESHOLD, frequentRule)) {
            AnomalyAlert alert = createAlert(transaction, "FREQUENT_TRANSACTION",
                    "HIGH", "检测到频繁交易", frequentRule);
            anomalyAlertMapper.insert(alert);
            alerts.add(convertToVO(alert));
        }

        // 2. 检测大额交易
        if (isLargeTransaction(transaction, amountRule)) {
            AnomalyAlert alert = createAlert(transaction, "LARGE_AMOUNT",
                    "MEDIUM", "检测到大额交易", amountRule);
            anomalyAlertMapper.insert(alert);
            alerts.add(convertToVO(alert));
        }

        // 3. 检测深夜交易
        if (detectMidnightTransaction(transaction)) {
            AnomalyAlert alert = createAlert(transaction, "MIDNIGHT_CONSUME",
                    "LOW", "检测到深夜交易", null);
            anomalyAlertMapper.insert(alert);
            alerts.add(convertToVO(alert));
        }

        // 4. 检测重复交易
        if (detectDuplicateTransaction(transaction, 30)) {
            AnomalyAlert alert = createAlert(transaction, "DUPLICATE_TRANSACTION",
                    "HIGH", "检测到疑似重复交易", null);
            anomalyAlertMapper.insert(alert);
            alerts.add(convertToVO(alert));
        }

        // 5. 更新风险分数缓存
        updateRiskScoreCache(transaction.getCardId());

        log.info("交易异常检测完成，发现{}个异常", alerts.size());
        return alerts;
    }

    @Override
    public AnomalyReportVO batchDetect(LocalDateTime startTime, LocalDateTime endTime) {
        log.info("开始批量检测历史交易，时间范围：{} 至 {}", startTime, endTime);
        
        // 查询时间范围内的所有交易
        LambdaQueryWrapper<CardTransaction> wrapper = Wrappers.lambdaQuery();
        wrapper.between(CardTransaction::getTransactionTime, startTime, endTime)
               .eq(CardTransaction::getStatus, "SUCCESS")
               .orderByDesc(CardTransaction::getTransactionTime);
        
        List<CardTransaction> transactions = transactionMapper.selectList(wrapper);
        
        // 对每笔交易进行检测
        List<AnomalyAlertVO> allAlerts = new ArrayList<>();
        for (CardTransaction transaction : transactions) {
            List<AnomalyAlertVO> alerts = detectTransaction(transaction);
            allAlerts.addAll(alerts);
        }

        // 生成异常报告
        AnomalyReportVO report = generateAnomalyReport(startTime, endTime);
        report.setAnomalyDetails(allAlerts);
        
        log.info("批量检测完成，共检测{}笔交易，发现{}个异常", transactions.size(), allAlerts.size());
        return report;
    }

    @Override
    public boolean detectFrequentTransactions(Long cardId, int minutes, int threshold) {
        return detectFrequentTransactions(cardId, minutes, threshold, null);
    }

    private boolean detectFrequentTransactions(Long cardId, int minutes, int threshold, AnomalyRule rule) {
        // 查询时间窗口内的交易记录
        int windowMinutes = minutes > 0 ? minutes
                : Optional.ofNullable(rule).map(AnomalyRule::getTimeWindow).orElse(DEFAULT_FREQUENT_WINDOW);
        int thresholdCount = threshold > 0 ? threshold
                : Optional.ofNullable(rule).map(AnomalyRule::getTransactionCountThreshold).orElse(DEFAULT_FREQUENT_THRESHOLD);

        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusMinutes(windowMinutes);
        
        // 尝试从Redis缓存获取最近交易数量
        String cacheKey = REDIS_KEY_TRANSACTION + cardId + ":" + windowMinutes;
        ValueOperations<String, Object> valueOps = redisTemplate.opsForValue();
        Object cachedCount = valueOps.get(cacheKey);
        
        long count;
        if (cachedCount != null) {
            count = ((Number) cachedCount).longValue();
            log.debug("从缓存获取交易数量，卡片ID：{}，数量：{}", cardId, count);
        } else {
            // 缓存未命中，查询数据库
            LambdaQueryWrapper<CardTransaction> wrapper = Wrappers.lambdaQuery();
            wrapper.eq(CardTransaction::getCardId, cardId)
                   .between(CardTransaction::getTransactionTime, startTime, endTime)
                   .eq(CardTransaction::getStatus, "SUCCESS");
            
            count = transactionMapper.selectCount(wrapper);
            
            // 缓存结果（缓存1分钟）
            valueOps.set(cacheKey, count, 1, TimeUnit.MINUTES);
        }
        
        boolean isAnomalous = count >= thresholdCount;
        if (isAnomalous) {
            log.warn("检测到频繁交易，卡片ID：{}，{}分钟内交易{}次", cardId, windowMinutes, count);
        }
        
        return isAnomalous;
    }

    @Override
    public boolean detectLargeTransaction(CardTransaction transaction) {
        return isLargeTransaction(transaction, getActiveRuleByType("AMOUNT"));
    }

    private boolean isLargeTransaction(CardTransaction transaction, AnomalyRule rule) {
        if (transaction.getAmount() == null) {
            return false;
        }

        BigDecimal threshold = Optional.ofNullable(rule)
                .map(AnomalyRule::getAmountThreshold)
                .orElse(DEFAULT_LARGE_AMOUNT);

        boolean isAnomalous = transaction.getAmount().compareTo(threshold) > 0;
        if (isAnomalous) {
            log.warn("检测到大额交易，卡片ID：{}，金额：{}", transaction.getCardId(), transaction.getAmount());
        }
        return isAnomalous;
    }

    @Override
    public boolean detectRemoteTransaction(Long cardId, String currentLocation, int timeWindow) {
        // 查询时间窗口内的最近一笔交易
        LocalDateTime startTime = LocalDateTime.now().minusMinutes(timeWindow);
        
        LambdaQueryWrapper<CardTransaction> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(CardTransaction::getCardId, cardId)
               .ge(CardTransaction::getTransactionTime, startTime)
               .eq(CardTransaction::getStatus, "SUCCESS")
               .orderByDesc(CardTransaction::getTransactionTime)
               .last("LIMIT 1");
        
        CardTransaction lastTransaction = transactionMapper.selectOne(wrapper);
        
        if (lastTransaction == null || lastTransaction.getTerminalLocation() == null) {
            return false;
        }
        
        // 简化的位置比较（实际应使用地理位置计算）
        boolean isAnomalous = !lastTransaction.getTerminalLocation().equals(currentLocation);
        if (isAnomalous) {
            log.warn("检测到异地交易，卡片ID：{}，上次位置：{}，当前位置：{}", 
                    cardId, lastTransaction.getTerminalLocation(), currentLocation);
        }
        
        return isAnomalous;
    }

    @Override
    public boolean detectMidnightTransaction(CardTransaction transaction) {
        if (transaction.getTransactionTime() == null) {
            return false;
        }
        
        int hour = transaction.getTransactionTime().getHour();
        boolean isAnomalous = hour >= MIDNIGHT_START_HOUR || hour < MIDNIGHT_END_HOUR;
        
        if (isAnomalous) {
            log.warn("检测到深夜交易，卡片ID：{}，交易时间：{}", 
                    transaction.getCardId(), transaction.getTransactionTime());
        }
        
        return isAnomalous;
    }

    @Override
    public boolean detectDuplicateTransaction(CardTransaction transaction, int seconds) {
        if (transaction.getCardId() == null || transaction.getAmount() == null) {
            return false;
        }
        
        LocalDateTime startTime = LocalDateTime.now().minusSeconds(seconds);
        
        // 使用Redis缓存最近的交易记录
        String recentTxKey = REDIS_KEY_TRANSACTION + "recent:" + transaction.getCardId();
        
        // 将当前交易添加到Redis List（保留最近的交易）
        redisTemplate.opsForList().leftPush(recentTxKey, 
                transaction.getAmount() + ":" + System.currentTimeMillis());
        redisTemplate.expire(recentTxKey, seconds, TimeUnit.SECONDS);
        
        // 查询数据库确认
        LambdaQueryWrapper<CardTransaction> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(CardTransaction::getCardId, transaction.getCardId())
               .eq(CardTransaction::getAmount, transaction.getAmount())
               .ge(CardTransaction::getTransactionTime, startTime)
               .eq(CardTransaction::getStatus, "SUCCESS");
        
        long count = transactionMapper.selectCount(wrapper);
        
        // 如果存在2笔或以上相同金额的交易，认为可能是重复交易
        boolean isAnomalous = count >= 2;
        if (isAnomalous) {
            log.warn("检测到可能的重复交易，卡片ID：{}，金额：{}", 
                    transaction.getCardId(), transaction.getAmount());
        }
        
        return isAnomalous;
    }

    @Override
    public boolean detectBalanceAnomaly(Long cardId) {
        Card card = cardMapper.selectById(cardId);
        if (card == null || card.getBalance() == null) {
            return false;
        }
        
        // 检查余额是否异常（负数或异常高）
        boolean isNegative = card.getBalance().compareTo(BigDecimal.ZERO) < 0;
        boolean isTooHigh = card.getBalance().compareTo(new BigDecimal("10000")) > 0;
        
        boolean isAnomalous = isNegative || isTooHigh;
        if (isAnomalous) {
            log.warn("检测到余额异常，卡片ID：{}，余额：{}", cardId, card.getBalance());
        }
        
        return isAnomalous;
    }

    @Override
    public List<AnomalyRuleVO> getAnomalyRules() {
        List<AnomalyRule> rules = anomalyRuleMapper.selectList(null);
        return rules.stream()
                .map(this::convertRuleToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAnomalyRule(Long ruleId, AnomalyRuleVO ruleVO) {
        AnomalyRule existingRule = anomalyRuleMapper.selectById(ruleId);
        if (existingRule == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "异常规则不存在");
        }
        
        AnomalyRule rule = new AnomalyRule();
        BeanUtils.copyProperties(ruleVO, rule);
        rule.setId(ruleId);
        
        int updated = anomalyRuleMapper.updateById(rule);
        log.info("更新异常规则，ID：{}，结果：{}", ruleId, updated > 0);
        
        return updated > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addAnomalyRule(AnomalyRuleVO ruleVO) {
        // 检查规则编码是否已存在
        LambdaQueryWrapper<AnomalyRule> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(AnomalyRule::getRuleCode, ruleVO.getRuleCode());
        Long count = anomalyRuleMapper.selectCount(wrapper);
        
        if (count > 0) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "规则编码已存在");
        }
        
        AnomalyRule rule = new AnomalyRule();
        BeanUtils.copyProperties(ruleVO, rule);
        rule.setEnabled(true);
        rule.setTriggerCount(0);
        
        anomalyRuleMapper.insert(rule);
        log.info("添加异常规则，规则编码：{}，ID：{}", rule.getRuleCode(), rule.getId());
        
        return rule.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteAnomalyRule(Long ruleId) {
        int deleted = anomalyRuleMapper.deleteById(ruleId);
        log.info("删除异常规则，ID：{}，结果：{}", ruleId, deleted > 0);
        return deleted > 0;
    }

    @Override
    public List<AnomalyAlertVO> getAnomalyAlerts(Long cardId, LocalDateTime startTime, 
                                                 LocalDateTime endTime) {
        LambdaQueryWrapper<AnomalyAlert> wrapper = Wrappers.lambdaQuery();
        
        if (cardId != null) {
            wrapper.eq(AnomalyAlert::getCardId, cardId);
        }
        if (startTime != null && endTime != null) {
            wrapper.between(AnomalyAlert::getOccurTime, startTime, endTime);
        }
        
        wrapper.orderByDesc(AnomalyAlert::getOccurTime);
        
        List<AnomalyAlert> alerts = anomalyAlertMapper.selectList(wrapper);
        return alerts.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleAnomalyAlert(Long alertId, String action, String remark) {
        AnomalyAlert alert = anomalyAlertMapper.selectById(alertId);
        if (alert == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "告警记录不存在");
        }
        
        // 根据动作处理
        switch (action) {
            case "IGNORE":
                alert.setHandleStatus("IGNORED");
                break;
            case "BLOCK":
                alert.setHandleStatus("RESOLVED");
                // 冻结卡片
                autoFreezeCard(alert.getCardId(), "异常交易，系统自动冻结");
                break;
            case "NOTIFY":
                alert.setHandleStatus("RESOLVED");
                // 发送通知（这里简化）
                sendAnomalyNotification(convertToVO(alert), "EMAIL");
                break;
            default:
                throw new BusinessException(ErrorCode.PARAM_ERROR, "无效的处理动作");
        }
        
        alert.setHandleTime(LocalDateTime.now());
        alert.setHandleRemark(remark);
        
        int updated = anomalyAlertMapper.updateById(alert);
        log.info("处理异常告警，ID：{}，动作：{}，结果：{}", alertId, action, updated > 0);
        
        return updated > 0;
    }

    @Override
    public AnomalyReportVO generateAnomalyReport(LocalDateTime startTime, LocalDateTime endTime) {
        log.info("开始生成异常分析报告，时间范围：{} 至 {}", startTime, endTime);
        
        AnomalyReportVO report = new AnomalyReportVO();
        report.setReportType("CUSTOM");
        report.setStartDate(startTime.toLocalDate());
        report.setEndDate(endTime.toLocalDate());
        report.setGenerateTime(LocalDate.now());

        // 统计异常数量
        LambdaQueryWrapper<AnomalyAlert> wrapper = Wrappers.lambdaQuery();
        wrapper.between(AnomalyAlert::getOccurTime, startTime, endTime);
        
        List<AnomalyAlert> alerts = anomalyAlertMapper.selectList(wrapper);
        report.setTotalAnomalies(alerts.size());
        
        // 按状态统计
        Map<String, Long> statusCount = alerts.stream()
                .collect(Collectors.groupingBy(AnomalyAlert::getHandleStatus, Collectors.counting()));
        report.setResolvedCount(statusCount.getOrDefault("RESOLVED", 0L).intValue());
        report.setPendingCount(statusCount.getOrDefault("PENDING", 0L).intValue());
        report.setIgnoredCount(statusCount.getOrDefault("IGNORED", 0L).intValue());

        // 按级别统计
        Map<String, Long> levelCount = alerts.stream()
                .collect(Collectors.groupingBy(AnomalyAlert::getAnomalyLevel, Collectors.counting()));
        report.setCriticalCount(levelCount.getOrDefault("CRITICAL", 0L).intValue());
        report.setHighCount(levelCount.getOrDefault("HIGH", 0L).intValue());
        report.setMediumCount(levelCount.getOrDefault("MEDIUM", 0L).intValue());
        report.setLowCount(levelCount.getOrDefault("LOW", 0L).intValue());

        // 按类型统计
        Map<String, Integer> typeDistribution = alerts.stream()
                .collect(Collectors.groupingBy(
                        AnomalyAlert::getAnomalyType, 
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));
        report.setTypeDistribution(typeDistribution);

        // 统计涉及卡片数
        Set<Long> affectedCardIds = alerts.stream()
                .map(AnomalyAlert::getCardId)
                .collect(Collectors.toSet());
        report.setAffectedCards(affectedCardIds.size());

        log.info("异常分析报告生成完成");
        return report;
    }

    @Override
    public List<Long> getHighRiskCards(int limit) {
        // 查询所有活跃卡片
        LambdaQueryWrapper<Card> cardWrapper = Wrappers.lambdaQuery();
        cardWrapper.eq(Card::getStatus, "NORMAL")
                   .orderByDesc(Card::getLastUseTime)
                   .last("LIMIT " + (limit * 2)); // 查询更多卡片用于排序
        
        List<Card> cards = cardMapper.selectList(cardWrapper);
        
        // 计算每张卡片的风险分数并排序
        return cards.stream()
                .map(card -> Map.entry(card.getId(), calculateRiskScore(card.getId())))
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    @Override
    public int calculateRiskScore(Long cardId) {
        // 尝试从缓存获取
        String cacheKey = REDIS_KEY_RISK_SCORE + cardId;
        ValueOperations<String, Object> valueOps = redisTemplate.opsForValue();
        Object cachedScore = valueOps.get(cacheKey);
        if (cachedScore != null) {
            return (Integer) cachedScore;
        }
        
        int score = 0;
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime last30Days = now.minusDays(30);

        // 1. 查询最近30天的异常告警数量（权重40%）
        LambdaQueryWrapper<AnomalyAlert> alertWrapper = Wrappers.lambdaQuery();
        alertWrapper.eq(AnomalyAlert::getCardId, cardId)
                   .ge(AnomalyAlert::getOccurTime, last30Days);
        long alertCount = anomalyAlertMapper.selectCount(alertWrapper);
        score += (int) Math.min(alertCount * 10, 40); // 每次异常10分，最高40分

        // 2. 查询最近30天的交易频率（权重30%）
        LambdaQueryWrapper<CardTransaction> transactionWrapper = Wrappers.lambdaQuery();
        transactionWrapper.eq(CardTransaction::getCardId, cardId)
                         .ge(CardTransaction::getTransactionTime, last30Days);
        long transactionCount = transactionMapper.selectCount(transactionWrapper);
        if (transactionCount > 100) {
            score += 30; // 交易频率过高
        } else if (transactionCount > 50) {
            score += 15;
        }

        // 3. 检查余额异常（权重30%）
        if (detectBalanceAnomaly(cardId)) {
            score += 30;
        }

        // 风险分数最高100分
        score = Math.min(score, 100);
        
        // 缓存10分钟
        valueOps.set(cacheKey, score, 10, TimeUnit.MINUTES);
        
        log.debug("计算卡片风险分数，卡片ID：{}，分数：{}", cardId, score);
        return score;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean autoFreezeCard(Long cardId, String reason) {
        Card card = cardMapper.selectById(cardId);
        if (card == null) {
            log.error("卡片不存在，无法冻结，卡片ID：{}", cardId);
            return false;
        }
        
        if ("FROZEN".equals(card.getStatus())) {
            log.warn("卡片已冻结，卡片ID：{}", cardId);
            return true;
        }
        
        card.setStatus("FROZEN");
        card.setRemark(reason);
        
        int updated = cardMapper.updateById(card);
        if (updated > 0) {
            log.warn("自动冻结卡片，卡片ID：{}，原因：{}", cardId, reason);
        }
        
        return updated > 0;
    }

    @Override
    public boolean sendAnomalyNotification(AnomalyAlertVO alert, String notifyType) {
        log.info("发送异常告警通知，告警ID：{}，类型：{}，级别：{}", 
                alert.getId(), notifyType, alert.getAnomalyLevel());
        
        // 集成说明：当前为简化实现，仅记录日志
        // 扩展建议：集成smart-campus-notice模块的通知服务
        // 集成示例：
        // @Autowired
        // private MessageService messageService;
        //
        // MessageSendRequest request = MessageSendRequest.builder()
        //     .userId(alert.getUserId())
        //     .title("异常交易告警")
        //     .content(buildNotificationContent(alert))
        //     .type(notifyType)
        //     .priority(mapAlertLevelToPriority(alert.getAnomalyLevel()))
        //     .build();
        // return messageService.sendMessage(request);
        
        try {
            // 构建通知内容
            String content = buildNotificationContent(alert);
            
            // 根据通知类型发送（简化实现：仅记录日志）
            switch (notifyType) {
                case "SMS":
                    log.info("【短信通知】卡号：{}，内容：{}", alert.getCardNumber(), content);
                    // 实际应调用：smsService.sendSms(alert.getUserId(), content)
                    break;
                case "EMAIL":
                    log.info("【邮件通知】卡号：{}，内容：{}", alert.getCardNumber(), content);
                    // 实际应调用：emailService.sendEmail(getUserEmail(alert.getUserId()), "异常交易告警", content)
                    break;
                case "PUSH":
                    log.info("【推送通知】卡号：{}，内容：{}", alert.getCardNumber(), content);
                    // 实际应调用：pushService.sendPush(alert.getUserId(), "异常交易告警", content)
                    break;
                case "WECHAT":
                    log.info("【微信通知】卡号：{}，内容：{}", alert.getCardNumber(), content);
                    // 实际应调用：wechatService.sendTemplateMessage(alert.getUserId(), templateId, content)
                    break;
                default:
                    log.warn("不支持的通知类型：{}", notifyType);
                    return false;
            }
            
            log.info("异常告警通知发送成功，告警ID：{}", alert.getId());
            return true;
            
        } catch (Exception e) {
            log.error("发送异常告警通知失败，告警ID：{}", alert.getId(), e);
            return false;
        }
    }
    
    /**
     * 构建通知内容
     */
    private String buildNotificationContent(AnomalyAlertVO alert) {
        StringBuilder content = new StringBuilder();
        content.append("【智慧校园-一卡通异常告警】\n");
        content.append("卡号：").append(alert.getCardNumber()).append("\n");
        content.append("异常类型：").append(translateAnomalyType(alert.getAnomalyType())).append("\n");
        content.append("异常级别：").append(alert.getAnomalyLevel()).append("\n");
        content.append("描述：").append(alert.getDescription()).append("\n");
        
        if (alert.getAmount() != null) {
            content.append("交易金额：").append(alert.getAmount()).append("元\n");
        }
        if (alert.getTransactionNo() != null) {
            content.append("交易流水号：").append(alert.getTransactionNo()).append("\n");
        }
        
        content.append("发生时间：").append(alert.getOccurTime()).append("\n");
        content.append("\n请及时处理！");
        
        return content.toString();
    }
    
    /**
     * 翻译异常类型为中文
     */
    private String translateAnomalyType(String type) {
        return switch (type) {
            case "FREQUENT_TRANSACTION" -> "频繁交易";
            case "LARGE_AMOUNT" -> "大额交易";
            case "MIDNIGHT_CONSUME" -> "深夜消费";
            case "DUPLICATE_TRANSACTION" -> "疑似重复交易";
            case "REMOTE_TRANSACTION" -> "异地交易";
            default -> type;
        };
    }

    /**
     * 创建异常告警记录
     */
    private AnomalyAlert createAlert(CardTransaction transaction, String type,
                                     String defaultLevel, String description, AnomalyRule rule) {
        AnomalyAlert alert = new AnomalyAlert();
        alert.setCardId(transaction.getCardId());
        alert.setCardNumber(transaction.getCardNumber());
        alert.setUserId(transaction.getUserId());
        alert.setAnomalyType(type);
        String level = Optional.ofNullable(rule)
                .map(AnomalyRule::getAlertLevel)
                .filter(StringUtils::isNotBlank)
                .orElse(defaultLevel);
        alert.setAnomalyLevel(level);
        alert.setDescription(description);
        alert.setTransactionId(transaction.getId());
        alert.setTransactionNo(transaction.getTransactionNo());
        alert.setAmount(transaction.getAmount());
        alert.setOccurTime(transaction.getTransactionTime());
        alert.setDetectTime(LocalDateTime.now());
        alert.setHandleStatus("PENDING");
        alert.setAutoHandled(false);
        if (rule != null) {
            alert.setRuleId(rule.getId());
            alert.setRuleName(rule.getRuleName());
        }
        
        return alert;
    }

    /**
     * 转换告警实体为VO
     */
    private AnomalyAlertVO convertToVO(AnomalyAlert alert) {
        AnomalyAlertVO vo = new AnomalyAlertVO();
        BeanUtils.copyProperties(alert, vo);
        return vo;
    }

    /**
     * 转换规则实体为VO
     */
    private AnomalyRuleVO convertRuleToVO(AnomalyRule rule) {
        AnomalyRuleVO vo = new AnomalyRuleVO();
        BeanUtils.copyProperties(rule, vo);
        return vo;
    }

    /**
     * 获取指定类型的活跃规则
     */
    private AnomalyRule getActiveRuleByType(String ruleType) {
        LambdaQueryWrapper<AnomalyRule> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(AnomalyRule::getRuleType, ruleType)
               .eq(AnomalyRule::getEnabled, true)
               .orderByAsc(AnomalyRule::getPriority)
               .last("LIMIT 1");
        
        return anomalyRuleMapper.selectOne(wrapper);
    }

    /**
     * 更新风险分数缓存
     */
    private void updateRiskScoreCache(Long cardId) {
        String cacheKey = REDIS_KEY_RISK_SCORE + cardId;
        redisTemplate.delete(cacheKey); // 删除缓存，下次查询时重新计算
    }
}
