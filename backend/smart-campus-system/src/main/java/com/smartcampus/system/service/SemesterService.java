package com.smartcampus.system.service;

/**
 * 学期管理Service接口
 *
 * @author BaSui
 * @date 2025-10-10
 */
public interface SemesterService {

    /**
     * 获取当前学期
     * 优先从数据字典获取，如果未配置则自动计算
     *
     * @return 当前学期（格式：2025-1）
     */
    String getCurrentSemester();

    /**
     * 设置当前学期（保存到数据字典）
     *
     * @param semester 学期（格式：2025-1）
     */
    void setCurrentSemester(String semester);

    /**
     * 获取当前学期（带缓存）
     * 优先从缓存获取，缓存未命中时从数据字典获取，数据字典未配置时自动计算
     *
     * @return 当前学期（格式：2025-1）
     */
    String getCurrentSemesterCached();

    /**
     * 刷新学期缓存
     */
    void refreshCache();
}
