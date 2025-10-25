package com.smartcampus.data.service;

import com.smartcampus.data.dto.DashboardDataDTO;

import java.util.Map;

/**
 * BI看板服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface BiDashboardService {

    /**
     * 获取招生数据看板
     *
     * @param year 年份
     * @return 看板数据
     */
    DashboardDataDTO getEnrollmentDashboard(Integer year);

    /**
     * 获取教学质量看板
     *
     * @param semester 学期
     * @return 看板数据
     */
    DashboardDataDTO getTeachingQualityDashboard(String semester);

    /**
     * 获取就业数据看板
     *
     * @param year 毕业年份
     * @return 看板数据
     */
    DashboardDataDTO getEmploymentDashboard(Integer year);

    /**
     * 获取财务数据看板
     *
     * @param year 年份
     * @return 看板数据
     */
    DashboardDataDTO getFinanceDashboard(Integer year);

    /**
     * 获取自定义看板数据
     *
     * @param dashboardCode 看板编码
     * @param params        查询参数
     * @return 看板数据
     */
    DashboardDataDTO getCustomDashboard(String dashboardCode, Map<String, Object> params);

    /**
     * 刷新看板缓存
     *
     * @param dashboardCode 看板编码
     */
    void refreshDashboardCache(String dashboardCode);
}
