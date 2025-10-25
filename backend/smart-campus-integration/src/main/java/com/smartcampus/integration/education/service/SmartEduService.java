package com.smartcampus.integration.education.service;

import com.smartcampus.integration.education.dto.CourseResourceDTO;

import java.util.List;

/**
 * 智慧教育平台对接服务接口
 *
 * @author BaSui
 * @date 2025-10-18
 */
public interface SmartEduService {
    
    /**
     * 上传课程资源
     *
     * @param resource 课程资源信息
     * @return 资源ID
     */
    String uploadCourseResource(CourseResourceDTO resource);
    
    /**
     * 下载资源
     *
     * @param resourceId 资源ID
     * @return 课程资源信息
     */
    CourseResourceDTO downloadResource(String resourceId);
    
    /**
     * 共享课程
     *
     * @param courseId      课程ID
     * @param targetSchools 目标学校列表
     */
    void shareCourse(String courseId, List<String> targetSchools);
    
    /**
     * 查询共享课程
     *
     * @param keyword 搜索关键词
     * @return 课程资源列表
     */
    List<CourseResourceDTO> querySharedCourses(String keyword);
    
    /**
     * 更新课程状态
     *
     * @param resourceId 资源ID
     * @param newStatus  新状态
     */
    void updateCourseStatus(String resourceId, String newStatus);
}
