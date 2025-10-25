package com.smartcampus.common.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.common.model.entity.monitor.ApiPerformance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 接口性能监控Mapper接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface ApiPerformanceMapper extends BaseMapper<ApiPerformance> {

    /**
     * 根据TraceId查询API性能数据
     *
     * @param traceId 链路追踪ID
     * @return API性能数据列表
     */
    List<ApiPerformance> findByTraceId(@Param("traceId") String traceId);

    /**
     * 根据API URI查询性能数据
     *
     * @param apiUri API路径
     * @return API性能数据列表
     */
    List<ApiPerformance> findByUri(@Param("apiUri") String apiUri);

    /**
     * 查询慢接口
     *
     * @param threshold 阈值(ms)
     * @param limit     查询数量
     * @return 慢接口列表
     */
    List<ApiPerformance> findSlowApis(@Param("threshold") Integer threshold,
                                       @Param("limit") Integer limit);

    /**
     * 查询最近的API性能数据
     *
     * @param limit 查询数量
     * @return API性能数据列表
     */
    List<ApiPerformance> findRecent(@Param("limit") Integer limit);

    /**
     * 根据时间范围查询API性能数据
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return API性能数据列表
     */
    List<ApiPerformance> findByTimeRange(@Param("startTime") LocalDateTime startTime,
                                          @Param("endTime") LocalDateTime endTime);

    /**
     * 获取指定API的平均执行时长
     *
     * @param apiUri API路径
     * @return 平均执行时长(ms)
     */
    Integer getAverageExecutionTime(@Param("apiUri") String apiUri);

    /**
     * 获取指定API的最大执行时长
     *
     * @param apiUri API路径
     * @return 最大执行时长(ms)
     */
    Integer getMaxExecutionTime(@Param("apiUri") String apiUri);

    /**
     * 获取指定API的最小执行时长
     *
     * @param apiUri API路径
     * @return 最小执行时长(ms)
     */
    Integer getMinExecutionTime(@Param("apiUri") String apiUri);

    /**
     * 统计指定API的总调用次数
     *
     * @param apiUri API路径
     * @return 总调用次数
     */
    Long countByUri(@Param("apiUri") String apiUri);

    /**
     * 统计指定API的失败次数
     *
     * @param apiUri API路径
     * @return 失败次数
     */
    Long countFailuresByUri(@Param("apiUri") String apiUri);
}
