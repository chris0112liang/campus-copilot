package com.smartcampus.common.persistence.service;

import com.smartcampus.common.model.entity.monitor.ApiPerformance;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 接口性能监控服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface ApiPerformanceService {

    /**
     * 保存API性能数据
     *
     * @param apiPerformance API性能数据
     */
    void save(ApiPerformance apiPerformance);

    /**
     * 异步保存API性能数据
     *
     * @param apiPerformance API性能数据
     */
    void saveAsync(ApiPerformance apiPerformance);

    /**
     * 根据TraceId查询API性能数据
     *
     * @param traceId 链路追踪ID
     * @return API性能数据列表
     */
    List<ApiPerformance> findByTraceId(String traceId);

    /**
     * 根据API URI查询性能数据
     *
     * @param apiUri API路径
     * @return API性能数据列表
     */
    List<ApiPerformance> findByUri(String apiUri);

    /**
     * 查询慢接口
     *
     * @param threshold 阈值(ms)
     * @param limit     查询数量
     * @return 慢接口列表
     */
    List<ApiPerformance> findSlowApis(Integer threshold, Integer limit);

    /**
     * 查询最近的API性能数据
     *
     * @param limit 查询数量
     * @return API性能数据列表
     */
    List<ApiPerformance> findRecent(Integer limit);

    /**
     * 根据时间范围查询API性能数据
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return API性能数据列表
     */
    List<ApiPerformance> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取指定API的平均执行时长
     *
     * @param apiUri API路径
     * @return 平均执行时长(ms)
     */
    Integer getAverageExecutionTime(String apiUri);

    /**
     * 获取指定API的最大执行时长
     *
     * @param apiUri API路径
     * @return 最大执行时长(ms)
     */
    Integer getMaxExecutionTime(String apiUri);

    /**
     * 获取指定API的最小执行时长
     *
     * @param apiUri API路径
     * @return 最小执行时长(ms)
     */
    Integer getMinExecutionTime(String apiUri);

    /**
     * 获取指定API的错误率
     *
     * @param apiUri API路径
     * @return 错误率（0-1之间）
     */
    Double getErrorRate(String apiUri);
}
