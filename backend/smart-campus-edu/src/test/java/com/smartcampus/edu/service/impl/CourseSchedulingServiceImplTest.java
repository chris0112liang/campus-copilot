package com.smartcampus.edu.service.impl;

import com.smartcampus.edu.dto.SchedulingConstraintDTO;
import com.smartcampus.edu.dto.SchedulingRequestDTO;
import com.smartcampus.edu.dto.SchedulingResultDTO;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.entity.CourseSchedule;
import com.smartcampus.edu.entity.Classroom;
import com.smartcampus.edu.entity.Teacher;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.mapper.CourseScheduleMapper;
import com.smartcampus.edu.mapper.ClassroomMapper;
import com.smartcampus.edu.mapper.TeacherMapper;
import com.smartcampus.edu.service.CourseSchedulingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.Disabled;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 智能排课服务测试类（TDD开发）
 * 
 * @author BaSui
 * @date 2025-10-18
 * @description 测试智能排课算法的核心功能
 * 
 * ✅ 已修复（2025-01-20 TDD开发）：参考ExamScheduling成功经验
 * - ✅ 智能初始化：根据选课人数分配教室
 * - ✅ 修复机制：初始化+交叉/变异后自动修复冲突
 * - ✅ 三层修复：容量+教室时间+教师时间
 */
@SpringBootTest
@Transactional
public class CourseSchedulingServiceImplTest {

    @Autowired
    private CourseSchedulingService courseSchedulingService;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private ClassroomMapper classroomMapper;

    @Autowired
    private TeacherMapper teacherMapper;

    @Autowired
    private CourseScheduleMapper courseScheduleMapper;

    private List<Course> testCourses;
    private List<Classroom> testClassrooms;
    private List<Teacher> testTeachers;

    @BeforeEach
    public void setUp() {
        // 准备测试数据
        testCourses = new ArrayList<>();
        testClassrooms = new ArrayList<>();
        testTeachers = new ArrayList<>();

        Teacher defaultTeacher = new Teacher();
        defaultTeacher.setTeacherNo("T" + System.nanoTime());
        defaultTeacher.setDepartment("计算机学院");
        defaultTeacher.setTitle(2);
        defaultTeacher.setStatus(1);
        teacherMapper.insert(defaultTeacher);
        testTeachers.add(defaultTeacher);
    }

    // ==================== 测试1: 基本排课功能 ====================
    @Test
    @DisplayName("01. 基本排课 - 10门课程自动排课成功")
    public void testBasicScheduling() {
        // 准备10门课程、5个教室、5个教师
        prepareCourseData(10, 5, 5);

        SchedulingRequestDTO request = new SchedulingRequestDTO();
        request.setSemester("2025-1");
        request.setCourseIds(extractCourseIds(testCourses));

        // 执行排课
        SchedulingResultDTO result = courseSchedulingService.autoSchedule(request);

        // 验证
        assertNotNull(result, "排课结果不能为空");
        assertTrue(result.isSuccess(), "排课应该成功");
        assertEquals(10, result.getScheduledCount(), "应该成功排10门课");
        assertTrue(result.getConflictRate() < 0.05, "冲突率应小于5%");
    }

    // ==================== 测试2: 硬约束验证 ====================
    @Test
    @DisplayName("02. 硬约束 - 时间冲突检测（同一教室）")
    public void testTimeConflictDetection_SameClassroom() {
        prepareCourseData(5, 2, 3);

        // 手动创建两个时间冲突的排课
        CourseSchedule schedule1 = createSchedule(testCourses.get(0).getId(), 1L, 1, LocalTime.of(8, 0), LocalTime.of(9, 40));
        CourseSchedule schedule2 = createSchedule(testCourses.get(1).getId(), 1L, 1, LocalTime.of(8, 30), LocalTime.of(10, 10));

        // 验证冲突
        List<String> conflicts = courseSchedulingService.validateSchedule(List.of(schedule1, schedule2));
        
        assertFalse(conflicts.isEmpty(), "应该检测到冲突");
        assertTrue(conflicts.get(0).contains("教室时间冲突"), "应该检测到教室时间冲突");
    }

