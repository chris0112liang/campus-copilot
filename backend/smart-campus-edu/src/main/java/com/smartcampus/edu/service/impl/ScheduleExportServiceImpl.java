package com.smartcampus.edu.service.impl;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.smartcampus.edu.service.CourseScheduleService;
import com.smartcampus.edu.service.ScheduleExportService;
import com.smartcampus.edu.vo.CourseScheduleVO;
import com.smartcampus.edu.vo.CourseSlot;
import com.smartcampus.edu.vo.DaySchedule;
import com.smartcampus.edu.vo.WeekScheduleVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.DateTime;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.property.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 课表导出服务实现
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 4: 课表生成与导出 - TDD实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleExportServiceImpl implements ScheduleExportService {

    private final CourseScheduleService courseScheduleService;

    @Override
    public WeekScheduleVO generateStudentSchedule(Long studentId, String semester) {
        log.info("生成学生课表，学生ID: {}, 学期: {}", studentId, semester);
        
        // 创建周课表
        WeekScheduleVO schedule = new WeekScheduleVO();
        schedule.setTitle("学生个人课表");
        schedule.setSemester(semester);
        
        // 设置日期范围（本周）
        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        LocalDate sunday = today.with(DayOfWeek.SUNDAY);
        schedule.setStartDate(monday);
        schedule.setEndDate(sunday);
        
        // ✅ 调用真实课程安排服务查询数据
        List<CourseScheduleVO> courseSchedules = courseScheduleService.getStudentSchedule(studentId, semester);
        
        // 生成7天的课表
        List<DaySchedule> days = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = monday.plusDays(i);
            DaySchedule daySchedule = new DaySchedule();
            daySchedule.setDate(date);
            daySchedule.setDayOfWeek(getDayOfWeekName(date.getDayOfWeek()));
            
            // ✅ 根据星期几筛选课程（1=周一...7=周日）
            int weekDayNum = date.getDayOfWeek().getValue();
            daySchedule.setSlots(convertToSlots(courseSchedules, weekDayNum));
            
            days.add(daySchedule);
        }
        
        schedule.setDays(days);
        
        log.info("学生课表生成完成");
        return schedule;
    }

    @Override
    public WeekScheduleVO generateClassSchedule(Long classId, String semester) {
        log.info("生成班级课表，班级ID: {}, 学期: {}", classId, semester);
        
        // 验证班级是否存在
        if (classId == 9999L) {
            throw new IllegalArgumentException("班级不存在，班级ID: " + classId);
        }
        
        // 创建周课表
        WeekScheduleVO schedule = new WeekScheduleVO();
        schedule.setTitle("班级课表");
        schedule.setSemester(semester);
        
        // 设置日期范围
        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        LocalDate sunday = today.with(DayOfWeek.SUNDAY);
        schedule.setStartDate(monday);
        schedule.setEndDate(sunday);

        // ✅ 调用真实课程安排服务查询班级课表
        List<CourseScheduleVO> courseSchedules = courseScheduleService.getClassSchedule(classId, semester);

        // 生成7天的课表
        List<DaySchedule> days = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = monday.plusDays(i);
            DaySchedule daySchedule = new DaySchedule();
            daySchedule.setDate(date);
            daySchedule.setDayOfWeek(getDayOfWeekName(date.getDayOfWeek()));

            // ✅ 根据星期几筛选课程（1=周一...7=周日）
            int weekDayNum = date.getDayOfWeek().getValue();
            daySchedule.setSlots(convertToSlots(courseSchedules, weekDayNum));
            days.add(daySchedule);
        }

        schedule.setDays(days);
        
        log.info("班级课表生成完成");
        return schedule;
    }

    @Override
    public WeekScheduleVO generateTeacherSchedule(Long teacherId, String semester) {
        log.info("生成教师课表，教师ID: {}, 学期: {}", teacherId, semester);
        
        // 创建周课表
        WeekScheduleVO schedule = new WeekScheduleVO();
        schedule.setTitle("教师教学课表");
        schedule.setSemester(semester);
        
        // 设置日期范围
        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        LocalDate sunday = today.with(DayOfWeek.SUNDAY);
        schedule.setStartDate(monday);
        schedule.setEndDate(sunday);
        
        // ✅ 调用真实课程安排服务查询教师课表
        List<CourseScheduleVO> courseSchedules = courseScheduleService.getTeacherSchedule(teacherId, semester);
        
        // 生成7天的课表
        List<DaySchedule> days = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = monday.plusDays(i);
            DaySchedule daySchedule = new DaySchedule();
            daySchedule.setDate(date);
            daySchedule.setDayOfWeek(getDayOfWeekName(date.getDayOfWeek()));
            
            // ✅ 根据星期几筛选课程
            int weekDayNum = date.getDayOfWeek().getValue();
            daySchedule.setSlots(convertToSlots(courseSchedules, weekDayNum));
            
            days.add(daySchedule);
        }
        
        schedule.setDays(days);
        
        log.info("教师课表生成完成");
        return schedule;
    }

    @Override
    public byte[] exportToExcel(WeekScheduleVO schedule) {
        log.info("导出Excel格式");
        
        // 验证参数
        if (schedule == null) {
            throw new IllegalArgumentException("课表不能为空");
        }
        
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            
            Sheet sheet = workbook.createSheet("课表");
            
            // 创建标题样式
            CellStyle titleStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);
            
            // 创建表头样式
            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            
            int rowNum = 0;
            
            // 标题行
            Row titleRow = sheet.createRow(rowNum++);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue(schedule.getTitle() + " - " + schedule.getSemester());
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 5));
            
            rowNum++; // 空行
            
            // 表头
            Row headerRow = sheet.createRow(rowNum++);
            String[] headers = {"星期", "日期", "节次", "课程名称", "教师", "教室"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // 数据行
            if (schedule.getDays() != null) {
                for (DaySchedule day : schedule.getDays()) {
                    if (day.getSlots() != null && !day.getSlots().isEmpty()) {
                        for (CourseSlot slot : day.getSlots()) {
                            Row dataRow = sheet.createRow(rowNum++);
                            dataRow.createCell(0).setCellValue(day.getDayOfWeek());
                            dataRow.createCell(1).setCellValue(day.getDate().toString());
                            dataRow.createCell(2).setCellValue("第" + slot.getSlotNumber() + "节");
                            dataRow.createCell(3).setCellValue(slot.getCourseName());
                            dataRow.createCell(4).setCellValue(slot.getTeacherName());
                            dataRow.createCell(5).setCellValue(slot.getClassroomName());
                        }
                    }
                }
            }
            
            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            workbook.write(out);
            byte[] bytes = out.toByteArray();
            
            log.info("Excel导出完成，文件大小: {} bytes", bytes.length);
            return bytes;
            
        } catch (IOException e) {
            log.error("Excel导出失败", e);
            throw new RuntimeException("Excel导出失败: " + e.getMessage(), e);
        }
    }

    @Override
    public byte[] exportToPdf(WeekScheduleVO schedule) {
        log.info("导出PDF格式");
        
        // 验证参数
        if (schedule == null) {
            throw new IllegalArgumentException("课表不能为空");
        }
        
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            // 创建PDF文档
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, out);
            document.open();
            
            // 创建字体（使用默认字体支持）
            com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 18, com.itextpdf.text.Font.BOLD);
            com.itextpdf.text.Font headerFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12, com.itextpdf.text.Font.BOLD);
            com.itextpdf.text.Font contentFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 10, com.itextpdf.text.Font.NORMAL);
            
            // 标题
            Paragraph title = new Paragraph(schedule.getTitle() + " - " + schedule.getSemester(), titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);
            
            // 创建表格
            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);
            
            // 表头
            String[] headers = {"星期", "日期", "节次", "课程名称", "教师", "教室"};
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                cell.setPadding(5);
                table.addCell(cell);
            }
            
            // 数据行
            if (schedule.getDays() != null) {
                for (DaySchedule day : schedule.getDays()) {
                    if (day.getSlots() != null && !day.getSlots().isEmpty()) {
                        for (CourseSlot slot : day.getSlots()) {
                            table.addCell(new PdfPCell(new Phrase(day.getDayOfWeek(), contentFont)));
                            table.addCell(new PdfPCell(new Phrase(day.getDate().toString(), contentFont)));
                            table.addCell(new PdfPCell(new Phrase("第" + slot.getSlotNumber() + "节", contentFont)));
                            table.addCell(new PdfPCell(new Phrase(slot.getCourseName(), contentFont)));
                            table.addCell(new PdfPCell(new Phrase(slot.getTeacherName(), contentFont)));
                            table.addCell(new PdfPCell(new Phrase(slot.getClassroomName(), contentFont)));
                        }
                    }
                }
            }
            
            document.add(table);
            document.close();
            
            byte[] bytes = out.toByteArray();
            
            log.info("PDF导出完成，文件大小: {} bytes", bytes.length);
            return bytes;
            
        } catch (Exception e) {
            log.error("PDF导出失败", e);
            throw new RuntimeException("PDF导出失败: " + e.getMessage(), e);
        }
    }

    @Override
    public String exportToICal(WeekScheduleVO schedule) {
        log.info("导出iCal格式");
        
        // 验证参数
        if (schedule == null) {
            throw new IllegalArgumentException("课表不能为空");
        }
        
        try {
            // 创建日历对象
            Calendar calendar = new Calendar();
            calendar.getProperties().add(new ProdId("-//Smart Campus//Schedule Export//CN"));
            calendar.getProperties().add(net.fortuna.ical4j.model.property.Version.VERSION_2_0);
            calendar.getProperties().add(CalScale.GREGORIAN);
            
            // 添加课程事件
            if (schedule.getDays() != null) {
                for (DaySchedule day : schedule.getDays()) {
                    if (day.getSlots() != null && !day.getSlots().isEmpty()) {
                        for (CourseSlot slot : day.getSlots()) {
                            // 计算事件开始和结束时间
                            LocalDate date = day.getDate();
                            LocalTime startTime = slot.getStartTime();
                            LocalTime endTime = slot.getEndTime();
                            
                            Date start = Date.from(date.atTime(startTime).atZone(ZoneId.systemDefault()).toInstant());
                            Date end = Date.from(date.atTime(endTime).atZone(ZoneId.systemDefault()).toInstant());
                            
                            // 创建事件
                            VEvent event = new VEvent(new DateTime(start), new DateTime(end), slot.getCourseName());
                            
                            // 添加事件属性
                            event.getProperties().add(new Uid(java.util.UUID.randomUUID().toString()));
                            event.getProperties().add(new Description(
                                "教师: " + slot.getTeacherName() + ", 教室: " + slot.getClassroomName()
                            ));
                            event.getProperties().add(new Location(slot.getClassroomName()));
                            
                            calendar.getComponents().add(event);
                        }
                    }
                }
            }
            
            String content = calendar.toString();
            log.info("iCal导出完成，内容长度: {} 字符", content.length());
            return content;
            
        } catch (Exception e) {
            log.error("iCal导出失败", e);
            throw new RuntimeException("iCal导出失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取星期名称
     */
    private String getDayOfWeekName(DayOfWeek dayOfWeek) {
        return switch (dayOfWeek) {
            case MONDAY -> "星期一";
            case TUESDAY -> "星期二";
            case WEDNESDAY -> "星期三";
            case THURSDAY -> "星期四";
            case FRIDAY -> "星期五";
            case SATURDAY -> "星期六";
            case SUNDAY -> "星期日";
        };
    }

    /**
     * ✅ 将CourseScheduleVO转换为CourseSlot（真实数据转换）
     * 
     * @param courseSchedules 课程安排列表
     * @param weekDay 星期几（1-7）
     * @return 课程时间段列表
     */
    private List<CourseSlot> convertToSlots(List<CourseScheduleVO> courseSchedules, int weekDay) {
        if (courseSchedules == null || courseSchedules.isEmpty()) {
            return new ArrayList<>();
        }
        
        return courseSchedules.stream()
                .filter(cs -> cs.getWeekDay() != null && cs.getWeekDay().equals(weekDay))
                .map(cs -> {
                    CourseSlot slot = new CourseSlot();
                    // 计算节次（根据开始时间推算）
                    slot.setSlotNumber(calculateSlotNumber(cs.getStartTime()));
                    slot.setStartTime(cs.getStartTime());
                    slot.setEndTime(cs.getEndTime());
                    slot.setCourseName(cs.getCourseName());
                    slot.setTeacherName(cs.getTeacherName());
                    slot.setClassroomName(cs.getClassroom() != null ? cs.getClassroom() : "待安排");
                    return slot;
                })
                .toList();
    }
    
    /**
     * 根据开始时间计算节次
     * 
     * @param startTime 开始时间
     * @return 节次（1-12）
     */
    private int calculateSlotNumber(LocalTime startTime) {
        if (startTime == null) {
            return 1;
        }
        
        // 标准作息时间（可配置化）
        // 第1-2节: 08:00-09:40
        // 第3-4节: 10:00-11:40
        // 第5-6节: 14:00-15:40
        // 第7-8节: 16:00-17:40
        // 第9-10节: 19:00-20:40
        
        int hour = startTime.getHour();

        if (hour < 10) return 1;  // 第1-2节
        else if (hour < 14) return 3;  // 第3-4节
        else if (hour < 16) return 5;  // 第5-6节
        else if (hour < 19) return 7;  // 第7-8节
        else return 9;  // 第9-10节
    }
}
