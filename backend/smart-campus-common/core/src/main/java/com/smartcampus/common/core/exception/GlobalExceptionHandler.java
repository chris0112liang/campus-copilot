package com.smartcampus.common.core.exception;

import com.smartcampus.common.model.dto.response.ApiResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 统一处理所有异常，包括业务异常、参数校验异常、系统异常等，返回统一的错误响应格式
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 处理业务异常
     *
     * @param e 业务异常对象
     * @return 统一错误响应
     */
    @ExceptionHandler(BusinessException.class)
    public ApiResult<?> handleBusinessException(BusinessException e, HttpServletResponse response) {
        log.warn("业务异常: code={}, message={}", e.getCode(), e.getMessage());
        // 根据错误码设置HTTP状态码
        setResponseStatus(response, e.getCode());
        return ApiResult.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理参数校验异常
     *
     * @param e 参数校验异常对象
     * @return 统一错误响应，包含所有校验失败的字段信息
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResult<?> handleValidationException(MethodArgumentNotValidException e, HttpServletResponse response) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.warn("参数校验失败: {}", message);
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        return ApiResult.error(400, "参数校验失败: " + message);
    }

    /**
     * 处理非法参数异常
     *
     * @param e 非法参数异常对象
     * @return 统一错误响应
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ApiResult<?> handleIllegalArgumentException(IllegalArgumentException e, HttpServletResponse response) {
        log.warn("非法参数: {}", e.getMessage());
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        return ApiResult.error(400, e.getMessage());
    }

    /**
     * 处理空指针异常
     *
     * @param e 空指针异常对象
     * @return 统一错误响应
     */
    @ExceptionHandler(NullPointerException.class)
    public ApiResult<?> handleNullPointerException(NullPointerException e, HttpServletResponse response) {
        log.error("空指针异常", e);
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        return ApiResult.error(500, "系统内部错误");
    }

    /**
     * 处理系统异常（兜底）
     *
     * @param e 异常对象
     * @return 统一错误响应
     */
    @ExceptionHandler(Exception.class)
    public ApiResult<?> handleException(Exception e, HttpServletResponse response) {
        log.error("系统异常", e);
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        return ApiResult.error(500, "系统错误，请联系管理员");
    }

    /**
     * 根据业务错误码设置HTTP响应状态码
     *
     * @param response HTTP响应对象
     * @param code     业务错误码
     */
    private void setResponseStatus(HttpServletResponse response, int code) {
        if (code == ErrorCode.UNAUTHORIZED.getCode()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        } else if (code == ErrorCode.FORBIDDEN.getCode()) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        } else if (code == ErrorCode.NOT_FOUND.getCode()) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        } else if (code == ErrorCode.RATE_LIMIT_EXCEEDED.getCode()) {
            response.setStatus(429); // SC_TOO_MANY_REQUESTS
        } else if (code >= 400 && code < 500) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        } else {
            // 其他业务异常，如果需要可以映射到不同的HTTP状态码
            // 默认为 Bad Request
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }
    }
}
