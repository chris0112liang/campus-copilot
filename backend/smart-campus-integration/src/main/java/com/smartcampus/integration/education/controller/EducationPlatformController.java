package com.smartcampus.integration.education.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.integration.education.dto.ChsiStudentDTO;
import com.smartcampus.integration.education.dto.CourseResourceDTO;
import com.smartcampus.integration.education.dto.EducationBureauDataDTO;
import com.smartcampus.integration.education.dto.VocationalCertDTO;
import com.smartcampus.integration.education.entity.EducationBureauReport;
import com.smartcampus.integration.education.service.ChsiService;
import com.smartcampus.integration.education.service.EducationBureauService;
import com.smartcampus.integration.education.service.SmartEduService;
import com.smartcampus.integration.education.service.VocationalCertService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDate;
import java.util.List;

/**
 * 教育平台对接API控制器
 *
 * @author BaSui
 * @date 2025-10-18
 */
@RestController
@RequestMapping("/api/education")
@RequiredArgsConstructor
public class EducationPlatformController {
    
    private final ChsiService chsiService;
    private final EducationBureauService educationBureauService;
    private final SmartEduService smartEduService;
    private final VocationalCertService vocationalCertService;
    
    // ==================== 学信网API（4个） ====================
    
    @PostMapping("/chsi/register")
    public ApiResult<String> registerStudent(@Valid @RequestBody ChsiStudentDTO student) {
        String chsiStudentId = chsiService.registerStudent(student);
        return ApiResult.success(chsiStudentId);
    }
    
    @PutMapping("/chsi/status")
    public ApiResult<Void> updateStudentStatus(@RequestParam String chsiStudentId, 
                                           @RequestParam String newStatus) {
        chsiService.updateStudentStatus(chsiStudentId, newStatus);
        return ApiResult.success();
    }
    
    @GetMapping("/chsi/student/{studentId}")
    public ApiResult<ChsiStudentDTO> queryStudentInfo(@PathVariable String studentId) {
        ChsiStudentDTO student = chsiService.queryStudentInfo(studentId);
        return ApiResult.success(student);
    }
    
    @PostMapping("/chsi/graduation")
    public ApiResult<Void> reportGraduationCertificate(@RequestParam String chsiStudentId, 
                                                    @RequestParam String certNo) {
        chsiService.reportGraduationCertificate(chsiStudentId, certNo);
        return ApiResult.success();
    }
    
    // ==================== 省教育厅API（4个） ====================
    
    @PostMapping("/bureau/report/student")
    public ApiResult<String> reportStudentData(@Valid @RequestBody EducationBureauDataDTO data) {
        String reportId = educationBureauService.reportStudentData(data);
        return ApiResult.success(reportId);
    }
    
    @PostMapping("/bureau/report/teacher")
    public ApiResult<String> reportTeacherData(@Valid @RequestBody EducationBureauDataDTO data) {
        String reportId = educationBureauService.reportTeacherData(data);
        return ApiResult.success(reportId);
    }
    
    @PostMapping("/bureau/report/course")
    public ApiResult<String> reportCourseData(@Valid @RequestBody EducationBureauDataDTO data) {
        String reportId = educationBureauService.reportCourseData(data);
        return ApiResult.success(reportId);
    }
    
    @GetMapping("/bureau/report/history")
    public ApiResult<List<EducationBureauReport>> queryReportHistory(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<EducationBureauReport> history = educationBureauService.queryReportHistory(startDate, endDate);
        return ApiResult.success(history);
    }
    
    // ==================== 智慧教育平台API（4个） ====================
    
    @PostMapping("/smartedu/upload")
    public ApiResult<String> uploadCourseResource(@Valid @RequestBody CourseResourceDTO resource) {
        String resourceId = smartEduService.uploadCourseResource(resource);
        return ApiResult.success(resourceId);
    }
    
    @GetMapping("/smartedu/resource/{resourceId}")
    public ApiResult<CourseResourceDTO> downloadResource(@PathVariable String resourceId) {
        CourseResourceDTO resource = smartEduService.downloadResource(resourceId);
        return ApiResult.success(resource);
    }
    
    @PostMapping("/smartedu/share")
    public ApiResult<Void> shareCourse(@RequestParam String courseId, 
                                    @RequestParam List<String> targetSchools) {
        smartEduService.shareCourse(courseId, targetSchools);
        return ApiResult.success();
    }
    
    @GetMapping("/smartedu/courses")
    public ApiResult<List<CourseResourceDTO>> querySharedCourses(@RequestParam(required = false) String keyword) {
        List<CourseResourceDTO> courses = smartEduService.querySharedCourses(keyword == null ? "" : keyword);
        return ApiResult.success(courses);
    }
    
    // ==================== 1+X证书API（4个） ====================
    
    @PostMapping("/voccert/apply")
    public ApiResult<String> applyCertificate(@Valid @RequestBody VocationalCertDTO certDTO) {
        String certNo = vocationalCertService.applyCertificate(certDTO);
        return ApiResult.success(certNo);
    }
    
    @GetMapping("/voccert/certificate/{certNo}")
    public ApiResult<VocationalCertDTO> queryCertificate(@PathVariable String certNo) {
        VocationalCertDTO cert = vocationalCertService.queryCertificate(certNo);
        return ApiResult.success(cert);
    }
    
    @PostMapping("/voccert/verify")
    public ApiResult<Boolean> verifyCertificate(@RequestParam String certNo, 
                                            @RequestParam String studentIdCard) {
        boolean isValid = vocationalCertService.verifyCertificate(certNo, studentIdCard);
        return ApiResult.success(isValid);
    }
    
    @PostMapping("/voccert/revoke")
    public ApiResult<Void> revokeCertificate(@RequestParam String certNo, 
                                         @RequestParam String reason) {
        vocationalCertService.revokeCertificate(certNo, reason);
        return ApiResult.success();
    }
}
