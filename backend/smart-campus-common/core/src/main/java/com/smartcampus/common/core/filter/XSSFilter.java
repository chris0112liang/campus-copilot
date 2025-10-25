package com.smartcampus.common.core.filter;

import com.smartcampus.common.util.web.XSSUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * XSS过滤器
 *
 * <p>拦截所有HTTP请求，对请求参数进行XSS过滤</p>
 *
 * <h3>过滤范围：</h3>
 * <ul>
 *   <li>URL参数（Query String）</li>
 *   <li>Form表单参数</li>
 *   <li>请求头（Header）</li>
 * </ul>
 *
 * <h3>过滤策略：</h3>
 * <ul>
 *   <li>移除危险脚本标签（script、iframe等）</li>
 *   <li>转义HTML特殊字符（<、>、&、"、'）</li>
 *   <li>过滤SQL注入关键字</li>
 * </ul>
 *
 * <h3>使用说明：</h3>
 * <pre>
 * 1. 此过滤器使用@Component注解自动注册
 * 2. @Order(1)确保优先级最高
 * 3. 所有请求都会经过此过滤器
 * </pre>
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Slf4j
@Component
@Order(1)
public class XSSFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("========== XSS过滤器初始化 ==========");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // 将ServletRequest转换为HttpServletRequest
        HttpServletRequest httpRequest = (HttpServletRequest) request;

        // 包装请求，进行XSS过滤
        XSSRequestWrapper wrappedRequest = new XSSRequestWrapper(httpRequest);

        // 继续过滤器链
        chain.doFilter(wrappedRequest, response);
    }

    @Override
    public void destroy() {
        log.info("========== XSS过滤器销毁 ==========");
    }

    /**
     * XSS请求包装器
     *
     * <p>包装原始请求，对所有参数进行XSS过滤</p>
     */
    private static class XSSRequestWrapper extends HttpServletRequestWrapper {

        public XSSRequestWrapper(HttpServletRequest request) {
            super(request);
        }

        /**
         * 过滤单个参数值
         *
         * @param parameter 参数名
         * @return 过滤后的参数值
         */
        @Override
        public String getParameter(String parameter) {
            String value = super.getParameter(parameter);
            return cleanXSS(value);
        }

        /**
         * 过滤多个参数值
         *
         * @param parameter 参数名
         * @return 过滤后的参数值数组
         */
        @Override
        public String[] getParameterValues(String parameter) {
            String[] values = super.getParameterValues(parameter);
            if (values == null) {
                return null;
            }

            String[] cleanValues = new String[values.length];
            for (int i = 0; i < values.length; i++) {
                cleanValues[i] = cleanXSS(values[i]);
            }
            return cleanValues;
        }

        /**
         * 过滤所有参数
         *
         * @return 过滤后的参数Map
         */
        @Override
        public Map<String, String[]> getParameterMap() {
            Map<String, String[]> originalMap = super.getParameterMap();
            Map<String, String[]> cleanMap = new HashMap<>();

            for (Map.Entry<String, String[]> entry : originalMap.entrySet()) {
                String key = entry.getKey();
                String[] values = entry.getValue();

                String[] cleanValues = new String[values.length];
                for (int i = 0; i < values.length; i++) {
                    cleanValues[i] = cleanXSS(values[i]);
                }

                cleanMap.put(key, cleanValues);
            }

            return cleanMap;
        }

        /**
         * 过滤请求头
         *
         * @param name 请求头名称
         * @return 过滤后的请求头值
         */
        @Override
        public String getHeader(String name) {
            String value = super.getHeader(name);
            return cleanXSS(value);
        }

        /**
         * XSS清理
         *
         * @param value 待清理的字符串
         * @return 清理后的字符串
         */
        private String cleanXSS(String value) {
            if (value == null || value.isEmpty()) {
                return value;
            }

            try {
                // 使用XSSUtil进行综合清理
                return XSSUtil.clean(value);
            } catch (Exception e) {
                log.error("XSS过滤失败: value={}", value, e);
                // 过滤失败，返回空字符串（安全第一）
                return "";
            }
        }
    }
}
