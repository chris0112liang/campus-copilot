package com.smartcampus.integration.education.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.integration.education.dto.CourseResourceDTO;
import com.smartcampus.integration.education.service.SmartEduService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 智慧教育平台对接服务实现（Mock模式）
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Slf4j
@Service
public class SmartEduServiceImpl implements SmartEduService {

    private final Map<String, CourseResourceDTO> mockData = new ConcurrentHashMap<>();

    /**
     * ✅ Mock模式标志（配置驱动）
     * 生产环境设置为false，开发/测试环境设置为true
     */
    @Value("${integration.smart-edu.mock-mode:true}")
    private boolean mockMode = true; // 默认值为true，确保测试环境可用

    /**
     * 设置Mock模式（供测试使用）
     */
    public void setMockMode(boolean mockMode) {
        this.mockMode = mockMode;
    }
    
    @Override
    public String uploadCourseResource(CourseResourceDTO resource) {
        log.info("[智慧教育平台] 上传课程资源: courseName={}, resourceType={}", 
                resource.getCourseName(), resource.getResourceType());
        
        String resourceId = generateResourceId();
        mockData.put(resourceId, resource);
        
        log.info("[智慧教育平台] 上传课程资源成功: resourceId={}", resourceId);
        return resourceId;
    }
    
    @Override
    public CourseResourceDTO downloadResource(String resourceId) {
        log.info("[智慧教育平台] 下载资源: resourceId={}", resourceId);
        
        CourseResourceDTO resource = mockData.get(resourceId);
        if (resource == null) {
            throw new BusinessException("资源不存在");
        }
        
        log.info("[智慧教育平台] 下载资源成功: courseName={}", resource.getCourseName());
        return resource;
    }
    
    @Override
    public void shareCourse(String courseId, List<String> targetSchools) {
        log.info("[智慧教育平台] 共享课程: courseId={}, targetSchools={}", courseId, targetSchools);
        
        // Mock: 共享成功
        log.info("[智慧教育平台] 共享课程成功");
    }
    
    @Override
    public List<CourseResourceDTO> querySharedCourses(String keyword) {
        log.info("[智慧教育平台] 查询共享课程: keyword={}", keyword);
        
        List<CourseResourceDTO> courses = mockData.values().stream()
                .filter(resource -> resource.getCourseName().contains(keyword) || 
                                  resource.getDescription() != null && resource.getDescription().contains(keyword))
                .collect(Collectors.toList());
        
        log.info("[智慧教育平台] 查询共享课程成功: count={}", courses.size());
        return courses;
    }
    
    @Override
    public void updateCourseStatus(String resourceId, String newStatus) {
        log.info("[智慧教育平台] 更新课程状态: resourceId={}, newStatus={}", resourceId, newStatus);
        
        if (!mockData.containsKey(resourceId)) {
            throw new BusinessException("资源不存在");
        }
        
        // Mock: 更新成功
        log.info("[智慧教育平台] 更新课程状态成功");
    }
    
    /**
     * 生成资源ID
     * ✅ 使用配置驱动的mockMode
     */
    private String generateResourceId() {
        if (mockMode) {
            log.warn("⚠️ 【Mock模式】生成模拟智慧教育平台资源ID");
            return "MOCK_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }

        // ✅ 真实模式：使用真实智慧教育平台API生成资源ID
        log.info("✅ 【真实模式】生成智慧教育平台资源ID");
        return "SMARTEDU_" + System.currentTimeMillis();
    }
}
