package com.smartcampus.asset.service.impl;

import com.smartcampus.asset.dto.ScrapCreateDTO;
import com.smartcampus.asset.entity.Asset;
import com.smartcampus.asset.entity.AssetScrap;
import com.smartcampus.asset.enums.AssetStatus;
import com.smartcampus.asset.enums.ScrapStatus;
import com.smartcampus.asset.mapper.AssetMapper;
import com.smartcampus.asset.mapper.AssetScrapMapper;
import com.smartcampus.asset.service.AssetScrapService;
import com.smartcampus.common.core.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 资产报废服务实现
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Service
@RequiredArgsConstructor
public class AssetScrapServiceImpl implements AssetScrapService {
    
    private final AssetScrapMapper scrapMapper;
    private final AssetMapper assetMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createScrap(ScrapCreateDTO dto) {
        Asset asset = assetMapper.selectById(dto.getAssetId());
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        if (asset.getStatus() == AssetStatus.IN_USE) {
            throw new BusinessException("在用状态的资产不允许报废");
        }
        
        AssetScrap scrap = new AssetScrap();
        scrap.setAssetId(dto.getAssetId());
        scrap.setScrapReason(dto.getScrapReason());
        scrap.setApplicantId(dto.getApplicantId());
        scrap.setApplyDate(LocalDate.now());
        scrap.setStatus(ScrapStatus.PENDING);
        scrap.setRemark(dto.getRemark());
        
        scrapMapper.insert(scrap);
        
        // 更新资产状态为报废中
        asset.setStatus(AssetStatus.SCRAPPED);
        assetMapper.updateById(asset);
        
        return scrap.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveScrap(Long id, String remark) {
        AssetScrap scrap = scrapMapper.selectById(id);
        if (scrap == null) {
            throw new BusinessException("报废申请不存在");
        }
        if (scrap.getStatus() != ScrapStatus.PENDING) {
            throw new BusinessException("报废申请不是待审批状态");
        }
        
        scrap.setStatus(ScrapStatus.APPROVED);
        scrap.setApprovalRemark(remark);
        scrap.setApproveDate(LocalDate.now());
        scrapMapper.updateById(scrap);
        
        // 审批通过后更新资产状态为报废
        Asset asset = assetMapper.selectById(scrap.getAssetId());
        asset.setStatus(AssetStatus.SCRAPPED);
        assetMapper.updateById(asset);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectScrap(Long id, String reason) {
        AssetScrap scrap = scrapMapper.selectById(id);
        if (scrap == null) {
            throw new BusinessException("报废申请不存在");
        }
        
        scrap.setStatus(ScrapStatus.REJECTED);
        scrap.setApprovalRemark(reason);
        scrap.setApproveDate(LocalDate.now());
        scrapMapper.updateById(scrap);
        
        // 恢复资产为空闲状态
        Asset asset = assetMapper.selectById(scrap.getAssetId());
        if (asset != null) {
            asset.setStatus(AssetStatus.IDLE);
            assetMapper.updateById(asset);
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disposeScrap(Long id, String disposalMethod, BigDecimal disposalValue) {
        AssetScrap scrap = scrapMapper.selectById(id);
        if (scrap == null) {
            throw new BusinessException("报废记录不存在");
        }
        if (scrap.getStatus() != ScrapStatus.APPROVED) {
            throw new BusinessException("未审批通过，不允许处置");
        }
        
        scrap.setStatus(ScrapStatus.DISPOSED);
        scrap.setDisposeMethod(disposalMethod);
        scrap.setResidualValue(disposalValue);
        scrap.setDisposeDate(LocalDate.now());
        scrapMapper.updateById(scrap);
    }
    
    @Override
    public AssetScrap getScrapRecord(Long assetId) {
        return scrapMapper.selectByAssetId(assetId);
    }
    
    @Override
    public Long countByStatus(ScrapStatus status) {
        return scrapMapper.countByStatus(status);
    }
}
