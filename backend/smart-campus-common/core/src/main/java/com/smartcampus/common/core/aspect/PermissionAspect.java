package com.smartcampus.common.core.aspect;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.util.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 权限校验切面
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 基于@RequirePermission注解的权限校验切面
 */
@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class PermissionAspect {

    /**
     * 权限校验前置通知
     *
     * @param joinPoint 连接点
     * @param requirePermission 权限校验注解
     */
    @Before("@annotation(requirePermission)")
    public void checkPermission(JoinPoint joinPoint, RequirePermission requirePermission) {
        // 1. 获取当前用户权限列表
        Collection<String> userPermissions = getCurrentUserPermissions();

        // 2. 获取需要的权限列表
        String[] requiredPermissions = requirePermission.value();
        if (requiredPermissions.length == 0) {
            // 没有指定权限要求，默认允许访问
            return;
        }

        // 3. 根据逻辑类型进行权限校验
        RequirePermission.LogicType logicType = requirePermission.logic();
        boolean hasPermission = checkPermissions(userPermissions, requiredPermissions, logicType);

        // 4. 校验结果处理
        if (!hasPermission) {
            String errorMessage = generateErrorMessage(requiredPermissions, logicType);
            log.warn("权限校验失败: 用户权限={}, 需要权限={}, 逻辑类型={}, 方法={}",
                    userPermissions, Arrays.toString(requiredPermissions), logicType,
                    getMethodName(joinPoint));
            throw new BusinessException(ErrorCode.FORBIDDEN, errorMessage);
        }

        log.debug("权限校验通过: 用户权限={}, 需要权限={}, 逻辑类型={}, 方法={}",
                userPermissions, Arrays.toString(requiredPermissions), logicType,
                getMethodName(joinPoint));
    }

    /**
     * 获取当前用户权限列表
     *
     * @return 权限标识列表
     */
    private Collection<String> getCurrentUserPermissions() {
        try {
            // 从Spring Security上下文获取用户权限
            Collection<? extends GrantedAuthority> authorities = SecurityUtils.getAuthorities();
            if (authorities == null || authorities.isEmpty()) {
                return List.of();
            }

            // 提取权限标识（过滤掉ROLE_开头的角色权限）
            return authorities.stream()
                    .map(GrantedAuthority::getAuthority)
                    .filter(auth -> !auth.startsWith("ROLE_"))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取用户权限失败", e);
            return List.of();
        }
    }

    /**
     * 检查权限
     *
     * @param userPermissions 用户权限列表
     * @param requiredPermissions 需要的权限列表
     * @param logicType 逻辑类型
     * @return 是否有权限
     */
    private boolean checkPermissions(Collection<String> userPermissions,
                                   String[] requiredPermissions,
                                   RequirePermission.LogicType logicType) {
        if (userPermissions == null || userPermissions.isEmpty()) {
            return false;
        }

        List<String> requiredList = Arrays.asList(requiredPermissions);

        switch (logicType) {
            case AND:
                // 必须拥有所有权限
                return userPermissions.containsAll(requiredList);
            case OR:
                // 拥有任意一个权限即可
                return requiredList.stream().anyMatch(userPermissions::contains);
            default:
                return false;
        }
    }

    /**
     * 生成错误信息
     *
     * @param requiredPermissions 需要的权限列表
     * @param logicType 逻辑类型
     * @return 错误信息
     */
    private String generateErrorMessage(String[] requiredPermissions, RequirePermission.LogicType logicType) {
        String permissionsStr = String.join(", ", requiredPermissions);
        String logicText = logicType == RequirePermission.LogicType.AND ? "所有" : "任意一个";
        return String.format("需要%s权限: %s", logicText, permissionsStr);
    }

    /**
     * 获取方法名称
     *
     * @param joinPoint 连接点
     * @return 方法名称
     */
    private String getMethodName(JoinPoint joinPoint) {
        if (joinPoint.getSignature() instanceof MethodSignature) {
            MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
            return methodSignature.getMethod().getName();
        }
        return joinPoint.getSignature().getName();
    }
}