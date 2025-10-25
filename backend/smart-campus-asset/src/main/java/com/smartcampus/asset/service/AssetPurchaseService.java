package com.smartcampus.asset.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.asset.dto.PurchaseCreateDTO;
import com.smartcampus.asset.dto.PurchaseQueryDTO;
import com.smartcampus.asset.dto.PurchaseUpdateDTO;
import com.smartcampus.asset.entity.AssetPurchase;
import com.smartcampus.asset.enums.PurchaseStatus;

/**
 * 采购管理服务接口
 *
 * @author BaSui
 * @date 2025-10-18
 */
public interface AssetPurchaseService {
    
    /**
     * 创建采购申请
     */
    Long createPurchase(PurchaseCreateDTO createDTO);
    
    /**
     * 更新采购申请
     */
    void updatePurchase(PurchaseUpdateDTO updateDTO);
    
    /**
     * 查询采购申请详情
     */
    AssetPurchase getPurchaseById(Long id);
    
    /**
     * 审批采购申请
     */
    void approvePurchase(Long id, String remark);
    
    /**
     * 驳回采购申请
     */
    void rejectPurchase(Long id, String reason);
    
    /**
     * 撤回采购申请
     */
    void withdrawPurchase(Long id);
    
    /**
     * 分页查询采购申请列表
     */
    Page<AssetPurchase> listPurchases(Page<AssetPurchase> page, PurchaseQueryDTO queryDTO);
    
    /**
     * 查询采购申请列表（旧方法，保留兼容）
     */
    @Deprecated
    void queryPurchases(Object page, Object queryDTO);
    
    /**
     * 按状态统计
     */
    Long countByStatus(PurchaseStatus status);
}
