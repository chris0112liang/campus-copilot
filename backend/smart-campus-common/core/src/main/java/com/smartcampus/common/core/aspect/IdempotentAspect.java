package com.smartcampus.common.core.aspect;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.smartcampus.common.core.annotation.Idempotent;
import com.smartcampus.common.model.entity.base.LoginUser;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.infrastructure.idempotent.IdempotentKeyStore;
import com.smartcampus.common.util.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Arrays;

/**
 * 幂等切面
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class IdempotentAspect {

    private static final ExpressionParser PARSER = new SpelExpressionParser();
    private static final DefaultParameterNameDiscoverer NAME_DISCOVERER = new DefaultParameterNameDiscoverer();
    private static final String HEADER_IDEMPOTENT_KEY = "Idempotency-Key";

    private final IdempotentKeyStore keyStore;

    @Around("@annotation(idempotent)")
    public Object around(ProceedingJoinPoint joinPoint, Idempotent idempotent) throws Throwable {
        String rawKey = resolveKey(joinPoint, idempotent);
        Duration ttl = Duration.ofMillis(idempotent.timeUnit().toMillis(idempotent.timeout()));
        boolean locked = keyStore.tryLock(rawKey, ttl);
        if (!locked) {
            log.warn("幂等校验失败，key={}", rawKey);
            throw new BusinessException(ErrorCode.DUPLICATE_REQUEST, idempotent.message());
        }
        return joinPoint.proceed();
    }

    private String resolveKey(ProceedingJoinPoint joinPoint, Idempotent idempotent) {
        String scene = idempotent.scene();
        String userPart = resolveUserPart();
        String customPart = evaluateCustomKey(joinPoint, idempotent);
        if (StrUtil.isNotBlank(customPart)) {
            return String.join(":", "IDEMPOTENT", scene, userPart, customPart);
        }
        String requestPayload = DigestUtil.sha256Hex(Arrays.deepToString(joinPoint.getArgs()));
        return String.join(":", "IDEMPOTENT", scene, userPart, requestPayload);
    }

    private String resolveUserPart() {
        LoginUser user = SecurityUtils.getCurrentUser();
        if (user != null && user.getUserId() != null) {
            return String.valueOf(user.getUserId());
        }
        HttpServletRequest request = currentRequest();
        if (request != null) {
            String headerKey = request.getHeader(HEADER_IDEMPOTENT_KEY);
            if (StrUtil.isNotBlank(headerKey)) {
                return headerKey;
            }
            String ip = request.getRemoteAddr();
            if (StrUtil.isNotBlank(ip)) {
                return ip;
            }
        }
        return "anonymous";
    }

    private HttpServletRequest currentRequest() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletRequestAttributes) {
            return servletRequestAttributes.getRequest();
        }
        return null;
    }

    private String evaluateCustomKey(ProceedingJoinPoint joinPoint, Idempotent idempotent) {
        if (!StrUtil.isNotBlank(idempotent.key())) {
            return null;
        }
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String[] parameterNames = NAME_DISCOVERER.getParameterNames(method);
        EvaluationContext context = new StandardEvaluationContext();
        if (parameterNames != null) {
            Object[] args = joinPoint.getArgs();
            for (int i = 0; i < parameterNames.length; i++) {
                context.setVariable(parameterNames[i], args[i]);
            }
        }
        Expression expression = PARSER.parseExpression(idempotent.key());
        Object value = expression.getValue(context);
        return value != null ? value.toString() : null;
    }
}
