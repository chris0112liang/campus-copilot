package com.smartcampus.common.core.filter;

import com.smartcampus.common.util.common.TraceIdUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * TraceId过滤器
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 为每个HTTP请求生成或传递TraceId，支持链路追踪
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter implements Filter {

    /**
     * TraceId请求头名称
     */
    private static final String TRACE_ID_HEADER = "X-Trace-Id";

    /**
     * MDC中TraceId的key
     */
    private static final String MDC_TRACE_ID_KEY = "traceId";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String traceId = null;

        try {
            // 1. 尝试从请求头获取TraceId（支持链路传递）
            traceId = httpRequest.getHeader(TRACE_ID_HEADER);

            // 2. 如果请求头没有TraceId，则生成新的TraceId
            if (traceId == null || traceId.trim().isEmpty()) {
                traceId = TraceIdUtil.generateTraceId();
            }

            // 3. 设置TraceId到ThreadLocal
            TraceIdUtil.setTraceId(traceId);

            // 4. 设置TraceId到MDC（用于日志输出）
            MDC.put(MDC_TRACE_ID_KEY, traceId);

            // 5. 设置TraceId到响应头（方便客户端获取）
            httpResponse.setHeader(TRACE_ID_HEADER, traceId);

            log.debug("Request TraceId: {} - {} {}", traceId, httpRequest.getMethod(), httpRequest.getRequestURI());

            // 6. 继续执行请求链
            chain.doFilter(request, response);

        } finally {
            // 7. 请求结束后清理ThreadLocal和MDC（防止内存泄漏）
            TraceIdUtil.clear();
            MDC.remove(MDC_TRACE_ID_KEY);

            if (traceId != null) {
                log.debug("Request completed: {}", traceId);
            }
        }
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("TraceIdFilter initialized");
    }

    @Override
    public void destroy() {
        log.info("TraceIdFilter destroyed");
    }
}
