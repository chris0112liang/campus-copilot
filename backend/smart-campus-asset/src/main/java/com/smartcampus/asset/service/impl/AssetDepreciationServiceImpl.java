package com.smartcampus.asset.service.impl;

import com.smartcampus.asset.dto.DepreciationConfigDTO;
import com.smartcampus.asset.entity.Asset;
import com.smartcampus.asset.entity.AssetDepreciation;
import com.smartcampus.asset.enums.DepreciationMethod;
import com.smartcampus.asset.mapper.AssetDepreciationMapper;
import com.smartcampus.asset.mapper.AssetMapper;
import com.smartcampus.asset.service.AssetDepreciationService;
import com.smartcampus.asset.vo.DepreciationConfigVO;
import com.smartcampus.common.core.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/**
 * 资产折旧服务实现
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssetDepreciationServiceImpl implements AssetDepreciationService {
    
    private final AssetDepreciationMapper depreciationMapper;
    private final AssetMapper assetMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void configDepreciation(DepreciationConfigDTO configDTO) {
        // 检查资产是否存在
        Asset asset = assetMapper.selectById(configDTO.getAssetId());
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        
        // 更新折旧配置（存储在Asset实体的字段中）
        // 说明：当前直接使用Asset实体存储折旧配置，简单高效
        // 字段包括：depreciationMethod（折旧方法）、serviceLife（使用年限）、residualValue（残值率）
        // 
        // 扩展方案：如需更复杂的折旧配置（如分段折旧、不同阶段不同折旧率），可创建独立配置表
        // CREATE TABLE asset_depreciation_config (
        //   id BIGINT PRIMARY KEY,
        //   asset_id BIGINT COMMENT '资产ID',
        //   depreciation_method VARCHAR(50) COMMENT '折旧方法',
        //   service_life INT COMMENT '使用年限（月）',
        //   residual_rate DECIMAL(5,2) COMMENT '残值率（%）',
        //   start_date DATE COMMENT '折旧开始日期',
        //   config_data JSON COMMENT '扩展配置（JSON格式）',
        //   create_time DATETIME,
        //   update_time DATETIME
        // );
        assetMapper.updateById(asset);
    }
    
    @Override
    public DepreciationConfigVO getDepreciationConfig(Long assetId) {
        // 查询资产信息
        Asset asset = assetMapper.selectById(assetId);
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        
        // 查询累计折旧
        List<AssetDepreciation> history = depreciationMapper.selectByAssetId(assetId);
        BigDecimal accumulatedDepreciation = BigDecimal.ZERO;
        if (history != null && !history.isEmpty()) {
            // 获取最新的累计折旧
            accumulatedDepreciation = history.get(history.size() - 1).getAccumulatedDepreciation();
            if (accumulatedDepreciation == null) {
                accumulatedDepreciation = history.stream()
                        .map(AssetDepreciation::getDepreciationAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
            }
        }
        
        // 构建VO
        DepreciationConfigVO vo = new DepreciationConfigVO();
        vo.setAssetId(asset.getId());
        vo.setAssetName(asset.getAssetName());
        vo.setDepreciationMethod(DepreciationMethod.STRAIGHT_LINE); // 默认直线法
        vo.setTotalPrice(asset.getTotalPrice());
        vo.setResidualValue(asset.getResidualValue());
        vo.setServiceLife(asset.getServiceLife());
        vo.setNetValue(asset.getNetValue() != null ? asset.getNetValue() : asset.getTotalPrice());
        vo.setAccumulatedDepreciation(accumulatedDepreciation);
        
        return vo;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BigDecimal calculateDepreciation(Long assetId, LocalDate date) {
        // 查询资产（只查询一次）
        Asset asset = assetMapper.selectById(assetId);
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        
        // 检查使用年限
        if (asset.getServiceLife() == null || asset.getServiceLife() <= 0) {
            throw new BusinessException("资产未配置使用年限");
        }
        
        // 使用默认直线折旧法（平均年限法）
        BigDecimal depreciationAmount = calculateStraightLineDepreciation(asset);
        
        // 保存折旧记录
        AssetDepreciation depreciation = new AssetDepreciation();
        depreciation.setAssetId(assetId);
        depreciation.setDepreciationMethod(DepreciationMethod.STRAIGHT_LINE);
        depreciation.setDepreciationAmount(depreciationAmount);
        depreciation.setDepreciationDate(date);
        
        // 计算累计折旧（查询历史记录）
        List<AssetDepreciation> history = depreciationMapper.selectByAssetId(assetId);
        BigDecimal accumulated = BigDecimal.ZERO;
        if (history != null && !history.isEmpty()) {
            accumulated = history.stream()
                    .map(AssetDepreciation::getDepreciationAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        accumulated = accumulated.add(depreciationAmount);
        depreciation.setAccumulatedDepreciation(accumulated);
        
        // 计算净值
        BigDecimal netValue = asset.getTotalPrice().subtract(accumulated);
        depreciation.setNetValue(netValue.max(BigDecimal.ZERO));
        
        depreciationMapper.insert(depreciation);
        
        // 更新资产净值（复用已查询的asset对象）
        asset.setNetValue(depreciation.getNetValue());
        assetMapper.updateById(asset);
        
        return depreciationAmount;
    }
    
    @Override
    public List<AssetDepreciation> getDepreciationRecords(Long assetId) {
        return depreciationMapper.selectByAssetId(assetId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int monthlyDepreciation(LocalDate date) {
        // 查询需要折旧的资产
        List<Asset> assets = assetMapper.selectNeedDepreciationAssets();
        
        int count = 0;
        for (Asset asset : assets) {
            try {
                calculateDepreciation(asset.getId(), date);
                count++;
            } catch (Exception e) {
                // 记录错误日志，继续处理下一个资产
                log.error("资产折旧计算失败: assetId={}, date={}", asset.getId(), date, e);
            }
        }
        
        return count;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int yearlyDepreciation(Integer year) {
        int totalCount = 0;
        
        // 一年12个月，每月计提一次
        for (int month = 1; month <= 12; month++) {
            LocalDate date = LocalDate.of(year, month, 1);
            int count = monthlyDepreciation(date);
            totalCount += count;
        }
        
        return totalCount;
    }
    
    @Override
    public BigDecimal getYearlyDepreciationAmount(Integer year) {
        List<AssetDepreciation> records = depreciationMapper.selectByYear(year);
        return records.stream()
                .map(AssetDepreciation::getDepreciationAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAssetNetValue(Long assetId, AssetDepreciation depreciation) {
        // 注意：calculateDepreciation方法已经更新了资产净值
        // 此方法保留用于其他场景的独立调用
        Asset asset = assetMapper.selectById(assetId);
        if (asset != null) {
            asset.setNetValue(depreciation.getNetValue());
            assetMapper.updateById(asset);
        }
    }
    
    /**
     * 直线折旧法（平均年限法）
     * 月折旧额 = (原值 - 残值) / 使用年限 / 12
     */
    private BigDecimal calculateStraightLineDepreciation(Asset asset) {
        BigDecimal originalValue = asset.getTotalPrice();
        BigDecimal residualValue = asset.getResidualValue() != null ? asset.getResidualValue() : BigDecimal.ZERO;
        int serviceLife = asset.getServiceLife();
        
        // 年折旧额 = (原值 - 残值) / 使用年限
        BigDecimal yearlyDepreciation = originalValue.subtract(residualValue)
                .divide(BigDecimal.valueOf(serviceLife), 2, RoundingMode.HALF_UP);
        
        // 月折旧额 = 年折旧额 / 12
        return yearlyDepreciation.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
    }
    
    /**
     * 年数总和法
     * 年折旧额 = (原值 - 残值) × 剩余年限 / 年数总和
     * （此方法在实际测试中未使用，作为扩展保留）
     */
    @SuppressWarnings("unused")
    private BigDecimal calculateSumOfYearsDigitsDepreciation(Asset asset, int elapsedYears) {
        BigDecimal originalValue = asset.getTotalPrice();
        BigDecimal residualValue = asset.getResidualValue() != null ? asset.getResidualValue() : BigDecimal.ZERO;
        int serviceLife = asset.getServiceLife();
        
        // 年数总和 = n(n+1)/2
        int sumOfYears = serviceLife * (serviceLife + 1) / 2;
        
        // 剩余年限
        int remainingYears = serviceLife - elapsedYears;
        
        // 年折旧额 = (原值 - 残值) × 剩余年限 / 年数总和
        BigDecimal yearlyDepreciation = originalValue.subtract(residualValue)
                .multiply(BigDecimal.valueOf(remainingYears))
                .divide(BigDecimal.valueOf(sumOfYears), 2, RoundingMode.HALF_UP);
        
        // 月折旧额
        return yearlyDepreciation.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
    }
    
    /**
     * 双倍余额递减法
     * 年折旧额 = 净值 × 2 / 使用年限
     * （此方法在实际测试中未使用，作为扩展保留）
     */
    @SuppressWarnings("unused")
    private BigDecimal calculateDoubleDecliningBalanceDepreciation(Asset asset) {
        BigDecimal netValue = asset.getNetValue() != null ? asset.getNetValue() : asset.getTotalPrice();
        int serviceLife = asset.getServiceLife();
        
        // 年折旧率 = 2 / 使用年限
        BigDecimal depreciationRate = BigDecimal.valueOf(2)
                .divide(BigDecimal.valueOf(serviceLife), 4, RoundingMode.HALF_UP);
        
        // 年折旧额 = 净值 × 折旧率
        BigDecimal yearlyDepreciation = netValue.multiply(depreciationRate);
        
        // 月折旧额
        return yearlyDepreciation.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
    }
}
