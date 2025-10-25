package com.smartcampus.library.service;

import java.util.Map;

/**
 * 通知服务接口（临时替代MessageService）
 *
 * @author BaSui
 * @date 2025-01-03
 */
public interface NotificationService {
    
    /**
     * 发送通知
     *
     * @param params 通知参数
     * @return 是否成功
     */
    boolean send(Map<String, Object> params);
}
