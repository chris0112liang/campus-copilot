package com.smartcampus.common.persistence.service.impl;

import com.smartcampus.common.model.entity.monitor.SlowSqlLog;
import com.smartcampus.common.persistence.mapper.SlowSqlLogMapper;
import com.smartcampus.common.persistence.service.SlowSqlLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 慢SQL日志服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 提供慢SQL日志的保存、查询、统计等功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SlowSqlLogServiceImpl implements SlowSqlLogService {

    private final SlowSqlLogMapper slowSqlLogMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(SlowSqlLog slowSqlLog) {
        try {
            // 设置创建时间
            if (slowSqlLog.getCreateTime() == null) {
                slowSqlLog.setCreateTime(LocalDateTime.now());
            }

            // 保存到数据库
            slowSqlLogMapper.insert(slowSqlLog);

            log.warn("检测到慢SQL: traceId={}, executionTime={}ms, threshold={}ms, sql={}",
                    slowSqlLog.getTraceId(),
                    slowSqlLog.getExecutionTime(),
                    slowSqlLog.getThreshold(),
                    truncateSql(slowSqlLog.getSqlText()));
        } catch (Exception e) {
            log.error("保存慢SQL日志失败: {}", slowSqlLog, e);
            throw e;
        }
    }

    @Override
    @Async("slowSqlLogExecutor")
    @Transactional(rollbackFor = Exception.class)
    public void saveAsync(SlowSqlLog slowSqlLog) {
        try {
            save(slowSqlLog);
        } catch (Exception e) {
            log.error("异步保存慢SQL日志失败: {}", slowSqlLog, e);
        }
    }

    @Override
    public List<SlowSqlLog> findByTraceId(String traceId) {
        return slowSqlLogMapper.findByTraceId(traceId);
    }

    @Override
    public List<SlowSqlLog> findByMapperMethod(String mapperMethod) {
        return slowSqlLogMapper.findByMapperMethod(mapperMethod);
    }

    @Override
    public List<SlowSqlLog> findRecent(Integer limit) {
        return slowSqlLogMapper.findRecent(limit);
    }

    @Override
    public Long countByThreshold(Integer threshold) {
        return slowSqlLogMapper.countByThreshold(threshold);
    }

    @Override
    public Integer getAverageExecutionTime() {
        Integer avgTime = slowSqlLogMapper.getAverageExecutionTime();
        return avgTime != null ? avgTime : 0;
    }

    @Override
    public Integer getMaxExecutionTime() {
        Integer maxTime = slowSqlLogMapper.getMaxExecutionTime();
        return maxTime != null ? maxTime : 0;
    }

    /**
     * 截断SQL语句（避免日志过长）
     */
    private String truncateSql(String sql) {
        if (sql == null) {
            return null;
        }
        if (sql.length() <= 200) {
            return sql;
        }
        return sql.substring(0, 200) + "...";
    }
}
