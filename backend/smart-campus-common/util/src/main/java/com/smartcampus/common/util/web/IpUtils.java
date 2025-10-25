package com.smartcampus.common.util.web;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * IP地址工具类
 *
 * @author BaSui
 * @date 2025-10-11
 * @description 提供统一的客户端IP地址获取方法
 */
@Slf4j
public class IpUtils {

    /**
     * 私有构造函数，防止实例化
     */
    private IpUtils() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    /**
     * 获取客户端真实IP地址
     * 
     * 支持多种反向代理和负载均衡场景：
     * - X-Forwarded-For: Nginx等代理服务器
     * - X-Real-IP: Nginx反向代理
     * - Proxy-Client-IP: Apache HTTP Server代理
     * - WL-Proxy-Client-IP: WebLogic代理
     * - HTTP_CLIENT_IP: 某些代理服务器
     * - HTTP_X_FORWARDED_FOR: 某些代理服务器的备用头
     * 
     * @param request HTTP请求对象
     * @return 客户端IP地址
     */
    public static String getClientIp(HttpServletRequest request) {
        if (request == null) {
            log.warn("HttpServletRequest is null, returning 'unknown'");
            return "unknown";
        }

        String ip = null;
        
        // 1. 优先从 X-Forwarded-For 获取（最常见的代理头）
        ip = request.getHeader("X-Forwarded-For");
        if (isValidIp(ip)) {
            // 处理多个IP的情况（取第一个非内网IP）
            if (ip.contains(",")) {
                String[] ips = ip.split(",");
                for (String tempIp : ips) {
                    tempIp = tempIp.trim();
                    if (isValidIp(tempIp) && !isInternalIp(tempIp)) {
                        return tempIp;
                    }
                }
                // 如果都是内网IP，返回第一个
                return ips[0].trim();
            }
            return ip;
        }

        // 2. X-Real-IP（Nginx常用）
        ip = request.getHeader("X-Real-IP");
        if (isValidIp(ip)) {
            return ip;
        }

        // 3. Proxy-Client-IP（Apache代理）
        ip = request.getHeader("Proxy-Client-IP");
        if (isValidIp(ip)) {
            return ip;
        }

        // 4. WL-Proxy-Client-IP（WebLogic代理）
        ip = request.getHeader("WL-Proxy-Client-IP");
        if (isValidIp(ip)) {
            return ip;
        }

        // 5. HTTP_CLIENT_IP（某些代理服务器）
        ip = request.getHeader("HTTP_CLIENT_IP");
        if (isValidIp(ip)) {
            return ip;
        }

        // 6. HTTP_X_FORWARDED_FOR（备用）
        ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        if (isValidIp(ip)) {
            return ip;
        }

        // 7. 最后从 RemoteAddr 获取
        ip = request.getRemoteAddr();
        
        // 8. 处理IPv6本地回环地址
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            ip = "127.0.0.1";
        }
        
        return ip != null ? ip : "unknown";
    }

    /**
     * 获取当前请求的客户端IP地址
     * 从Spring RequestContextHolder中获取当前请求
     * 
     * @return 客户端IP地址，如果无法获取则返回 "unknown"
     */
    public static String getClientIp() {
        try {
            ServletRequestAttributes attributes = 
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                return getClientIp(request);
            }
        } catch (Exception e) {
            log.error("获取客户端IP地址失败", e);
        }
        return "unknown";
    }

    /**
     * 判断IP地址是否有效
     * 
     * @param ip IP地址字符串
     * @return true-有效，false-无效
     */
    private static boolean isValidIp(String ip) {
        return ip != null 
            && !ip.isEmpty() 
            && !"unknown".equalsIgnoreCase(ip)
            && !"null".equalsIgnoreCase(ip);
    }

    /**
     * 判断是否为内网IP
     * 
     * @param ip IP地址
     * @return true-内网IP，false-公网IP
     */
    private static boolean isInternalIp(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }
        
        // 本地回环地址
        if (ip.startsWith("127.") || ip.equals("::1")) {
            return true;
        }
        
        // A类内网地址: 10.0.0.0 - 10.255.255.255
        if (ip.startsWith("10.")) {
            return true;
        }
        
        // B类内网地址: 172.16.0.0 - 172.31.255.255
        if (ip.startsWith("172.")) {
            String[] segments = ip.split("\\.");
            if (segments.length >= 2) {
                try {
                    int second = Integer.parseInt(segments[1]);
                    if (second >= 16 && second <= 31) {
                        return true;
                    }
                } catch (NumberFormatException e) {
                    // 忽略解析错误
                }
            }
        }
        
        // C类内网地址: 192.168.0.0 - 192.168.255.255
        if (ip.startsWith("192.168.")) {
            return true;
        }
        
        // 链路本地地址: 169.254.0.0 - 169.254.255.255
        if (ip.startsWith("169.254.")) {
            return true;
        }
        
        return false;
    }

    /**
     * 获取IP地址的地理位置（预留接口）
     * 可以后续集成IP地理位置查询服务
     * 
     * @param ip IP地址
     * @return 地理位置信息
     */
    public static String getIpLocation(String ip) {
        // 注：可以集成第三方IP地理位置查询服务（如：ip2region、GeoIP2、淘宝IP库等）
        return "未知";
    }

    /**
     * 判断IP是否在白名单中（预留接口）
     * 
     * @param ip IP地址
     * @param whitelist 白名单列表
     * @return true-在白名单中，false-不在白名单中
     */
    public static boolean isInWhitelist(String ip, String[] whitelist) {
        if (ip == null || whitelist == null || whitelist.length == 0) {
            return false;
        }
        
        for (String allowedIp : whitelist) {
            if (ip.equals(allowedIp)) {
                return true;
            }
            // 支持通配符匹配，如 192.168.1.*
            if (allowedIp.endsWith("*")) {
                String prefix = allowedIp.substring(0, allowedIp.length() - 1);
                if (ip.startsWith(prefix)) {
                    return true;
                }
            }
        }
        
        return false;
    }
}