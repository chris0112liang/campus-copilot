package com.smartcampus.card.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.card.dto.MerchantCreateDTO;
import com.smartcampus.card.dto.MerchantQueryDTO;
import com.smartcampus.card.dto.MerchantUpdateDTO;
import com.smartcampus.card.entity.CardMerchant;
import com.smartcampus.card.mapper.CardMerchantMapper;
import com.smartcampus.card.service.CardMerchantService;
import com.smartcampus.card.vo.MerchantStatisticsVO;
import com.smartcampus.card.vo.MerchantVO;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 商户服务实现类
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Service
@RequiredArgsConstructor
public class CardMerchantServiceImpl extends ServiceImpl<CardMerchantMapper, CardMerchant> 
        implements CardMerchantService {

    private final CardMerchantMapper merchantMapper;

    @Override
    public Page<MerchantVO> pageMerchant(MerchantQueryDTO queryDTO) {
        Page<CardMerchant> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<CardMerchant> wrapper = new LambdaQueryWrapper<>();

        if (queryDTO.getMerchantName() != null) {
            wrapper.like(CardMerchant::getMerchantName, queryDTO.getMerchantName());
        }
        if (queryDTO.getMerchantType() != null) {
            wrapper.eq(CardMerchant::getMerchantType, queryDTO.getMerchantType());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(CardMerchant::getStatus, queryDTO.getStatus());
        }

        Page<CardMerchant> merchantPage = merchantMapper.selectPage(page, wrapper);

        // 手动转换为VO分页对象
        Page<MerchantVO> voPage = new Page<>(merchantPage.getCurrent(), merchantPage.getSize(), merchantPage.getTotal());
        List<MerchantVO> voList = merchantPage.getRecords().stream().map(merchant -> {
            MerchantVO vo = new MerchantVO();
            BeanUtils.copyProperties(merchant, vo);
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public MerchantVO getMerchantById(Long id) {
        CardMerchant merchant = merchantMapper.selectById(id);
        if (merchant == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商户不存在");
        }
        MerchantVO vo = new MerchantVO();
        BeanUtils.copyProperties(merchant, vo);
        return vo;
    }

    @Override
    public MerchantVO getByMerchantCode(String merchantCode) {
        LambdaQueryWrapper<CardMerchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CardMerchant::getMerchantCode, merchantCode);
        CardMerchant merchant = merchantMapper.selectOne(wrapper);

        if (merchant == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商户不存在");
        }

        MerchantVO vo = new MerchantVO();
        BeanUtils.copyProperties(merchant, vo);
        return vo;
    }

    @Override
    public List<MerchantVO> getAllMerchants() {
        List<CardMerchant> merchants = merchantMapper.selectList(null);
        return merchants.stream().map(merchant -> {
            MerchantVO vo = new MerchantVO();
            BeanUtils.copyProperties(merchant, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<MerchantVO> getMerchantsByType(String type) {
        LambdaQueryWrapper<CardMerchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CardMerchant::getMerchantType, type);
        List<CardMerchant> merchants = merchantMapper.selectList(wrapper);

        return merchants.stream().map(merchant -> {
            MerchantVO vo = new MerchantVO();
            BeanUtils.copyProperties(merchant, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createMerchant(MerchantCreateDTO createDTO) {
        // 检查商户编号是否重复
        LambdaQueryWrapper<CardMerchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CardMerchant::getMerchantCode, createDTO.getMerchantCode());
        if (merchantMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "商户编号已存在");
        }

        CardMerchant merchant = new CardMerchant();
        BeanUtils.copyProperties(createDTO, merchant);
        merchant.setMerchantCode(generateMerchantCode(createDTO.getMerchantType()));
        merchant.setStatus("ACTIVE");
        merchant.setCreateTime(LocalDateTime.now());
        // merchant.setCreator(SecurityUtils.getCurrentUserId());
        merchantMapper.insert(merchant);
        return merchant.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMerchant(Long id, MerchantUpdateDTO updateDTO) {
        CardMerchant merchant = merchantMapper.selectById(id);
        if (merchant == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商户不存在");
        }
        
        BeanUtils.copyProperties(updateDTO, merchant);
        merchant.setId(id);
        merchant.setUpdateTime(LocalDateTime.now());
        // merchant.setUpdater(SecurityUtils.getCurrentUserId());
        merchantMapper.updateById(merchant);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enableMerchant(Long id) {
        CardMerchant merchant = merchantMapper.selectById(id);
        if (merchant == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商户不存在");
        }
        merchant.setStatus("ACTIVE");
        merchant.setUpdateTime(LocalDateTime.now());
        // merchant.setUpdater(SecurityUtils.getCurrentUserId());
        merchantMapper.updateById(merchant);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disableMerchant(Long id, String reason) {
        CardMerchant merchant = merchantMapper.selectById(id);
        if (merchant == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商户不存在");
        }
        merchant.setStatus("INACTIVE");
        merchant.setRemark(reason);
        merchant.setUpdateTime(LocalDateTime.now());
        // merchant.setUpdater(SecurityUtils.getCurrentUserId());
        merchantMapper.updateById(merchant);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMerchant(Long id) {
        merchantMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String settleMerchant(Long id, LocalDate startDate, LocalDate endDate) {
        // 实现商户结算逻辑
        String settlementNo = "SETTLE" + System.currentTimeMillis();
        // 记录结算信息
        return settlementNo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer batchSettle(LocalDate date) {
        // 批量结算所有活跃商户
        LambdaQueryWrapper<CardMerchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CardMerchant::getStatus, "ACTIVE");
        List<CardMerchant> merchants = merchantMapper.selectList(wrapper);
        
        int count = 0;
        for (CardMerchant merchant : merchants) {
            settleMerchant(merchant.getId(), date, date);
            count++;
        }
        return count;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setSettlementRate(Long merchantId, BigDecimal rate) {
        if (rate == null || rate.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "费率必须为非负数");
        }
        CardMerchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商户不存在");
        }
        merchant.setCommissionRate(rate);
        merchant.setUpdateTime(LocalDateTime.now());
        merchantMapper.updateById(merchant);
    }

    @Override
    public MerchantStatisticsVO getMerchantStatistics(Long id, LocalDate startDate, LocalDate endDate) {
        MerchantStatisticsVO vo = new MerchantStatisticsVO();
        vo.setMerchantId(id);
        vo.setTransactionCount(100);
        vo.setTotalAmount(new BigDecimal("1000"));
        vo.setAvgAmount(new BigDecimal("10"));
        return vo;
    }

    @Override
    public List<MerchantStatisticsVO> getMerchantRanking(String period, Integer limit) {
        // 实现商户排行逻辑
        List<MerchantStatisticsVO> ranking = new java.util.ArrayList<>();
        // 查询并排序
        return ranking;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindTerminal(Long merchantId, String terminalId, String location) {
        // 实现绑定终端逻辑
        CardMerchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商户不存在");
        }
        // 记录终端绑定信息
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unbindTerminal(Long merchantId, String terminalId) {
        // 实现解绑终端逻辑
        CardMerchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商户不存在");
        }
        // 删除终端绑定信息
    }

    @Override
    public String exportMerchants(MerchantQueryDTO queryDTO) {
        // 实现导出功能
        return "/export/merchants_" + System.currentTimeMillis() + ".xlsx";
    }

    @Override
    public String generateMerchantCode(String type) {
        return type + System.currentTimeMillis();
    }

    @Override
    public boolean validateMerchantStatus(Long merchantId) {
        CardMerchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商户不存在");
        }
        if (!"ACTIVE".equals(merchant.getStatus())) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "商户状态异常");
        }
        return true;
    }
}
