package com.smartcampus.asset.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.asset.dto.AssetCreateDTO;
import com.smartcampus.asset.dto.AssetImportResultDTO;
import com.smartcampus.asset.dto.AssetQueryDTO;
import com.smartcampus.asset.dto.AssetUpdateDTO;
import com.smartcampus.asset.entity.Asset;
import com.smartcampus.asset.enums.AssetCategory;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 资产服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface AssetService {
    
    /**
     * 创建资产
     *
     * @param createDTO 创建DTO
     * @return 资产ID
     */
    Long createAsset(AssetCreateDTO createDTO);
    
    /**
     * 更新资产
     *
     * @param id        资产ID
     * @param updateDTO 更新DTO
     */
    void updateAsset(Long id, AssetUpdateDTO updateDTO);
    
    /**
     * 删除资产
     *
     * @param id 资产ID
     */
    void deleteAsset(Long id);
    
    /**
     * 根据ID查询资产
     *
     * @param id 资产ID
     * @return 资产信息
     */
    Asset getAssetById(Long id);
    
    /**
     * 分页查询资产列表
     *
     * @param page     分页对象
     * @param queryDTO 查询条件
     * @return 资产分页列表
     */
    IPage<Asset> queryAssets(Page<Asset> page, AssetQueryDTO queryDTO);
    
    /**
     * 按分类统计资产数量
     *
     * @param category 资产分类
     * @return 资产数量
     */
    Long countByCategory(AssetCategory category);
    
    /**
     * 导出资产数据
     *
     * @param queryDTO 查询条件
     * @return 资产列表
     */
    List<Asset> exportAssets(AssetQueryDTO queryDTO);
    
    /**
     * 批量导入资产
     *
     * @param file Excel文件
     * @return 导入结果
     */
    AssetImportResultDTO importAssets(MultipartFile file);
}
