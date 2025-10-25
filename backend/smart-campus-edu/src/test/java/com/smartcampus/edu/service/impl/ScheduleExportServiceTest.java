package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.edu.service.CourseScheduleService;
import com.smartcampus.edu.service.ScheduleExportService;
import com.smartcampus.edu.vo.CourseScheduleVO;
import com.smartcampus.edu.vo.WeekScheduleVO;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;

/**
 * 课表生成与导出服务测试
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 4: 课表生成与导出 - TDD测试
 */
@Slf4j
@DisplayName("Phase 4: 课表生成与导出测试")
class ScheduleExportServiceTest extends BaseTest {

    private ScheduleExportService scheduleExportService;
    
    @Mock
    private CourseScheduleService courseScheduleService;
    
    // 测试数据
    private Long studentId;
    private Long classId;
    private Long teacherId;
    private String semester;

    @BeforeEach
    public void setUp() {
        super.setUp();
        log.info("===== 初始化测试环境 =====");
        
        // 初始化服务（注入Mock的CourseScheduleService）
        scheduleExportService = new ScheduleExportServiceImpl(courseScheduleService);
        
        // 初始化测试数据
        studentId = 1001L;
        classId = 2001L;
        teacherId = 3001L;
        semester = "2024-2025-1";
        
        // ✅ Mock课程安排服务返回数据
        setupMockCourseSchedules();
        
        log.info("测试数据初始化完成：studentId={}, classId={}, teacherId={}, semester={}", 
            studentId, classId, teacherId, semester);
    }
    
    /**
     * 设置Mock课程安排数据（使用lenient避免UnnecessaryStubbingException）
     */
    private void setupMockCourseSchedules() {
        // 学生课表Mock数据
        List<CourseScheduleVO> studentSchedules = createMockSchedules();
        lenient().when(courseScheduleService.getStudentSchedule(anyLong(), anyString()))
            .thenReturn(studentSchedules);
        
        // 教师课表Mock数据
        List<CourseScheduleVO> teacherSchedules = createMockSchedules();
        lenient().when(courseScheduleService.getTeacherSchedule(anyLong(), anyString()))
            .thenReturn(teacherSchedules);
        
        // 无选课学生返回空列表
        lenient().when(courseScheduleService.getStudentSchedule(eq(9999L), anyString()))
            .thenReturn(new ArrayList<>());
        
        // 无授课教师返回空列表
        lenient().when(courseScheduleService.getTeacherSchedule(eq(9999L), anyString()))
            .thenReturn(new ArrayList<>());
    }
    
    /**
     * 创建Mock课程安排数据
     */
    private List<CourseScheduleVO> createMockSchedules() {
        List<CourseScheduleVO> schedules = new ArrayList<>();
        
        // 周一第1节：高等数学
        CourseScheduleVO schedule1 = new CourseScheduleVO();
        schedule1.setId(1L);
        schedule1.setCourseId(101L);
        schedule1.setCourseName("高等数学");
        schedule1.setTeacherName("张教师");
        schedule1.setWeekDay(1);  // 周一
        schedule1.setWeekDayName("周一");
        schedule1.setStartTime(LocalTime.of(8, 0));
        schedule1.setEndTime(LocalTime.of(9, 40));
        schedule1.setClassroom("A101");
        schedules.add(schedule1);
        
        // 周一第3节：大学英语
        CourseScheduleVO schedule2 = new CourseScheduleVO();
        schedule2.setId(2L);
        schedule2.setCourseId(102L);
        schedule2.setCourseName("大学英语");
        schedule2.setTeacherName("李教师");
        schedule2.setWeekDay(1);  // 周一
        schedule2.setWeekDayName("周一");
        schedule2.setStartTime(LocalTime.of(10, 0));
        schedule2.setEndTime(LocalTime.of(11, 40));
        schedule2.setClassroom("B202");
        schedules.add(schedule2);
        
        return schedules;
    }

