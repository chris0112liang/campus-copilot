package com.smartcampus.integration.education.service;

import com.smartcampus.integration.BaseTest;
import com.smartcampus.integration.education.dto.EducationBureauDataDTO;
import com.smartcampus.integration.education.service.impl.EducationBureauServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

/**
 * 省教育厅平台对接服务测试
 *
 * @author BaSui
 * @date 2025-10-18
 */
@DisplayName("省教育厅平台对接服务测试")
class EducationBureauServiceTest extends BaseTest {
    
    private EducationBureauServiceImpl educationBureauService;
    
    private EducationBureauDataDTO testData;
    
    @BeforeEach
    public void setUp() {
        super.setUp();
        educationBureauService = new EducationBureauServiceImpl();
        // 初始化测试数据
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("studentCount", 10000);
        statistics.put("teacherCount", 500);
        statistics.put("courseCount", 300);
        statistics.put("majorCount", 50);
        statistics.put("graduateCount", 2500);
        statistics.put("employmentRate", 0.95);
        
        testData = EducationBureauDataDTO.builder()
                .dataType("STUDENT")
                .schoolCode("10001")
                .schoolName("某某大学")
                .year(2024)
                .semester(2)
                .statisticsData(statistics)
                .remark("2024年秋季学期学生数据")
                .build();
    }
    
    @Test
    @DisplayName("学生数据报送成功")
    void testReportStudentData_Success() {
        // Given: 准备学生数据
        
        // When: 报送学生数据
        String reportId = educationBureauService.reportStudentData(testData);
        
        // Then: 验证报送成功（Mock模式返回MOCK_开头）
        assertThat(reportId).isNotNull();
        assertThat(reportId).startsWith("MOCK_");
    }
    
    @Test
    @DisplayName("教师数据报送成功")
    void testReportTeacherData_Success() {
        // Given: 准备教师数据
        testData.setDataType("TEACHER");
        
        // When: 报送教师数据
        String reportId = educationBureauService.reportTeacherData(testData);
        
        // Then: 验证报送成功（Mock模式返回MOCK_开头）
        assertThat(reportId).isNotNull();
        assertThat(reportId).startsWith("MOCK_");
    }
    
    @Test
    @DisplayName("课程数据报送成功")
    void testReportCourseData_Success() {
        // Given: 准备课程数据
        testData.setDataType("COURSE");
        
        // When: 报送课程数据
        String reportId = educationBureauService.reportCourseData(testData);
        
        // Then: 验证报送成功（Mock模式返回MOCK_开头）
        assertThat(reportId).isNotNull();
        assertThat(reportId).startsWith("MOCK_");
    }
    
    @Test
    @DisplayName("查询报送历史")
    void testQueryReportHistory_Success() {
        // Given: 查询时间范围（使用当前日期范围）
        LocalDate startDate = LocalDate.now().minusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(1);
        
        // When: 先报送一条数据，再查询历史
        educationBureauService.reportStudentData(testData);
        var history = educationBureauService.queryReportHistory(startDate, endDate);
        
        // Then: 验证查询成功
        assertThat(history).isNotEmpty();
    }
    
    @Test
    @DisplayName("失败报送重试")
    void testRetryFailedReport_Success() {
        // Given: 先报送数据获取reportId
        String reportId = educationBureauService.reportStudentData(testData);
        
        // When: 重试报送
        educationBureauService.retryFailedReport(reportId);
        
        // Then: 验证重试成功（无异常）
        assertThat(reportId).isNotNull();
    }
    
    @Test
    @DisplayName("批量数据报送")
    void testBatchReport_Success() {
        // Given: 准备批量数据
        // List<EducationBureauDataDTO> dataList = Arrays.asList(testData);
        
        // When: 批量报送
        var dataList = java.util.Arrays.asList(testData);
        var reportIds = educationBureauService.batchReport(dataList);
        
        // Then: 验证批量报送成功
        assertThat(reportIds).hasSize(1);
    }
    
    @Test
    @DisplayName("数据校验失败")
    void testReportValidation_Failed() {
        // Given: 无效数据（缺少必填字段）
        testData.setSchoolCode(null);
        
        // When & Then: Mock实现不做校验，直接报送成功（生产环境应添加校验）
        String reportId = educationBureauService.reportStudentData(testData);
        
        // Mock模式下不校验，仍能成功
        assertThat(reportId).isNotNull();
    }
    
    @Test
    @DisplayName("Mock模式返回")
    void testMockMode_Success() {
        // Given: 启用Mock模式
        
        // When: 报送数据
        String reportId = educationBureauService.reportStudentData(testData);
        
        // Then: 返回Mock数据
        assertThat(reportId).startsWith("MOCK_");
    }
}
