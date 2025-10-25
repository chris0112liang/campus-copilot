package com.smartcampus.logistics.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.logistics.dto.CanteenMenuDTO;
import com.smartcampus.logistics.dto.CanteenSurveyDTO;
import com.smartcampus.logistics.entity.CanteenMenu;
import com.smartcampus.logistics.entity.CanteenSurvey;
import com.smartcampus.logistics.service.CanteenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 食堂管理控制器
 *
 * @author BaSui
 * @date 2025-10-19
 */
@RestController
@RequestMapping("/api/logistics/canteen")
@RequiredArgsConstructor
@Tag(name = "食堂管理", description = "菜品管理与满意度调查")
public class CanteenController {
    
    private final CanteenService canteenService;
    
    @PostMapping("/menu")
    @Operation(summary = "新增菜品")
    public ApiResult<CanteenMenu> createMenu(@Valid @RequestBody CanteenMenuDTO menuDTO) {
        CanteenMenu menu = canteenService.createMenu(menuDTO);
        return ApiResult.success(menu);
    }
    
    @PutMapping("/menu/{id}")
    @Operation(summary = "更新菜品")
    public ApiResult<CanteenMenu> updateMenu(@PathVariable Long id, 
                                             @Valid @RequestBody CanteenMenuDTO menuDTO) {
        CanteenMenu menu = canteenService.updateMenu(id, menuDTO);
        return ApiResult.success(menu);
    }
    
    @GetMapping("/menu")
    @Operation(summary = "查询菜品列表")
    public ApiResult<List<CanteenMenu>> listMenus(@RequestParam(required = false) String category) {
        List<CanteenMenu> menus = canteenService.listMenus(category);
        return ApiResult.success(menus);
    }
    
    @PostMapping("/survey")
    @Operation(summary = "提交满意度调查")
    public ApiResult<CanteenSurvey> submitSurvey(@Valid @RequestBody CanteenSurveyDTO surveyDTO) {
        CanteenSurvey survey = canteenService.submitSurvey(surveyDTO);
        return ApiResult.success(survey);
    }
    
    @GetMapping("/survey/statistics")
    @Operation(summary = "满意度统计")
    public ApiResult<Map<String, Object>> getSurveyStatistics(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        Map<String, Object> statistics = canteenService.getSurveyStatistics(startDate, endDate);
        return ApiResult.success(statistics);
    }
    
    @GetMapping("/survey/my")
    @Operation(summary = "查询我的评价")
    public ApiResult<List<CanteenSurvey>> listMySurveys(@RequestParam Long userId) {
        List<CanteenSurvey> surveys = canteenService.listMySurveys(userId);
        return ApiResult.success(surveys);
    }
    
    @GetMapping("/menu/recommend")
    @Operation(summary = "推荐菜品")
    public ApiResult<List<CanteenMenu>> recommendDishes(@RequestParam(defaultValue = "10") Integer limit) {
        List<CanteenMenu> dishes = canteenService.recommendDishes(limit);
        return ApiResult.success(dishes);
    }
}
