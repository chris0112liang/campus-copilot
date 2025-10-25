package com.smartcampus.asset.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.asset.dto.InventoryCreateDTO;
import com.smartcampus.asset.dto.InventoryDetailDTO;
import com.smartcampus.asset.entity.Asset;
import com.smartcampus.asset.entity.AssetInventory;
import com.smartcampus.asset.entity.AssetInventoryDetail;
import com.smartcampus.asset.enums.InventoryStatus;
import com.smartcampus.asset.mapper.AssetInventoryDetailMapper;
import com.smartcampus.asset.mapper.AssetInventoryMapper;
import com.smartcampus.asset.mapper.AssetMapper;
import com.smartcampus.asset.service.AssetInventoryService;
import com.smartcampus.common.core.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 资产盘点服务实现
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Service
@RequiredArgsConstructor
public class AssetInventoryServiceImpl implements AssetInventoryService {
    
    private final AssetInventoryMapper inventoryMapper;
    private final AssetInventoryDetailMapper detailMapper;
    private final AssetMapper assetMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createInventory(InventoryCreateDTO createDTO) {
        // 生成盘点编号
        String inventoryNo = generateInventoryNo();
        
        // 创建盘点任务
        AssetInventory inventory = new AssetInventory();
        inventory.setInventoryNo(inventoryNo);
        inventory.setInventoryName(createDTO.getInventoryName());
        inventory.setInventoryDate(createDTO.getInventoryDate());
        inventory.setDepartmentId(createDTO.getDepartmentId());
        inventory.setStatus(InventoryStatus.IN_PROGRESS);
        inventory.setRemark(createDTO.getRemark());
        
        inventoryMapper.insert(inventory);
        return inventory.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addInventoryDetail(Long inventoryId, InventoryDetailDTO detailDTO) {
        // 检查盘点任务是否存在
        AssetInventory inventory = inventoryMapper.selectById(inventoryId);
        if (inventory == null) {
            throw new BusinessException("盘点任务不存在");
        }
        
        // 检查盘点状态
        if (inventory.getStatus() == InventoryStatus.COMPLETED) {
            throw new BusinessException("盘点已完成，不允许修改");
        }
        
        // 添加盘点明细
        AssetInventoryDetail detail = new AssetInventoryDetail();
        detail.setInventoryId(inventoryId);
        detail.setAssetId(detailDTO.getAssetId());
        detail.setExpectedQuantity(detailDTO.getExpectedQuantity());
        detail.setActualQuantity(detailDTO.getActualQuantity());
        detail.setDifference(detailDTO.getActualQuantity() - detailDTO.getExpectedQuantity());
        detail.setRemark(detailDTO.getRemark());
        
        detailMapper.insert(detail);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleDifference(Long inventoryId) {
        // 检查盘点任务是否存在
        AssetInventory inventory = inventoryMapper.selectById(inventoryId);
        if (inventory == null) {
            throw new BusinessException("盘点任务不存在");
        }
        
        // 查询盘点明细
        List<AssetInventoryDetail> details = detailMapper.selectByInventoryId(inventoryId);
        
        // 处理盘盈盘亏（更新资产数量）
        for (AssetInventoryDetail detail : details) {
            if (detail.getDifference() != 0) {
                Asset asset = assetMapper.selectById(detail.getAssetId());
                if (asset != null) {
                    // 更新资产数量
                    asset.setQuantity(detail.getActualQuantity());
                    assetMapper.updateById(asset);
                }
            }
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeInventory(Long inventoryId) {
        // 检查盘点任务是否存在
        AssetInventory inventory = inventoryMapper.selectById(inventoryId);
        if (inventory == null) {
            throw new BusinessException("盘点任务不存在");
        }
        
        // 检查盘点状态
        if (inventory.getStatus() == InventoryStatus.COMPLETED) {
            throw new BusinessException("盘点已完成");
        }
        
        // 更新盘点状态
        inventory.setStatus(InventoryStatus.COMPLETED);
        inventoryMapper.updateById(inventory);
    }
    
    @Override
    public AssetInventory getInventoryDetail(Long inventoryId) {
        // 查询盘点任务
        AssetInventory inventory = inventoryMapper.selectById(inventoryId);
        if (inventory == null) {
            throw new BusinessException("盘点任务不存在");
        }
        
        // 查询盘点明细
        List<AssetInventoryDetail> details = detailMapper.selectByInventoryId(inventoryId);
        inventory.setDetails(details);
        
        return inventory;
    }
    
    @Override
    public String generateInventoryReport(Long inventoryId) {
        // 查询盘点任务
        AssetInventory inventory = inventoryMapper.selectById(inventoryId);
        if (inventory == null) {
            throw new BusinessException("盘点任务不存在");
        }
        
        // 查询盘点明细
        List<AssetInventoryDetail> details = detailMapper.selectByInventoryId(inventoryId);
        
        // 生成盘点报告
        StringBuilder report = new StringBuilder();
        report.append("=== 资产盘点报告 ===\n");
        report.append("盘点编号：").append(inventory.getInventoryNo()).append("\n");
        report.append("盘点名称：").append(inventory.getInventoryName()).append("\n");
        report.append("盘点日期：").append(inventory.getInventoryDate()).append("\n");
        report.append("盘点状态：").append(inventory.getStatus()).append("\n");
        report.append("\n");
        
        // 统计数据
        long totalAssets = details.size();
        long normalAssets = details.stream().filter(d -> d.getDifference() == 0).count();
        long profitAssets = details.stream().filter(d -> d.getDifference() > 0).count();
        long lossAssets = details.stream().filter(d -> d.getDifference() < 0).count();
        
        report.append("=== 盘点统计 ===\n");
        report.append("盘点资产总数：").append(totalAssets).append("\n");
        report.append("账实相符：").append(normalAssets).append("\n");
        report.append("盘盈资产：").append(profitAssets).append("\n");
        report.append("盘亏资产：").append(lossAssets).append("\n");
        
        return report.toString();
    }
    
    @Override
    public Page<AssetInventory> listInventories(Page<AssetInventory> page) {
        return inventoryMapper.selectPage(page, null);
    }
    
    /**
     * 生成盘点编号
     */
    private String generateInventoryNo() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return "INV-" + dateStr + "-" + System.currentTimeMillis() % 10000;
    }
}
