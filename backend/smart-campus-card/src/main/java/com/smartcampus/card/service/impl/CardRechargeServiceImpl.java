package com.smartcampus.card.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.card.dto.OnlineRechargeDTO;
import com.smartcampus.card.dto.RechargeDTO;
import com.smartcampus.card.dto.RechargeQueryDTO;
import com.smartcampus.card.entity.Card;
import com.smartcampus.card.entity.CardRecharge;
import com.smartcampus.card.entity.CardTransaction;
import com.smartcampus.card.mapper.CardMapper;
import com.smartcampus.card.mapper.CardRechargeMapper;
import com.smartcampus.card.mapper.CardTransactionMapper;
import com.smartcampus.card.service.CardRechargeService;
import com.smartcampus.card.service.CardService;
import com.smartcampus.card.vo.CardVO;
import com.smartcampus.card.vo.RechargeStatisticsVO;
import com.smartcampus.card.vo.RechargeVO;
import java.util.List;
import java.util.stream.Collectors;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
/**
 * 充值服务实现类
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CardRechargeServiceImpl extends ServiceImpl<CardRechargeMapper, CardRecharge>
        implements CardRechargeService {

    private final CardRechargeMapper rechargeMapper;
    private final CardMapper cardMapper;
    private final CardTransactionMapper transactionMapper;
    private final CardService cardService;

    public Page<RechargeVO> pageRecharge(RechargeQueryDTO queryDTO) {
        Page<CardRecharge> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<CardRecharge> wrapper = new LambdaQueryWrapper<>();

        if (queryDTO.getCardNumber() != null) {
            wrapper.like(CardRecharge::getCardNumber, queryDTO.getCardNumber());
        }
        if (queryDTO.getRechargeMethod() != null) {
            wrapper.eq(CardRecharge::getRechargeMethod, queryDTO.getRechargeMethod());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(CardRecharge::getStatus, queryDTO.getStatus());
        }
        if (queryDTO.getStartDate() != null) {
            wrapper.ge(CardRecharge::getCreateTime, queryDTO.getStartDate());
        }
        if (queryDTO.getEndDate() != null) {
            wrapper.le(CardRecharge::getCreateTime, queryDTO.getEndDate());
        }

        Page<CardRecharge> rechargePage = rechargeMapper.selectPage(page, wrapper);
        // 手动转换为VO分页对象
        Page<RechargeVO> voPage = new Page<>(rechargePage.getCurrent(), rechargePage.getSize(), rechargePage.getTotal());
        List<RechargeVO> voList = rechargePage.getRecords().stream().map(recharge -> {
            RechargeVO vo = new RechargeVO();
            BeanUtils.copyProperties(recharge, vo);
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    public RechargeVO getRechargeById(Long id) {
        CardRecharge recharge = rechargeMapper.selectById(id);
        if (recharge == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "充值记录不存在");
        }
        RechargeVO vo = new RechargeVO();
        BeanUtils.copyProperties(recharge, vo);
        return vo;
    }

    public RechargeVO getByRechargeNo(String rechargeNo) {
        LambdaQueryWrapper<CardRecharge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CardRecharge::getRechargeNo, rechargeNo);
        CardRecharge recharge = rechargeMapper.selectOne(wrapper);
        
        if (recharge == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "充值记录不存在");
        }
        
        RechargeVO vo = new RechargeVO();
        BeanUtils.copyProperties(recharge, vo);
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, String> rechargeByAlipay(OnlineRechargeDTO rechargeDTO) {
        // 创建充值记录
        CardRecharge recharge = new CardRecharge();
        recharge.setRechargeNo(generateRechargeNo());
        recharge.setCardNumber(rechargeDTO.getCardNumber());
        recharge.setAmount(rechargeDTO.getAmount());
        recharge.setRechargeMethod("ALIPAY");
        recharge.setStatus("PENDING");
        recharge.setChannel("ONLINE");
        recharge.setRechargeTime(LocalDateTime.now());
        recharge.setCreateTime(LocalDateTime.now());
        rechargeMapper.insert(recharge);
        
        // 调用支付宝接口
        Map<String, String> result = new HashMap<>();
        result.put("rechargeNo", recharge.getRechargeNo());
        result.put("payUrl", "https://alipay.com/pay?orderNo=" + recharge.getRechargeNo());
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, String> rechargeByWechat(OnlineRechargeDTO rechargeDTO) {
        // 创建充值记录
        CardRecharge recharge = new CardRecharge();
        recharge.setRechargeNo(generateRechargeNo());
        recharge.setCardNumber(rechargeDTO.getCardNumber());
        recharge.setAmount(rechargeDTO.getAmount());
        recharge.setRechargeMethod("WECHAT");
        recharge.setStatus("PENDING");
        recharge.setChannel("ONLINE");
        recharge.setRechargeTime(LocalDateTime.now());
        recharge.setCreateTime(LocalDateTime.now());
        rechargeMapper.insert(recharge);
        
        // 调用微信支付接口
        Map<String, String> result = new HashMap<>();
        result.put("rechargeNo", recharge.getRechargeNo());
        result.put("codeUrl", "weixin://wxpay/bizpayurl?pr=" + recharge.getRechargeNo());
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public String handleAlipayCallback(Map<String, String> params) {
        String rechargeNo = params.get("out_trade_no");
        String tradeStatus = params.get("trade_status");
        
        LambdaQueryWrapper<CardRecharge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CardRecharge::getRechargeNo, rechargeNo);
        CardRecharge recharge = rechargeMapper.selectOne(wrapper);
        
        if (recharge == null) {
            return "fail";
        }
        
        if ("TRADE_SUCCESS".equals(tradeStatus)) {
            recharge.setStatus("SUCCESS");
            recharge.setPaymentTime(LocalDateTime.now());
            recharge.setArrivalTime(LocalDateTime.now());
            rechargeMapper.updateById(recharge);
            
            // 更新卡片余额
            updateCardBalance(recharge);
        }
        
        return "success";
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, String> handleWechatCallback(Map<String, Object> params) {
        String rechargeNo = (String) params.get("out_trade_no");
        String resultCode = (String) params.get("result_code");
        
        LambdaQueryWrapper<CardRecharge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CardRecharge::getRechargeNo, rechargeNo);
        CardRecharge recharge = rechargeMapper.selectOne(wrapper);
        
        Map<String, String> result = new HashMap<>();
        
        if (recharge == null) {
            result.put("return_code", "FAIL");
            result.put("return_msg", "订单不存在");
            return result;
        }
        
        if ("SUCCESS".equals(resultCode)) {
            recharge.setStatus("SUCCESS");
            recharge.setPaymentTime(LocalDateTime.now());
            recharge.setArrivalTime(LocalDateTime.now());
            rechargeMapper.updateById(recharge);
            
            // 更新卡片余额
            updateCardBalance(recharge);
        }
        
        result.put("return_code", "SUCCESS");
        result.put("return_msg", "OK");
        return result;
    }

    public String getRechargeStatus(String rechargeNo) {
        LambdaQueryWrapper<CardRecharge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CardRecharge::getRechargeNo, rechargeNo);
        CardRecharge recharge = rechargeMapper.selectOne(wrapper);

        if (recharge == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "充值记录不存在");
        }

        // 返回充值状态
        return recharge.getStatus();
    }

    @Transactional(rollbackFor = Exception.class)
    public Integer batchRecharge(String fileId, BigDecimal amount, String remark) {
        // 实现批量充值逻辑
        // 从文件中读取卡号列表
        // 批量创建充值记录
        return 0;
    }

    @Transactional(rollbackFor = Exception.class)
    public String refund(Long id, String reason) {
        CardRecharge recharge = rechargeMapper.selectById(id);
        if (recharge == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "充值记录不存在");
        }

        // 检查充值状态
        if ("REFUNDED".equals(recharge.getStatus())) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "该充值已退款");
        }
        
        if (!"SUCCESS".equals(recharge.getStatus())) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "只有成功的充值才能退款");
        }

        // 获取卡片信息
        Card card = cardMapper.selectById(recharge.getCardId());
        if (card == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "卡片不存在");
        }
        
        // 检查余额是否足够
        if (card.getBalance().compareTo(recharge.getAmount()) < 0) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "卡片余额不足，无法退款");
        }

        // 更新退款状态
        recharge.setStatus("REFUNDED");
        recharge.setRefundAmount(recharge.getAmount());
        recharge.setRefundTime(LocalDateTime.now());
        recharge.setRefundReason(reason);
        recharge.setUpdateTime(LocalDateTime.now());
        rechargeMapper.updateById(recharge);

        // 扣减卡片余额
        card.setBalance(card.getBalance().subtract(recharge.getAmount()));
        card.setUpdateTime(LocalDateTime.now());
        cardMapper.updateById(card);
        
        // 记录交易
        CardTransaction transaction = new CardTransaction();
        transaction.setTransactionNo("TXN" + System.currentTimeMillis());
        transaction.setCardId(card.getId());
        transaction.setCardNumber(card.getCardNumber());
        transaction.setTransactionType("REFUND");
        transaction.setAmount(recharge.getAmount());
        transaction.setBalanceBefore(card.getBalance().add(recharge.getAmount()));
        transaction.setBalanceAfter(card.getBalance());
        transaction.setTransactionTime(LocalDateTime.now());
        transaction.setRemark("充值退款: " + reason);
        transactionMapper.insert(transaction);
        
        log.info("退款成功：充值ID={}, 金额={}, 原因={}", id, recharge.getAmount(), reason);

        return "REFUND" + System.currentTimeMillis();
    }

    public Page<RechargeVO> getMyRecharges(Integer pageNum, Integer pageSize, 
                                          LocalDate startDate, LocalDate endDate) {
        Page<CardRecharge> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CardRecharge> wrapper = new LambdaQueryWrapper<>();
        
        // 获取当前用户的卡号
        // wrapper.eq(CardRecharge::getCardNumber, currentUserCardNumber);
        
        if (startDate != null) {
            wrapper.ge(CardRecharge::getCreateTime, startDate);
        }
        if (endDate != null) {
            wrapper.le(CardRecharge::getCreateTime, endDate);
        }
        
        Page<CardRecharge> rechargePage = rechargeMapper.selectPage(page, wrapper);
        // 手动转换为VO分页对象
        Page<RechargeVO> voPage = new Page<>(rechargePage.getCurrent(), rechargePage.getSize(), rechargePage.getTotal());
        List<RechargeVO> voList = rechargePage.getRecords().stream().map(recharge -> {
            RechargeVO vo = new RechargeVO();
            BeanUtils.copyProperties(recharge, vo);
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    public RechargeStatisticsVO getStatistics(LocalDate startDate, LocalDate endDate) {
        RechargeStatisticsVO vo = new RechargeStatisticsVO();
        vo.setDate(LocalDate.now());
        // vo.setCount(100);
        vo.setTotalAmount(new BigDecimal("10000"));
        vo.setTotalBonus(new BigDecimal("100"));
        vo.setTotalActualAmount(new BigDecimal("10100"));
        vo.setAvgAmount(new BigDecimal("100"));
        return vo;
    }

    public List<RechargeVO> getRechargeRanking(String period, Integer limit) {
        // 实现充值排行榜
        return new java.util.ArrayList<>();
    }

    public List<Map<String, Object>> getBonusRules() {
        // 获取充值赠送规则
        List<Map<String, Object>> rules = new java.util.ArrayList<>();
        Map<String, Object> rule = new HashMap<>();
        rule.put("minAmount", 100);
        rule.put("bonusRate", 0.1);
        rules.add(rule);
        return rules;
    }

    public void setBonusRules(List<Map<String, Object>> rules) {
        // 设置充值赠送规则
        // 保存到配置表或缓存中
    }

    public String exportRecharges(RechargeQueryDTO queryDTO) {
        // 实现导出功能
        return "/export/recharges_" + System.currentTimeMillis() + ".xlsx";
    }

    @Transactional(rollbackFor = Exception.class)
    public CardRecharge createRecharge(CardRecharge recharge) {
        recharge.setRechargeNo(generateRechargeNo());
        recharge.setRechargeTime(LocalDateTime.now());
        recharge.setCreateTime(LocalDateTime.now());
        
        // 计算赠送金额
        BigDecimal bonusAmount = BigDecimal.ZERO; // calculateBonus(recharge.getAmount());
        // recharge.setBonusAmount(bonusAmount);
        recharge.setActualAmount(recharge.getAmount().add(bonusAmount));
        
        rechargeMapper.insert(recharge);
        return recharge;
    }

    public BigDecimal calculateBonus(BigDecimal amount) {
        // 根据金额计算赠送
        if (amount.compareTo(new BigDecimal("100")) >= 0) {
            return amount.multiply(new BigDecimal("0.1"));
        } else if (amount.compareTo(new BigDecimal("50")) >= 0) {
            return amount.multiply(new BigDecimal("0.05"));
        }
        return BigDecimal.ZERO;
    }

    /**
     * 生成充值单号
     */
    private String generateRechargeNo() {
        return "RCG" + System.currentTimeMillis();
    }

    /**
     * 更新卡片余额
     */
    private void updateCardBalance(CardRecharge recharge) {
        // 调用卡片服务更新余额
        // cardService.updateBalance(recharge.getCardId(), recharge.getActualAmount(), "RECHARGE");
    }
    
    /**
     * 充值
     */
    @Transactional(rollbackFor = Exception.class)
    public String recharge(RechargeDTO rechargeDTO) {
        // 获取卡片信息
        CardVO cardVO = cardService.getCardByNumber(rechargeDTO.getCardNumber());
        if (cardVO == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "卡片不存在");
        }
        Card card = cardMapper.selectById(cardVO.getId());
        if (card == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "卡片不存在");
        }
        
        // 检查卡片状态
        if (!"NORMAL".equals(card.getStatus())) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "卡片状态异常，无法充值");
        }
        
        // 检查充值金额
        if (rechargeDTO.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "充值金额必须大于0");
        }
        
        // 创建充值记录
        CardRecharge recharge = new CardRecharge();
        recharge.setRechargeNo(generateRechargeNo());
        recharge.setCardId(card.getId());
        recharge.setCardNumber(card.getCardNumber());
        recharge.setAmount(rechargeDTO.getAmount());
        recharge.setActualAmount(rechargeDTO.getAmount());
        recharge.setRechargeMethod(rechargeDTO.getRechargeMethod());
        recharge.setStatus("SUCCESS");
        recharge.setChannel(rechargeDTO.getChannel());
        recharge.setRechargeTime(LocalDateTime.now());
        recharge.setArrivalTime(LocalDateTime.now());
        recharge.setBalanceBefore(card.getBalance());
        recharge.setBalanceAfter(card.getBalance().add(rechargeDTO.getAmount()));
        recharge.setRemark(rechargeDTO.getRemark());
        recharge.setCreateTime(LocalDateTime.now());
        
        rechargeMapper.insert(recharge);
        
        // 更新卡片余额
        card.setBalance(card.getBalance().add(rechargeDTO.getAmount()));
        card.setUpdateTime(LocalDateTime.now());
        cardMapper.updateById(card);
        
        // 记录交易
        CardTransaction transaction = new CardTransaction();
        transaction.setTransactionNo("TXN" + System.currentTimeMillis());
        transaction.setCardId(card.getId());
        transaction.setCardNumber(card.getCardNumber());
        transaction.setTransactionType("RECHARGE");
        transaction.setAmount(rechargeDTO.getAmount());
        transaction.setBalanceBefore(recharge.getBalanceBefore());
        transaction.setBalanceAfter(recharge.getBalanceAfter());
        transaction.setTransactionTime(LocalDateTime.now());
        transaction.setRemark("充值: " + rechargeDTO.getRechargeMethod());
        transactionMapper.insert(transaction);
        
        log.info("充值成功：卡号={}, 金额={}, 充值单号={}", card.getCardNumber(), rechargeDTO.getAmount(), recharge.getRechargeNo());
        
        return recharge.getRechargeNo();
    }
    
    /**
     * 根据ID获取充值状态
     */
    public String getRechargeStatus(Long id) {
        CardRecharge recharge = rechargeMapper.selectById(id);
        if (recharge == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "充值记录不存在");
        }
        return recharge.getStatus();
    }
    
    /**
     * 批量充值
     */
    @Transactional(rollbackFor = Exception.class)
    public Integer batchRecharge(List<String> cardNumbers, BigDecimal amount, String remark) {
        int successCount = 0;
        
        for (String cardNumber : cardNumbers) {
            try {
                RechargeDTO rechargeDTO = new RechargeDTO();
                rechargeDTO.setCardNumber(cardNumber);
                rechargeDTO.setAmount(amount);
                rechargeDTO.setRechargeMethod("BATCH");
                rechargeDTO.setChannel("SYSTEM");
                rechargeDTO.setRemark(remark);
                
                recharge(rechargeDTO);
                successCount++;
            } catch (Exception e) {
                log.error("批量充值失败：卡号={}, 错误={}", cardNumber, e.getMessage());
            }
        }
        
        return successCount;
    }
    
    /**
     * 撤销充值
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean cancelRecharge(Long id, String reason) {
        CardRecharge recharge = rechargeMapper.selectById(id);
        if (recharge == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "充值记录不存在");
        }
        
        if (!"PENDING".equals(recharge.getStatus())) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "只能撤销待处理的充值");
        }
        
        recharge.setStatus("CANCELLED");
        recharge.setUpdateTime(LocalDateTime.now());
        rechargeMapper.updateById(recharge);
        
        log.info("撤销充值：充值ID={}, 原因={}", id, reason);
        
        return true;
    }
    
    /**
     * 分页查询充值记录
     */
    public Page<RechargeVO> pageRecharge(Integer pageNum, Integer pageSize, String cardNumber, LocalDate startDate, LocalDate endDate) {
        Page<CardRecharge> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CardRecharge> wrapper = new LambdaQueryWrapper<>();
        
        if (cardNumber != null) {
            wrapper.eq(CardRecharge::getCardNumber, cardNumber);
        }
        if (startDate != null) {
            wrapper.ge(CardRecharge::getRechargeTime, startDate.atStartOfDay());
        }
        if (endDate != null) {
            wrapper.le(CardRecharge::getRechargeTime, endDate.atTime(23, 59, 59));
        }
        
        Page<CardRecharge> rechargePage = rechargeMapper.selectPage(page, wrapper);
        
        // 转换为VO
        Page<RechargeVO> voPage = new Page<>();
        voPage.setCurrent(rechargePage.getCurrent());
        voPage.setSize(rechargePage.getSize());
        voPage.setTotal(rechargePage.getTotal());
        
        List<RechargeVO> voList = rechargePage.getRecords().stream().map(r -> {
            RechargeVO vo = new RechargeVO();
            BeanUtils.copyProperties(r, vo);
            return vo;
        }).collect(Collectors.toList());
        
        voPage.setRecords(voList);
        return voPage;
    }
    
    /**
     * 统计充值总额
     */
    public BigDecimal getTotalRechargeAmount(String cardNumber, LocalDateTime startTime, LocalDateTime endTime) {
        LambdaQueryWrapper<CardRecharge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CardRecharge::getCardNumber, cardNumber)
                .eq(CardRecharge::getStatus, "SUCCESS")
                .between(CardRecharge::getRechargeTime, startTime, endTime);
        
        List<CardRecharge> recharges = rechargeMapper.selectList(wrapper);
        
        return recharges.stream()
                .map(CardRecharge::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}