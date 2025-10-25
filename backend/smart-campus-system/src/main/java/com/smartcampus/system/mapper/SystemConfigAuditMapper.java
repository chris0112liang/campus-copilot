package com.smartcampus.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.system.entity.SystemConfigAudit;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 配置审计Mapper
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface SystemConfigAuditMapper extends BaseMapper<SystemConfigAudit> {

    /**
     * 查询配置的审计记录（按时间降序）
     *
     * @param configId 配置ID
     * @return 审计记录列表
     */
    @Select("SELECT * FROM sys_config_audit WHERE config_id = #{configId} " +
            "ORDER BY operate_time DESC")
    List<SystemConfigAudit> selectByConfigId(@Param("configId") Long configId);

    /**
     * 查询操作人的审计记录（按时间降序）
     *
     * @param operatorId 操作人ID
     * @return 审计记录列表
     */
    @Select("SELECT * FROM sys_config_audit WHERE operator_id = #{operatorId} " +
            "ORDER BY operate_time DESC")
    List<SystemConfigAudit> selectByOperator(@Param("operatorId") Long operatorId);

    /**
     * 查询时间范围内的审计记录
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 审计记录列表
     */
    @Select("SELECT * FROM sys_config_audit " +
            "WHERE operate_time >= #{startTime} AND operate_time <= #{endTime} " +
            "ORDER BY operate_time DESC")
    List<SystemConfigAudit> selectByTimeRange(@Param("startTime") LocalDateTime startTime,
                                               @Param("endTime") LocalDateTime endTime);
}
