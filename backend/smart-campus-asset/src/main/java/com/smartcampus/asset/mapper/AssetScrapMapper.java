package com.smartcampus.asset.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.asset.entity.AssetScrap;
import com.smartcampus.asset.enums.ScrapStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 资产报废Mapper
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Mapper
public interface AssetScrapMapper extends BaseMapper<AssetScrap> {
    
    /**
     * 按资产ID查询报废记录
     *
     * @param assetId 资产ID
     * @return 报废记录
     */
    @Select("SELECT * FROM asset_scrap WHERE asset_id = #{assetId} LIMIT 1")
    AssetScrap selectByAssetId(Long assetId);
    
    /**
     * 按状态统计报废数量
     *
     * @param status 报废状态
     * @return 数量
     */
    @Select("SELECT COUNT(*) FROM asset_scrap WHERE status = #{status}")
    Long countByStatus(ScrapStatus status);
}
