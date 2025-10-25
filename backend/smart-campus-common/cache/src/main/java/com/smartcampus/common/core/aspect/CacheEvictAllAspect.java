package com.smartcampus.common.core.aspect;

import com.smartcampus.common.core.annotation.CacheEvictAll;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.core.annotation.Order;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 清除所有缓存切面
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 处理@CacheEvictAll注解，用于清除指定缓存的所有数据
 */
@Slf4j
@Aspect
@Order(1)
@Component
@RequiredArgsConstructor
@ConditionalOnBean(CacheManager.class)
public class CacheEvictAllAspect {

    private final CacheManager cacheManager;
    private final ExpressionParser parser = new SpelExpressionParser();

    /**
     * 环绕通知处理@CacheEvictAll注解
     *
     * @param joinPoint 连接点
     * @param cacheEvictAll 注解
     * @return 方法执行结果
     * @throws Throwable 异常
     */
    @Around("@annotation(cacheEvictAll)")
    public Object handleCacheEvictAll(ProceedingJoinPoint joinPoint, CacheEvictAll cacheEvictAll) throws Throwable {
        // 检查是否满足条件
        if (!shouldEvict(cacheEvictAll.condition(), joinPoint)) {
            return joinPoint.proceed();
        }

        // 是否在方法执行前清除缓存
        if (cacheEvictAll.beforeInvocation()) {
            evictCaches(cacheEvictAll.value());
        }

        Object result = null;
        boolean hasError = false;

        try {
            // 执行目标方法
            result = joinPoint.proceed();
        } catch (Throwable e) {
            hasError = true;
            throw e;
        } finally {
            // 方法执行后清除缓存（如果没有错误且不是beforeInvocation）
            if (!cacheEvictAll.beforeInvocation() && !hasError) {
                evictCaches(cacheEvictAll.value());
            }
        }

        return result;
    }

    /**
     * 清除指定的缓存
     *
     * @param cacheNames 缓存名称数组
     */
    private void evictCaches(String[] cacheNames) {
        for (String cacheName : cacheNames) {
            Cache cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                cache.clear();
                log.info("清除缓存：{}", cacheName);
            } else {
                log.warn("缓存不存在：{}", cacheName);
            }
        }
    }

    /**
     * 判断是否应该清除缓存
     *
     * @param condition 条件表达式
     * @param joinPoint 连接点
     * @return 是否清除
     */
    private boolean shouldEvict(String condition, ProceedingJoinPoint joinPoint) {
        // 如果没有条件，直接返回true
        if (!StringUtils.hasText(condition)) {
            return true;
        }

        try {
            // 创建SpEL上下文
            EvaluationContext context = createEvaluationContext(joinPoint);

            // 解析并计算表达式
            Expression expression = parser.parseExpression(condition);
            Object result = expression.getValue(context);

            // 返回布尔结果
            if (result instanceof Boolean) {
                return (Boolean) result;
            }

            log.warn("条件表达式结果不是布尔值：{}", condition);
            return true;
        } catch (Exception e) {
            log.error("解析条件表达式失败：{}", condition, e);
            // 解析失败时默认清除缓存
            return true;
        }
    }

    /**
     * 创建SpEL评估上下文
     *
     * @param joinPoint 连接点
     * @return 评估上下文
     */
    private EvaluationContext createEvaluationContext(ProceedingJoinPoint joinPoint) {
        StandardEvaluationContext context = new StandardEvaluationContext();

        // 获取方法参数名和值
        String[] parameterNames = getParameterNames(joinPoint);
        Object[] args = joinPoint.getArgs();

        // 将参数添加到上下文
        if (parameterNames != null && args != null) {
            for (int i = 0; i < parameterNames.length && i < args.length; i++) {
                context.setVariable(parameterNames[i], args[i]);
            }
        }

        return context;
    }

    /**
     * 获取方法参数名
     *
     * @param joinPoint 连接点
     * @return 参数名数组
     */
    private String[] getParameterNames(ProceedingJoinPoint joinPoint) {
        // 简化实现，使用默认参数名
        Object[] args = joinPoint.getArgs();
        if (args != null && args.length > 0) {
            String[] names = new String[args.length];
            for (int i = 0; i < args.length; i++) {
                names[i] = "arg" + i;
            }
            return names;
        }
        return new String[0];
    }
}