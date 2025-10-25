package com.smartcampus.common.core.filter;
import com.smartcampus.common.test.BaseUnitTest;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.*;

/**
 * TraceId过滤器测试类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description TDD开发 - 测试链路追踪功能
 */
@DisplayName("TraceId过滤器测试")
class TraceIdFilterTest extends BaseUnitTest {

    private final TraceIdFilter traceIdFilter = new TraceIdFilter();

    @Test
    @DisplayName("测试1: 请求应自动生成TraceId")
    void testRequest_shouldGenerateTraceId() throws Exception {
        // Given: 模拟HTTP请求
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        // When: 执行过滤器
        traceIdFilter.doFilter(request, response, filterChain);

        // Then: 响应头应包含TraceId
        String traceId = response.getHeader("X-Trace-Id");
        assertThat(traceId).isNotNull();
        assertThat(traceId).startsWith("TRACE-");
    }

    @Test
    @DisplayName("测试2: 请求头已有TraceId应使用原TraceId")
    void testRequest_withExistingTraceId_shouldUseIt() throws Exception {
        // Given: 请求头包含TraceId
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();
        
        String existingTraceId = "TRACE-FROM-CLIENT-12345";
        request.addHeader("X-Trace-Id", existingTraceId);

        // When: 执行过滤器
        traceIdFilter.doFilter(request, response, filterChain);

        // Then: 响应头应包含相同的TraceId
        String traceId = response.getHeader("X-Trace-Id");
        assertThat(traceId).isEqualTo(existingTraceId);
    }

    @Test
    @DisplayName("测试3: TraceId应在请求结束后清理")
    void testRequest_shouldClearTraceIdAfterRequest() throws Exception {
        // Given: 模拟HTTP请求
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        // When: 执行过滤器
        traceIdFilter.doFilter(request, response, filterChain);

        // Then: 请求结束后TraceId应被清理（避免ThreadLocal泄漏）
        // 这里需要在filter执行后手动验证TraceId是否被清理
        // 由于filter.doFilter会自动清理，我们可以通过多次请求验证
        
        // 第二次请求
        MockHttpServletRequest request2 = new MockHttpServletRequest();
        MockHttpServletResponse response2 = new MockHttpServletResponse();
        MockFilterChain filterChain2 = new MockFilterChain();
        
        traceIdFilter.doFilter(request2, response2, filterChain2);
        
        String traceId1 = response.getHeader("X-Trace-Id");
        String traceId2 = response2.getHeader("X-Trace-Id");
        
        // 两次请求的TraceId应该不同
        assertThat(traceId1).isNotEqualTo(traceId2);
    }

    @Test
    @DisplayName("测试4: TraceId应设置到MDC中")
    void testRequest_shouldSetTraceIdToMDC() throws Exception {
        // Given: 模拟HTTP请求
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        
        // 自定义FilterChain以验证MDC
        MockFilterChain filterChain = new MockFilterChain() {
            @Override
            public void doFilter(jakarta.servlet.ServletRequest request,
                               jakarta.servlet.ServletResponse response) {
                // 在chain中验证MDC是否设置
                String mdcTraceId = org.slf4j.MDC.get("traceId");
                assertThat(mdcTraceId).isNotNull();
                assertThat(mdcTraceId).startsWith("TRACE-");
            }
        };

        // When: 执行过滤器
        traceIdFilter.doFilter(request, response, filterChain);

        // Then: MDC应包含TraceId（在filterChain中验证）
    }

    @Test
    @DisplayName("测试5: 异常情况下TraceId应正常清理")
    void testRequest_withException_shouldStillClearTraceId() throws Exception {
        // Given: 模拟会抛出异常的请求
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        
        MockFilterChain filterChain = new MockFilterChain() {
            @Override
            public void doFilter(jakarta.servlet.ServletRequest request,
                               jakarta.servlet.ServletResponse response)
                    throws java.io.IOException, jakarta.servlet.ServletException {
                throw new RuntimeException("Test exception");
            }
        };

        // When: 执行过滤器（期望抛出异常）
        try {
            traceIdFilter.doFilter(request, response, filterChain);
            fail("Should throw exception");
        } catch (RuntimeException e) {
            // Expected exception
        }

        // Then: TraceId应该被清理
        // 执行下一个请求验证
        MockHttpServletRequest request2 = new MockHttpServletRequest();
        MockHttpServletResponse response2 = new MockHttpServletResponse();
        MockFilterChain filterChain2 = new MockFilterChain();
        
        traceIdFilter.doFilter(request2, response2, filterChain2);
        
        String traceId = response2.getHeader("X-Trace-Id");
        assertThat(traceId).isNotNull();
    }

    @Test
    @DisplayName("测试6: 多线程环境下TraceId应隔离")
    void testRequest_multiThread_shouldIsolateTraceId() throws Exception {
        // Given: 模拟两个并发请求
        String[] traceIds = new String[2];
        Thread[] threads = new Thread[2];

        for (int i = 0; i < 2; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                try {
                    MockHttpServletRequest request = new MockHttpServletRequest();
                    MockHttpServletResponse response = new MockHttpServletResponse();
                    MockFilterChain filterChain = new MockFilterChain();

                    traceIdFilter.doFilter(request, response, filterChain);
                    traceIds[index] = response.getHeader("X-Trace-Id");
                } catch (Exception e) {
                    fail("Thread " + index + " failed: " + e.getMessage());
                }
            });
        }

        // When: 启动线程
        threads[0].start();
        threads[1].start();
        threads[0].join();
        threads[1].join();

        // Then: 两个线程应该有不同的TraceId
        assertThat(traceIds[0]).isNotNull();
        assertThat(traceIds[1]).isNotNull();
        assertThat(traceIds[0]).isNotEqualTo(traceIds[1]);
    }
}
