package com.smartcampus.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.ai.entity.AiConfigChangeHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * AI配置变更历史Mapper
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Mapper
public interface AiConfigChangeHistoryMapper extends BaseMapper<AiConfigChangeHistory> {

    /**
     * 根据配置键查询变更历史
     *
     * @param configKey 配置键
     * @param limit     查询数量限制
     * @return 历史记录列表
     */
    @Select("SELECT * FROM ai_config_change_history " +
            "WHERE config_key = #{configKey} " +
            "ORDER BY change_time DESC " +
            "LIMIT #{limit}")
    List<AiConfigChangeHistory> selectByConfigKey(@Param("configKey") String configKey,
                                                   @Param("limit") int limit);

    /**
     * 根据配置ID查询变更历史
     *
     * @param configId 配置ID
     * @param limit    查询数量限制
     * @return 历史记录列表
     */
    @Select("SELECT * FROM ai_config_change_history " +
            "WHERE config_id = #{configId} " +
            "ORDER BY change_time DESC " +
            "LIMIT #{limit}")
    List<AiConfigChangeHistory> selectByConfigId(@Param("configId") Long configId,
                                                  @Param("limit") int limit);

    /**
     * 根据用户ID查询变更历史
     *
     * @param userId 用户ID
     * @param limit  查询数量限制
     * @return 历史记录列表
     */
    @Select("SELECT * FROM ai_config_change_history " +
            "WHERE user_id = #{userId} " +
            "ORDER BY change_time DESC " +
            "LIMIT #{limit}")
    List<AiConfigChangeHistory> selectByUserId(@Param("userId") Long userId,
                                                @Param("limit") int limit);

    /**
     * 查询最近的变更记录
     *
     * @param limit 查询数量限制
     * @return 历史记录列表
     */
    @Select("SELECT * FROM ai_config_change_history " +
            "ORDER BY change_time DESC " +
            "LIMIT #{limit}")
    List<AiConfigChangeHistory> selectRecent(@Param("limit") int limit);

    /**
     * 统计指定配置的变更次数
     *
     * @param configKey 配置键
     * @return 变更次数
     */
    @Select("SELECT COUNT(*) FROM ai_config_change_history " +
            "WHERE config_key = #{configKey}")
    int countByConfigKey(@Param("configKey") String configKey);
}