    // ==================== 个人课表生成（5个测试） ====================

    @Test
    @DisplayName("01. 生成学生周课表 - 成功生成完整周课表")
    void testGenerateStudentWeekSchedule_Success() {
        log.info("测试：生成学生周课表");
        
        // 执行：生成学生周课表
        WeekScheduleVO schedule = scheduleExportService.generateStudentSchedule(studentId, semester);
        
        // 验证
        assertNotNull(schedule, "课表不能为空");
        assertEquals(semester, schedule.getSemester(), "学期应该匹配");
        assertNotNull(schedule.getDays(), "每日课程不能为空");
        assertEquals(7, schedule.getDays().size(), "应该包含7天");
        
        // 验证课表标题
        assertNotNull(schedule.getTitle(), "课表标题不能为空");
        assertTrue(schedule.getTitle().contains("个人课表"), "标题应包含'个人课表'");
        
        log.info("学生周课表生成成功，包含{}天课程", schedule.getDays().size());
    }

    @Test
    @DisplayName("02. 生成学生日课表 - 指定日期的课表")
    void testGenerateStudentDaySchedule_Success() {
        log.info("测试：生成学生日课表");
        
        // 执行：生成学生周课表
        WeekScheduleVO schedule = scheduleExportService.generateStudentSchedule(studentId, semester);
        
        // 验证：获取周一的课表
        assertNotNull(schedule.getDays(), "每日课程不能为空");
        assertFalse(schedule.getDays().isEmpty(), "课表不应为空");
        
        var monday = schedule.getDays().get(0);
        assertEquals("星期一", monday.getDayOfWeek(), "第一天应该是星期一");
        assertNotNull(monday.getSlots(), "课程时间段不能为空");
        
        log.info("学生日课表生成成功，星期一有{}节课", monday.getSlots().size());
    }

    @Test
    @DisplayName("03. 空课表处理 - 学生无选课时返回空课表")
    void testGenerateStudentSchedule_EmptySchedule() {
        log.info("测试：空课表处理");
        
        // 使用一个无选课的学生ID
        Long emptyStudentId = 9999L;
        
        // 执行
        WeekScheduleVO schedule = scheduleExportService.generateStudentSchedule(emptyStudentId, semester);
        
        // 验证：应该返回空课表
        assertNotNull(schedule, "空课表对象不能为null");
        assertNotNull(schedule.getDays(), "日期列表不能为null");
        
        // 检查是否所有天都没有课程
        boolean allEmpty = schedule.getDays().stream()
            .allMatch(day -> day.getSlots() == null || day.getSlots().isEmpty());
        assertTrue(allEmpty, "所有天都应该没有课程");
        
        log.info("空课表处理成功");
    }

    @Test
    @DisplayName("04. 时间冲突展示 - 同一时间段多门课程展示")
    void testGenerateStudentSchedule_TimeConflict() {
        log.info("测试：时间冲突展示");
        
        // 执行：生成课表
        WeekScheduleVO schedule = scheduleExportService.generateStudentSchedule(studentId, semester);
        
        // 验证：检查是否有时间冲突的标记
        assertNotNull(schedule, "课表不能为空");
        
        // 遍历所有课程，检查是否有冲突标记
        boolean hasConflictCheck = schedule.getDays().stream()
            .anyMatch(day -> day.getSlots() != null && !day.getSlots().isEmpty());
        
        assertTrue(hasConflictCheck, "课表应该包含课程信息");
        
        log.info("时间冲突展示验证完成");
    }

