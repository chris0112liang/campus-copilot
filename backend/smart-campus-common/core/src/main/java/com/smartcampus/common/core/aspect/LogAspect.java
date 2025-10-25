package com.smartcampus.common.core.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.common.model.entity.monitor.OperationLog;
import com.smartcampus.common.persistence.service.OperationLogService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.scheduling.annotation.Async;

import org.springframework.stereotype.Component;



/**
 * 操作日志AOP切面
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 自动记录标注了@OperationLog注解的方法的操作日志
 */
@Aspect
@Component
@Slf4j
public class LogAspect extends BaseLoggingAspect {

    private final OperationLogService operationLogService;

    public LogAspect(ObjectMapper objectMapper, OperationLogService operationLogService) {
        super(objectMapper);
        this.operationLogService = operationLogService;
    }

    /**
     * 环绕通知，处理@OperationLog注解
     */
    @Around("@annotation(com.smartcampus.common.core.annotation.OperationLog)")
    public Object logAround(ProceedingJoinPoint point) throws Throwable {
        ExecutionContext context = createContext(point);
        
        try {
            executeMethod(context);
            return context.result;
        } finally {
            // 异步保存日志
            saveLog(context);
        }
    }

    /**
     * 保存操作日志（实现基类抽象方法）
     */
    @Override
    @Async("loggingExecutor")
    protected void saveLog(ExecutionContext context) {
        try {
            com.smartcampus.common.core.annotation.OperationLog annotation = 
                context.method.getAnnotation(com.smartcampus.common.core.annotation.OperationLog.class);
            
            String username = getCurrentUsername();
            long executionTime = context.getExecutionTime();
            
            OperationLog logEntity = new OperationLog();
            logEntity.setModule(annotation.module());
            logEntity.setOperationType(annotation.type());
            logEntity.setDescription(annotation.description());
            logEntity.setOperator(username);

            // 请求信息
            if (context.request != null) {
                logEntity.setRequestMethod(context.request.getMethod());
                logEntity.setRequestUrl(context.request.getRequestURI());
                logEntity.setIp(getClientIp(context.request));
            }

            // 请求参数
            if (annotation.saveRequestData()) {
                try {
                    String params = truncate(toJson(context.point.getArgs()), 2000);
                    logEntity.setRequestParams(params);
                } catch (Exception e) {
                    log.warn("记录请求参数失败", e);
                }
            }

            // 响应结果
            if (annotation.saveResult() && context.result != null) {
                try {
                    String resultStr = truncate(toJson(context.result), 2000);
                    logEntity.setResponseData(resultStr);
                } catch (Exception e) {
                    log.warn("记录响应结果失败", e);
                }
            }

            // 执行状态
            if (context.exception != null) {
                logEntity.setStatus("FAIL");
                String errorMsg = truncate(context.exception.getMessage(), 500);
                logEntity.setErrorMessage(errorMsg);
            } else {
                logEntity.setStatus("SUCCESS");
            }

            // 执行时长
            logEntity.setExecutionTime(executionTime);

            // 异步保存
            operationLogService.saveAsync(logEntity);
        } catch (Exception e) {
            log.error("保存操作日志失败", e);
        }
    }
}
