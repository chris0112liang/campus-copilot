package com.smartcampus.asset.service;

import com.smartcampus.asset.dto.ScrapCreateDTO;
import com.smartcampus.asset.entity.AssetScrap;
import com.smartcampus.asset.enums.ScrapStatus;

import java.math.BigDecimal;

/**
 * 资产报废服务接口
 *
 * @author BaSui
 * @date 2025-10-19
 */
public interface AssetScrapService {
    
    /**
     * 创建报废申请
     *
     * @param dto 报废信息
     * @return 报废ID
     */
    Long createScrap(ScrapCreateDTO dto);
    
    /**
     * 审批报废申请
     *
     * @param id     报废ID
     * @param remark 审批备注
     */
    void approveScrap(Long id, String remark);
    
    /**
     * 拒绝报废申请
     *
     * @param id     报废ID
     * @param reason 拒绝原因
     */
    void rejectScrap(Long id, String reason);
    
    /**
     * 处置报废资产
     *
     * @param id            报废ID
     * @param disposalMethod 处置方式（回收/销毁）
     * @param disposalValue  处置价值
     */
    void disposeScrap(Long id, String disposalMethod, BigDecimal disposalValue);
    
    /**
     * 查询报废记录（按资产）
     *
     * @param assetId 资产ID
     * @return 报废记录
     */
    AssetScrap getScrapRecord(Long assetId);
    
    /**
     * 按状态统计报废数量
     *
     * @param status 报废状态
     * @return 数量
     */
    Long countByStatus(ScrapStatus status);
}
