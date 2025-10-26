package com.smartcampus.card.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.card.dto.CardCreateDTO;
import com.smartcampus.card.dto.CardImportDTO;
import com.smartcampus.card.dto.CardQueryDTO;
import com.smartcampus.card.dto.CardRechargeDTO;
import com.smartcampus.card.entity.Card;
import com.smartcampus.card.mapper.CardMapper;
import com.smartcampus.card.service.CardService;
import com.smartcampus.card.vo.CardStatisticsVO;
import com.smartcampus.card.vo.CardVO;
import com.smartcampus.common.core.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Base64;
import java.util.Collections;
import java.util.stream.Collectors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 一卡通服务实现类
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 一卡通业务逻辑实现(简化版)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CardServiceImpl extends ServiceImpl<CardMapper, Card> implements CardService {

    private final CardMapper cardMapper;
    private static final String CARD_NUMBER_PREFIX = "INT";
    private static final String DEFAULT_CARD_NUMERIC = "2025001001";
    private static final Pattern CARD_NUMBER_PATTERN = Pattern.compile("^(?<prefix>[A-Za-z]*)(?<numeric>\\d+)$");

    @Override
    public Page<CardVO> pageCard(CardQueryDTO queryDTO) {
        Page<Card> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<Card> wrapper = new LambdaQueryWrapper<>();

        // 添加查询条件
        if (queryDTO.getCardNumber() != null) {
            wrapper.like(Card::getCardNumber, queryDTO.getCardNumber());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Card::getStatus, queryDTO.getStatus());
        }

        Page<Card> cardPage = cardMapper.selectPage(page, wrapper);

        // 转换为VO
        Page<CardVO> voPage = new Page<>(cardPage.getCurrent(), cardPage.getSize(), cardPage.getTotal());
        List<CardVO> records = cardPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(records);

        return voPage;
    }

    @Override
    public CardVO getCardById(Long id) {
        Card card = cardMapper.selectById(id);
        if (card == null) {
            throw new BusinessException("卡片不存在");
        }
        return convertToVO(card);
    }

    @Override
    public CardVO getCardByNumber(String cardNumber) {
        LambdaQueryWrapper<Card> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Card::getCardNumber, cardNumber);
        Card card = cardMapper.selectOne(wrapper);
        if (card == null) {
            throw new BusinessException("卡片不存在");
        }
        return convertToVO(card);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long issueCard(CardCreateDTO createDTO) {
        // 检查用户是否已有卡片
        LambdaQueryWrapper<Card> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Card::getUserId, createDTO.getStudentId());
        Long count = cardMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException("该用户已有卡片");
        }

        List<Card> existing = cardMapper.selectList(new LambdaQueryWrapper<>());
        log.debug("issueCard existingRecords={}", existing.size());

        Card card = new Card();
        BeanUtils.copyProperties(createDTO, card);
        card.setUserId(createDTO.getStudentId()); // 使用studentId作为userId
        card.setCardNumber(generateCardNumber());
        card.setStatus("NORMAL");
        card.setBalance(createDTO.getBalance() != null ? createDTO.getBalance() : BigDecimal.ZERO);
        if (!StringUtils.hasText(card.getPassword())) {
            card.setPassword("123456");
        }
        card.setCreateTime(LocalDateTime.now());
        card.setUpdateTime(LocalDateTime.now());
        card.setDeleted(0);
        if (card.getId() == null) {
            card.setId(IdWorker.getId());
        }
        cardMapper.insert(card);
        List<Card> afterInsert = cardMapper.selectList(new LambdaQueryWrapper<>());
        log.debug("issueCard afterInsertRecords={}", afterInsert.size());
        log.info("发卡成功: cardNumber={}, userId={}", card.getCardNumber(), card.getUserId());
        return card.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reportLoss(Long id, String reason) {
        Card card = cardMapper.selectById(id);
        if (card == null) {
            throw new BusinessException("卡片不存在");
        }
        if ("LOST".equals(card.getStatus())) {
            throw new BusinessException("卡片已挂失");
        }

        card.setStatus("LOST");
        card.setUpdateTime(LocalDateTime.now());
        cardMapper.updateById(card);
        log.info("挂失成功: id={}, reason={}", id, reason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelLoss(Long id) {
        Card card = cardMapper.selectById(id);
        if (card == null) {
            throw new BusinessException("卡片不存在");
        }
        if (!"LOST".equals(card.getStatus())) {
            throw new BusinessException("卡片未挂失");
        }

        card.setStatus("NORMAL");
        card.setUpdateTime(LocalDateTime.now());
        cardMapper.updateById(card);
        log.info("解挂成功: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freeze(Long id, String reason) {
        Card card = cardMapper.selectById(id);
        if (card == null) {
            throw new BusinessException("卡片不存在");
        }

        card.setStatus("FROZEN");
        card.setUpdateTime(LocalDateTime.now());
        cardMapper.updateById(card);
        log.info("冻结成功: id={}, reason={}", id, reason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfreeze(Long id) {
        Card card = cardMapper.selectById(id);
        if (card == null) {
            throw new BusinessException("卡片不存在");
        }
        if (!"FROZEN".equals(card.getStatus())) {
            throw new BusinessException("卡片未冻结");
        }

        card.setStatus("NORMAL");
        card.setUpdateTime(LocalDateTime.now());
        cardMapper.updateById(card);
        log.info("解冻成功: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id, String reason) {
        Card card = cardMapper.selectById(id);
        if (card == null) {
            throw new BusinessException("卡片不存在");
        }
        if ("CANCELLED".equals(card.getStatus())) {
            throw new BusinessException("卡片已注销");
        }

        card.setStatus("CANCELLED");
        card.setUpdateTime(LocalDateTime.now());
        cardMapper.updateById(card);
        log.info("注销成功: id={}, reason={}", id, reason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long replaceCard(Long oldCardId, String newCardNumber) {
        Card oldCard = cardMapper.selectById(oldCardId);
        if (oldCard == null) {
            throw new BusinessException("原卡片不存在");
        }

        // 注销旧卡
        oldCard.setStatus("CANCELLED");
        oldCard.setUpdateTime(LocalDateTime.now());
        cardMapper.updateById(oldCard);

        // 创建新卡
        Card newCard = new Card();
        newCard.setUserId(oldCard.getUserId());
        newCard.setCardNumber(newCardNumber != null ? newCardNumber : generateCardNumber());
        newCard.setStatus("NORMAL");
        newCard.setBalance(oldCard.getBalance()); // 继承余额
        newCard.setPassword(oldCard.getPassword());
        newCard.setDailyLimit(oldCard.getDailyLimit());
        newCard.setSingleLimit(oldCard.getSingleLimit());
        newCard.setCreateTime(LocalDateTime.now());
        newCard.setUpdateTime(LocalDateTime.now());
        if (newCard.getId() == null) {
            newCard.setId(IdWorker.getId());
        }

        cardMapper.insert(newCard);
        log.info("补卡成功: oldCardId={}, newCardId={}", oldCardId, newCard.getId());
        return newCard.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String recharge(Long id, CardRechargeDTO rechargeDTO) {
        Card card = cardMapper.selectById(id);
        if (card == null) {
            throw new BusinessException("卡片不存在");
        }
        if (!"NORMAL".equals(card.getStatus())) {
            throw new BusinessException("卡片状态异常,无法充值");
        }

        // 更新余额
        BigDecimal newBalance = card.getBalance().add(rechargeDTO.getAmount());
        card.setBalance(newBalance);
        card.setUpdateTime(LocalDateTime.now());
        cardMapper.updateById(card);

        // 生成充值订单号
        String orderNo = "RCG" + System.currentTimeMillis();
        log.info("充值成功: id={}, amount={}, orderNo={}", id, rechargeDTO.getAmount(), orderNo);
        return orderNo;
    }

    @Override
    public BigDecimal getBalance(Long id) {
        Card card = cardMapper.selectById(id);
        if (card == null) {
            throw new BusinessException("卡片不存在");
        }
        return card.getBalance();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long id, String oldPassword, String newPassword) {
        Card card = cardMapper.selectById(id);
        if (card == null) {
            throw new BusinessException("卡片不存在");
        }
        if (!oldPassword.equals(card.getPassword())) {
            throw new BusinessException("原密码错误");
        }

        card.setPassword(newPassword);
        card.setUpdateTime(LocalDateTime.now());
        cardMapper.updateById(card);
        log.info("修改密码成功: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long id) {
        Card card = cardMapper.selectById(id);
        if (card == null) {
            throw new BusinessException("卡片不存在");
        }

        card.setPassword("123456"); // 重置为默认密码
        card.setUpdateTime(LocalDateTime.now());
        cardMapper.updateById(card);
        log.info("重置密码成功: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setLimit(Long id, BigDecimal dailyLimit, BigDecimal singleLimit) {
        Card card = cardMapper.selectById(id);
        if (card == null) {
            throw new BusinessException("卡片不存在");
        }

        card.setDailyLimit(dailyLimit);
        card.setSingleLimit(singleLimit);
        card.setUpdateTime(LocalDateTime.now());
        cardMapper.updateById(card);
        log.info("设置限额成功: id={}, dailyLimit={}, singleLimit={}", id, dailyLimit, singleLimit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer importCards(String source) {
        log.info("开始批量导入一卡通: sourceLength={}", source != null ? source.length() : 0);

        try {
            List<CardImportDTO> importList = parseExcelFile(source);

            if (importList == null || importList.isEmpty()) {
                log.warn("Excel文件为空或解析失败");
                return 0;
            }

            int successCount = 0;
            for (CardImportDTO dto : importList) {
                try {
                    if (!validateImportData(dto)) {
                        log.warn("数据验证失败，跳过: {}", dto);
                        continue;
                    }

                    if (existsCardNumber(dto.getCardNo())) {
                        log.warn("卡号已存在，跳过: {}", dto.getCardNo());
                        continue;
                    }

                    Long userId = resolveUserId(dto.getStudentNo());
                    if (existsUserId(userId)) {
                        log.warn("用户已存在卡片，跳过: {}", dto.getStudentNo());
                        continue;
                    }

                    Card card = new Card();
                    card.setUserId(userId);
                    card.setCardNumber(dto.getCardNo());
                    card.setHolderName(dto.getStudentName());
                    card.setHolderType(dto.getCardType());
                    card.setHolderCode(dto.getStudentNo());
                    card.setBalance(dto.getInitialBalance() != null ? dto.getInitialBalance() : BigDecimal.ZERO);
                    card.setStatus("NORMAL");
                    card.setPassword("123456");
                    card.setDailyLimit(new BigDecimal("500.00"));
                    card.setSingleLimit(new BigDecimal("200.00"));
                    card.setCreateTime(LocalDateTime.now());
                    card.setUpdateTime(LocalDateTime.now());

                    cardMapper.insert(card);
                    successCount++;
                } catch (Exception itemError) {
                    log.error("导入单条记录失败: {}", dto, itemError);
                }
            }

            log.info("批量导入完成: 总数={}, 成功={}", importList.size(), successCount);
            return successCount;

        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception e) {
            log.error("批量导入失败", e);
            throw new BusinessException("批量导入失败: " + e.getMessage());
        }
    }
    
    /**
     * 验证导入数据
     */
    private boolean validateImportData(CardImportDTO dto) {
        if (dto == null) {
            return false;
        }
        
        // 学号必填
        if (!StringUtils.hasText(dto.getStudentNo())) {
            log.warn("学号为空");
            return false;
        }
        
        // 姓名必填
        if (!StringUtils.hasText(dto.getStudentName())) {
            log.warn("姓名为空");
            return false;
        }
        
        // 卡号必填
        if (!StringUtils.hasText(dto.getCardNo())) {
            log.warn("卡号为空");
            return false;
        }
        
        // 初始余额不能为负
        if (dto.getInitialBalance() != null && dto.getInitialBalance().compareTo(BigDecimal.ZERO) < 0) {
            log.warn("初始余额不能为负数");
            return false;
        }
        
        return true;
    }

    @Override
    public String exportCards(CardQueryDTO queryDTO) {
        log.info("开始导出一卡通数据: queryDTO={}", queryDTO);
        
        try {
            // 1. 查询数据
            LambdaQueryWrapper<Card> wrapper = buildQueryWrapper(queryDTO);
            List<Card> cardList = cardMapper.selectList(wrapper);
            
            // 2. 生成文件名和路径
            String fileName = "cards_" + System.currentTimeMillis() + ".xlsx";
            String filePath = System.getProperty("java.io.tmpdir") + File.separator + fileName;
            
            // 3. 转换为导出DTO
            List<CardImportDTO> exportList = cardList == null ? Collections.emptyList()
                    : cardList.stream()
                    .map(this::convertToExportDTO)
                    .collect(Collectors.toList());
            
            // 4. 生成Excel文件
            com.alibaba.excel.EasyExcel.write(filePath, CardImportDTO.class)
                    .sheet("一卡通数据")
                    .doWrite(exportList);
            
            log.info("导出成功: 文件={}, 记录数={}", filePath, exportList.size());
            return filePath;
            
        } catch (Exception e) {
            log.error("导出失败", e);
            throw new BusinessException("导出失败: " + e.getMessage());
        }
    }
    
    /**
     * 转换为导出DTO
     */
    private CardImportDTO convertToExportDTO(Card card) {
        CardImportDTO dto = new CardImportDTO();
        dto.setStudentNo(String.valueOf(card.getUserId()));
        dto.setStudentName(card.getHolderName());
        dto.setCardNo(card.getCardNumber());
        dto.setInitialBalance(card.getBalance());
        dto.setCardType(card.getHolderType());
        return dto;
    }

    @Override
    public CardStatisticsVO getStatistics() {
        CardStatisticsVO statistics = cardMapper.selectStatistics();
        if (statistics != null) {
            // 兼容老字段定义，normalCards 视为 activeCards
            Integer normal = statistics.getNormalCards();
            if (normal != null) {
                statistics.setActiveCards(normal);
                if (statistics.getTotalCards() == null) {
                    statistics.setTotalCards(normal);
                }
            }
            if (statistics.getTotalCards() == null && statistics.getActiveCards() != null) {
                statistics.setTotalCards(statistics.getActiveCards());
            }
            return statistics;
        }

        LambdaQueryWrapper<Card> activeWrapper = new LambdaQueryWrapper<>();
        activeWrapper.eq(Card::getStatus, "NORMAL");
        Long activeCount = cardMapper.selectCount(activeWrapper);

        LambdaQueryWrapper<Card> frozenWrapper = new LambdaQueryWrapper<>();
        frozenWrapper.eq(Card::getStatus, "FROZEN");
        Long frozenCount = cardMapper.selectCount(frozenWrapper);

        LambdaQueryWrapper<Card> lostWrapper = new LambdaQueryWrapper<>();
        lostWrapper.eq(Card::getStatus, "LOST");
        Long lostCount = cardMapper.selectCount(lostWrapper);

        CardStatisticsVO fallback = new CardStatisticsVO();
        int active = activeCount != null ? activeCount.intValue() : 0;
        int frozen = frozenCount != null ? frozenCount.intValue() : 0;
        int lost = lostCount != null ? lostCount.intValue() : 0;
        fallback.setActiveCards(active);
        fallback.setNormalCards(active);
        fallback.setFrozenCards(frozen);
        fallback.setLostCards(lost);
        fallback.setTotalCards(active);
        fallback.setCancelledCards(0);
        fallback.setTotalBalance(BigDecimal.ZERO);
        fallback.setAvgBalance(BigDecimal.ZERO);
        log.debug("卡片统计(降级): 总数={}, 正常={}, 冻结={}, 挂失={}", active, active, frozen, lost);
        return fallback;
    }

    @Override
    public boolean verifyPassword(String cardNumber, String password) {
        LambdaQueryWrapper<Card> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Card::getCardNumber, cardNumber);
        Card card = cardMapper.selectOne(wrapper);

        if (card == null) {
            return false;
        }
        return password.equals(card.getPassword());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBalance(Long id, BigDecimal amount, String transactionType) {
        Card card = cardMapper.selectById(id);
        if (card == null) {
            throw new BusinessException("卡片不存在");
        }
        if (!"NORMAL".equals(card.getStatus())) {
            throw new BusinessException("卡片状态异常");
        }

        BigDecimal newBalance = card.getBalance().add(amount);
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("余额不足");
        }

        card.setBalance(newBalance);
        card.setUpdateTime(LocalDateTime.now());
        cardMapper.updateById(card);

        log.info("余额更新成功: id={}, amount={}, type={}, newBalance={}",
                id, amount, transactionType, newBalance);
    }

    /**
     * 生成卡号(8位随机数字)
     */
    private String generateCardNumber() {
        String maxCardNumber = cardMapper.selectMaxCardNumber();
        if (!StringUtils.hasText(maxCardNumber)) {
            return CARD_NUMBER_PREFIX + DEFAULT_CARD_NUMERIC;
        }

        String prefix = CARD_NUMBER_PREFIX;
        String numericPart;
        Matcher matcher = CARD_NUMBER_PATTERN.matcher(maxCardNumber.trim());
        if (matcher.matches()) {
            String matchedPrefix = matcher.group("prefix");
            if (StringUtils.hasText(matchedPrefix)) {
                prefix = matchedPrefix;
            }
            numericPart = matcher.group("numeric");
        } else {
            numericPart = maxCardNumber.replaceAll("\\D", "");
            if (!StringUtils.hasText(numericPart)) {
                numericPart = DEFAULT_CARD_NUMERIC;
            }
        }

        long next = Long.parseLong(numericPart) + 1;
        String formatted = String.format("%0" + numericPart.length() + "d", next);
        return prefix + formatted;
    }

    /**
     * 转换为VO对象
     */
    private CardVO convertToVO(Card card) {
        CardVO vo = new CardVO();
        BeanUtils.copyProperties(card, vo);
        return vo;
    }
    
    /**
     * 批量更新状态
     */
    @Transactional(rollbackFor = Exception.class)
    public Integer batchUpdateStatus(List<Long> cardIds, String status) {
        int count = 0;
        for (Long cardId : cardIds) {
            Card card = new Card();
            card.setId(cardId);
            card.setStatus(status);
            card.setUpdateTime(LocalDateTime.now());
            count += cardMapper.updateById(card);
        }
        log.info("批量更新状态: 数量={}, 状态={}", count, status);
        return count;
    }
    
    /**
     * 批量发卡
     */
    @Transactional(rollbackFor = Exception.class)
    public Integer batchIssueCards(List<Long> userIds) {
        int count = 0;
        for (Long userId : userIds) {
            try {
                // 检查用户是否已有卡片
                LambdaQueryWrapper<Card> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(Card::getUserId, userId);
                Card existingCard = cardMapper.selectOne(wrapper);
                
                if (existingCard == null) {
                    Card card = new Card();
                    card.setUserId(userId);
                    card.setCardNumber(generateCardNumber());
                    card.setStatus("NORMAL");
                    card.setBalance(BigDecimal.ZERO);
                    card.setDeposit(new BigDecimal("20.00"));
                    card.setCreateTime(LocalDateTime.now());
                    
                    cardMapper.insert(card);
                    count++;
                }
            } catch (Exception e) {
                log.error("发卡失败: userId={}, error={}", userId, e.getMessage());
            }
        }
        log.info("批量发卡完成: 用户数={}, 成功={}", userIds.size(), count);
        return count;
    }
    
    /**
     * 解析Excel文件
     */
    private List<CardImportDTO> parseExcelFile(String source) {
        log.info("解析Excel文件内容");

        if (!StringUtils.hasText(source)) {
            throw new BusinessException("文件格式错误: 内容为空");
        }

        File file = new File(source);
        if (file.exists()) {
            try {
                List<CardImportDTO> dataList = com.alibaba.excel.EasyExcel.read(file)
                        .head(CardImportDTO.class)
                        .sheet()
                        .doReadSync();
                log.info("Excel文件解析完成: 总记录数={}", dataList.size());
                return dataList;
            } catch (Exception e) {
                log.error("Excel文件解析失败: {}", file.getAbsolutePath(), e);
                throw new BusinessException("文件格式错误: " + e.getMessage());
            }
        } else if (isLikelyFilePath(source)) {
            throw new BusinessException("文件不存在: " + source);
        }

        byte[] bytes = decodeExcelBytes(source);
        // 简单校验Excel（ZIP）文件头：'PK'，否则判定为格式错误
        if (bytes == null || bytes.length < 2 || bytes[0] != 'P' || bytes[1] != 'K') {
            throw new BusinessException("文件格式错误: 无效的Excel内容");
        }
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes)) {
            List<CardImportDTO> dataList = com.alibaba.excel.EasyExcel.read(inputStream)
                    .head(CardImportDTO.class)
                    .sheet()
                    .doReadSync();
            log.info("Excel内存流解析完成: 总记录数={}", dataList.size());
            return dataList;
        } catch (Exception e) {
            log.error("Excel内容解析失败", e);
            throw new BusinessException("文件格式错误: " + e.getMessage());
        }
    }

    private byte[] decodeExcelBytes(String content) {
        String trimmed = content.trim();
        if (isProbablyBase64(trimmed)) {
            try {
                return Base64.getDecoder().decode(trimmed);
            } catch (IllegalArgumentException ignored) {
                // fall back to raw bytes
            }
        }
        return content.getBytes(Charset.defaultCharset());
    }

    private boolean existsCardNumber(String cardNo) {
        if (!StringUtils.hasText(cardNo)) {
            return false;
        }
        LambdaQueryWrapper<Card> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Card::getCardNumber, cardNo);
        return cardMapper.selectOne(wrapper) != null;
    }

    private boolean existsUserId(Long userId) {
        if (userId == null) {
            return false;
        }
        LambdaQueryWrapper<Card> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Card::getUserId, userId);
        return cardMapper.selectCount(wrapper) > 0;
    }

    private Long resolveUserId(String studentNo) {
        if (!StringUtils.hasText(studentNo)) {
            return IdWorker.getId();
        }
        String numeric = studentNo.replaceAll("[^0-9]", "");
        if (StringUtils.hasText(numeric)) {
            try {
                return Long.parseLong(numeric);
            } catch (NumberFormatException ignored) {
                // fall through
            }
        }
        return Math.abs(studentNo.hashCode() & 0x7fffffffL);
    }

    private boolean isLikelyFilePath(String source) {
        if (!StringUtils.hasText(source)) {
            return false;
        }
        String trimmed = source.trim();
        if (trimmed.startsWith("data:")) {
            return false;
        }
        if (trimmed.startsWith("./") || trimmed.startsWith("../") || trimmed.startsWith("/")) {
            return true;
        }
        if (trimmed.length() > 2 && trimmed.charAt(1) == ':') {
            return true;
        }
        if (trimmed.endsWith(".xlsx") || trimmed.endsWith(".xls")) {
            return true;
        }
        return trimmed.contains("\\");
    }

    private boolean isProbablyBase64(String content) {
        if (!StringUtils.hasText(content)) {
            return false;
        }
        String candidate = content.replaceAll("\\s", "");
        if (candidate.length() % 4 != 0) {
            return false;
        }
        return candidate.matches("[A-Za-z0-9+/]+={0,2}");
    }
    
    /**
     * 构建查询条件
     */
    private LambdaQueryWrapper<Card> buildQueryWrapper(CardQueryDTO queryDTO) {
        LambdaQueryWrapper<Card> wrapper = new LambdaQueryWrapper<>();
        
        if (queryDTO.getCardNumber() != null) {
            wrapper.like(Card::getCardNumber, queryDTO.getCardNumber());
        }
        if (queryDTO.getHolderName() != null) {
            wrapper.like(Card::getHolderName, queryDTO.getHolderName());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Card::getStatus, queryDTO.getStatus());
        }
        if (queryDTO.getHolderType() != null) {
            wrapper.eq(Card::getHolderType, queryDTO.getHolderType());
        }
        
        return wrapper;
    }
}
