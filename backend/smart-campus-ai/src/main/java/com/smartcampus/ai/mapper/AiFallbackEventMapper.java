package com.smartcampus.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.ai.entity.AiFallbackEvent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * AI降级事件Mapper
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Mapper
public interface AiFallbackEventMapper extends BaseMapper<AiFallbackEvent> {

    /**
     * 根据模型ID查询降级事件
     *
     * @param modelId 模型ID
     * @param limit   查询数量限制
     * @return 降级事件列表
     */
    @Select("SELECT * FROM ai_fallback_event " +
            "WHERE original_model = #{modelId} OR fallback_model = #{modelId} " +
            "ORDER BY create_time DESC " +
            "LIMIT #{limit}")
    List<AiFallbackEvent> selectByModelId(@Param("modelId") String modelId,
                                           @Param("limit") int limit);

    /**
     * 根据用户ID查询降级事件
     *
     * @param userId 用户ID
     * @param limit  查询数量限制
     * @return 降级事件列表
     */
    @Select("SELECT * FROM ai_fallback_event " +
            "WHERE user_id = #{userId} " +
            "ORDER BY create_time DESC " +
            "LIMIT #{limit}")
    List<AiFallbackEvent> selectByUserId(@Param("userId") Long userId,
                                          @Param("limit") int limit);

    /**
     * 查询最近的降级事件
     *
     * @param limit 查询数量限制
     * @return 降级事件列表
     */
    @Select("SELECT * FROM ai_fallback_event " +
            "ORDER BY create_time DESC " +
            "LIMIT #{limit}")
    List<AiFallbackEvent> selectRecent(@Param("limit") int limit);

    /**
     * 统计指定模型的降级次数
     *
     * @param modelId 模型ID
     * @return 降级次数
     */
    @Select("SELECT COUNT(*) FROM ai_fallback_event " +
            "WHERE original_model = #{modelId}")
    int countByOriginalModel(@Param("modelId") String modelId);

    /**
     * 统计指定模型作为备用模型被使用的次数
     *
     * @param modelId 模型ID
     * @return 使用次数
     */
    @Select("SELECT COUNT(*) FROM ai_fallback_event " +
            "WHERE fallback_model = #{modelId} AND success = 1")
    int countByFallbackModel(@Param("modelId") String modelId);

    /**
     * 根据错误类型统计降级事件
     *
     * @param errorType 错误类型
     * @return 降级事件数量
     */
    @Select("SELECT COUNT(*) FROM ai_fallback_event " +
            "WHERE error_type = #{errorType}")
    int countByErrorType(@Param("errorType") String errorType);

    /**
     * 查询指定时间范围内的降级事件
     *
     * @param startTime 开始时间（时间戳）
     * @param endTime   结束时间（时间戳）
     * @return 降级事件列表
     */
    @Select("SELECT * FROM ai_fallback_event " +
            "WHERE timestamp BETWEEN #{startTime} AND #{endTime} " +
            "ORDER BY timestamp DESC")
    List<AiFallbackEvent> selectByTimeRange(@Param("startTime") Long startTime,
                                             @Param("endTime") Long endTime);
}
