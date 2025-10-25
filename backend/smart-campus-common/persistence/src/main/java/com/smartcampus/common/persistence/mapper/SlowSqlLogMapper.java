package com.smartcampus.common.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.common.model.entity.monitor.SlowSqlLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 慢SQL日志Mapper接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface SlowSqlLogMapper extends BaseMapper<SlowSqlLog> {

    /**
     * 根据TraceId查询慢SQL日志
     *
     * @param traceId 链路追踪ID
     * @return 慢SQL日志列表
     */
    List<SlowSqlLog> findByTraceId(@Param("traceId") String traceId);

    /**
     * 根据Mapper方法查询慢SQL日志
     *
     * @param mapperMethod Mapper方法全路径
     * @return 慢SQL日志列表
     */
    List<SlowSqlLog> findByMapperMethod(@Param("mapperMethod") String mapperMethod);

    /**
     * 查询最近的慢SQL日志
     *
     * @param limit 查询数量
     * @return 慢SQL日志列表
     */
    List<SlowSqlLog> findRecent(@Param("limit") Integer limit);

    /**
     * 统计超过指定阈值的慢SQL数量
     *
     * @param threshold 阈值(ms)
     * @return 慢SQL数量
     */
    Long countByThreshold(@Param("threshold") Integer threshold);

    /**
     * 获取平均执行时长
     *
     * @return 平均执行时长(ms)
     */
    Integer getAverageExecutionTime();

    /**
     * 获取最大执行时长
     *
     * @return 最大执行时长(ms)
     */
    Integer getMaxExecutionTime();
}
