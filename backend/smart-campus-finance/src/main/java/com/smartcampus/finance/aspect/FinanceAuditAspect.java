package com.smartcampus.finance.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.finance.service.FinanceAuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

/**
 * 财务审计AOP切面
 * 自动记录所有财务操作的审计日志
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class FinanceAuditAspect {

    private final FinanceAuditLogService auditLogService;
    private final ObjectMapper objectMapper;

    /**
     * 定义切点：所有finance包下的Controller方法
     */
    @Pointcut("execution(* com.smartcampus.finance.controller..*.*(..))")
    public void financeControllerMethods() {}

    /**
     * 定义切点：标注了@FinanceAudit注解的方法
     */
    @Pointcut("@annotation(com.smartcampus.finance.annotation.FinanceAudit)")
    public void financeAuditAnnotation() {}

    /**
     * 后置通知：方法执行成功后记录审计日志
     */
    @AfterReturning(pointcut = "financeAuditAnnotation()", returning = "result")
    public void afterReturning(JoinPoint joinPoint, Object result) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            
            // 获取@FinanceAudit注解
            com.smartcampus.finance.annotation.FinanceAudit auditAnnotation = 
                    method.getAnnotation(com.smartcampus.finance.annotation.FinanceAudit.class);
            
            if (auditAnnotation == null) {
                return;
            }

            // 获取请求参数
            Object[] args = joinPoint.getArgs();
            String afterData = args.length > 0 ? objectMapper.writeValueAsString(args[0]) : null;

            // 获取IP地址
            String ipAddress = getIpAddress();

            // 记录审计日志
            auditLogService.logAudit(
                    auditAnnotation.operationType().getCode(),
                    auditAnnotation.tableName(),
                    null, // businessId 从参数中提取
                    null, // studentId 从参数中提取
                    null, // studentName 从参数中提取
                    auditAnnotation.description(),
                    null, // beforeData 可选
                    afterData,
                    ipAddress
            );

            log.info("财务审计日志记录成功: 操作={}, 方法={}", 
                    auditAnnotation.description(), method.getName());
        } catch (Exception e) {
            log.error("记录审计日志失败", e);
            // 不抛出异常，避免影响业务流程
        }
    }

    /**
     * 获取客户端IP地址
     */
    private String getIpAddress() {
        try {
            ServletRequestAttributes attributes = 
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String ip = request.getHeader("X-Forwarded-For");
                if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getHeader("X-Real-IP");
                }
                if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getRemoteAddr();
                }
                return ip;
            }
        } catch (Exception e) {
            log.warn("获取IP地址失败", e);
        }
        return "unknown";
    }
}
