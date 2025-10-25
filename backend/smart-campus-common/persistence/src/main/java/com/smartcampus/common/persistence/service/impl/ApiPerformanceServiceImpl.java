package com.smartcampus.common.persistence.service.impl;

import com.smartcampus.common.model.entity.monitor.ApiPerformance;
import com.smartcampus.common.persistence.mapper.ApiPerformanceMapper;
import com.smartcampus.common.persistence.service.ApiPerformanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 接口性能监控服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 提供API性能数据的保存、查询、统计等功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApiPerformanceServiceImpl implements ApiPerformanceService {

    private final ApiPerformanceMapper apiPerformanceMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(ApiPerformance apiPerformance) {
        try {
            // 设置创建时间
            if (apiPerformance.getCreateTime() == null) {
                apiPerformance.setCreateTime(LocalDateTime.now());
            }

            // 保存到数据库
            apiPerformanceMapper.insert(apiPerformance);

            // 如果是慢接口或失败接口，记录警告日志
            if (apiPerformance.getExecutionTime() != null && apiPerformance.getExecutionTime() > 3000) {
                log.warn("检测到慢接口: uri={}, executionTime={}ms, traceId={}",
                        apiPerformance.getApiUri(),
                        apiPerformance.getExecutionTime(),
                        apiPerformance.getTraceId());
            }

            if (apiPerformance.getSuccess() != null && !apiPerformance.getSuccess()) {
                log.error("API调用失败: uri={}, statusCode={}, error={}, traceId={}",
                        apiPerformance.getApiUri(),
                        apiPerformance.getStatusCode(),
                        truncate(apiPerformance.getErrorMessage(), 100),
                        apiPerformance.getTraceId());
            }
        } catch (Exception e) {
            log.error("保存API性能数据失败: {}", apiPerformance, e);
            throw e;
        }
    }

    @Override
    @Async("apiPerformanceExecutor")
    @Transactional(rollbackFor = Exception.class)
    public void saveAsync(ApiPerformance apiPerformance) {
        try {
            save(apiPerformance);
        } catch (Exception e) {
            log.error("异步保存API性能数据失败: {}", apiPerformance, e);
        }
    }

    @Override
    public List<ApiPerformance> findByTraceId(String traceId) {
        return apiPerformanceMapper.findByTraceId(traceId);
    }

    @Override
    public List<ApiPerformance> findByUri(String apiUri) {
        return apiPerformanceMapper.findByUri(apiUri);
    }

    @Override
    public List<ApiPerformance> findSlowApis(Integer threshold, Integer limit) {
        return apiPerformanceMapper.findSlowApis(threshold, limit);
    }

    @Override
    public List<ApiPerformance> findRecent(Integer limit) {
        return apiPerformanceMapper.findRecent(limit);
    }

    @Override
    public List<ApiPerformance> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return apiPerformanceMapper.findByTimeRange(startTime, endTime);
    }

    @Override
    public Integer getAverageExecutionTime(String apiUri) {
        Integer avgTime = apiPerformanceMapper.getAverageExecutionTime(apiUri);
        return avgTime != null ? avgTime : 0;
    }

    @Override
    public Integer getMaxExecutionTime(String apiUri) {
        Integer maxTime = apiPerformanceMapper.getMaxExecutionTime(apiUri);
        return maxTime != null ? maxTime : 0;
    }

    @Override
    public Integer getMinExecutionTime(String apiUri) {
        Integer minTime = apiPerformanceMapper.getMinExecutionTime(apiUri);
        return minTime != null ? minTime : 0;
    }

    @Override
    public Double getErrorRate(String apiUri) {
        Long totalCount = apiPerformanceMapper.countByUri(apiUri);
        if (totalCount == null || totalCount == 0) {
            return 0.0;
        }

        Long failureCount = apiPerformanceMapper.countFailuresByUri(apiUri);
        if (failureCount == null) {
            return 0.0;
        }

        return (double) failureCount / totalCount;
    }

    /**
     * 截断字符串
     */
    private String truncate(String str, int maxLength) {
        if (str == null) {
            return null;
        }
        if (str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength) + "...";
    }
}
