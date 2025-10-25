package com.smartcampus.integration.education.service;

import com.smartcampus.integration.education.dto.EducationBureauDataDTO;
import com.smartcampus.integration.education.entity.EducationBureauReport;

import java.time.LocalDate;
import java.util.List;

/**
 * 省教育厅平台对接服务接口
 *
 * @author BaSui
 * @date 2025-10-18
 */
public interface EducationBureauService {
    
    /**
     * 报送学生数据
     *
     * @param data 学生数据
     * @return 报送ID
     */
    String reportStudentData(EducationBureauDataDTO data);
    
    /**
     * 报送教师数据
     *
     * @param data 教师数据
     * @return 报送ID
     */
    String reportTeacherData(EducationBureauDataDTO data);
    
    /**
     * 报送课程数据
     *
     * @param data 课程数据
     * @return 报送ID
     */
    String reportCourseData(EducationBureauDataDTO data);
    
    /**
     * 查询报送历史
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 报送记录列表
     */
    List<EducationBureauReport> queryReportHistory(LocalDate startDate, LocalDate endDate);
    
    /**
     * 重试失败的报送
     *
     * @param reportId 报送ID
     */
    void retryFailedReport(String reportId);
    
    /**
     * 批量报送数据
     *
     * @param dataList 数据列表
     * @return 报送ID列表
     */
    List<String> batchReport(List<EducationBureauDataDTO> dataList);
}