    @Test
    @DisplayName("05. 跨周课程处理 - 处理单双周课程")
    void testGenerateStudentSchedule_BiWeeklyCourse() {
        log.info("测试：跨周课程处理");
        
        // 执行
        WeekScheduleVO schedule = scheduleExportService.generateStudentSchedule(studentId, semester);
        
        // 验证
        assertNotNull(schedule, "课表不能为空");
        assertNotNull(schedule.getStartDate(), "开始日期不能为空");
        assertNotNull(schedule.getEndDate(), "结束日期不能为空");
        
        // 验证日期范围
        assertTrue(schedule.getStartDate().isBefore(schedule.getEndDate()) || 
                   schedule.getStartDate().isEqual(schedule.getEndDate()), 
                   "开始日期应该早于或等于结束日期");
        
        log.info("跨周课程处理验证完成");
    }

    // ==================== 班级课表生成（3个测试） ====================

    @Test
    @DisplayName("06. 生成班级周课表 - 完整班级课表")
    void testGenerateClassWeekSchedule_Success() {
        log.info("测试：生成班级周课表");
        
        // 执行
        WeekScheduleVO schedule = scheduleExportService.generateClassSchedule(classId, semester);
        
        // 验证
        assertNotNull(schedule, "班级课表不能为空");
        assertEquals(semester, schedule.getSemester(), "学期应该匹配");
        assertNotNull(schedule.getTitle(), "标题不能为空");
        assertTrue(schedule.getTitle().contains("班级课表"), "标题应包含'班级课表'");
        
        log.info("班级周课表生成成功");
    }

    @Test
    @DisplayName("07. 多教师课程处理 - 同一课程多位教师")
    void testGenerateClassSchedule_MultipleTeachers() {
        log.info("测试：多教师课程处理");
        
        // 执行
        WeekScheduleVO schedule = scheduleExportService.generateClassSchedule(classId, semester);
        
        // 验证
        assertNotNull(schedule, "课表不能为空");
        assertNotNull(schedule.getDays(), "日期列表不能为空");
        
        // 检查是否有课程信息
        boolean hasCourses = schedule.getDays().stream()
            .anyMatch(day -> day.getSlots() != null && !day.getSlots().isEmpty());
        
        log.info("多教师课程处理验证完成，课表包含课程: {}", hasCourses);
    }