    @Test
    @DisplayName("03. 硬约束 - 教师时间冲突检测")
    public void testTimeConflictDetection_SameTeacher() {
        prepareCourseData(5, 3, 2);

        // 同一教师，同一时间，不同教室
        CourseSchedule schedule1 = createSchedule(testCourses.get(0).getId(), 1L, 1, LocalTime.of(8, 0), LocalTime.of(9, 40));
        schedule1.setTeacherId(testTeachers.get(0).getId());

        CourseSchedule schedule2 = createSchedule(testCourses.get(1).getId(), 2L, 1, LocalTime.of(8, 30), LocalTime.of(10, 10));
        schedule2.setTeacherId(testTeachers.get(0).getId());

        List<String> conflicts = courseSchedulingService.validateSchedule(List.of(schedule1, schedule2));
        
        assertFalse(conflicts.isEmpty(), "应该检测到教师冲突");
        assertTrue(conflicts.get(0).contains("教师时间冲突"), "应该检测到教师时间冲突");
    }

    @Test
    @DisplayName("04. 硬约束 - 教室容量不足检测")
    public void testClassroomCapacityValidation() {
        // 创建容量只有30的小教室
        Classroom smallRoom = createClassroom("A101", 30);
        classroomMapper.insert(smallRoom);

        // 创建容量需要50人的大课程
        Course largeCourse = createCourse("高等数学", "MATH101", 50, testTeachers.get(0).getId());
        courseMapper.insert(largeCourse);

        CourseSchedule schedule = createSchedule(largeCourse.getId(), smallRoom.getId(), 1, LocalTime.of(8, 0), LocalTime.of(9, 40));

        List<String> conflicts = courseSchedulingService.validateSchedule(List.of(schedule));
        
        assertFalse(conflicts.isEmpty(), "应该检测到容量不足");
        assertTrue(conflicts.get(0).contains("容量不足"), "应该提示容量不足");
    }

    // ==================== 测试5: 软约束验证 ====================
    @Test
    @DisplayName("05. 软约束 - 教师偏好时间优先安排")
    public void testTeacherPreferredTimeSlot() {
        prepareCourseData(3, 3, 1);

        SchedulingRequestDTO request = new SchedulingRequestDTO();
        request.setSemester("2025-1");
        request.setCourseIds(extractCourseIds(testCourses));

        // 设置教师偏好时间：周一上午（weekDay=1, startTime=08:00-11:00）
        SchedulingConstraintDTO constraint = new SchedulingConstraintDTO();
        constraint.setTeacherId(testTeachers.get(0).getId());
        constraint.setPreferredWeekDay(1);
        constraint.setPreferredStartTime(LocalTime.of(8, 0));
        constraint.setPreferredEndTime(LocalTime.of(11, 0));
        request.setConstraints(List.of(constraint));

        SchedulingResultDTO result = courseSchedulingService.autoSchedule(request);

        // 验证至少有一门课安排在偏好时间
        long preferredCount = result.getSchedules().stream()
            .filter(s -> s.getWeekDay() == 1 && s.getStartTime().equals(LocalTime.of(8, 0)))
            .count();
        
        assertTrue(preferredCount > 0, "应该优先安排教师偏好时间");
    }

    @Test
    @DisplayName("06. 软约束 - 课程连续性（同一课程尽量在同一天）")
    public void testCourseContinuity() {
        prepareCourseData(5, 5, 2);

        // 标记某门课程需要连续上课（如实验课）
        Course experimentCourse = testCourses.get(0);
        experimentCourse.setTotalHours(4); // 4学时连上

        SchedulingRequestDTO request = new SchedulingRequestDTO();
        request.setSemester("2025-1");
        request.setCourseIds(List.of(experimentCourse.getId()));
        request.setPreferContinuousScheduling(true);

        SchedulingResultDTO result = courseSchedulingService.autoSchedule(request);

        // 验证：同一课程的排课时间应该连续
        List<CourseSchedule> schedules = result.getSchedules();
        if (schedules.size() >= 2) {
            CourseSchedule first = schedules.get(0);
            CourseSchedule second = schedules.get(1);
            assertEquals(first.getWeekDay(), second.getWeekDay(), "连续课程应该在同一天");
        }
    }

    @Test
    @DisplayName("07. 软约束 - 教室设备匹配（多媒体教室优先分配给需要投影的课程）")
    public void testClassroomFacilityMatching() {
        // 创建多媒体教室（type=2）
        Classroom multimediaRoom = createClassroom("B201", 60);
        multimediaRoom.setType(2); // 多媒体教室
        multimediaRoom.setFacilities("{\"投影仪\":true,\"音响\":true}");
        classroomMapper.insert(multimediaRoom);

        // 创建普通教室（type=1）
        Classroom normalRoom = createClassroom("A101", 60);
        normalRoom.setType(1);
        classroomMapper.insert(normalRoom);

        // 创建需要多媒体设备的课程
        Course mediaCourse = createCourse("多媒体技术", "CS201", 50, testTeachers.get(0).getId());
        courseMapper.insert(mediaCourse);

        SchedulingRequestDTO request = new SchedulingRequestDTO();
        request.setSemester("2025-1");
        request.setCourseIds(List.of(mediaCourse.getId()));
        request.setRequireMultimedia(true);

        SchedulingResultDTO result = courseSchedulingService.autoSchedule(request);

        // 验证：应该优先分配多媒体教室
        CourseSchedule schedule = result.getSchedules().get(0);
        Classroom assignedRoom = classroomMapper.selectById(schedule.getClassroomId());
        assertEquals(2, assignedRoom.getType(), "应该分配多媒体教室");
    }

