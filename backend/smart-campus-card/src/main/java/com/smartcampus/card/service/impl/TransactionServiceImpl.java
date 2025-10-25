package com.smartcampus.card.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.card.dto.ConsumeDTO;
import com.smartcampus.card.dto.TransactionQueryDTO;
import com.smartcampus.card.entity.Card;
import com.smartcampus.card.entity.CardTransaction;
import com.smartcampus.card.mapper.CardMapper;
import com.smartcampus.card.mapper.CardTransactionMapper;
import com.smartcampus.card.service.TransactionService;
import com.smartcampus.card.vo.TransactionStatisticsVO;
import com.smartcampus.card.vo.TransactionVO;
import com.smartcampus.common.core.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 一卡通交易服务实现类
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 实现交易相关的核心业务逻辑，包括消费、退款、查询、统计等
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionServiceImpl extends ServiceImpl<CardTransactionMapper, CardTransaction> implements TransactionService {

    private final CardTransactionMapper transactionMapper;
    private final CardMapper cardMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String consume(ConsumeDTO consumeDTO) {
        // 1. 验证卡片状态
        Card card = cardMapper.selectById(consumeDTO.getCardId());
        if (card == null) {
            throw new BusinessException("卡片不存在");
        }
        if (!"NORMAL".equals(card.getStatus())) {
            throw new BusinessException("卡片状态异常，无法消费");
        }

        // 2. 验证密码（如果需要）
        if (consumeDTO.getPassword() != null && !consumeDTO.getPassword().isEmpty()) {
            if (!consumeDTO.getPassword().equals(card.getPassword())) {
                throw new BusinessException("支付密码错误");
            }
        }

        // 3. 检查余额
        if (card.getBalance().compareTo(consumeDTO.getAmount()) < 0) {
            throw new BusinessException("余额不足");
        }

        // 4. 检查消费限额
        if (!checkConsumptionLimit(card.getId(), consumeDTO.getAmount())) {
            throw new BusinessException("超出消费限额");
        }

        // 5. 扣款
        BigDecimal balanceBefore = card.getBalance();
        BigDecimal balanceAfter = balanceBefore.subtract(consumeDTO.getAmount());

        // 使用乐观锁更新余额
        card.setBalance(balanceAfter);
        card.setLastUseTime(LocalDateTime.now());
        int updated = cardMapper.updateById(card);
        if (updated == 0) {
            throw new BusinessException("消费失败，请重试");
        }

        // 6. 记录交易
        CardTransaction transaction = new CardTransaction();
        transaction.setTransactionNo(generateTransactionNo());
        transaction.setCardId(card.getId());
        transaction.setUserId(card.getUserId());
        transaction.setTransactionType("CONSUME");
        transaction.setBusinessType(consumeDTO.getBusinessType());
        transaction.setAmount(consumeDTO.getAmount());
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setPaymentMethod("CARD");
        transaction.setMerchantId(consumeDTO.getMerchantId());
        transaction.setMerchantName(consumeDTO.getMerchantName());
        transaction.setTerminalNo(consumeDTO.getTerminalNo());
        transaction.setPosNo(consumeDTO.getPosNo());
        transaction.setOperatorId(consumeDTO.getOperatorId());
        transaction.setOperatorName(consumeDTO.getOperatorName());
        transaction.setTransactionStatus("SUCCESS");
        transaction.setTransactionTime(LocalDateTime.now());
        transaction.setRemark(consumeDTO.getRemark());

        transactionMapper.insert(transaction);

        // 7. 更新今日消费金额缓存
        updateDailyConsumptionCache(card.getId(), consumeDTO.getAmount());

        log.info("消费成功: transactionNo={}, cardId={}, amount={}",
                transaction.getTransactionNo(), card.getId(), consumeDTO.getAmount());

        return transaction.getTransactionNo();
    }

    @Override
    public Page<TransactionVO> pageTransaction(TransactionQueryDTO queryDTO) {
        Page<CardTransaction> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<CardTransaction> wrapper = new LambdaQueryWrapper<>();

        // 添加查询条件
        if (queryDTO.getCardId() != null) {
            wrapper.eq(CardTransaction::getCardId, queryDTO.getCardId());
        }
        if (queryDTO.getUserId() != null) {
            wrapper.eq(CardTransaction::getUserId, queryDTO.getUserId());
        }
        if (queryDTO.getTransactionType() != null) {
            wrapper.eq(CardTransaction::getTransactionType, queryDTO.getTransactionType());
        }
        if (queryDTO.getBusinessType() != null) {
            wrapper.eq(CardTransaction::getBusinessType, queryDTO.getBusinessType());
        }
        if (queryDTO.getMerchantId() != null) {
            wrapper.eq(CardTransaction::getMerchantId, queryDTO.getMerchantId());
        }
        if (queryDTO.getStartTime() != null) {
            wrapper.ge(CardTransaction::getTransactionTime, queryDTO.getStartTime());
        }
        if (queryDTO.getEndTime() != null) {
            wrapper.le(CardTransaction::getTransactionTime, queryDTO.getEndTime());
        }
        if (queryDTO.getTransactionNo() != null) {
            wrapper.like(CardTransaction::getTransactionNo, queryDTO.getTransactionNo());
        }

        // 按时间倒序
        wrapper.orderByDesc(CardTransaction::getTransactionTime);

        Page<CardTransaction> transactionPage = transactionMapper.selectPage(page, wrapper);

        // 转换为VO
        Page<TransactionVO> voPage = new Page<>(transactionPage.getCurrent(), transactionPage.getSize(), transactionPage.getTotal());
        List<TransactionVO> records = transactionPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(records);

        return voPage;
    }

    @Override
    public TransactionVO getByTransactionNo(String transactionNo) {
        LambdaQueryWrapper<CardTransaction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CardTransaction::getTransactionNo, transactionNo);
        CardTransaction transaction = transactionMapper.selectOne(wrapper);

        if (transaction == null) {
            throw new BusinessException("交易记录不存在");
        }

        return convertToVO(transaction);
    }

    @Override
    public List<TransactionVO> getUserTransactions(Long userId, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<CardTransaction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CardTransaction::getUserId, userId);

        if (startDate != null) {
            wrapper.ge(CardTransaction::getTransactionTime, startDate.atStartOfDay());
        }
        if (endDate != null) {
            wrapper.le(CardTransaction::getTransactionTime, endDate.plusDays(1).atStartOfDay());
        }

        wrapper.orderByDesc(CardTransaction::getTransactionTime);

        List<CardTransaction> transactions = transactionMapper.selectList(wrapper);
        return transactions.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public TransactionStatisticsVO getTodayStatistics(Long cardId) {
        LocalDate today = LocalDate.now();
        return getStatistics(cardId, today.atStartOfDay(), today.plusDays(1).atStartOfDay());
    }

    @Override
    public TransactionStatisticsVO getMonthlyStatistics(Long cardId, int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.plusMonths(1);
        return getStatistics(cardId, startDate.atStartOfDay(), endDate.atStartOfDay());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String refund(String transactionNo, BigDecimal amount, String reason) {
        // 1. 查找原交易
        LambdaQueryWrapper<CardTransaction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CardTransaction::getTransactionNo, transactionNo);
        CardTransaction originalTransaction = transactionMapper.selectOne(wrapper);

        if (originalTransaction == null) {
            throw new BusinessException("原交易不存在");
        }
        if (!"SUCCESS".equals(originalTransaction.getTransactionStatus())) {
            throw new BusinessException("原交易状态异常，无法退款");
        }
        if (!"CONSUME".equals(originalTransaction.getTransactionType())) {
            throw new BusinessException("只能对消费交易进行退款");
        }

        // 2. 确定退款金额
        BigDecimal refundAmount = amount != null ? amount : originalTransaction.getAmount();
        if (refundAmount.compareTo(originalTransaction.getAmount()) > 0) {
            throw new BusinessException("退款金额不能超过原交易金额");
        }

        // 3. 退款到卡片
        Card card = cardMapper.selectById(originalTransaction.getCardId());
        BigDecimal balanceBefore = card.getBalance();
        BigDecimal balanceAfter = balanceBefore.add(refundAmount);
        card.setBalance(balanceAfter);
        card.setUpdateTime(LocalDateTime.now());
        cardMapper.updateById(card);

        // 4. 记录退款交易
        CardTransaction refundTransaction = new CardTransaction();
        refundTransaction.setTransactionNo(generateTransactionNo());
        refundTransaction.setCardId(card.getId());
        refundTransaction.setUserId(card.getUserId());
        refundTransaction.setTransactionType("REFUND");
        refundTransaction.setBusinessType(originalTransaction.getBusinessType());
        refundTransaction.setAmount(refundAmount);
        refundTransaction.setBalanceBefore(balanceBefore);
        refundTransaction.setBalanceAfter(balanceAfter);
        refundTransaction.setPaymentMethod("CARD");
        refundTransaction.setMerchantId(originalTransaction.getMerchantId());
        refundTransaction.setMerchantName(originalTransaction.getMerchantName());
        refundTransaction.setTransactionStatus("SUCCESS");
        refundTransaction.setTransactionTime(LocalDateTime.now());
        refundTransaction.setRemark("退款原因：" + reason + "，原交易号：" + transactionNo);

        transactionMapper.insert(refundTransaction);

        log.info("退款成功: refundNo={}, originalNo={}, amount={}",
                refundTransaction.getTransactionNo(), transactionNo, refundAmount);

        return refundTransaction.getTransactionNo();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean reverse(String transactionNo, String reason) {
        // 1. 查找交易
        LambdaQueryWrapper<CardTransaction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CardTransaction::getTransactionNo, transactionNo);
        CardTransaction transaction = transactionMapper.selectOne(wrapper);

        if (transaction == null) {
            throw new BusinessException("交易不存在");
        }
        if ("REVERSED".equals(transaction.getTransactionStatus())) {
            throw new BusinessException("交易已冲正");
        }

        // 2. 根据交易类型执行冲正
        Card card = cardMapper.selectById(transaction.getCardId());
        if ("CONSUME".equals(transaction.getTransactionType())) {
            // 消费冲正：退回金额
            card.setBalance(card.getBalance().add(transaction.getAmount()));
        } else if ("RECHARGE".equals(transaction.getTransactionType())) {
            // 充值冲正：扣除金额
            if (card.getBalance().compareTo(transaction.getAmount()) < 0) {
                throw new BusinessException("余额不足，无法冲正充值交易");
            }
            card.setBalance(card.getBalance().subtract(transaction.getAmount()));
        } else {
            throw new BusinessException("该交易类型不支持冲正");
        }

        card.setUpdateTime(LocalDateTime.now());
        cardMapper.updateById(card);

        // 3. 更新交易状态
        transaction.setTransactionStatus("REVERSED");
        transaction.setRemark((transaction.getRemark() != null ? transaction.getRemark() + "；" : "") +
                            "冲正原因：" + reason + "，冲正时间：" + LocalDateTime.now());
        transactionMapper.updateById(transaction);

        log.info("交易冲正成功: transactionNo={}, reason={}", transactionNo, reason);
        return true;
    }

    @Override
    public boolean checkConsumptionLimit(Long cardId, BigDecimal amount) {
        Card card = cardMapper.selectById(cardId);
        if (card == null) {
            return false;
        }

        // 1. 检查单笔限额
        if (card.getSingleLimit() != null && amount.compareTo(card.getSingleLimit()) > 0) {
            log.warn("超出单笔消费限额: cardId={}, amount={}, limit={}",
                    cardId, amount, card.getSingleLimit());
            return false;
        }

        // 2. 检查日限额
        if (card.getDailyLimit() != null) {
            String key = "card:daily:consumption:" + cardId + ":" + LocalDate.now();
            Object consumed = redisTemplate.opsForValue().get(key);
            BigDecimal dailyConsumed = consumed != null ? new BigDecimal(consumed.toString()) : BigDecimal.ZERO;

            if (dailyConsumed.add(amount).compareTo(card.getDailyLimit()) > 0) {
                log.warn("超出日消费限额: cardId={}, todayConsumed={}, amount={}, limit={}",
                        cardId, dailyConsumed, amount, card.getDailyLimit());
                return false;
            }
        }

        return true;
    }

    @Override
    public TransactionStatisticsVO getMerchantSummary(Long merchantId, LocalDate date) {
        LocalDateTime startTime = date.atStartOfDay();
        LocalDateTime endTime = date.plusDays(1).atStartOfDay();

        LambdaQueryWrapper<CardTransaction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CardTransaction::getMerchantId, merchantId)
               .between(CardTransaction::getTransactionTime, startTime, endTime);

        return calculateStatistics(wrapper);
    }

    /**
     * 生成交易流水号
     */
    private String generateTransactionNo() {
        return "TXN" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) +
               UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    /**
     * 转换为VO
     */
    private TransactionVO convertToVO(CardTransaction transaction) {
        TransactionVO vo = new TransactionVO();
        BeanUtils.copyProperties(transaction, vo);
        return vo;
    }

    /**
     * 获取统计数据
     */
    private TransactionStatisticsVO getStatistics(Long cardId, LocalDateTime startTime, LocalDateTime endTime) {
        LambdaQueryWrapper<CardTransaction> wrapper = new LambdaQueryWrapper<>();
        if (cardId != null) {
            wrapper.eq(CardTransaction::getCardId, cardId);
        }
        wrapper.between(CardTransaction::getTransactionTime, startTime, endTime);

        return calculateStatistics(wrapper);
    }

    /**
     * 计算统计数据
     */
    private TransactionStatisticsVO calculateStatistics(LambdaQueryWrapper<CardTransaction> wrapper) {
        List<CardTransaction> transactions = transactionMapper.selectList(wrapper);

        TransactionStatisticsVO vo = new TransactionStatisticsVO();
        vo.setTotalCount(transactions.size());

        // 计算各类型交易统计
        BigDecimal totalRecharge = BigDecimal.ZERO;
        BigDecimal totalConsume = BigDecimal.ZERO;
        BigDecimal totalRefund = BigDecimal.ZERO;
        int rechargeCount = 0;
        int consumeCount = 0;
        int refundCount = 0;

        for (CardTransaction transaction : transactions) {
            switch (transaction.getTransactionType()) {
                case "RECHARGE":
                    totalRecharge = totalRecharge.add(transaction.getAmount());
                    rechargeCount++;
                    break;
                case "CONSUME":
                    totalConsume = totalConsume.add(transaction.getAmount());
                    consumeCount++;
                    break;
                case "REFUND":
                    totalRefund = totalRefund.add(transaction.getAmount());
                    refundCount++;
                    break;
            }
        }

        vo.setRechargeAmount(totalRecharge);
        vo.setRechargeCount(rechargeCount);
        vo.setConsumeAmount(totalConsume);
        vo.setConsumeCount(consumeCount);
        vo.setRefundAmount(totalRefund);
        vo.setRefundCount(refundCount);
        vo.setTotalAmount(totalRecharge.add(totalConsume).add(totalRefund));

        return vo;
    }

    /**
     * 更新今日消费金额缓存
     */
    private void updateDailyConsumptionCache(Long cardId, BigDecimal amount) {
        String key = "card:daily:consumption:" + cardId + ":" + LocalDate.now();
        Object consumed = redisTemplate.opsForValue().get(key);
        BigDecimal dailyConsumed = consumed != null ? new BigDecimal(consumed.toString()) : BigDecimal.ZERO;
        dailyConsumed = dailyConsumed.add(amount);

        // 设置缓存，过期时间到第二天凌晨
        long seconds = LocalDateTime.now().until(LocalDate.now().plusDays(1).atStartOfDay(),
                                                 java.time.temporal.ChronoUnit.SECONDS);
        redisTemplate.opsForValue().set(key, dailyConsumed.toString(), seconds, TimeUnit.SECONDS);
    }
}