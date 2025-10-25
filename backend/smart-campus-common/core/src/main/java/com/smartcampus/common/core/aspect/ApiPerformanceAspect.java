package com.smartcampus.common.core.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.common.core.annotation.ApiMonitoring;
import com.smartcampus.common.model.entity.monitor.ApiPerformance;
import com.smartcampus.common.persistence.service.ApiPerformanceService;
import com.smartcampus.common.util.web.IpUtils;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.common.util.common.TraceIdUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 接口性能监控切面
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 自动记录标注了@ApiMonitoring注解的方法的性能数据
 */
@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class ApiPerformanceAspect {

    private final ApiPerformanceService apiPerformanceService;
    private final ObjectMapper objectMapper;

    /**
     * 环绕通知，处理@ApiMonitoring注解
     * 同时也监控所有@RestController中的方法（可选）
     */
    @Around("@annotation(apiMonitoring)")
    public Object monitorAround(ProceedingJoinPoint point, ApiMonitoring apiMonitoring) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 获取方法信息
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();

        // 获取请求信息
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes != null ? attributes.getRequest() : null;
        HttpServletResponse response = attributes != null ? attributes.getResponse() : null;

        // 获取TraceId
        String traceId = TraceIdUtil.getTraceId();

        // 获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = getCurrentUserId(authentication);
        
        // 使用method对象记录API元数据（方法签名）
        String methodFullName = method.getDeclaringClass().getName() + "." + method.getName();
        if (log.isDebugEnabled()) {
            log.debug("API监控开始 - TraceId: {}, Method: {}, User: {}", traceId, methodFullName, userId);
        }

        // 执行方法
        Object result = null;
        Exception exception = null;

        try {
            result = point.proceed();
            return result;
        } catch (Exception e) {
            exception = e;
            throw e;
        } finally {
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;

            // 保存性能数据
            savePerformanceData(point, apiMonitoring, request, response,
                    traceId, userId, startTime, executionTime, result, exception);
        }
    }

    /**
     * 保存性能数据
     */
    @Async("monitoringExecutor")
    private void savePerformanceData(ProceedingJoinPoint point, ApiMonitoring apiMonitoring,
                                     HttpServletRequest request, HttpServletResponse response,
                                     String traceId, Long userId,
                                     long startTime, long executionTime,
                                     Object result, Exception exception) {
        try {
            MethodSignature signature = (MethodSignature) point.getSignature();
            Method method = signature.getMethod();

            ApiPerformance performance = new ApiPerformance();
            performance.setTraceId(traceId);
            performance.setUserId(userId);
            performance.setExecutionTime((int) executionTime);
            performance.setResponseTime((int) executionTime); // 简化处理，实际应区分
            performance.setCreateTime(LocalDateTime.now());

            // 获取API路径
            if (request != null) {
                performance.setApiUri(request.getRequestURI());
                performance.setHttpMethod(request.getMethod());
                performance.setIpAddress(IpUtils.getClientIp(request));
            }

            // 获取Controller方法全路径
            String controllerMethod = method.getDeclaringClass().getName() + "." + method.getName();
            performance.setControllerMethod(controllerMethod);

            // 记录请求参数
            if (apiMonitoring.recordRequest() && request != null) {
                try {
                    String params = objectMapper.writeValueAsString(point.getArgs());
                    performance.setRequestParams(truncate(params, 2000));
                } catch (Exception e) {
                    log.warn("序列化请求参数失败", e);
                }
            }

            // 获取状态码
            if (response != null) {
                performance.setStatusCode(response.getStatus());
            }

            // 判断是否成功
            if (exception != null) {
                performance.setSuccess(false);
                String errorMsg = exception.getMessage();
                performance.setErrorMessage(truncate(errorMsg, 1000));
                if (performance.getStatusCode() == null) {
                    performance.setStatusCode(500);
                }
            } else {
                performance.setSuccess(true);
                if (performance.getStatusCode() == null) {
                    performance.setStatusCode(200);
                }
            }

            // 记录响应数据大小（简化处理）
            if (apiMonitoring.recordResponse() && result != null) {
                try {
                    String resultJson = objectMapper.writeValueAsString(result);
                    performance.setResponseSize(resultJson.getBytes().length);
                } catch (Exception e) {
                    log.warn("序列化响应数据失败", e);
                }
            }

            // 异步或同步保存
            if (apiMonitoring.async()) {
                apiPerformanceService.saveAsync(performance);
            } else {
                apiPerformanceService.save(performance);
            }
        } catch (Exception e) {
            log.error("保存API性能数据失败", e);
        }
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
