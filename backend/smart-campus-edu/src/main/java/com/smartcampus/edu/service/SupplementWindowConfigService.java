package com.smartcampus.edu.service;

import com.smartcampus.edu.entity.SupplementWindowConfig;

/**
 * 补退选时间窗口配置服务
 *
 * @author BaSui
 * @date 2025-10-19
 */
public interface SupplementWindowConfigService {

    /**
     * 根据学期获取补退选配置
     */
    SupplementWindowConfig getConfigBySemester(String semester);
}
