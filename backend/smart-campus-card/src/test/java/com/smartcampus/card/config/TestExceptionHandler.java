package com.smartcampus.card.config;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.ApiResult;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * 测试用全局异常处理器
 *
 * @author BaSui
 * @date 2025-10-14
 * @description 用于单元测试的异常处理器，模拟生产环境的异常处理行为
 */
@RestControllerAdvice
public class TestExceptionHandler {

    /**
     * 处理业务异常
     *
     * @param e 业务异常
     * @return 统一响应
     */
    @ExceptionHandler(BusinessException.class)
    public ApiResult<?> handleBusinessException(BusinessException e) {
        return ApiResult.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理权限不足异常
     *
     * @param e 权限异常
     * @return 统一响应
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ApiResult<?> handleAccessDeniedException(AccessDeniedException e) {
        return ApiResult.error(HttpStatus.FORBIDDEN.value(), e.getMessage());
    }

    /**
     * 处理其他异常
     *
     * @param e 异常
     * @return 统一响应
     */
    @ExceptionHandler(Exception.class)
    public ApiResult<?> handleException(Exception e) {
        return ApiResult.error(500, "系统错误: " + e.getMessage());
    }
}
