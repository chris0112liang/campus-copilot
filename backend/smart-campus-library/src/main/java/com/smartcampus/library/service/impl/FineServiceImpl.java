package com.smartcampus.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.library.dto.FinePayDTO;
import com.smartcampus.library.dto.FineQueryDTO;
import com.smartcampus.library.entity.BorrowRecord;
import com.smartcampus.library.entity.Fine;
import com.smartcampus.library.mapper.BorrowRecordMapper;
import com.smartcampus.library.mapper.FineMapper;
import com.smartcampus.library.service.FineService;
import com.smartcampus.library.vo.CreditScoreVO;
import com.smartcampus.library.vo.FineStatisticsVO;
import com.smartcampus.library.vo.FineVO;
import com.smartcampus.library.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

/**
 * 罚款服务实现类
 *
 * @author BaSui
 * @date 2025-01-03
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FineServiceImpl implements FineService {

    private final FineMapper fineMapper;
    private final BorrowRecordMapper borrowRecordMapper;
    private final NotificationService notificationService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final com.smartcampus.library.mapper.CreditScoreMapper creditScoreMapper;
    private final com.smartcampus.system.service.UserService userService;
    
    // 并发控制锁
    private final Map<String, Lock> lockMap = new HashMap<>();
    
    // 常量定义
    private static final String CACHE_KEY_PREFIX = "fine:detail:";
    private static final String LOCK_KEY_PREFIX = "fine:lock:";
    private static final BigDecimal DEFAULT_DAILY_RATE = new BigDecimal("1.00");
    private static final BigDecimal MAX_FINE_LIMIT = new BigDecimal("50.00");
    private static final long CACHE_TTL_MINUTES = 10;

    /**
     * 计算罚款金额（不带上限）
     */
    public BigDecimal calculateFineAmount(Long borrowId, Integer overdueDays, BigDecimal dailyFineRate) {
        log.info("计算罚款金额 - borrowId: {}, overdueDays: {}, dailyRate: {}", 
                 borrowId, overdueDays, dailyFineRate);
        
        // 获取借阅记录
        BorrowRecord borrowRecord = borrowRecordMapper.selectById(borrowId);
        if (borrowRecord == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "借阅记录不存在");
        }
        
        // 计算罚款
        BigDecimal fineAmount = dailyFineRate.multiply(BigDecimal.valueOf(overdueDays));
        
        log.debug("罚款计算完成 - amount: {}", fineAmount);
        return fineAmount;
    }

    /**
     * 计算罚款金额（带上限）
     */
    public BigDecimal calculateFineAmountWithLimit(Long borrowId, Integer overdueDays, 
                                                   BigDecimal dailyFineRate, BigDecimal maxFineLimit) {
        BigDecimal calculatedAmount = calculateFineAmount(borrowId, overdueDays, dailyFineRate);
        
        // 应用上限
        if (calculatedAmount.compareTo(maxFineLimit) > 0) {
            log.info("罚款金额超过上限，应用上限值: {}", maxFineLimit);
            return maxFineLimit;
        }
        
        return calculatedAmount;
    }

    /**
     * 创建罚款（幂等性保证）
     */
    @Transactional(rollbackFor = Exception.class)
    public Fine createFineWithIdempotency(Long borrowId) {
        String lockKey = LOCK_KEY_PREFIX + borrowId;
        Lock lock = lockMap.computeIfAbsent(lockKey, k -> new ReentrantLock());
        
        try {
            if (lock.tryLock(5, TimeUnit.SECONDS)) {
                try {
                    // 检查是否已存在罚款记录
                    Fine existingFine = fineMapper.selectByBorrowId(borrowId);
                    if (existingFine != null) {
                        log.warn("罚款记录已存在，返回已有记录 - borrowId: {}", borrowId);
                        return existingFine;
                    }
                    
                    // 获取借阅记录
                    BorrowRecord borrowRecord = borrowRecordMapper.selectById(borrowId);
                    if (borrowRecord == null) {
                        throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "借阅记录不存在");
                    }
                    
                    // 计算逾期天数
                    LocalDate dueDate = borrowRecord.getDueDate();
                    LocalDate returnDate = borrowRecord.getReturnDate() != null ? 
                                          borrowRecord.getReturnDate() : LocalDate.now();
                    long overdueDays = ChronoUnit.DAYS.between(dueDate, returnDate);
                    
                    if (overdueDays <= 0) {
                        log.info("图书未逾期，无需创建罚款 - borrowId: {}", borrowId);
                        return null;
                    }
                    
                    // 创建罚款记录
                    Fine fine = new Fine();
                    fine.setBorrowId(borrowId);
                    fine.setUserId(borrowRecord.getUserId());
                    fine.setAmount(calculateFineAmountWithLimit(
                        borrowId, (int) overdueDays, DEFAULT_DAILY_RATE, MAX_FINE_LIMIT
                    ));
                    fine.setReason("图书逾期归还 " + overdueDays + " 天");
                    fine.setStatus(0); // 未缴纳
                    fine.setDueDate(LocalDate.now().plusDays(7));
                    fine.setCreateTime(LocalDateTime.now());
                    
                    fineMapper.insert(fine);
                    log.info("罚款记录创建成功 - fineId: {}", fine.getId());
                    
                    // 发送通知
                    sendFineNotification(fine);
                    
                    return fine;
                } finally {
                    lock.unlock();
                }
            } else {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "获取锁超时");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "创建罚款被中断");
        }
    }

    @Override
    public Page<FineVO> pageFines(FineQueryDTO queryDTO) {
        Page<Fine> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        LambdaQueryWrapper<Fine> wrapper = new LambdaQueryWrapper<>();
        // 根据查询条件构建查询
        if (queryDTO.getUserId() != null) {
            wrapper.eq(Fine::getUserId, queryDTO.getUserId());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Fine::getStatus, queryDTO.getStatus());
        }
        
        Page<Fine> finePage = fineMapper.selectPage(page, wrapper);
        
        // 转换为VO
        Page<FineVO> voPage = new Page<>(finePage.getCurrent(), finePage.getSize(), finePage.getTotal());
        List<FineVO> voList = finePage.getRecords().stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
        voPage.setRecords(voList);
        
        return voPage;
    }

    @Override
    public FineVO getFineById(Long id) {
        String cacheKey = CACHE_KEY_PREFIX + id;
        
        // 尝试从缓存获取
        FineVO cachedFine = (FineVO) redisTemplate.opsForValue().get(cacheKey);
        if (cachedFine != null) {
            log.debug("从缓存获取罚款详情 - id: {}", id);
            return cachedFine;
        }
        
        // 从数据库获取
        Fine fine = fineMapper.selectById(id);
        if (fine == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "罚款记录不存在");
        }
        
        FineVO vo = convertToVO(fine);
        
        // 写入缓存
        redisTemplate.opsForValue().set(cacheKey, vo, CACHE_TTL_MINUTES, TimeUnit.MINUTES);
        
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> payFine(Long id, FinePayDTO payDTO) {
        log.info("处理罚款缴纳 - fineId: {}, method: {}", id, payDTO.getPaymentMethod());
        
        Fine fine = fineMapper.selectById(id);
        if (fine == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "罚款记录不存在");
        }
        
        if (fine.getStatus() == 1) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "罚款已缴纳");
        }
        
        // 更新罚款状态
        fine.setStatus(1); // 已缴纳
        fine.setPayTime(LocalDateTime.now());
        fine.setPaymentMethod(payDTO.getPaymentMethod());
        fine.setTransactionId(payDTO.getTransactionId());
        
        fineMapper.updateById(fine);
        
        // 清除缓存
        String cacheKey = CACHE_KEY_PREFIX + id;
        redisTemplate.delete(cacheKey);
        
        // 更新用户信用积分
        updateCreditScore(fine.getUserId(), 5, "按时缴纳罚款");
        
        Map<String, Object> result = new HashMap<>();
        result.put("status", "SUCCESS");
        result.put("fineId", id);
        result.put("amount", fine.getAmount());
        result.put("payTime", fine.getPayTime());
        
        log.info("罚款缴纳成功 - result: {}", result);
        
        return result;
    }

    @Override
    public FineStatisticsVO getStatistics(String startDate, String endDate, Long userId) {
        log.info("获取罚款统计 - startDate: {}, endDate: {}, userId: {}", 
                 startDate, endDate, userId);
        
        FineStatisticsVO statistics = fineMapper.selectStatistics(startDate, endDate, userId);
        
        if (statistics == null) {
            statistics = new FineStatisticsVO();
            statistics.setTotalAmount(BigDecimal.ZERO);
            statistics.setPaidAmount(BigDecimal.ZERO);
            statistics.setUnpaidAmount(BigDecimal.ZERO);
            statistics.setTotalCount(0);
        }
        
        // 计算缴纳率
        if (statistics.getTotalAmount() != null && 
            statistics.getTotalAmount().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal paymentRate = statistics.getPaidAmount()
                .divide(statistics.getTotalAmount(), 2, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
            statistics.setPaymentRate(paymentRate.doubleValue());
        }
        
        return statistics;
    }

    @Override
    public List<FineVO> getOutstandingFines(Long userId) {
        List<Fine> unpaidFines = fineMapper.selectUnpaidByUserId(userId);
        
        return unpaidFines.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    @Override
    public CreditScoreVO getCreditScore(Long userId) {
        log.info("获取用户信用积分 - userId: {}", userId);
        
        CreditScoreVO creditScore = new CreditScoreVO();
        creditScore.setUserId(userId);
        
        // 基础分100分
        int score = 100;
        
        // 查询违规记录
        LambdaQueryWrapper<Fine> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Fine::getUserId, userId);
        List<Fine> fines = fineMapper.selectList(wrapper);
        
        // 未缴罚款扣分
        long unpaidCount = fines.stream().filter(f -> f.getStatus() == 0).count();
        score -= (int) Math.min(Integer.MAX_VALUE, unpaidCount * 10);
        
        // 逾期罚款扣分
        long overdueCount = fines.stream()
            .filter(f -> f.getStatus() == 0 && f.getDueDate().isBefore(LocalDate.now()))
            .count();
        score -= (int) Math.min(Integer.MAX_VALUE, overdueCount * 5);
        
        // 确保分数在0-100之间
        score = Math.max(0, Math.min(100, score));
        
        creditScore.setScore(score);
        creditScore.setCurrentScore(score);
        
        // 设置信用等级
        String level;
        if (score >= 90) {
            level = "EXCELLENT";
        } else if (score >= 80) {
            level = "GOOD";
        } else if (score >= 60) {
            level = "NORMAL";
        } else if (score >= 40) {
            level = "POOR";
        } else {
            level = "BAD";
        }
        
        creditScore.setLevel(level);
        creditScore.setCreditLevel(level);
        
        return creditScore;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> batchCreateFines(List<FineVO> fineList) {
        log.info("批量创建罚款 - count: {}", fineList.size());
        
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failCount = 0;
        List<String> errors = new ArrayList<>();
        
        for (FineVO fineVO : fineList) {
            try {
                Fine fine = new Fine();
                BeanUtils.copyProperties(fineVO, fine);
                fine.setCreateTime(LocalDateTime.now());
                fine.setStatus(0); // 未缴纳
                
                fineMapper.insert(fine);
                successCount++;
            } catch (Exception e) {
                log.error("创建罚款失败 - userId: {}, error: {}", 
                         fineVO.getUserId(), e.getMessage());
                failCount++;
                errors.add("用户" + fineVO.getUserId() + ":" + e.getMessage());
            }
        }
        
        result.put("totalCount", fineList.size());
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("errors", errors);
        
        log.info("批量创建罚款完成 - result: {}", result);
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reduceFine(Long id, Double reduceAmount, String reason) {
        log.info("减免罚款 - fineId: {}, reduceAmount: {}, reason: {}", 
                 id, reduceAmount, reason);
        
        Fine fine = fineMapper.selectById(id);
        if (fine == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "罚款记录不存在");
        }
        
        if (fine.getStatus() == 1) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "罚款已缴纳，无法减免");
        }
        
        BigDecimal reduction = BigDecimal.valueOf(reduceAmount);
        BigDecimal newAmount = fine.getAmount().subtract(reduction);
        
        if (newAmount.compareTo(BigDecimal.ZERO) < 0) {
            newAmount = BigDecimal.ZERO;
        }
        
        // 更新罚款信息
        fine.setOriginalAmount(fine.getAmount());
        fine.setAmount(newAmount);
        fine.setReductionAmount(reduction);
        fine.setReductionReason(reason);
        
        if (newAmount.compareTo(BigDecimal.ZERO) == 0) {
            fine.setStatus(2); // 已减免
        }
        
        fineMapper.updateById(fine);
        
        // 清除缓存
        String cacheKey = CACHE_KEY_PREFIX + id;
        redisTemplate.delete(cacheKey);
        
        log.info("罚款减免成功 - newAmount: {}", newAmount);
    }

    @Override
    public int sendReminders(Long userId, Integer overdueDays) {
        log.info("发送罚款提醒 - userId: {}, overdueDays: {}", userId, overdueDays);
        
        List<Fine> unpaidFines = fineMapper.selectUnpaidByUserId(userId);
        
        if (unpaidFines.isEmpty()) {
            log.info("用户没有未缴罚款，无需发送提醒");
            return 0;
        }
        
        int sentCount = 0;
        for (Fine fine : unpaidFines) {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", userId);
            params.put("fineId", fine.getId());
            params.put("amount", fine.getAmount());
            params.put("reason", fine.getReason());
            params.put("dueDate", fine.getDueDate());
            
            boolean sent = notificationService.send(params);
            if (sent) {
                sentCount++;
            }
        }
        
        log.info("罚款提醒发送完成 - sentCount: {}", sentCount);
        
        return sentCount;
    }

    @Override
    public String exportFines(FineQueryDTO queryDTO) {
        log.info("导出罚款记录 - query: {}", queryDTO);
        
        try {
            // 1. 查询数据
            LambdaQueryWrapper<Fine> wrapper = buildQueryWrapper(queryDTO);
            List<Fine> fineList = fineMapper.selectList(wrapper);
            
            if (fineList == null || fineList.isEmpty()) {
                log.warn("没有数据可导出");
                throw new BusinessException("没有数据可导出");
            }
            
            // 2. 生成文件路径
            String fileName = "fines_" + System.currentTimeMillis() + ".xlsx";
            String filePath = System.getProperty("java.io.tmpdir") + java.io.File.separator + fileName;
            
            // 3. 转换为导出DTO
            List<com.smartcampus.library.dto.FineExportDTO> exportList = fineList.stream()
                    .map(this::convertToExportDTO)
                    .collect(java.util.stream.Collectors.toList());
            
            // 4. 导出Excel
            com.alibaba.excel.EasyExcel.write(filePath, com.smartcampus.library.dto.FineExportDTO.class)
                    .sheet("罚款记录")
                    .doWrite(exportList);
            
            log.info("罚款记录导出成功 - path: {}, count: {}", filePath, exportList.size());
            
            return filePath;
            
        } catch (Exception e) {
            log.error("导出罚款记录失败", e);
            throw new BusinessException("导出失败: " + e.getMessage());
        }
    }
    
    /**
     * 转换为导出DTO
     */
    private com.smartcampus.library.dto.FineExportDTO convertToExportDTO(Fine fine) {
        com.smartcampus.library.dto.FineExportDTO dto = new com.smartcampus.library.dto.FineExportDTO();
        
        dto.setUserId(String.valueOf(fine.getUserId()));
        
        // 从用户服务获取用户名
        try {
            com.smartcampus.system.entity.User user = userService.getUserById(fine.getUserId());
            dto.setUserName(user != null ? user.getRealName() : "未知用户");
        } catch (Exception e) {
            log.warn("获取用户名失败 - userId: {}, error: {}", fine.getUserId(), e.getMessage());
            dto.setUserName("未知用户");
        }
        
        dto.setBorrowId(String.valueOf(fine.getBorrowId()));
        dto.setAmount(fine.getAmount());
        dto.setOriginalAmount(fine.getOriginalAmount());
        dto.setReductionAmount(fine.getReductionAmount());
        dto.setReason(fine.getReason());
        
        // 设置状态名称
        switch (fine.getStatus()) {
            case 0:
                dto.setStatusName("未缴纳");
                break;
            case 1:
                dto.setStatusName("已缴纳");
                break;
            case 2:
                dto.setStatusName("已减免");
                break;
            default:
                dto.setStatusName("未知");
        }
        
        dto.setPayTime(fine.getPayTime() != null ? fine.getPayTime().toString() : "");
        dto.setPaymentMethod(fine.getPaymentMethod());
        dto.setDueDate(fine.getDueDate() != null ? fine.getDueDate().toString() : "");
        dto.setRemark(fine.getRemark());
        
        return dto;
    }
    
    /**
     * 构建查询条件
     */
    private LambdaQueryWrapper<Fine> buildQueryWrapper(FineQueryDTO queryDTO) {
        LambdaQueryWrapper<Fine> wrapper = new LambdaQueryWrapper<>();
        
        if (queryDTO.getUserId() != null) {
            wrapper.eq(Fine::getUserId, queryDTO.getUserId());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Fine::getStatus, queryDTO.getStatus());
        }
        if (queryDTO.getStartDate() != null) {
            wrapper.ge(Fine::getCreateTime, queryDTO.getStartDate());
        }
        if (queryDTO.getEndDate() != null) {
            wrapper.le(Fine::getCreateTime, queryDTO.getEndDate());
        }
        
        return wrapper;
    }

    /**
     * 转换实体到VO
     */
    private FineVO convertToVO(Fine fine) {
        FineVO vo = new FineVO();
        BeanUtils.copyProperties(fine, vo);
        
        // 设置状态名称
        switch (fine.getStatus()) {
            case 0:
                vo.setStatusName("未缴纳");
                break;
            case 1:
                vo.setStatusName("已缴纳");
                break;
            case 2:
                vo.setStatusName("已减免");
                break;
            default:
                vo.setStatusName("未知");
        }
        
        return vo;
    }

    /**
     * 发送罚款通知
     */
    private void sendFineNotification(Fine fine) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", fine.getUserId());
            params.put("fineId", fine.getId());
            params.put("amount", fine.getAmount());
            params.put("reason", fine.getReason());
            
            notificationService.send(params);
        } catch (Exception e) {
            log.error("发送罚款通知失败", e);
        }
    }

    /**
     * 更新用户信用积分
     */
    private void updateCreditScore(Long userId, int changeScore, String reason) {
        log.info("更新用户信用积分 - userId: {}, change: {}, reason: {}", 
                 userId, changeScore, reason);
        
        try {
            // 查询用户的信用积分
            com.smartcampus.library.entity.CreditScore creditScore = creditScoreMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.smartcampus.library.entity.CreditScore>()
                            .eq(com.smartcampus.library.entity.CreditScore::getUserId, userId)
            );
            
            if (creditScore == null) {
                // 创建新的信用记录
                creditScore = new com.smartcampus.library.entity.CreditScore();
                creditScore.setUserId(userId);
                creditScore.setScore(100); // 初始积分100
                creditScore.setLevel("NORMAL");
                creditScore.setCreateTime(java.time.LocalDateTime.now());
                creditScore.setUpdateTime(java.time.LocalDateTime.now());
                creditScoreMapper.insert(creditScore);
            }
            
            // 更新积分
            int newScore = creditScore.getScore() + changeScore;
            
            // 积分最低0分，最高100分
            if (newScore < 0) {
                newScore = 0;
            } else if (newScore > 100) {
                newScore = 100;
            }
            
            creditScore.setScore(newScore);
            
            // 根据积分更新等级
            String level;
            if (newScore >= 90) {
                level = "EXCELLENT";  // 优秀
            } else if (newScore >= 70) {
                level = "GOOD";  // 良好
            } else if (newScore >= 50) {
                level = "NORMAL";  // 一般
            } else if (newScore >= 30) {
                level = "POOR";  // 较差
            } else {
                level = "BAD";  // 差
            }
            
            creditScore.setLevel(level);
            creditScore.setUpdateTime(java.time.LocalDateTime.now());
            
            // 保存
            creditScoreMapper.updateById(creditScore);
            
            log.info("信用积分更新成功 - userId: {}, newScore: {}, level: {}", 
                    userId, newScore, level);
            
        } catch (Exception e) {
            log.error("信用积分更新失败 - userId: {}, reason: {}", userId, reason, e);
            // 积分更新失败不影响主流程，只记录日志
        }
    }
}
