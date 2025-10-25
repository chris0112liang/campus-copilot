package com.smartcampus.asset.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.asset.dto.AssetQueryDTO;
import com.smartcampus.asset.entity.Asset;
import com.smartcampus.asset.enums.AssetCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 资产Mapper接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface AssetMapper extends BaseMapper<Asset> {
    
    /**
     * 根据资产编码查询资产
     *
     * @param assetCode 资产编码
     * @return 资产信息
     */
    Asset selectByAssetCode(@Param("assetCode") String assetCode);
    
    /**
     * 分页查询资产列表
     *
     * @param page     分页对象
     * @param queryDTO 查询条件
     * @return 资产分页列表
     */
    IPage<Asset> selectByPage(Page<Asset> page, @Param("query") AssetQueryDTO queryDTO);
    
    /**
     * 按分类统计资产数量
     *
     * @param category 资产分类
     * @return 资产数量
     */
    Long countByCategory(@Param("category") AssetCategory category);
    
    /**
     * 按条件查询资产列表（用于导出）
     *
     * @param queryDTO 查询条件
     * @return 资产列表
     */
    List<Asset> selectByQuery(@Param("query") AssetQueryDTO queryDTO);
    
    /**
     * 查询需要折旧的资产列表
     *
     * @return 需要折旧的资产列表
     */
    List<Asset> selectNeedDepreciationAssets();
}
