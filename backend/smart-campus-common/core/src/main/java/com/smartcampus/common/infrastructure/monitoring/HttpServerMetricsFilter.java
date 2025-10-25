package com.smartcampus.common.infrastructure.monitoring;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import io.micrometer.core.instrument.Timer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerMapping;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

/**
 * HTTP监控过滤器
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
@ConditionalOnBean(MeterRegistry.class)
@RequiredArgsConstructor
public class HttpServerMetricsFilter extends OncePerRequestFilter {

    private static final String METRIC_NAME = "smartcampus.http.server.requests";
    private static final String ERROR_METRIC = "smartcampus.http.server.errors";
    private static final String TRACE_ID = "traceId";

    private final MeterRegistry meterRegistry;
    private final ConcurrentHashMap<String, Timer> timers = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        String traceId = MDC.get(TRACE_ID);
        boolean success = false;
        Throwable throwable = null;
        try {
            filterChain.doFilter(request, response);
            success = response.getStatus() < 500;
        } catch (Throwable ex) {
            throwable = ex;
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            throw ex;
        } finally {
            stopWatch.stop();
            long duration = stopWatch.getTotalTimeNanos();
            String method = request.getMethod();
            String uri = resolvePath(request);
            String status = String.valueOf(response.getStatus());

            Tags tags = Tags.of(
                "method", method,
                "uri", uri,
                "status", status,
                "outcome", outcome(status),
                "trace", traceId == null ? "N/A" : traceId
            );

            Timer timer = timers.computeIfAbsent(tags.toString(), key -> Timer
                .builder(METRIC_NAME)
                .publishPercentileHistogram()
                .publishPercentiles(0.5, 0.75, 0.95, 0.99)
                .maximumExpectedValue(Duration.ofSeconds(10))
                .minimumExpectedValue(Duration.ofMillis(5))
                .tags(tags)
                .register(meterRegistry));

            timer.record(duration, java.util.concurrent.TimeUnit.NANOSECONDS);

            if (!success || throwable != null) {
                Counter counter = meterRegistry.counter(ERROR_METRIC, tags);
                counter.increment();
            }
        }
    }

    private String resolvePath(HttpServletRequest request) {
        Object bestPattern = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        String path = bestPattern != null ? bestPattern.toString() : request.getRequestURI();
        if (path == null || path.isBlank()) {
            return "UNKNOWN";
        }
        if (path.length() > 100) {
            return path.substring(0, 100);
        }
        return path;
    }

    private String outcome(String status) {
        try {
            int statusCode = Integer.parseInt(status);
            if (statusCode >= 200 && statusCode < 300) {
                return "SUCCESS";
            }
            if (statusCode >= 400 && statusCode < 500) {
                return "CLIENT_ERROR";
            }
            if (statusCode >= 500) {
                return "SERVER_ERROR";
            }
        } catch (NumberFormatException ignore) {
            // ignore
        }
        return "UNKNOWN";
    }
}
