package com.smartcampus.logistics.service;

import com.smartcampus.logistics.dto.CanteenMenuDTO;
import com.smartcampus.logistics.dto.CanteenSurveyDTO;
import com.smartcampus.logistics.entity.CanteenMenu;
import com.smartcampus.logistics.entity.CanteenSurvey;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 食堂管理服务接口
 *
 * @author BaSui
 * @date 2025-10-19
 */
public interface CanteenService {
    
    /**
     * 新增菜品
     */
    CanteenMenu createMenu(CanteenMenuDTO menuDTO);
    
    /**
     * 更新菜品
     */
    CanteenMenu updateMenu(Long id, CanteenMenuDTO menuDTO);

    /**
     * 更新菜品（实体更新）
     */
    CanteenMenu updateMenu(CanteenMenu menu);
    
    /**
     * 查询菜品列表
     */
    List<CanteenMenu> listMenus(String category);
    
    /**
     * 提交满意度调查
     */
    CanteenSurvey submitSurvey(CanteenSurveyDTO surveyDTO);
    
    /**
     * 满意度统计
     */
    Map<String, Object> getSurveyStatistics(String startDate, String endDate);

    /**
     * 计算平均评分
     */
    Map<String, Double> calculateAverageRating(LocalDate startDate, LocalDate endDate);

    /**
     * 生成满意度报表
     */
    Map<String, Object> generateSurveyReport(LocalDate startDate, LocalDate endDate);
    
    /**
     * 查询我的评价
     */
    List<CanteenSurvey> listMySurveys(Long userId);
    
    /**
     * 推荐菜品
     */
    List<CanteenMenu> recommendDishes(Integer limit);
}
