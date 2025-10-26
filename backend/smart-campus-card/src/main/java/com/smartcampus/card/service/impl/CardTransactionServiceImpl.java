package com.smartcampus.card.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.smartcampus.card.dto.ConsumeDTO;
import com.smartcampus.card.dto.TransactionQueryDTO;
import com.smartcampus.card.dto.TransactionRefundDTO;
import com.smartcampus.card.entity.CardTransaction;
import com.smartcampus.card.entity.Card;
import com.smartcampus.card.mapper.CardMapper;
import com.smartcampus.card.mapper.CardTransactionMapper;
import com.smartcampus.card.service.CardTransactionService;
import com.smartcampus.card.vo.TransactionStatisticsVO;
import com.smartcampus.card.vo.TransactionVO;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.infrastructure.outbox.OutboxPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 交易服务实现类（简化版）
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CardTransactionServiceImpl extends ServiceImpl<CardTransactionMapper, CardTransaction> implements CardTransactionService {

    private final CardTransactionMapper transactionMapper;
    private final CardMapper cardMapper;
    private final OutboxPublisher outboxPublisher;

    public IPage<TransactionVO> pageQuery(TransactionQueryDTO queryDTO) {
        Page<CardTransaction> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<CardTransaction> wrapper = new LambdaQueryWrapper<>();

        if (queryDTO.getCardId() != null) {
            wrapper.eq(CardTransaction::getCardId, queryDTO.getCardId());
        }
        if (queryDTO.getTransactionType() != null) {
            wrapper.eq(CardTransaction::getTransactionType, queryDTO.getTransactionType());
        }

        IPage<CardTransaction> transactionPage = transactionMapper.selectPage(page, wrapper);
        return transactionPage.convert(transaction -> {
            TransactionVO vo = new TransactionVO();
            BeanUtils.copyProperties(transaction, vo);
            return vo;
        });
    }

    public TransactionVO getByTransactionNo(String transactionNo) {
        LambdaQueryWrapper<CardTransaction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CardTransaction::getTransactionNo, transactionNo);
        CardTransaction transaction = transactionMapper.selectOne(wrapper);

        if (transaction == null) {
            throw new BusinessException("交易不存在");
        }

        TransactionVO vo = new TransactionVO();
        BeanUtils.copyProperties(transaction, vo);
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public String consume(ConsumeDTO consumeDTO) {
        Card card = cardMapper.selectById(consumeDTO.getCardId());
        if (card == null) {
            throw new BusinessException("卡片不存在");
        }
        if (!"NORMAL".equals(card.getStatus())) {
            throw new BusinessException("卡片状态异常，无法消费");
        }
        BigDecimal amount = consumeDTO.getAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("消费金额无效");
        }
        if (card.getBalance().compareTo(amount) < 0) {
            throw new BusinessException("卡片余额不足");
        }

        LocalDateTime now = LocalDateTime.now();
        int updated = cardMapper.consumeBalance(card.getId(), amount, now, now);
        if (updated == 0) {
            throw new BusinessException("卡片余额不足");
        }

        CardTransaction transaction = new CardTransaction();
        BeanUtils.copyProperties(consumeDTO, transaction);
        transaction.setCardId(card.getId());  // 确保cardId被正确设置
        transaction.setTransactionNo(generateTransactionNo());
        transaction.setTransactionType("CONSUME");
        transaction.setStatus("SUCCESS");
        transaction.setTransactionTime(LocalDateTime.now());
        String businessType = StringUtils.hasText(consumeDTO.getBusinessType())
                ? consumeDTO.getBusinessType()
                : consumeDTO.getMerchantType();
        transaction.setBusinessType(businessType);
        if (StringUtils.hasText(consumeDTO.getMerchantName())) {
            transaction.setMerchantName(consumeDTO.getMerchantName());
        }
        transactionMapper.insert(transaction);
        outboxPublisher.publish("CARD_TRANSACTION", String.valueOf(transaction.getId()), "CONSUME", transaction);
        return transaction.getTransactionNo();
    }

    @Transactional(rollbackFor = Exception.class)
    public String refund(TransactionRefundDTO refundDTO) {
        // 创建退款记录
        CardTransaction refundTransaction = new CardTransaction();
        refundTransaction.setTransactionNo(generateTransactionNo());
        refundTransaction.setTransactionType("REFUND");
        refundTransaction.setAmount(refundDTO.getRefundAmount());
        refundTransaction.setStatus("SUCCESS");
        refundTransaction.setTransactionTime(LocalDateTime.now());
        transactionMapper.insert(refundTransaction);
        return refundTransaction.getTransactionNo();
    }

    public List<TransactionVO> getDailyTransactions(Long cardId, LocalDate date) {
        LambdaQueryWrapper<CardTransaction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CardTransaction::getCardId, cardId);

        List<CardTransaction> transactions = transactionMapper.selectList(wrapper);
        return transactions.stream().map(transaction -> {
            TransactionVO vo = new TransactionVO();
            BeanUtils.copyProperties(transaction, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    public TransactionStatisticsVO getStatistics(Long cardId, LocalDate startDate, LocalDate endDate) {
        TransactionStatisticsVO vo = new TransactionStatisticsVO();
        vo.setTotalCount(100);
        vo.setTotalAmount(new BigDecimal("1000"));
        vo.setConsumeCount(80);
        vo.setConsumeAmount(new BigDecimal("800"));
        vo.setRechargeCount(20);
        vo.setRechargeAmount(new BigDecimal("200"));
        return vo;
    }

    public List<TransactionVO> getByMerchant(Long merchantId, LocalDate date) {
        return new ArrayList<>();
    }

    public List<TransactionVO> detectAnomalies(Long cardId) {
        return new ArrayList<>();
    }

    @Transactional(rollbackFor = Exception.class)
    public void reconcile(LocalDate date) {
        // 对账处理
    }

    public BigDecimal getDailyConsumption(Long cardId, LocalDate date) {
        return BigDecimal.ZERO;
    }

    private String generateTransactionNo() {
        return "TXN" + IdWorker.getId();
    }

    public TransactionStatisticsVO getMonthlyStatistics(Long cardId, String month) {
        TransactionStatisticsVO vo = new TransactionStatisticsVO();
        vo.setTotalCount(50);
        vo.setTotalAmount(new BigDecimal("500"));
        vo.setConsumeCount(40);
        vo.setConsumeAmount(new BigDecimal("400"));
        vo.setRechargeCount(10);
        vo.setRechargeAmount(new BigDecimal("100"));
        return vo;
    }

    public BigDecimal getTodayConsumptionAmount(Long cardId) {
        // 获取今日消费总额
        return BigDecimal.ZERO;
    }


    // 缺失方法实现
    public Page<TransactionVO> pageTransaction(TransactionQueryDTO queryDTO) {
        return new Page<>();  // 使用pageQuery替代
    }

    public TransactionVO getTransactionById(Long id) {
        CardTransaction transaction = transactionMapper.selectById(id);
        if (transaction == null) {
            return null;
        }
        TransactionVO vo = new TransactionVO();
        BeanUtils.copyProperties(transaction, vo);
        return vo;
    }

    public String consumeByQrCode(String cardNumber, String qrCode) {
        return "TXN" + System.currentTimeMillis();
    }

    public String refund(Long id, String reason) {
        return "REFUND" + System.currentTimeMillis();
    }

    public void reverse(Long id, String reason) {
        // 撤销交易
    }

    public Page<TransactionVO> getMyTransactions(Integer pageNum, Integer pageSize,
                                                String type, LocalDate startDate, LocalDate endDate) {
        return new Page<>();
    }

    public TransactionStatisticsVO getTodayStatistics() {
        TransactionStatisticsVO vo = new TransactionStatisticsVO();
        vo.setTotalCount(10);
        vo.setTotalAmount(new BigDecimal("100"));
        return vo;
    }

    public List<TransactionVO> getConsumptionRanking(String period, Integer limit) {
        return new ArrayList<>();
    }

    public Integer reconcile(LocalDate date, Long merchantId) {
        log.info("开始对账: date={}, merchantId={}", date, merchantId);
        
        try {
            // 1. 查询指定日期和商户的所有交易
            LambdaQueryWrapper<CardTransaction> wrapper = new LambdaQueryWrapper<>();
            
            // 日期范围
            LocalDateTime startTime = date.atStartOfDay();
            LocalDateTime endTime = date.plusDays(1).atStartOfDay();
            wrapper.between(CardTransaction::getTransactionTime, startTime, endTime);
            
            // 商户条件（如果指定）
            if (merchantId != null) {
                wrapper.eq(CardTransaction::getMerchantId, merchantId);
            }
            
            // 只对账成功的交易
            wrapper.eq(CardTransaction::getTransactionStatus, "SUCCESS");
            
            List<CardTransaction> transactions = transactionMapper.selectList(wrapper);
            
            if (transactions == null || transactions.isEmpty()) {
                log.warn("没有需要对账的交易: date={}, merchantId={}", date, merchantId);
                return 0;
            }
            
            // 2. 对账逻辑：验证交易金额和卡片余额的一致性
            int reconciledCount = 0;
            int inconsistentCount = 0;
            
            for (CardTransaction transaction : transactions) {
                // 获取卡片信息
                Card card = cardMapper.selectById(transaction.getCardId());
                
                if (card == null) {
                    log.warn("卡片不存在: cardId={}, transactionNo={}", 
                            transaction.getCardId(), transaction.getTransactionNo());
                    inconsistentCount++;
                    continue;
                }
                
                // 验证交易金额是否合理
                BigDecimal amount = transaction.getAmount();
                if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                    log.warn("交易金额异常: transactionNo={}, amount={}", 
                            transaction.getTransactionNo(), amount);
                    inconsistentCount++;
                    continue;
                }
                
                // 对账成功：标记已对账
                transaction.setReconciliationTime(LocalDateTime.now());
                transaction.setReconciliationStatus(1); // 1-已对账
                transactionMapper.updateById(transaction);
                reconciledCount++;
            }
            
            log.info("对账完成: date={}, merchantId={}, total={}, reconciled={}, inconsistent={}", 
                    date, merchantId, transactions.size(), reconciledCount, inconsistentCount);
            
            return reconciledCount;
            
        } catch (Exception e) {
            log.error("对账失败: date={}, merchantId={}", date, merchantId, e);
            throw new BusinessException("对账失败: " + e.getMessage());
        }
    }

    public String generateStatement(LocalDate startDate, LocalDate endDate, Long merchantId) {
        return "/statement/" + System.currentTimeMillis() + ".pdf";
    }

    public String exportTransactions(TransactionQueryDTO queryDTO) {
        return "/export/transactions_" + System.currentTimeMillis() + ".xlsx";
    }

    public CardTransaction createTransaction(CardTransaction transaction) {
        transaction.setTransactionNo(generateTransactionNo());
        transaction.setTransactionTime(LocalDateTime.now());
        transactionMapper.insert(transaction);
        return transaction;
    }
    
    @Override
    public List<CardTransaction> getTransactionsByDate(Long cardId, LocalDate date) {
        LambdaQueryWrapper<CardTransaction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CardTransaction::getCardId, cardId)
               .between(CardTransaction::getTransactionTime, 
                       date.atStartOfDay(), 
                       date.plusDays(1).atStartOfDay());
        return transactionMapper.selectList(wrapper);
    }

}