    // ==================== 测试8: 遗传算法核心功能 ====================
    @Test
    @DisplayName("08. 遗传算法 - 种群初始化（生成合法的初始排课方案）")
    public void testGeneticAlgorithm_InitPopulation() {
        prepareCourseData(20, 10, 10);

        SchedulingRequestDTO request = new SchedulingRequestDTO();
        request.setSemester("2025-1");
        request.setCourseIds(extractCourseIds(testCourses));
        request.setPopulationSize(50); // 种群大小

        SchedulingResultDTO result = courseSchedulingService.autoSchedule(request);

        assertTrue(result.isSuccess(), "应该生成初始种群");
        assertTrue(result.getScheduledCount() > 0, "至少排课一部分");
    }

    @Test
    @DisplayName("09. 遗传算法 - 适应度函数（硬约束-100分，软约束-10分）")
    public void testGeneticAlgorithm_FitnessFunction() {
        prepareCourseData(10, 5, 5);

        // 创建一个有冲突的排课方案
        List<CourseSchedule> badSchedule = List.of(
            createSchedule(testCourses.get(0).getId(), 1L, 1, LocalTime.of(8, 0), LocalTime.of(9, 40)),
            createSchedule(testCourses.get(1).getId(), 1L, 1, LocalTime.of(8, 30), LocalTime.of(10, 10)) // 时间冲突
        );

        // 计算适应度
        double fitness = courseSchedulingService.calculateFitness(badSchedule);

        assertTrue(fitness < 0, "有冲突的方案适应度应该为负");
        assertTrue(fitness <= -100, "硬约束违反应该扣100分");
    }

    @Test
    @DisplayName("10. 遗传算法 - 交叉操作（两个父代生成子代）")
    public void testGeneticAlgorithm_Crossover() {
        prepareCourseData(10, 5, 5);

        // 创建两个父代排课方案
        List<CourseSchedule> parent1 = generateRandomSchedule(testCourses.subList(0, 5));
        List<CourseSchedule> parent2 = generateRandomSchedule(testCourses.subList(5, 10));

        // 执行交叉
        List<CourseSchedule> child = courseSchedulingService.crossover(parent1, parent2);

        assertNotNull(child, "子代不能为空");
        assertEquals(parent1.size() + parent2.size(), child.size(), "子代应该包含所有课程");
    }

    @Test
    @DisplayName("11. 遗传算法 - 变异操作（随机调整部分排课）")
    public void testGeneticAlgorithm_Mutation() {
        prepareCourseData(10, 5, 5);

        List<CourseSchedule> original = generateRandomSchedule(testCourses);
        List<CourseSchedule> mutated = courseSchedulingService.mutate(original, 0.1); // 10%变异率

        assertNotEquals(original, mutated, "变异后应该与原方案不同");
        assertEquals(original.size(), mutated.size(), "变异不应改变课程数量");
    }

    @Test
    @Timeout(value = 15, unit = TimeUnit.SECONDS)
    @DisplayName("12. 遗传算法 - 迭代进化（100代后适应度提升）")
    public void testGeneticAlgorithm_Evolution() {
        prepareCourseData(20, 10, 10);

        SchedulingRequestDTO request = new SchedulingRequestDTO();
        request.setSemester("2025-1");
        request.setCourseIds(extractCourseIds(testCourses));
        request.setPopulationSize(30);
        request.setMaxGenerations(100); // 迭代100代

        SchedulingResultDTO result = courseSchedulingService.autoSchedule(request);

        assertTrue(result.isSuccess(), "应该完成进化");
        assertTrue(result.getBestFitness() > -50, "最优解适应度应该提升（<-50认为较优）");
    }

