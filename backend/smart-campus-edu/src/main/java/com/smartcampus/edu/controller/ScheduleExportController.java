package com.smartcampus.edu.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.edu.service.ScheduleExportService;
import com.smartcampus.edu.vo.WeekScheduleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 课表导出控制器
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 4: 课表生成与导出 - REST API
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/edu/schedule-export")
@RequiredArgsConstructor
@Tag(name = "课表导出管理", description = "课表生成与多格式导出")
public class ScheduleExportController {

    private final ScheduleExportService scheduleExportService;

    @Operation(summary = "生成学生个人课表", description = "根据学生ID和学期生成个人周课表")
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAuthority('edu:schedule:view')")
    public ApiResult<WeekScheduleVO> generateStudentSchedule(
            @Parameter(description = "学生ID", required = true)
            @PathVariable Long studentId,
            @Parameter(description = "学期", required = true, example = "2024-2025-1")
            @RequestParam String semester) {
        
        log.info("生成学生课表，学生ID: {}, 学期: {}", studentId, semester);
        
        WeekScheduleVO schedule = scheduleExportService.generateStudentSchedule(studentId, semester);
        
        return ApiResult.success(schedule);
    }

    @Operation(summary = "生成班级课表", description = "根据班级ID和学期生成班级周课表")
    @GetMapping("/class/{classId}")
    @PreAuthorize("hasAuthority('edu:schedule:view')")
    public ApiResult<WeekScheduleVO> generateClassSchedule(
            @Parameter(description = "班级ID", required = true)
            @PathVariable Long classId,
            @Parameter(description = "学期", required = true, example = "2024-2025-1")
            @RequestParam String semester) {
        
        log.info("生成班级课表，班级ID: {}, 学期: {}", classId, semester);
        
        WeekScheduleVO schedule = scheduleExportService.generateClassSchedule(classId, semester);
        
        return ApiResult.success(schedule);
    }

    @Operation(summary = "生成教师课表", description = "根据教师ID和学期生成教师周课表")
    @GetMapping("/teacher/{teacherId}")
    @PreAuthorize("hasAuthority('edu:schedule:view')")
    public ApiResult<WeekScheduleVO> generateTeacherSchedule(
            @Parameter(description = "教师ID", required = true)
            @PathVariable Long teacherId,
            @Parameter(description = "学期", required = true, example = "2024-2025-1")
            @RequestParam String semester) {
        
        log.info("生成教师课表，教师ID: {}, 学期: {}", teacherId, semester);
        
        WeekScheduleVO schedule = scheduleExportService.generateTeacherSchedule(teacherId, semester);
        
        return ApiResult.success(schedule);
    }

    @Operation(summary = "导出Excel格式课表", description = "导出课表为Excel文件（.xlsx）")
    @PostMapping("/export/excel")
    @PreAuthorize("hasAuthority('edu:schedule:export')")
    public ResponseEntity<byte[]> exportToExcel(@RequestBody WeekScheduleVO schedule) {
        
        log.info("导出Excel格式课表");
        
        byte[] excelBytes = scheduleExportService.exportToExcel(schedule);
        
        String filename = schedule.getTitle() + "_" + schedule.getSemester() + ".xlsx";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", filename);
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(excelBytes);
    }

    @Operation(summary = "导出PDF格式课表", description = "导出课表为PDF文件（打印友好）")
    @PostMapping("/export/pdf")
    @PreAuthorize("hasAuthority('edu:schedule:export')")
    public ResponseEntity<byte[]> exportToPdf(@RequestBody WeekScheduleVO schedule) {
        
        log.info("导出PDF格式课表");
        
        byte[] pdfBytes = scheduleExportService.exportToPdf(schedule);
        
        String filename = schedule.getTitle() + "_" + schedule.getSemester() + ".pdf";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", filename);
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
    }

    @Operation(summary = "导出iCal格式课表", description = "导出课表为iCalendar格式（日历应用集成）")
    @PostMapping("/export/ical")
    @PreAuthorize("hasAuthority('edu:schedule:export')")
    public ResponseEntity<String> exportToICal(@RequestBody WeekScheduleVO schedule) {
        
        log.info("导出iCal格式课表");
        
        String iCalContent = scheduleExportService.exportToICal(schedule);
        
        String filename = schedule.getTitle() + "_" + schedule.getSemester() + ".ics";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/calendar"));
        headers.setContentDispositionFormData("attachment", filename);
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(iCalContent);
    }
}
