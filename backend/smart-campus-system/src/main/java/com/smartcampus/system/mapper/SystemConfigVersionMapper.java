package com.smartcampus.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.system.entity.SystemConfigVersion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 配置版本Mapper
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface SystemConfigVersionMapper extends BaseMapper<SystemConfigVersion> {

    /**
     * 查询配置的所有历史版本（按版本号降序）
     *
     * @param configId 配置ID
     * @return 版本列表
     */
    @Select("SELECT * FROM sys_config_version WHERE config_id = #{configId} " +
            "ORDER BY version_number DESC")
    List<SystemConfigVersion> selectByConfigId(@Param("configId") Long configId);

    /**
     * 根据配置ID和版本号查询版本
     *
     * @param configId      配置ID
     * @param versionNumber 版本号
     * @return 版本对象
     */
    @Select("SELECT * FROM sys_config_version WHERE config_id = #{configId} " +
            "AND version_number = #{versionNumber} LIMIT 1")
    SystemConfigVersion selectByConfigIdAndVersion(@Param("configId") Long configId,
                                                    @Param("versionNumber") Integer versionNumber);
}
