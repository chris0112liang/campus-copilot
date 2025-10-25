package com.smartcampus.common.core.context;

/**
 * 数据权限上下文持有者
 * 
 * <p>使用ThreadLocal存储数据权限SQL条件，供MyBatis拦截器使用</p>
 *
 * @author BaSui
 * @date 2025-10-16
 */
public class DataScopeContextHolder {

    private static final ThreadLocal<String> CONTEXT_HOLDER = new ThreadLocal<>();

    /**
     * 设置数据权限SQL条件
     *
     * @param sqlCondition SQL条件（如：dept_id = 1）
     */
    public static void setCondition(String sqlCondition) {
        CONTEXT_HOLDER.set(sqlCondition);
    }

    /**
     * 获取数据权限SQL条件
     *
     * @return SQL条件，如果不存在则返回null
     */
    public static String getCondition() {
        return CONTEXT_HOLDER.get();
    }

    /**
     * 清除数据权限SQL条件
     * 
     * <p>必须在请求结束后调用，避免ThreadLocal内存泄漏</p>
     */
    public static void clear() {
        CONTEXT_HOLDER.remove();
    }

    /**
     * 检查是否存在数据权限条件
     *
     * @return true-存在，false-不存在
     */
    public static boolean hasCondition() {
        return CONTEXT_HOLDER.get() != null;
    }
}
