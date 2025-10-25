package com.smartcampus.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.ai.entity.AiModel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * AI模型Mapper接口
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Mapper
public interface AiModelMapper extends BaseMapper<AiModel> {

    /**
     * 根据服务商ID查询模型列表
     * @param providerId 服务商ID
     * @return 模型列表
     */
    @Select("SELECT * FROM ai_model WHERE provider_id = #{providerId} AND deleted = 0 " +
            "ORDER BY fallback_priority ASC, created_time ASC")
    List<AiModel> selectByProviderId(@Param("providerId") Long providerId);

    /**
     * 根据模型ID查询模型
     * @param modelId 模型ID
     * @return 模型信息
     */
    @Select("SELECT * FROM ai_model WHERE model_id = #{modelId} AND deleted = 0")
    AiModel selectByModelId(@Param("modelId") String modelId);

    /**
     * 查询所有可用的模型
     * @return 可用模型列表
     */
    @Select("SELECT * FROM ai_model WHERE status = 1 AND deleted = 0 " +
            "ORDER BY fallback_priority ASC, created_time ASC")
    List<AiModel> selectAvailableModels();

    /**
     * 根据服务商编码查询模型列表
     * @param providerCode 服务商编码
     * @return 模型列表
     */
    @Select("SELECT m.* FROM ai_model m " +
            "INNER JOIN ai_provider p ON m.provider_id = p.id " +
            "WHERE p.provider_code = #{providerCode} AND m.status = 1 AND m.deleted = 0 AND p.deleted = 0 " +
            "ORDER BY m.fallback_priority ASC, m.created_time ASC")
    List<AiModel> selectByProviderCode(@Param("providerCode") String providerCode);

    /**
     * 根据能力查询模型列表
     * @param capability 能力
     * @return 模型列表
     */
    @Select("SELECT * FROM ai_model WHERE status = 1 AND deleted = 0 " +
            "AND capabilities LIKE CONCAT('%', '\"', #{capability}, '\"', '%') " +
            "ORDER BY fallback_priority ASC, created_time ASC")
    List<AiModel> selectByCapability(@Param("capability") String capability);

    /**
     * 根据使用场景查询模型列表
     * @param useCase 使用场景
     * @return 模型列表
     */
    @Select("SELECT * FROM ai_model WHERE status = 1 AND deleted = 0 " +
            "AND use_cases LIKE CONCAT('%', '\"', #{useCase}, '\"', '%') " +
            "ORDER BY fallback_priority ASC, created_time ASC")
    List<AiModel> selectByUseCase(@Param("useCase") String useCase);

    /**
     * 查询支持流式输出的模型
     * @return 模型列表
     */
    @Select("SELECT * FROM ai_model WHERE status = 1 AND deleted = 0 AND supports_streaming = 1 " +
            "ORDER BY fallback_priority ASC, created_time ASC")
    List<AiModel> selectStreamingModels();

    /**
     * 查询支持图像输入的模型
     * @return 模型列表
     */
    @Select("SELECT * FROM ai_model WHERE status = 1 AND deleted = 0 AND supports_vision = 1 " +
            "ORDER BY fallback_priority ASC, created_time ASC")
    List<AiModel> selectVisionModels();

    /**
     * 查询支持函数调用的模型
     * @return 模型列表
     */
    @Select("SELECT * FROM ai_model WHERE status = 1 AND deleted = 0 AND supports_function_call = 1 " +
            "ORDER BY fallback_priority ASC, created_time ASC")
    List<AiModel> selectFunctionCallModels();

    /**
     * 根据降级优先级查询模型列表
     * @param maxPriority 最大优先级（包含）
     * @return 模型列表
     */
    @Select("SELECT * FROM ai_model WHERE status = 1 AND deleted = 0 " +
            "AND fallback_priority <= #{maxPriority} " +
            "ORDER BY fallback_priority ASC, created_time ASC")
    List<AiModel> selectByFallbackPriority(@Param("maxPriority") Integer maxPriority);

    /**
     * 检查模型ID是否存在
     * @param modelId 模型ID
     * @param excludeId 排除的ID（用于更新时检查）
     * @return 数量
     */
    @Select("SELECT COUNT(*) FROM ai_model WHERE model_id = #{modelId} AND deleted = 0 " +
            "AND (#{excludeId} IS NULL OR id != #{excludeId})")
    int countByModelId(@Param("modelId") String modelId, @Param("excludeId") Long excludeId);

    /**
     * 批量更新模型状态
     * @param ids ID列表
     * @param status 状态
     * @return 影响行数
     */
    @Select("<script>" +
            "UPDATE ai_model SET status = #{status} WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            " AND deleted = 0" +
            "</script>")
    int batchUpdateStatus(@Param("ids") List<Long> ids, @Param("status") Short status);

    /**
     * 批量删除服务商的模型
     * @param providerId 服务商ID
     * @return 影响行数
     */
    @Select("UPDATE ai_model SET deleted = 1 WHERE provider_id = #{providerId} AND deleted = 0")
    int deleteByProviderId(@Param("providerId") Long providerId);

    /**
     * 查询默认模型
     * @return 默认模型
     */
    @Select("SELECT * FROM ai_model WHERE is_default = 1 AND status = 1 AND deleted = 0 " +
            "ORDER BY fallback_priority ASC, created_time ASC LIMIT 1")
    AiModel selectDefaultModel();

    /**
     * 设置默认模型（取消其他默认，设置新的默认）
     * @param providerId 服务商ID
     * @param modelId 模型ID
     * @return 影响行数
     */
    @Select("UPDATE ai_model SET is_default = CASE " +
            "WHEN provider_id = #{providerId} AND model_id = #{modelId} THEN 1 " +
            "ELSE 0 END " +
            "WHERE provider_id = #{providerId} AND deleted = 0")
    int setDefaultModel(@Param("providerId") Long providerId, @Param("modelId") String modelId);
}