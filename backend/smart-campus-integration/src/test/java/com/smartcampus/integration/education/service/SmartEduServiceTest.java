package com.smartcampus.integration.education.service;

import com.smartcampus.integration.BaseTest;
import com.smartcampus.integration.education.dto.CourseResourceDTO;
import com.smartcampus.integration.education.enums.ResourceType;
import com.smartcampus.integration.education.service.impl.SmartEduServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * 智慧教育平台对接服务测试
 *
 * @author BaSui
 * @date 2025-10-18
 */
@DisplayName("智慧教育平台对接服务测试")
class SmartEduServiceTest extends BaseTest {
    
    private SmartEduServiceImpl smartEduService;
    
    private CourseResourceDTO testResource;
    
    @BeforeEach
    public void setUp() {
        super.setUp();
        smartEduService = new SmartEduServiceImpl();
        // 初始化测试数据
        testResource = CourseResourceDTO.builder()
                .courseId(1001L)
                .courseName("数据结构与算法")
                .courseCode("CS101")
                .resourceType(ResourceType.VIDEO)
                .resourceUrl("https://cdn.example.com/course/ds_video.mp4")
                .resourceSize(1024 * 1024 * 500L) // 500MB
                .coverImageUrl("https://cdn.example.com/course/ds_cover.jpg")
                .description("数据结构与算法视频课程")
                .introduction("本课程系统讲解数据结构与算法的基础知识")
                .teacherName("李四")
                .teacherIntro("高级讲师，10年教学经验")
                .courseHours(48)
                .credits(3.0)
                .applicableMajors(Arrays.asList("计算机科学与技术", "软件工程"))
                .tags(Arrays.asList("数据结构", "算法", "编程"))
                .isPublic(true)
                .build();
    }
    
    @Test
    @DisplayName("课程资源上传成功")
    void testUploadCourse_Success() {
        // Given: 准备课程资源

        // When: 上传课程资源
        String resourceId = smartEduService.uploadCourseResource(testResource);

        // Then: 验证上传成功（Mock模式返回MOCK_开头）
        assertThat(resourceId).isNotNull();
        assertThat(resourceId).startsWith("MOCK_");
    }
    
    @Test
    @DisplayName("资源下载成功")
    void testDownloadResource_Success() {
        // Given: 先上传资源获取ID
        String resourceId = smartEduService.uploadCourseResource(testResource);
        
        // When: 下载资源
        CourseResourceDTO resource = smartEduService.downloadResource(resourceId);
        
        // Then: 验证下载成功
        assertThat(resource).isNotNull();
        assertThat(resource.getCourseName()).isEqualTo("数据结构与算法");
    }
    
    @Test
    @DisplayName("课程共享成功")
    void testShareCourse_Success() {
        // Given: 先上传课程获取ID，准备目标学校列表
        String courseId = smartEduService.uploadCourseResource(testResource);
        List<String> targetSchools = Arrays.asList("10002", "10003");
        
        // When: 共享课程
        smartEduService.shareCourse(courseId, targetSchools);
        
        // Then: 验证共享成功（无异常）
        assertThat(courseId).isNotNull();
    }
    
    @Test
    @DisplayName("查询共享课程")
    void testQuerySharedCourses_Success() {
        // Given: 搜索关键词
        String keyword = "数据结构";
        
        // When: 先上传课程，再查询
        smartEduService.uploadCourseResource(testResource);
        List<CourseResourceDTO> courses = smartEduService.querySharedCourses(keyword);
        
        // Then: 验证查询成功
        assertThat(courses).isNotEmpty();
    }
    
    @Test
    @DisplayName("更新课程状态")
    void testUpdateCourseStatus_Success() {
        // Given: 先上传课程获取ID
        String resourceId = smartEduService.uploadCourseResource(testResource);
        String newStatus = "PUBLISHED";
        
        // When: 更新课程状态
        smartEduService.updateCourseStatus(resourceId, newStatus);
        
        // Then: 验证更新成功（无异常）
        assertThat(resourceId).isNotNull();
    }
    
    @Test
    @DisplayName("Mock模式返回")
    void testMockMode_Success() {
        // Given: 启用Mock模式
        
        // When: 上传课程资源
        String resourceId = smartEduService.uploadCourseResource(testResource);
        
        // Then: 返回Mock数据
        assertThat(resourceId).startsWith("MOCK_");
    }
}
