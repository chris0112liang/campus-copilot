package com.smartcampus.common.util.common;

import java.util.UUID;

/**
 * 链路追踪ID工具类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 基于ThreadLocal实现链路追踪
 */
public class TraceIdUtil {

    private static final ThreadLocal<String> TRACE_ID_HOLDER = new ThreadLocal<>();

    /**
     * 生成TraceId
     */
    public static String generateTraceId() {
        return "TRACE-" + UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 设置TraceId
     */
    public static void setTraceId(String traceId) {
        TRACE_ID_HOLDER.set(traceId);
    }

    /**
     * 获取TraceId
     */
    public static String getTraceId() {
        String traceId = TRACE_ID_HOLDER.get();
        if (traceId == null) {
            traceId = generateTraceId();
            TRACE_ID_HOLDER.set(traceId);
        }
        return traceId;
    }

    /**
     * 清除TraceId
     */
    public static void clear() {
        TRACE_ID_HOLDER.remove();
    }
}
