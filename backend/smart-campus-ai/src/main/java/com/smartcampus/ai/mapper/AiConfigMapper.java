package com.smartcampus.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.ai.entity.AiConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * AI配置Mapper接口
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Mapper
public interface AiConfigMapper extends BaseMapper<AiConfig> {

    /**
     * 根据配置键查询配置
     * @param configKey 配置键
     * @return 配置信息
     */
    @Select("SELECT * FROM ai_config WHERE config_key = #{configKey} AND deleted = 0")
    AiConfig selectByConfigKey(@Param("configKey") String configKey);

    /**
     * 根据配置分组查询配置列表
     * @param configGroup 配置分组
     * @return 配置列表
     */
    @Select("SELECT * FROM ai_config WHERE config_group = #{configGroup} AND deleted = 0 " +
            "ORDER BY config_key ASC")
    List<AiConfig> selectByConfigGroup(@Param("configGroup") String configGroup);

    /**
     * 根据环境查询配置列表
     * @param environment 环境标识
     * @return 配置列表
     */
    @Select("SELECT * FROM ai_config WHERE (environment = #{environment} OR environment = 'all') AND deleted = 0 " +
            "ORDER BY config_group ASC, config_key ASC")
    List<AiConfig> selectByEnvironment(@Param("environment") String environment);

    /**
     * 查询敏感配置列表
     * @return 敏感配置列表
     */
    @Select("SELECT * FROM ai_config WHERE is_sensitive = 1 AND deleted = 0 " +
            "ORDER BY config_group ASC, config_key ASC")
    List<AiConfig> selectSensitiveConfigs();

    /**
     * 查询加密配置列表
     * @return 加密配置列表
     */
    @Select("SELECT * FROM ai_config WHERE is_encrypted = 1 AND deleted = 0 " +
            "ORDER BY config_group ASC, config_key ASC")
    List<AiConfig> selectEncryptedConfigs();

    /**
     * 查询只读配置列表
     * @return 只读配置列表
     */
    @Select("SELECT * FROM ai_config WHERE is_readonly = 1 AND deleted = 0 " +
            "ORDER BY config_group ASC, config_key ASC")
    List<AiConfig> selectReadonlyConfigs();

    /**
     * 查询需要重启的配置列表
     * @return 需要重启的配置列表
     */
    @Select("SELECT * FROM ai_config WHERE requires_restart = 1 AND deleted = 0 " +
            "ORDER BY config_group ASC, config_key ASC")
    List<AiConfig> selectRestartRequiredConfigs();

    /**
     * 根据配置类型查询配置列表
     * @param configType 配置类型
     * @return 配置列表
     */
    @Select("SELECT * FROM ai_config WHERE config_type = #{configType} AND deleted = 0 " +
            "ORDER BY config_group ASC, config_key ASC")
    List<AiConfig> selectByConfigType(@Param("configType") String configType);

    /**
     * 检查配置键是否存在
     * @param configKey 配置键
     * @param excludeId 排除的ID（用于更新时检查）
     * @return 数量（使用 Integer 避免 null 值异常）
     */
    @Select("SELECT COALESCE(COUNT(*), 0) FROM ai_config WHERE config_key = #{configKey} AND deleted = 0 " +
            "AND (#{excludeId} IS NULL OR id != #{excludeId})")
    Integer countByConfigKey(@Param("configKey") String configKey, @Param("excludeId") Long excludeId);

    /**
     * 批量更新配置状态
     * @param ids ID列表
     * @param status 状态
     * @return 影响行数
     */
    @Update("<script>" +
            "UPDATE ai_config SET status = #{status} WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            " AND deleted = 0" +
            "</script>")
    int batchUpdateStatus(@Param("ids") List<Long> ids, @Param("status") Short status);

    /**
     * 更新配置版本号
     * @param id 配置ID
     * @param version 新版本号
     * @return 影响行数
     */
    @Update("UPDATE ai_config SET version = #{version}, updated_time = NOW() WHERE id = #{id} AND deleted = 0")
    int updateVersion(@Param("id") Long id, @Param("version") Integer version);

    /**
     * 批量更新配置值
     * @param configs 配置键值对
     * @return 影响行数
     */
    @Update("<script>" +
            "UPDATE ai_config SET config_value = #{configs[${key}]}, version = version + 1, updated_time = NOW() " +
            "WHERE config_key = #{key} AND deleted = 0 AND is_readonly = 0" +
            "</script>")
    int batchUpdateValues(@Param("configs") java.util.Map<String, String> configs);

    /**
     * 查询所有配置分组
     * @return 配置分组列表
     */
    @Select("SELECT DISTINCT config_group FROM ai_config WHERE deleted = 0 AND config_group IS NOT NULL " +
            "ORDER BY config_group ASC")
    List<String> selectConfigGroups();

    /**
     * 查询最近修改的配置列表
     * @param limit 限制数量
     * @return 配置列表
     */
    @Select("SELECT * FROM ai_config WHERE deleted = 0 " +
            "ORDER BY updated_time DESC LIMIT #{limit}")
    List<AiConfig> selectRecentlyUpdated(@Param("limit") Integer limit);

    /**
     * 根据配置键模糊查询
     * @param keyword 关键词
     * @return 配置列表
     */
    @Select("SELECT * FROM ai_config WHERE deleted = 0 " +
            "AND (config_key LIKE CONCAT('%', #{keyword}, '%') OR description LIKE CONCAT('%', #{keyword}, '%')) " +
            "ORDER BY config_group ASC, config_key ASC")
    List<AiConfig> selectByKeyword(@Param("keyword") String keyword);

    /**
     * 清空指定分组的配置
     * @param configGroup 配置分组
     * @return 影响行数
     */
    @Update("UPDATE ai_config SET deleted = 1 WHERE config_group = #{configGroup} AND deleted = 0")
    int clearConfigGroup(@Param("configGroup") String configGroup);
}