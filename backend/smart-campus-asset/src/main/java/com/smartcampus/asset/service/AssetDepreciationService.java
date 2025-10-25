package com.smartcampus.asset.service;

import com.smartcampus.asset.dto.DepreciationConfigDTO;
import com.smartcampus.asset.entity.AssetDepreciation;
import com.smartcampus.asset.vo.DepreciationConfigVO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 资产折旧服务接口
 *
 * @author BaSui
 * @date 2025-10-18
 */
public interface AssetDepreciationService {
    
    /**
     * 配置折旧方法
     *
     * @param configDTO 配置DTO
     */
    void configDepreciation(DepreciationConfigDTO configDTO);
    
    /**
     * 查询折旧配置
     *
     * @param assetId 资产ID
     * @return 折旧配置VO
     */
    DepreciationConfigVO getDepreciationConfig(Long assetId);
    
    /**
     * 计算折旧
     *
     * @param assetId 资产ID
     * @param date    折旧日期
     * @return 折旧金额
     */
    BigDecimal calculateDepreciation(Long assetId, LocalDate date);
    
    /**
     * 查询资产折旧记录
     *
     * @param assetId 资产ID
     * @return 折旧记录列表
     */
    List<AssetDepreciation> getDepreciationRecords(Long assetId);
    
    /**
     * 月度计提折旧
     *
     * @param date 折旧日期
     * @return 计提资产数量
     */
    int monthlyDepreciation(LocalDate date);
    
    /**
     * 年度计提折旧
     *
     * @param year 年度
     * @return 计提资产数量
     */
    int yearlyDepreciation(Integer year);
    
    /**
     * 查询年度折旧总额
     *
     * @param year 年度
     * @return 折旧总额
     */
    BigDecimal getYearlyDepreciationAmount(Integer year);
    
    /**
     * 更新资产净值
     *
     * @param assetId      资产ID
     * @param depreciation 折旧记录
     */
    void updateAssetNetValue(Long assetId, AssetDepreciation depreciation);
}
