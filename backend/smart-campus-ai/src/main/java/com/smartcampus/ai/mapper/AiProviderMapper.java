package com.smartcampus.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.ai.entity.AiProvider;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * AI服务商Mapper接口
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Mapper
public interface AiProviderMapper extends BaseMapper<AiProvider> {

    /**
     * 根据服务商编码查询服务商
     * @param providerCode 服务商编码
     * @return 服务商信息
     */
    @Select("SELECT * FROM ai_provider WHERE provider_code = #{providerCode} AND deleted = 0")
    AiProvider selectByProviderCode(@Param("providerCode") String providerCode);

    /**
     * 查询所有可用的服务商
     * @return 可用服务商列表
     */
    @Select("SELECT * FROM ai_provider WHERE status = 1 AND deleted = 0 ORDER BY sort_order ASC, created_time ASC")
    List<AiProvider> selectAvailableProviders();

    /**
     * 根据状态查询服务商列表
     * @param status 状态
     * @return 服务商列表
     */
    @Select("SELECT * FROM ai_provider WHERE status = #{status} AND deleted = 0 ORDER BY sort_order ASC, created_time ASC")
    List<AiProvider> selectByStatus(@Param("status") Short status);

    /**
     * 检查服务商编码是否存在
     * @param providerCode 服务商编码
     * @param excludeId 排除的ID（用于更新时检查）
     * @return 数量
     */
    @Select("SELECT COUNT(*) FROM ai_provider WHERE provider_code = #{providerCode} AND deleted = 0 " +
            "AND (#{excludeId} IS NULL OR id != #{excludeId})")
    int countByProviderCode(@Param("providerCode") String providerCode, @Param("excludeId") Long excludeId);

    /**
     * 批量更新服务商状态
     * @param ids ID列表
     * @param status 状态
     * @return 影响行数
     */
    @Select("<script>" +
            "UPDATE ai_provider SET status = #{status} WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            " AND deleted = 0" +
            "</script>")
    int batchUpdateStatus(@Param("ids") List<Long> ids, @Param("status") Short status);

    /**
     * 根据能力查询服务商
     * @param capability 能力
     * @return 服务商列表
     */
    @Select("SELECT * FROM ai_provider WHERE status = 1 AND deleted = 0 " +
            "AND capabilities LIKE CONCAT('%', '\"', #{capability}, '\"', '%') " +
            "ORDER BY sort_order ASC, created_time ASC")
    List<AiProvider> selectByCapability(@Param("capability") String capability);
}