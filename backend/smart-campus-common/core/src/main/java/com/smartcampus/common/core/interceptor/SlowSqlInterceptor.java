package com.smartcampus.common.core.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.common.model.entity.monitor.SlowSqlLog;
import com.smartcampus.common.persistence.service.SlowSqlLogService;
import com.smartcampus.common.util.web.IpUtils;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.common.util.common.TraceIdUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.cache.CacheKey;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.ParameterMapping;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Plugin;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.apache.ibatis.type.TypeHandlerRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.text.DateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;

/**
 * 慢SQL拦截器
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 拦截SQL执行，记录执行时长超过阈值的慢SQL
 */
@Slf4j
@Component
@Intercepts({
        @Signature(type = Executor.class, method = "update", 
                args = {MappedStatement.class, Object.class}),
        @Signature(type = Executor.class, method = "query", 
                args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class}),
        @Signature(type = Executor.class, method = "query", 
                args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class, 
                        CacheKey.class, BoundSql.class})
})
public class SlowSqlInterceptor implements Interceptor {

    private final SlowSqlLogService slowSqlLogService;
    private final ObjectMapper objectMapper;

    public SlowSqlInterceptor(@Lazy SlowSqlLogService slowSqlLogService, ObjectMapper objectMapper) {
        this.slowSqlLogService = slowSqlLogService;
        this.objectMapper = objectMapper;
    }

    /**
     * 慢SQL阈值（毫秒），默认1000ms
     */
    @Value("${slow-sql.threshold:1000}")
    private Integer slowSqlThreshold;

    /**
     * 是否启用慢SQL监控
     */
    @Value("${slow-sql.enabled:true}")
    private Boolean slowSqlEnabled;

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        if (!slowSqlEnabled) {
            return invocation.proceed();
        }

        long startTime = System.currentTimeMillis();
        Object result = null;
        Exception exception = null;

        try {
            // 执行SQL
            result = invocation.proceed();
            return result;
        } catch (Exception e) {
            exception = e;
            throw e;
        } finally {
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;

            // 如果执行时间超过阈值，记录慢SQL
            if (executionTime > slowSqlThreshold) {
                try {
                    recordSlowSql(invocation, executionTime, result, exception);
                } catch (Exception e) {
                    log.error("记录慢SQL失败", e);
                }
            }
        }
    }

    /**
     * 记录慢SQL
     */
    private void recordSlowSql(Invocation invocation, long executionTime,
                                Object result, Exception exception) {
        try {
            MappedStatement mappedStatement = (MappedStatement) invocation.getArgs()[0];
            Object parameter = null;
            if (invocation.getArgs().length > 1) {
                parameter = invocation.getArgs()[1];
            }

            // 获取BoundSql
            BoundSql boundSql = mappedStatement.getBoundSql(parameter);
            Configuration configuration = mappedStatement.getConfiguration();

            // 获取完整SQL（含参数）
            String sql = formatSql(configuration, boundSql);

            // 获取Mapper方法
            String mapperMethod = mappedStatement.getId();

            // 获取TraceId
            String traceId = TraceIdUtil.getTraceId();

            // 获取请求信息
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = attributes != null ? attributes.getRequest() : null;

            // 获取当前用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Long userId = getCurrentUserId(authentication);

            // 获取影响行数
            Integer affectedRows = getAffectedRows(result);

            // 构建慢SQL日志
            SlowSqlLog slowSqlLog = new SlowSqlLog();
            slowSqlLog.setTraceId(traceId);
            slowSqlLog.setSqlText(truncateSql(sql, 5000));
            slowSqlLog.setExecutionTime((int) executionTime);
            slowSqlLog.setThreshold(slowSqlThreshold);
            slowSqlLog.setMapperMethod(mapperMethod);
            slowSqlLog.setAffectedRows(affectedRows);
            slowSqlLog.setUserId(userId);
            slowSqlLog.setCreateTime(LocalDateTime.now());

            // 获取IP地址
            if (request != null) {
                slowSqlLog.setIpAddress(IpUtils.getClientIp(request));
            }

            // 获取参数（JSON格式）
            if (parameter != null) {
                try {
                    String params = objectMapper.writeValueAsString(parameter);
                    slowSqlLog.setParams(truncateSql(params, 2000));
                } catch (Exception e) {
                    log.warn("序列化SQL参数失败", e);
                }
            }

            // 异步保存慢SQL日志
            slowSqlLogService.saveAsync(slowSqlLog);
        } catch (Exception e) {
            log.error("记录慢SQL失败", e);
        }
    }

    /**
     * 格式化SQL（将占位符替换为实际参数）
     */
    private String formatSql(Configuration configuration, BoundSql boundSql) {
        Object parameterObject = boundSql.getParameterObject();
        List<ParameterMapping> parameterMappings = boundSql.getParameterMappings();
        String sql = boundSql.getSql().replaceAll("[\\s]+", " ");

        if (parameterMappings.size() > 0 && parameterObject != null) {
            TypeHandlerRegistry typeHandlerRegistry = configuration.getTypeHandlerRegistry();
            if (typeHandlerRegistry.hasTypeHandler(parameterObject.getClass())) {
                sql = sql.replaceFirst("\\?", Matcher.quoteReplacement(getParameterValue(parameterObject)));
            } else {
                MetaObject metaObject = configuration.newMetaObject(parameterObject);
                for (ParameterMapping parameterMapping : parameterMappings) {
                    String propertyName = parameterMapping.getProperty();
                    if (metaObject.hasGetter(propertyName)) {
                        Object obj = metaObject.getValue(propertyName);
                        sql = sql.replaceFirst("\\?", Matcher.quoteReplacement(getParameterValue(obj)));
                    } else if (boundSql.hasAdditionalParameter(propertyName)) {
                        Object obj = boundSql.getAdditionalParameter(propertyName);
                        sql = sql.replaceFirst("\\?", Matcher.quoteReplacement(getParameterValue(obj)));
                    } else {
                        sql = sql.replaceFirst("\\?", "?");
                    }
                }
            }
        }
        return sql;
    }

    /**
     * 获取参数值的字符串表示
     */
    private String getParameterValue(Object obj) {
        String value;
        if (obj instanceof String) {
            value = "'" + obj.toString() + "'";
        } else if (obj instanceof Date) {
            DateFormat formatter = DateFormat.getDateTimeInstance(DateFormat.DEFAULT, DateFormat.DEFAULT, Locale.CHINA);
            value = "'" + formatter.format((Date) obj) + "'";
        } else {
            if (obj != null) {
                value = obj.toString();
            } else {
                value = "NULL";
            }
        }
        return value;
    }

    /**
     * 获取影响行数
     */
    private Integer getAffectedRows(Object result) {
        if (result == null) {
            return 0;
        }
        if (result instanceof List) {
            return ((List<?>) result).size();
        }
        if (result instanceof Integer) {
            return (Integer) result;
        }
        return 1;
    }

    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId(Authentication authentication) {
        try {
            return SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            log.debug("获取用户ID失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 截断字符串
     */
    private String truncateSql(String str, int maxLength) {
        if (str == null) {
            return null;
        }
        if (str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength) + "...";
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }
}