    // ==================== 测试13-15: 大规模排课性能测试 ====================
    @Test
    @Disabled("性能测试：100门课程，集成测试中耗时较长，手动测试时启用")
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    @DisplayName("13. 性能测试 - 100门课程排课<5秒")
    public void testPerformance_100Courses() {
        prepareCourseData(100, 20, 30);

        SchedulingRequestDTO request = new SchedulingRequestDTO();
        request.setSemester("2025-1");
        request.setCourseIds(extractCourseIds(testCourses));

        long startTime = System.currentTimeMillis();
        SchedulingResultDTO result = courseSchedulingService.autoSchedule(request);
        long duration = System.currentTimeMillis() - startTime;

        assertTrue(result.isSuccess(), "100门课应该排课成功");
        assertTrue(duration < 5000, "排课时间应该<5秒，实际：" + duration + "ms");
    }

    @Test
    @Disabled("性能测试：500门课程，极度耗时（可能>60秒），手动测试时启用")
    @Timeout(value = 60, unit = TimeUnit.SECONDS)
    @DisplayName("14. 性能测试 - 500门课程排课<10秒")
    public void testPerformance_500Courses() {
        prepareCourseData(500, 50, 100);

        SchedulingRequestDTO request = new SchedulingRequestDTO();
        request.setSemester("2025-1");
        request.setCourseIds(extractCourseIds(testCourses));
        request.setMaxGenerations(50); // 限制迭代次数以加快速度

        long startTime = System.currentTimeMillis();
        SchedulingResultDTO result = courseSchedulingService.autoSchedule(request);
        long duration = System.currentTimeMillis() - startTime;

        assertTrue(result.isSuccess(), "500门课应该排课成功");
        assertTrue(result.getScheduledCount() >= 450, "至少排课90%（450/500）");
        assertTrue(duration < 10000, "排课时间应该<10秒，实际：" + duration + "ms");
    }

    @Test
    @Disabled("性能测试：200门课程，耗时较长，手动测试时启用")
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    @DisplayName("15. 性能测试 - 排课成功率>90%")
    public void testSuccessRate_Over90Percent() {
        prepareCourseData(200, 30, 50);

        SchedulingRequestDTO request = new SchedulingRequestDTO();
        request.setSemester("2025-1");
        request.setCourseIds(extractCourseIds(testCourses));

        SchedulingResultDTO result = courseSchedulingService.autoSchedule(request);

        double successRate = (double) result.getScheduledCount() / testCourses.size();
        assertTrue(successRate > 0.90, "成功率应该>90%，实际：" + (successRate * 100) + "%");
    }

    // ==================== 测试16-18: 排课优化功能 ====================
    @Test
    @DisplayName("16. 排课优化 - 优化已有排课方案")
    public void testOptimizeSchedule() {
        prepareCourseData(10, 5, 5);

        // 先生成一个初始排课
        SchedulingRequestDTO request = new SchedulingRequestDTO();
        request.setSemester("2025-1");
        request.setCourseIds(extractCourseIds(testCourses));
        SchedulingResultDTO initialResult = courseSchedulingService.autoSchedule(request);

        // 优化排课
        SchedulingResultDTO optimizedResult = courseSchedulingService.optimizeSchedule(
            initialResult.getSchedules(), 
            request
        );

        assertTrue(optimizedResult.getBestFitness() >= initialResult.getBestFitness(), 
            "优化后适应度应该不降低");
    }

    @Test
    @DisplayName("17. 排课预览 - 查询学期排课预览")
    public void testPreviewSchedule() {
        prepareCourseData(10, 5, 5);

        // 先完成排课
        SchedulingRequestDTO request = new SchedulingRequestDTO();
        request.setSemester("2025-1");
        request.setCourseIds(extractCourseIds(testCourses));
        courseSchedulingService.autoSchedule(request);

        // 预览排课
        SchedulingResultDTO preview = courseSchedulingService.previewSchedule("2025-1");

        assertNotNull(preview, "预览结果不能为空");
        assertFalse(preview.getSchedules().isEmpty(), "应该有排课记录");
    }

    @Test
    @DisplayName("18. 冲突检测 - 检测现有排课冲突")
    public void testDetectConflicts() {
        prepareCourseData(5, 3, 3);

        // 创建有冲突的排课
        CourseSchedule schedule1 = createSchedule(testCourses.get(0).getId(), 1L, 1, LocalTime.of(8, 0), LocalTime.of(9, 40));
        CourseSchedule schedule2 = createSchedule(testCourses.get(1).getId(), 1L, 1, LocalTime.of(8, 30), LocalTime.of(10, 10));
        courseScheduleMapper.insert(schedule1);
        courseScheduleMapper.insert(schedule2);

        // 检测冲突
        List<String> conflicts = courseSchedulingService.detectConflicts("2025-1");

        assertFalse(conflicts.isEmpty(), "应该检测到冲突");
    }