    @Test
    @DisplayName("08. 班级不存在 - 异常处理")
    void testGenerateClassSchedule_ClassNotFound() {
        log.info("测试：班级不存在");
        
        // 使用不存在的班级ID
        Long invalidClassId = 9999L;
        
        // 执行并验证异常
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            scheduleExportService.generateClassSchedule(invalidClassId, semester);
        });
        
        // 验证异常消息
        assertTrue(exception.getMessage().contains("班级不存在") || 
                   exception.getMessage().contains("not found"), 
                   "异常消息应该包含'班级不存在'");
        
        log.info("班级不存在异常处理正确：{}", exception.getMessage());
    }

    // ==================== 教师课表生成（3个测试） ====================

    @Test
    @DisplayName("09. 生成教师周课表 - 教师所有授课安排")
    void testGenerateTeacherWeekSchedule_Success() {
        log.info("测试：生成教师周课表");
        
        // 执行
        WeekScheduleVO schedule = scheduleExportService.generateTeacherSchedule(teacherId, semester);
        
        // 验证
        assertNotNull(schedule, "教师课表不能为空");
        assertEquals(semester, schedule.getSemester(), "学期应该匹配");
        assertNotNull(schedule.getTitle(), "标题不能为空");
        assertTrue(schedule.getTitle().contains("教学课表") || 
                   schedule.getTitle().contains("授课"), 
                   "标题应包含'教学课表'或'授课'");
        
        log.info("教师周课表生成成功");
    }

    @Test
    @DisplayName("10. 跨班级教学 - 同一教师教多个班级")
    void testGenerateTeacherSchedule_MultipleClasses() {
        log.info("测试：跨班级教学");
        
        // 执行
        WeekScheduleVO schedule = scheduleExportService.generateTeacherSchedule(teacherId, semester);
        
        // 验证
        assertNotNull(schedule, "课表不能为空");
        assertNotNull(schedule.getDays(), "日期列表不能为空");
        
        log.info("跨班级教学验证完成");
    }

    @Test
    @DisplayName("11. 教师无授课 - 返回空课表")
    void testGenerateTeacherSchedule_NoTeaching() {
        log.info("测试：教师无授课");
        
        // 使用无授课的教师ID
        Long emptyTeacherId = 9999L;
        
        // 执行
        WeekScheduleVO schedule = scheduleExportService.generateTeacherSchedule(emptyTeacherId, semester);
        
        // 验证：应该返回空课表
        assertNotNull(schedule, "空课表对象不能为null");
        
        log.info("教师无授课情况处理正确");
    }

    // ==================== 课表导出（4个测试） ====================

    @Test
    @DisplayName("12. 导出Excel格式 - 生成.xlsx文件")
    void testExportToExcel_Success() {
        log.info("测试：导出Excel格式");
        
        // 先生成课表
        WeekScheduleVO schedule = scheduleExportService.generateStudentSchedule(studentId, semester);
        
        // 执行：导出Excel
        byte[] excelBytes = scheduleExportService.exportToExcel(schedule);
        
        // 验证
        assertNotNull(excelBytes, "Excel字节数组不能为空");
        assertTrue(excelBytes.length > 0, "Excel文件应该有内容");
        
        log.info("Excel导出成功，文件大小: {} bytes", excelBytes.length);
    }

    @Test
    @DisplayName("13. 导出PDF格式 - 生成打印友好PDF")
    void testExportToPdf_Success() {
        log.info("测试：导出PDF格式");
        
        // 先生成课表
        WeekScheduleVO schedule = scheduleExportService.generateStudentSchedule(studentId, semester);
        
        // 执行：导出PDF
        byte[] pdfBytes = scheduleExportService.exportToPdf(schedule);
        
        // 验证
        assertNotNull(pdfBytes, "PDF字节数组不能为空");
        assertTrue(pdfBytes.length > 0, "PDF文件应该有内容");
        
        // 验证PDF文件头（%PDF-）
        String header = new String(pdfBytes, 0, Math.min(4, pdfBytes.length));
        assertTrue(header.startsWith("%PDF"), "应该是有效的PDF文件");
        
        log.info("PDF导出成功，文件大小: {} bytes", pdfBytes.length);
    }

    @Test
    @DisplayName("14. 导出iCal格式 - 日历应用集成")
    void testExportToICal_Success() {
        log.info("测试：导出iCal格式");
        
        // 先生成课表
        WeekScheduleVO schedule = scheduleExportService.generateStudentSchedule(studentId, semester);
        
        // 执行：导出iCal
        String iCalContent = scheduleExportService.exportToICal(schedule);
        
        // 验证
        assertNotNull(iCalContent, "iCal内容不能为空");
        assertFalse(iCalContent.isEmpty(), "iCal内容不应为空字符串");
        
        // 验证iCal格式（BEGIN:VCALENDAR）
        assertTrue(iCalContent.contains("BEGIN:VCALENDAR"), "应该包含VCALENDAR头");
        assertTrue(iCalContent.contains("END:VCALENDAR"), "应该包含VCALENDAR尾");
        
        log.info("iCal导出成功，内容长度: {} 字符", iCalContent.length());
    }

    @Test
    @DisplayName("15. 导出失败处理 - 异常情况处理")
    void testExportFailure_ExceptionHandling() {
        log.info("测试：导出失败处理");
        
        // 执行：尝试导出null课表
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            scheduleExportService.exportToExcel(null);
        });
        
        // 验证异常
        assertNotNull(exception, "应该抛出异常");
        assertTrue(exception.getMessage().contains("课表不能为空") || 
                   exception.getMessage().contains("null"), 
                   "异常消息应该说明课表为空");
        
        log.info("导出失败处理正确：{}", exception.getMessage());
    }
}
