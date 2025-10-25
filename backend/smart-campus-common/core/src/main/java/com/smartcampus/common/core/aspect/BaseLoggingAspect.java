package com.smartcampus.common.core.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.common.util.web.IpUtils;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.common.util.common.TraceIdUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

/**
 * 日志切面基类
 * 
 * 抽取LogAspect和AuditLogAspect的公共逻辑
 * 
 * @author BaSui
 * @date 2025-10-19
 */
@Slf4j
@RequiredArgsConstructor
public abstract class BaseLoggingAspect {

    protected final ObjectMapper objectMapper;

    /**
     * 执行上下文（封装公共数据）
     */
    protected static class ExecutionContext {
        public final ProceedingJoinPoint point;
        public final Method method;
        public final HttpServletRequest request;
        public final Authentication authentication;
        public final Long startTime;
        public Object result;
        public Exception exception;

        public ExecutionContext(ProceedingJoinPoint point, Method method, 
                               HttpServletRequest request, Authentication authentication) {
            this.point = point;
            this.method = method;
            this.request = request;
            this.authentication = authentication;
            this.startTime = System.currentTimeMillis();
        }

        public long getExecutionTime() {
            return System.currentTimeMillis() - startTime;
        }
    }

    /**
     * 获取当前HTTP请求
     */
    protected HttpServletRequest getRequest() {
        try {
            ServletRequestAttributes attributes = 
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            return attributes != null ? attributes.getRequest() : null;
        } catch (Exception e) {
            log.debug("获取HttpServletRequest失败", e);
            return null;
        }
    }

    /**
     * 获取当前认证信息
     */
    protected Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * 获取方法签名
     */
    protected Method getMethod(ProceedingJoinPoint point) {
        MethodSignature signature = (MethodSignature) point.getSignature();
        return signature.getMethod();
    }

    /**
     * 获取当前用户ID
     */
    protected Long getCurrentUserId() {
        try {
            return SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            log.debug("获取用户ID失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 获取当前用户名
     */
    protected String getCurrentUsername() {
        try {
            return SecurityUtils.getCurrentUsername();
        } catch (Exception e) {
            log.debug("获取用户名失败: {}", e.getMessage());
            return "unknown";
        }
    }

    /**
     * 获取客户端IP地址
     */
    protected String getClientIp(HttpServletRequest request) {
        return request != null ? IpUtils.getClientIp(request) : null;
    }

    /**
     * 获取TraceId
     */
    protected String getTraceId() {
        return TraceIdUtil.getTraceId();
    }

    /**
     * 创建执行上下文
     */
    protected ExecutionContext createContext(ProceedingJoinPoint point) {
        Method method = getMethod(point);
        HttpServletRequest request = getRequest();
        Authentication authentication = getAuthentication();
        
        return new ExecutionContext(point, method, request, authentication);
    }

    /**
     * 执行方法并捕获结果/异常
     */
    protected void executeMethod(ExecutionContext context) throws Throwable {
        try {
            context.result = context.point.proceed();
        } catch (Exception e) {
            context.exception = e;
            throw e;
        }
    }

    /**
     * 序列化对象为JSON
     */
    protected String toJson(Object obj) {
        if (obj == null) {
            return null;
        }
        
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.warn("序列化对象失败: {}", obj.getClass().getSimpleName(), e);
            return obj.toString();
        }
    }

    /**
     * 截断字符串（防止日志过长）
     */
    protected String truncate(String str, int maxLength) {
        if (str == null) {
            return null;
        }
        if (str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength) + "...";
    }

    /**
     * 异步保存日志（由子类实现具体逻辑）
     */
    protected abstract void saveLog(ExecutionContext context);
}
