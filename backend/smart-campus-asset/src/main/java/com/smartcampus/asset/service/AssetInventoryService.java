package com.smartcampus.asset.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.asset.dto.InventoryCreateDTO;
import com.smartcampus.asset.dto.InventoryDetailDTO;
import com.smartcampus.asset.entity.AssetInventory;

/**
 * 资产盘点服务接口
 *
 * @author BaSui
 * @date 2025-10-18
 */
public interface AssetInventoryService {
    
    /**
     * 创建盘点任务
     *
     * @param createDTO 创建DTO
     * @return 盘点任务ID
     */
    Long createInventory(InventoryCreateDTO createDTO);
    
    /**
     * 添加盘点明细
     *
     * @param inventoryId 盘点任务ID
     * @param detailDTO   明细DTO
     */
    void addInventoryDetail(Long inventoryId, InventoryDetailDTO detailDTO);
    
    /**
     * 处理盘盈盘亏
     *
     * @param inventoryId 盘点任务ID
     */
    void handleDifference(Long inventoryId);
    
    /**
     * 完成盘点
     *
     * @param inventoryId 盘点任务ID
     */
    void completeInventory(Long inventoryId);
    
    /**
     * 查询盘点详情
     *
     * @param inventoryId 盘点任务ID
     * @return 盘点详情
     */
    AssetInventory getInventoryDetail(Long inventoryId);
    
    /**
     * 生成盘点报告
     *
     * @param inventoryId 盘点任务ID
     * @return 报告内容
     */
    String generateInventoryReport(Long inventoryId);
    
    /**
     * 分页查询盘点任务列表
     *
     * @param page 分页参数
     * @return 盘点任务列表
     */
    Page<AssetInventory> listInventories(Page<AssetInventory> page);
}
