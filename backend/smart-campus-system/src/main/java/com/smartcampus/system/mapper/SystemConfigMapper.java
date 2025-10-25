package com.smartcampus.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.system.entity.SystemConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 系统配置Mapper
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface SystemConfigMapper extends BaseMapper<SystemConfig> {

    /**
     * 根据配置键和环境查询配置
     *
     * @param configKey   配置键
     * @param environment 环境
     * @return 配置对象
     */
    @Select("SELECT * FROM sys_config WHERE config_key = #{configKey} " +
            "AND environment = #{environment} AND status = 1 LIMIT 1")
    SystemConfig selectByKeyAndEnv(@Param("configKey") String configKey,
                                    @Param("environment") String environment);

    /**
     * 使用乐观锁更新配置值。
     *
     * <p>当版本不匹配时返回0，调用方应当进行重试。</p>
     *
     * @param configId        配置ID
     * @param newValue        新的配置值（可能已加密）
     * @param updatedBy       更新人ID
     * @param expectedVersion 期望的版本号
     * @return 影响行数，0 表示版本冲突
     */
    @Update("UPDATE sys_config SET config_value = #{newValue}, version = version + 1, " +
            "updated_by = #{updatedBy}, update_time = CURRENT_TIMESTAMP " +
            "WHERE config_id = #{configId} AND version = #{expectedVersion}")
    int updateValueWithOptimisticLock(@Param("configId") Long configId,
                                      @Param("newValue") String newValue,
                                      @Param("updatedBy") Long updatedBy,
                                      @Param("expectedVersion") Integer expectedVersion);

    /**
     * 查询所有启用状态的系统配置
     *
     * <p>PostgreSQL 中 status 列为 TEXT 类型，因此在比较时统一转换为字符串。</p>
     *
     * @return 配置列表
     */
    @Select("SELECT config_id, config_key, config_value, config_desc, environment, is_encrypted, is_hot_reload, " +
            "config_type, version, status, created_by, create_time, updated_by, update_time " +
            "FROM sys_config WHERE deleted = 0 AND (status = '1' OR UPPER(status) = 'ACTIVE')")
    List<SystemConfig> selectAllEnabled();
}
