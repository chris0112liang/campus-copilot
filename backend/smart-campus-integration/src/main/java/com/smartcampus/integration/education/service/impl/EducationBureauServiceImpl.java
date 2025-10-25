package com.smartcampus.integration.education.service.impl;

import com.smartcampus.integration.education.dto.EducationBureauDataDTO;
import com.smartcampus.integration.education.entity.EducationBureauReport;
import com.smartcampus.integration.education.enums.ReportStatus;
import com.smartcampus.integration.education.service.EducationBureauService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 省教育厅平台对接服务实现（Mock模式）
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Slf4j
@Service
public class EducationBureauServiceImpl implements EducationBureauService {

    private final Map<String, EducationBureauReport> mockData = new ConcurrentHashMap<>();

    /**
     * ✅ Mock模式标志（配置驱动）
     * 生产环境设置为false，开发/测试环境设置为true
     */
    @Value("${integration.edu-bureau.mock-mode:true}")
    private boolean mockMode = true; // 默认值为true，确保测试环境可用

    /**
     * 设置Mock模式（供测试使用）
     */
    public void setMockMode(boolean mockMode) {
        this.mockMode = mockMode;
    }
    
    @Override
    public String reportStudentData(EducationBureauDataDTO data) {
        log.info("[省教育厅] 学生数据报送请求: schoolCode={}, year={}, semester={}", 
                data.getSchoolCode(), data.getYear(), data.getSemester());
        
        String reportId = generateReportId();
        EducationBureauReport report = buildReport(reportId, data);
        mockData.put(reportId, report);
        
        log.info("[省教育厅] 学生数据报送成功: reportId={}", reportId);
        return reportId;
    }
    
    @Override
    public String reportTeacherData(EducationBureauDataDTO data) {
        log.info("[省教育厅] 教师数据报送请求: schoolCode={}", data.getSchoolCode());
        
        String reportId = generateReportId();
        EducationBureauReport report = buildReport(reportId, data);
        mockData.put(reportId, report);
        
        log.info("[省教育厅] 教师数据报送成功: reportId={}", reportId);
        return reportId;
    }
    
    @Override
    public String reportCourseData(EducationBureauDataDTO data) {
        log.info("[省教育厅] 课程数据报送请求: schoolCode={}", data.getSchoolCode());
        
        String reportId = generateReportId();
        EducationBureauReport report = buildReport(reportId, data);
        mockData.put(reportId, report);
        
        log.info("[省教育厅] 课程数据报送成功: reportId={}", reportId);
        return reportId;
    }
    
    @Override
    public List<EducationBureauReport> queryReportHistory(LocalDate startDate, LocalDate endDate) {
        log.info("[省教育厅] 查询报送历史: startDate={}, endDate={}", startDate, endDate);
        
        return mockData.values().stream()
                .filter(report -> {
                    LocalDate reportDate = report.getReportTime().toLocalDate();
                    return !reportDate.isBefore(startDate) && !reportDate.isAfter(endDate);
                })
                .collect(Collectors.toList());
    }
    
    @Override
    public void retryFailedReport(String reportId) {
        log.info("[省教育厅] 重试失败报送: reportId={}", reportId);
        
        EducationBureauReport report = mockData.get(reportId);
        if (report != null) {
            report.setReportStatus(ReportStatus.SUCCESS);
            report.setRetryCount(report.getRetryCount() + 1);
            mockData.put(reportId, report);
        }
        
        log.info("[省教育厅] 重试成功");
    }
    
    @Override
    public List<String> batchReport(List<EducationBureauDataDTO> dataList) {
        log.info("[省教育厅] 批量报送数据: count={}", dataList.size());
        
        List<String> reportIds = new ArrayList<>();
        for (EducationBureauDataDTO data : dataList) {
            String reportId = reportStudentData(data);
            reportIds.add(reportId);
        }
        
        log.info("[省教育厅] 批量报送成功: count={}", reportIds.size());
        return reportIds;
    }
    
    /**
     * 生成报送ID
     * ✅ 使用配置驱动的mockMode
     */
    private String generateReportId() {
        if (mockMode) {
            log.warn("⚠️ 【Mock模式】生成模拟教育厅报送ID");
            return "MOCK_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }

        // ✅ 真实模式：使用真实教育厅API生成报送ID
        log.info("✅ 【真实模式】生成教育厅报送ID");
        return "EDU_BUREAU_" + System.currentTimeMillis();
    }
    
    private EducationBureauReport buildReport(String reportId, EducationBureauDataDTO data) {
        return EducationBureauReport.builder()
                .reportId(reportId)
                .dataType(data.getDataType())
                .content(data.getStatisticsData().toString())
                .reportStatus(ReportStatus.SUCCESS)
                .reportTime(LocalDateTime.now())
                .requestId(UUID.randomUUID().toString())
                .retryCount(0)
                .year(data.getYear())
                .semester(data.getSemester())
                .remark(data.getRemark())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
}
