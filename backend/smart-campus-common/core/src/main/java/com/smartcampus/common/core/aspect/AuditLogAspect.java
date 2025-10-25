package com.smartcampus.common.core.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.common.core.annotation.AuditLog;
import com.smartcampus.common.persistence.service.AuditLogService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;



import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;




import java.time.LocalDateTime;

/**
 * 审计日志AOP切面
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 自动记录标注了@AuditLog注解的方法的审计日志
 */
@Aspect
@Component
@Slf4j
public class AuditLogAspect extends BaseLoggingAspect {

    private final AuditLogService auditLogService;

    public AuditLogAspect(ObjectMapper objectMapper, AuditLogService auditLogService) {
        super(objectMapper);
        this.auditLogService = auditLogService;
    }

    /**
     * 环绕通知，处理@AuditLog注解
     */
    @Around("@annotation(com.smartcampus.common.core.annotation.AuditLog)")
    public Object auditAround(ProceedingJoinPoint point) throws Throwable {
        ExecutionContext context = createContext(point);
        AuditLog annotation = context.method.getAnnotation(AuditLog.class);
        
        Object oldValue = null;
        try {
            // 如果需要记录旧值，则在执行前获取
            if (annotation.recordOldValue() && point.getArgs().length > 0) {
                oldValue = point.getArgs()[0];
            }

            executeMethod(context);
            return context.result;
        } finally {
            // 保存审计日志（将oldValue存入context.extras）
            saveAuditLog(context, annotation, oldValue);
        }
    }

    /**
     * 保存审计日志（实现基类抽象方法）
     */
    @Override
    protected void saveLog(ExecutionContext context) {
        // 不在这里实现，使用saveAuditLog
    }

    /**
     * 保存审计日志
     */
    @Async("loggingExecutor")
    private void saveAuditLog(ExecutionContext context, AuditLog annotation, Object oldValue) {
        try {
            Long userId = getCurrentUserId();
            String username = getCurrentUsername();
            String traceId = getTraceId();
            long executionTime = context.getExecutionTime();
            
            com.smartcampus.common.model.entity.monitor.AuditLog logEntity =
                    new com.smartcampus.common.model.entity.monitor.AuditLog();

            logEntity.setTraceId(traceId);
            logEntity.setModule(annotation.module());
            logEntity.setOperationType(annotation.operationType());
            logEntity.setOperationDesc(annotation.description());
            logEntity.setEntityType(annotation.entityType());
            logEntity.setOperatorId(userId);
            logEntity.setOperatorName(username);

            // 请求信息
            if (context.request != null) {
                logEntity.setRequestUri(context.request.getRequestURI());
                logEntity.setIpAddress(getClientIp(context.request));
            }

            // 记录旧值
            if (annotation.recordOldValue() && oldValue != null) {
                try {
                    String oldValueJson = toJson(oldValue);
                    logEntity.setOldValue(truncate(oldValueJson, 2000));
                } catch (Exception e) {
                    log.warn("序列化旧值失败", e);
                }
            }

            // 记录新值
            if (annotation.recordNewValue() && context.result != null) {
                try {
                    String newValueJson = toJson(context.result);
                    logEntity.setNewValue(truncate(newValueJson, 2000));
                } catch (Exception e) {
                    log.warn("序列化新值失败", e);
                }
            }

            // 执行状态
            if (context.exception != null) {
                logEntity.setStatus("FAIL");
                String errorMsg = context.exception.getMessage();
                logEntity.setErrorMessage(truncate(errorMsg, 500));
            } else {
                logEntity.setStatus("SUCCESS");
            }

            // 执行时长
            logEntity.setExecutionTime((int) executionTime);
            logEntity.setCreateTime(LocalDateTime.now());

            // 异步或同步保存
            if (annotation.async()) {
                auditLogService.saveAsync(logEntity);
            } else {
                auditLogService.save(logEntity);
            }
        } catch (Exception e) {
            log.error("保存审计日志失败", e);
        }
    }


}
