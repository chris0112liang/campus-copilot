package com.smartcampus.asset.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.asset.entity.AssetDepreciation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 资产折旧Mapper接口
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Mapper
public interface AssetDepreciationMapper extends BaseMapper<AssetDepreciation> {
    
    /**
     * 根据资产ID查询折旧记录
     *
     * @param assetId 资产ID
     * @return 折旧记录列表
     */
    List<AssetDepreciation> selectByAssetId(@Param("assetId") Long assetId);
    
    /**
     * 根据年度查询折旧记录
     *
     * @param year 年度
     * @return 折旧记录列表
     */
    List<AssetDepreciation> selectByYear(@Param("year") Integer year);
}
