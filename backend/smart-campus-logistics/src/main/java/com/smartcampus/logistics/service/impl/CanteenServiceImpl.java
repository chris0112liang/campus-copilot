package com.smartcampus.logistics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.logistics.dto.CanteenMenuDTO;
import com.smartcampus.logistics.dto.CanteenSurveyDTO;
import com.smartcampus.logistics.entity.CanteenMenu;
import com.smartcampus.logistics.entity.CanteenSurvey;
import com.smartcampus.logistics.enums.MenuStatus;
import com.smartcampus.logistics.mapper.CanteenMenuMapper;
import com.smartcampus.logistics.mapper.CanteenSurveyMapper;
import com.smartcampus.logistics.service.CanteenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 食堂管理服务实现
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Service
@RequiredArgsConstructor
public class CanteenServiceImpl implements CanteenService {
    
    private final CanteenMenuMapper canteenMenuMapper;
    private final CanteenSurveyMapper canteenSurveyMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CanteenMenu createMenu(CanteenMenuDTO menuDTO) {
        CanteenMenu menu = new CanteenMenu();
        menu.setDishName(menuDTO.getDishName());
        menu.setCategory(menuDTO.getCategory());
        menu.setPrice(menuDTO.getPrice());
        menu.setImageUrl(menuDTO.getImageUrl());
        menu.setNutritionInfo(menuDTO.getNutritionInfo());
        menu.setAllergenInfo(menuDTO.getAllergenInfo());
        menu.setStatus("AVAILABLE");
        
        canteenMenuMapper.insert(menu);
        return menu;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CanteenMenu updateMenu(Long id, CanteenMenuDTO menuDTO) {
        CanteenMenu menu = canteenMenuMapper.selectById(id);
        if (menu == null) {
            throw new BusinessException("菜品不存在");
        }
        
        menu.setDishName(menuDTO.getDishName());
        menu.setCategory(menuDTO.getCategory());
        menu.setPrice(menuDTO.getPrice());
        menu.setImageUrl(menuDTO.getImageUrl());
        menu.setNutritionInfo(menuDTO.getNutritionInfo());
        menu.setAllergenInfo(menuDTO.getAllergenInfo());
        
        canteenMenuMapper.updateById(menu);
        return menu;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CanteenMenu updateMenu(CanteenMenu menu) {
        if (menu == null || menu.getId() == null) {
            throw new BusinessException("菜品不存在");
        }

        CanteenMenu existing = canteenMenuMapper.selectById(menu.getId());
        if (existing == null) {
            throw new BusinessException("菜品不存在");
        }

        existing.setDishName(menu.getDishName());
        existing.setCategory(menu.getCategory());
        existing.setPrice(menu.getPrice());
        existing.setImageUrl(menu.getImageUrl());
        existing.setNutritionInfo(menu.getNutritionInfo());
        existing.setAllergenInfo(menu.getAllergenInfo());
        existing.setStatus(menu.getStatus());

        canteenMenuMapper.updateById(existing);
        return existing;
    }
    
    @Override
    public List<CanteenMenu> listMenus(String category) {
        LambdaQueryWrapper<CanteenMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CanteenMenu::getStatus, MenuStatus.AVAILABLE);
        
        if (StringUtils.hasText(category)) {
            wrapper.eq(CanteenMenu::getCategory, category);
        }
        
        return canteenMenuMapper.selectList(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CanteenSurvey submitSurvey(CanteenSurveyDTO surveyDTO) {
        // 防止重复提交（每天只能提交一次）
        LambdaQueryWrapper<CanteenSurvey> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CanteenSurvey::getUserId, surveyDTO.getUserId())
               .eq(CanteenSurvey::getSurveyDate, LocalDate.now());
        
        if (canteenSurveyMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("今天已提交过评价");
        }
        
        CanteenSurvey survey = new CanteenSurvey();
        survey.setUserId(surveyDTO.getUserId());
        survey.setSurveyDate(LocalDate.now());
        survey.setFoodRating(surveyDTO.getFoodRating());
        survey.setServiceRating(surveyDTO.getServiceRating());
        survey.setHygieneRating(surveyDTO.getHygieneRating());
        survey.setOverallRating(surveyDTO.getOverallRating());
        survey.setSuggestion(surveyDTO.getSuggestion());
        
        canteenSurveyMapper.insert(survey);
        return survey;
    }
    
    @Override
    public Map<String, Object> getSurveyStatistics(String startDate, String endDate) {
        LambdaQueryWrapper<CanteenSurvey> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(startDate)) {
            wrapper.ge(CanteenSurvey::getSurveyDate, LocalDate.parse(startDate));
        }
        if (StringUtils.hasText(endDate)) {
            wrapper.le(CanteenSurvey::getSurveyDate, LocalDate.parse(endDate));
        }
        
        List<CanteenSurvey> surveys = canteenSurveyMapper.selectList(wrapper);
        
        if (surveys.isEmpty()) {
            return new HashMap<>();
        }
        
        // 计算平均评分
        double avgFoodRating = surveys.stream()
                .mapToInt(CanteenSurvey::getFoodRating)
                .average()
                .orElse(0.0);
        
        double avgServiceRating = surveys.stream()
                .mapToInt(CanteenSurvey::getServiceRating)
                .average()
                .orElse(0.0);
        
        double avgHygieneRating = surveys.stream()
                .mapToInt(CanteenSurvey::getHygieneRating)
                .average()
                .orElse(0.0);
        
        double avgOverallRating = surveys.stream()
                .mapToInt(CanteenSurvey::getOverallRating)
                .average()
                .orElse(0.0);
        
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalCount", surveys.size());
        statistics.put("avgFoodRating", Math.round(avgFoodRating * 10) / 10.0);
        statistics.put("avgServiceRating", Math.round(avgServiceRating * 10) / 10.0);
        statistics.put("avgHygieneRating", Math.round(avgHygieneRating * 10) / 10.0);
        statistics.put("avgOverallRating", Math.round(avgOverallRating * 10) / 10.0);
        
        return statistics;
    }

    @Override
    public Map<String, Double> calculateAverageRating(LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<CanteenSurvey> wrapper = new LambdaQueryWrapper<>();
        if (startDate != null) {
            wrapper.ge(CanteenSurvey::getSurveyDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(CanteenSurvey::getSurveyDate, endDate);
        }

        List<CanteenSurvey> surveys = canteenSurveyMapper.selectList(wrapper);
        Map<String, Double> averages = new HashMap<>();
        if (surveys.isEmpty()) {
            averages.put("food", 0.0);
            averages.put("service", 0.0);
            averages.put("hygiene", 0.0);
            averages.put("overall", 0.0);
            return averages;
        }

        averages.put("food", surveys.stream().mapToInt(CanteenSurvey::getFoodRating).average().orElse(0.0));
        averages.put("service", surveys.stream().mapToInt(CanteenSurvey::getServiceRating).average().orElse(0.0));
        averages.put("hygiene", surveys.stream().mapToInt(CanteenSurvey::getHygieneRating).average().orElse(0.0));
        averages.put("overall", surveys.stream().mapToInt(CanteenSurvey::getOverallRating).average().orElse(0.0));
        return averages;
    }

    @Override
    public Map<String, Object> generateSurveyReport(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> report = new HashMap<>();
        List<CanteenSurvey> surveys = canteenSurveyMapper.selectList(new LambdaQueryWrapper<CanteenSurvey>()
                .ge(startDate != null, CanteenSurvey::getSurveyDate, startDate)
                .le(endDate != null, CanteenSurvey::getSurveyDate, endDate));

        report.put("totalCount", surveys.size());
        report.put("averageRatings", calculateAverageRating(startDate, endDate));
        List<String> suggestions = new ArrayList<>();
        surveys.stream()
                .map(CanteenSurvey::getSuggestion)
                .filter(StringUtils::hasText)
                .forEach(suggestions::add);
        report.put("suggestions", suggestions);
        return report;
    }
    
    @Override
    public List<CanteenSurvey> listMySurveys(Long userId) {
        LambdaQueryWrapper<CanteenSurvey> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CanteenSurvey::getUserId, userId)
               .orderByDesc(CanteenSurvey::getSurveyDate);
        
        return canteenSurveyMapper.selectList(wrapper);
    }
    
    @Override
    public List<CanteenMenu> recommendDishes(Integer limit) {
        LambdaQueryWrapper<CanteenMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CanteenMenu::getStatus, MenuStatus.AVAILABLE)
               .last("LIMIT " + (limit != null ? limit : 10));
        
        return canteenMenuMapper.selectList(wrapper);
    }
}
