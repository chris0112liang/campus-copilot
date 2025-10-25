package com.smartcampus.asset.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.asset.dto.PurchaseCreateDTO;
import com.smartcampus.asset.dto.PurchaseQueryDTO;
import com.smartcampus.asset.dto.PurchaseUpdateDTO;
import com.smartcampus.asset.entity.AssetPurchase;
import com.smartcampus.asset.enums.PurchaseStatus;
import com.smartcampus.asset.mapper.AssetPurchaseMapper;
import com.smartcampus.asset.service.AssetPurchaseService;
import com.smartcampus.common.core.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * 采购管理服务实现
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Service
@RequiredArgsConstructor
public class AssetPurchaseServiceImpl implements AssetPurchaseService {
    
    private final AssetPurchaseMapper purchaseMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPurchase(PurchaseCreateDTO createDTO) {
        AssetPurchase purchase = new AssetPurchase();
        purchase.setPurchaseNo("PUR-" + System.currentTimeMillis());
        purchase.setPurchaseName(createDTO.getPurchaseName());
        purchase.setDepartmentId(createDTO.getDepartmentId());
        purchase.setApplicantId(createDTO.getApplicantId());
        purchase.setTotalAmount(createDTO.getTotalAmount());
        purchase.setStatus(PurchaseStatus.PENDING);
        purchase.setApplyDate(LocalDate.now());
        purchase.setRemark(createDTO.getRemark());
        
        purchaseMapper.insert(purchase);
        return purchase.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approvePurchase(Long id, String remark) {
        AssetPurchase purchase = purchaseMapper.selectById(id);
        if (purchase == null) {
            throw new BusinessException("采购申请不存在");
        }
        if (purchase.getStatus() != PurchaseStatus.PENDING) {
            throw new BusinessException("当前状态不允许审批");
        }
        
        purchase.setStatus(PurchaseStatus.APPROVED);
        purchase.setApproveDate(LocalDate.now());
        purchase.setRemark(remark);
        purchaseMapper.updateById(purchase);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectPurchase(Long id, String reason) {
        AssetPurchase purchase = purchaseMapper.selectById(id);
        if (purchase == null) {
            throw new BusinessException("采购申请不存在");
        }
        
        purchase.setStatus(PurchaseStatus.REJECTED);
        purchase.setRemark(reason);
        purchaseMapper.updateById(purchase);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdrawPurchase(Long id) {
        AssetPurchase purchase = purchaseMapper.selectById(id);
        if (purchase == null) {
            throw new BusinessException("采购申请不存在");
        }
        if (purchase.getStatus() == PurchaseStatus.APPROVED) {
            throw new BusinessException("已审批的申请不允许撤回");
        }
        
        purchaseMapper.deleteById(id);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePurchase(PurchaseUpdateDTO updateDTO) {
        AssetPurchase purchase = purchaseMapper.selectById(updateDTO.getId());
        if (purchase == null) {
            throw new BusinessException("采购申请不存在");
        }
        if (purchase.getStatus() == PurchaseStatus.APPROVED) {
            throw new BusinessException("已审批的申请不允许修改");
        }
        
        purchase.setPurchaseName(updateDTO.getPurchaseName());
        if (updateDTO.getDepartmentId() != null) {
            purchase.setDepartmentId(updateDTO.getDepartmentId());
        }
        if (updateDTO.getTotalAmount() != null) {
            purchase.setTotalAmount(updateDTO.getTotalAmount());
        }
        if (updateDTO.getRemark() != null) {
            purchase.setRemark(updateDTO.getRemark());
        }
        
        purchaseMapper.updateById(purchase);
    }
    
    @Override
    public AssetPurchase getPurchaseById(Long id) {
        AssetPurchase purchase = purchaseMapper.selectById(id);
        if (purchase == null) {
            throw new BusinessException("采购申请不存在");
        }
        return purchase;
    }
    
    @Override
    public Page<AssetPurchase> listPurchases(Page<AssetPurchase> page, PurchaseQueryDTO queryDTO) {
        return purchaseMapper.selectByPage(page, queryDTO);
    }
    
    @Override
    @Deprecated
    @SuppressWarnings("unchecked") // 已废弃方法，保持兼容性
    public void queryPurchases(Object page, Object queryDTO) {
        purchaseMapper.selectByPage((com.baomidou.mybatisplus.extension.plugins.pagination.Page<AssetPurchase>) page, queryDTO);
    }
    
    @Override
    public Long countByStatus(PurchaseStatus status) {
        return purchaseMapper.countByStatus(status);
    }
}
