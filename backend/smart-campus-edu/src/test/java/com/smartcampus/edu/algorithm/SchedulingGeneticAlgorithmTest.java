package com.smartcampus.edu.algorithm;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.edu.entity.Classroom;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.entity.CourseSchedule;
import com.smartcampus.edu.mapper.EnrollmentMapper;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 智能排课遗传算法单元测试
 * 
 * @author BaSui
 * @date 2025-10-19
 * @description TDD开发 - 完善getEnrollmentCount()方法测试
 */
@Slf4j
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SchedulingGeneticAlgorithmTest extends BaseTest {

    private SchedulingGeneticAlgorithm algorithm;
    private List<Course> courses;
    private List<Classroom> classrooms;
    
    @Mock
    private EnrollmentMapper enrollmentMapper;
    
    private AutoCloseable closeable;

    @BeforeEach
    public void setUp() {
        super.setUp();
        closeable = MockitoAnnotations.openMocks(this);
        
        // 初始化算法
        algorithm = new SchedulingGeneticAlgorithm();
        algorithm.setEnrollmentMapper(enrollmentMapper);
        
        // 初始化课程数据（5门课程）
        courses = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Course course = new Course();
            course.setId((long) i);
            course.setCourseName("课程" + i);
            course.setCourseCode("CS00" + i);
            course.setCredit(3);
            course.setCapacity(100);
            course.setEnrolled(0);
            course.setTeacherId((long) i);
            course.setSemester("2025-1");
            courses.add(course);
        }
        
        // 初始化教室数据（3个教室）
        classrooms = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Classroom classroom = new Classroom();
            classroom.setId((long) i);
            classroom.setName("教室" + i);
            classroom.setBuilding("教学楼A");
            classroom.setCapacity(100);
            classrooms.add(classroom);
        }
        
        // 配置算法
        algorithm.setCourses(courses);
        algorithm.setClassrooms(classrooms);
        algorithm.setSemester("2025-1");
        algorithm.setPopulationSize(20);
        algorithm.setMaxGenerations(50);
        algorithm.setMutationRate(0.1);
        algorithm.setCrossoverRate(0.8);
    }
    
    @AfterEach
    void tearDown() throws Exception {
        if (closeable != null) {
            closeable.close();
        }
    }

    /**
     * 测试1：getEnrollmentCount() - 验证从数据库查询选课人数
     */
    @Test
    @Order(1)
    @DisplayName("1. getEnrollmentCount() - 验证从数据库查询选课人数")
    void testGetEnrollmentCount() {
        // Arrange
        Course course = courses.get(0);
        when(enrollmentMapper.countByCourseId(course.getId())).thenReturn(45);

        // Act
        int count = algorithm.getEnrollmentCount(course);

        // Assert
        assertEquals(45, count, "应该返回数据库查询的选课人数");
        verify(enrollmentMapper, times(1)).countByCourseId(course.getId());
        
        log.info("✅ 测试1通过：getEnrollmentCount()返回正确的选课人数={}", count);
    }

    /**
     * 测试2：getEnrollmentCount() - 验证课程ID为null时返回默认值
     */
    @Test
    @Order(2)
    @DisplayName("2. getEnrollmentCount() - 验证课程ID为null时返回默认值")
    void testGetEnrollmentCountWhenCourseIdNull() {
        // Arrange
        Course course = new Course();
        course.setId(null);

        // Act
        int count = algorithm.getEnrollmentCount(course);

        // Assert
        assertEquals(0, count, "课程ID为null时应返回0");
        verify(enrollmentMapper, never()).countByCourseId(any());
        
        log.info("✅ 测试2通过：课程ID为null时返回默认值0");
    }

    /**
     * 测试3：getEnrollmentCount() - 验证数据库返回0时的处理
     */
    @Test
    @Order(3)
    @DisplayName("3. getEnrollmentCount() - 验证数据库返回0时的处理")
    void testGetEnrollmentCountWhenZero() {
        // Arrange
        Course course = courses.get(0);
        when(enrollmentMapper.countByCourseId(course.getId())).thenReturn(0);

        // Act
        int count = algorithm.getEnrollmentCount(course);

        // Assert
        assertEquals(0, count, "数据库返回0时应返回0");
        verify(enrollmentMapper, times(1)).countByCourseId(course.getId());
        
        log.info("✅ 测试3通过：数据库返回0时正确处理");
    }

    /**
     * 测试4：基础排课功能 - 验证算法能够生成排课方案
     */
    @Test
    @Order(4)
    @DisplayName("4. 基础排课功能 - 验证算法能够生成排课方案")
    void testBasicScheduling() {
        // Arrange: Mock所有课程的选课人数
        for (Course course : courses) {
            when(enrollmentMapper.countByCourseId(course.getId())).thenReturn(50);
        }

        // Act
        SchedulingGeneticAlgorithm.Individual best = algorithm.evolve();

        // Assert
        assertNotNull(best, "最优解不能为null");
        assertNotNull(best.getSchedules(), "排课方案不能为null");
        assertEquals(5, best.getSchedules().size(), "应该生成5门课程的排课方案");
        assertTrue(best.getFitness() >= -100, "适应度应>=-100");
        
        log.info("✅ 测试4通过：基础排课功能正常，适应度={}", best.getFitness());
    }

    /**
     * 测试5：教室容量约束 - 验证算法能够检测容量不足
     */
    @Test
    @Order(5)
    @DisplayName("5. 教室容量约束 - 验证算法能够检测容量不足")
    void testClassroomCapacityConstraint() {
        // Arrange: Mock选课人数超过教室容量
        for (Course course : courses) {
            when(enrollmentMapper.countByCourseId(course.getId())).thenReturn(150); // 超过容量100
        }

        // Act
        SchedulingGeneticAlgorithm.Individual best = algorithm.evolve();

        // Assert
        assertNotNull(best, "最优解不能为null");
        assertTrue(best.getFitness() < 0, "存在容量约束违反时，适应度应<0");
        
        log.info("✅ 测试5通过：教室容量约束检测正常，适应度={}", best.getFitness());
    }

    /**
     * 测试6：评估函数 - 验证适应度计算
     */
    @Test
    @Order(6)
    @DisplayName("6. 评估函数 - 验证适应度计算")
    void testEvaluateFunction() {
        // Arrange: Mock选课人数
        for (Course course : courses) {
            when(enrollmentMapper.countByCourseId(course.getId())).thenReturn(50);
        }
        
        // 创建一个无冲突的排课方案
        List<CourseSchedule> schedules = new ArrayList<>();
        for (int i = 0; i < courses.size(); i++) {
            CourseSchedule schedule = new CourseSchedule();
            schedule.setCourseId(courses.get(i).getId());
            schedule.setClassroomId(classrooms.get(i % classrooms.size()).getId());
            schedule.setWeekDay(i + 1); // 不同的周几
            schedule.setSemester("2025-1");
            schedules.add(schedule);
        }
        
        SchedulingGeneticAlgorithm.Individual individual = 
            new SchedulingGeneticAlgorithm.Individual(schedules);

        // Act
        double fitness = algorithm.evaluate(individual);

        // Assert
        assertTrue(fitness >= 0, "无冲突的排课方案适应度应>=0");
        
        log.info("✅ 测试6通过：评估函数计算正确，适应度={}", fitness);
    }

    /**
     * 测试7：交叉操作 - 验证单点交叉
     */
    @Test
    @Order(7)
    @DisplayName("7. 交叉操作 - 验证单点交叉")
    void testCrossoverOperation() {
        // Arrange: 交叉操作不需要查询选课人数，所以不mock enrollmentMapper
        
        List<CourseSchedule> schedules1 = new ArrayList<>();
        List<CourseSchedule> schedules2 = new ArrayList<>();
        
        for (Course course : courses) {
            CourseSchedule s1 = new CourseSchedule();
            s1.setCourseId(course.getId());
            s1.setClassroomId(1L);
            schedules1.add(s1);
            
            CourseSchedule s2 = new CourseSchedule();
            s2.setCourseId(course.getId());
            s2.setClassroomId(2L);
            schedules2.add(s2);
        }
        
        SchedulingGeneticAlgorithm.Individual parent1 = 
            new SchedulingGeneticAlgorithm.Individual(schedules1);
        SchedulingGeneticAlgorithm.Individual parent2 = 
            new SchedulingGeneticAlgorithm.Individual(schedules2);

        // Act
        SchedulingGeneticAlgorithm.Individual child = algorithm.crossover(parent1, parent2);

        // Assert
        assertNotNull(child, "交叉生成的子代不能为null");
        assertEquals(5, child.getSchedules().size(), "子代应该有5门课程");
        
        log.info("✅ 测试7通过：交叉操作正常");
    }

    /**
     * 测试8：变异操作 - 验证随机变异
     */
    @Test
    @Order(8)
    @DisplayName("8. 变异操作 - 验证随机变异")
    void testMutationOperation() {
        // Arrange: 变异操作不需要查询选课人数，所以不mock enrollmentMapper
        
        List<CourseSchedule> schedules = new ArrayList<>();
        for (Course course : courses) {
            CourseSchedule s = new CourseSchedule();
            s.setCourseId(course.getId());
            s.setClassroomId(1L);
            schedules.add(s);
        }
        
        SchedulingGeneticAlgorithm.Individual individual = 
            new SchedulingGeneticAlgorithm.Individual(schedules);
        
        @SuppressWarnings("unused") // 预留变量，后续可验证变异是否修改了教室分配
        Long originalClassroomId = schedules.get(0).getClassroomId();

        // Act
        algorithm.mutate(individual);

        // Assert
        assertNotNull(individual.getSchedules(), "变异后的个体不能为null");
        assertEquals(5, individual.getSchedules().size(), "变异后应该仍有5门课程");
        // 变异可能改变某个基因（但不是每次都改变）
        
        log.info("✅ 测试8通过：变异操作正常");
    }

    /**
     * 测试9：算法性能测试 - 验证排课速度
     */
    @Test
    @Order(9)
    @DisplayName("9. 算法性能测试 - 验证排课速度")
    void testPerformance() {
        // Arrange: 扩展到20门课程
        courses.clear();
        for (int i = 1; i <= 20; i++) {
            Course course = new Course();
            course.setId((long) i);
            course.setCourseName("课程" + i);
            course.setCourseCode("CS0" + i);
            course.setCredit(3);
            course.setCapacity(100);
            course.setEnrolled(0);
            course.setTeacherId((long) i);
            course.setSemester("2025-1");
            courses.add(course);
            
            when(enrollmentMapper.countByCourseId((long) i)).thenReturn(50);
        }
        algorithm.setCourses(courses);

        // Act
        long startTime = System.currentTimeMillis();
        SchedulingGeneticAlgorithm.Individual best = algorithm.evolve();
        long duration = System.currentTimeMillis() - startTime;

        // Assert
        assertNotNull(best, "最优解不能为null");
        assertEquals(20, best.getSchedules().size(), "应该生成20门课程的排课方案");
        assertTrue(duration < 5000, "20门课程排课应<5秒（实际" + duration + "ms）");
        
        log.info("✅ 测试9通过：20门课程排课耗时{}ms，适应度={}", duration, best.getFitness());
    }
}