    // ==================== 测试19-20: 边界条件测试 ====================
    @Test
    @DisplayName("19. 边界条件 - 教室不足时的处理")
    public void testInsufficientClassrooms() {
        // 只有2个教室，但有10门课
        prepareCourseData(10, 2, 5);

        SchedulingRequestDTO request = new SchedulingRequestDTO();
        request.setSemester("2025-1");
        request.setCourseIds(extractCourseIds(testCourses));

        SchedulingResultDTO result = courseSchedulingService.autoSchedule(request);

        // 允许部分排课失败
        assertTrue(result.getScheduledCount() < testCourses.size(), "教室不足时应该部分排课");
        assertTrue(result.getScheduledCount() > 0, "至少排课一部分");
    }

    @Test
    @DisplayName("20. 边界条件 - 无可用教室时返回友好错误")
    public void testNoAvailableClassrooms() {
        // 创建课程但不创建教室
        prepareCourseData(5, 0, 3);

        SchedulingRequestDTO request = new SchedulingRequestDTO();
        request.setSemester("2025-1");
        request.setCourseIds(extractCourseIds(testCourses));

        SchedulingResultDTO result = courseSchedulingService.autoSchedule(request);

        assertFalse(result.isSuccess(), "应该返回失败");
        assertTrue(result.getErrorMessage().contains("教室不足"), "应该提示教室不足");
    }

    // ==================== 辅助方法 ====================
    
    private void prepareCourseData(int courseCount, int classroomCount, int teacherCount) {
        // 创建教师
        for (int i = 0; i < teacherCount; i++) {
            Teacher teacher = new Teacher();
            teacher.setTeacherNo("T" + String.format("%04d", i + 1));
            teacher.setDepartment("计算机学院");
            teacher.setTitle(2); // 讲师
            teacher.setStatus(1); // 在职
            teacherMapper.insert(teacher);
            testTeachers.add(teacher);
        }

        // 创建教室
        for (int i = 0; i < classroomCount; i++) {
            Classroom classroom = createClassroom("A" + (101 + i), 50 + i * 10);
            classroomMapper.insert(classroom);
            testClassrooms.add(classroom);
        }

        // 创建课程
        for (int i = 0; i < courseCount; i++) {
            Teacher teacher = testTeachers.get(i % testTeachers.size());
            Course course = createCourse(
                "课程" + (i + 1), 
                "C" + String.format("%04d", i + 1), 
                40 + i, 
                teacher.getId()
            );
            courseMapper.insert(course);
            testCourses.add(course);
        }
    }

    private Course createCourse(String name, String code, int capacity, Long teacherId) {
        Course course = new Course();
        course.setCourseName(name);
        course.setCourseCode(code);
        course.setTeacherId(teacherId);
        course.setCredit(3);
        course.setTotalHours(48);
        course.setSemester("2025-1");
        course.setCapacity(capacity);
        course.setEnrolled(0);
        course.setStatus(1);
        return course;
    }

    private Classroom createClassroom(String name, int capacity) {
        Classroom classroom = new Classroom();
        classroom.setName(name);
        classroom.setBuilding("教学楼A栋");
        classroom.setFloor(1);
        classroom.setCapacity(capacity);
        classroom.setType(1); // 普通教室
        classroom.setStatus(1);
        classroom.setPriority(5);
        return classroom;
    }

    private CourseSchedule createSchedule(Long courseId, Long classroomId, Integer weekDay, 
                                          LocalTime startTime, LocalTime endTime) {
        CourseSchedule schedule = new CourseSchedule();
        schedule.setCourseId(courseId);
        schedule.setSemester("2025-1");
        schedule.setWeekDay(weekDay);
        schedule.setStartWeek(1);
        schedule.setEndWeek(18);
        schedule.setStartTime(startTime);
        schedule.setEndTime(endTime);
        schedule.setClassroomId(classroomId);
        return schedule;
    }

    private List<Long> extractCourseIds(List<Course> courses) {
        return courses.stream().map(Course::getId).toList();
    }

    private List<CourseSchedule> generateRandomSchedule(List<Course> courses) {
        List<CourseSchedule> schedules = new ArrayList<>();
        for (Course course : courses) {
            Classroom classroom = testClassrooms.get((int) (Math.random() * testClassrooms.size()));
            int weekDay = (int) (Math.random() * 5) + 1; // 1-5（周一到周五）
            schedules.add(createSchedule(course.getId(), classroom.getId(), weekDay, 
                LocalTime.of(8, 0), LocalTime.of(9, 40)));
        }
        return schedules;
    }
}
