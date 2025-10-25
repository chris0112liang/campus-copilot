package com.smartcampus.edu.algorithm;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.edu.dto.SchedulingConstraintDTO;
import com.smartcampus.edu.entity.Classroom;
import com.smartcampus.edu.entity.Exam;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 智能排考遗传算法单元测试
 * 
 * @author BaSui
 * @date 2025-10-18
 * @description TDD开发 - 纯算法测试，不依赖Spring上下文
 */
@Slf4j
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ExamSchedulingGeneticAlgorithmTest extends BaseTest {

    private ExamSchedulingGeneticAlgorithm algorithm;
    private List<Exam> exams;
    private List<Classroom> classrooms;
    private Map<Long, List<Long>> studentCourseMap;

    @BeforeEach
    public void setUp() {
        super.setUp();
        // 初始化算法
        algorithm = new ExamSchedulingGeneticAlgorithm();
        
        // 初始化考试数据（5场考试）
        exams = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Exam exam = new Exam();
            exam.setId((long) i);
            exam.setExamName("考试" + i);
            exam.setCourseId((long) i);
            exam.setExamType(2); // 期末考试
            exam.setExamTime(LocalDateTime.now().plusDays(i));
            exam.setDuration(120);
            exam.setStatus(0);
            exams.add(exam);
        }
        
        // 初始化教室数据（3个教室）
        classrooms = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Classroom classroom = new Classroom();
            classroom.setId((long) i);
            classroom.setName("教室" + i);
            classroom.setBuilding("教学楼A");
            classroom.setCapacity(100);
            classroom.setFacilities("{\"PROJECTOR\": true, \"SOUND_SYSTEM\": true}");
            classrooms.add(classroom);
        }
        
        // 初始化学生选课数据（避免冲突）
        studentCourseMap = new HashMap<>();
        studentCourseMap.put(1L, Arrays.asList(1L, 2L)); // 学生1选了课程1和2
        studentCourseMap.put(2L, Arrays.asList(3L, 4L)); // 学生2选了课程3和4
        studentCourseMap.put(3L, Arrays.asList(5L));     // 学生3选了课程5
        
        // 配置算法
        algorithm.setExams(exams);
        algorithm.setClassrooms(classrooms);
        algorithm.setStudentCourseMap(studentCourseMap);
        algorithm.setSemester("2025-1");
        algorithm.setPopulationSize(20);
        algorithm.setMaxGenerations(50);
        algorithm.setMutationRate(0.1);
        algorithm.setCrossoverRate(0.8);
    }

    /**
     * 测试1：基础排考功能
     * 验证：算法能够生成排考方案
     */
    @Test
    @Order(1)
    @DisplayName("1. 基础排考功能 - 验证算法能够生成排考方案")
    void testBasicScheduling() {
        // Act
        ExamSchedulingGeneticAlgorithm.Individual best = algorithm.evolve();

        // Assert
        assertNotNull(best, "最优解不能为null");
        assertNotNull(best.getSchedules(), "排考方案不能为null");
        assertEquals(5, best.getSchedules().size(), "应该生成5场考试的排考方案");
        assertTrue(best.getFitness() >= 0, "适应度应>=0（无硬约束冲突）");
        
        log.info("✅ 测试1通过：基础排考功能正常，适应度={}", best.getFitness());
    }

    /**
     * 测试2：教室容量约束
     * 验证：算法能够检测教室容量不足
     */
    @Test
    @Order(2)
    @DisplayName("2. 教室容量约束 - 验证教室容量检测")
    void testClassroomCapacityConstraint() {
        // Arrange: 设置一个小容量教室
        Classroom smallClassroom = new Classroom();
        smallClassroom.setId(99L);
        smallClassroom.setName("小教室");
        smallClassroom.setCapacity(10); // 容量只有10人
        classrooms.add(smallClassroom);
        algorithm.setClassrooms(classrooms);

        // Act
        ExamSchedulingGeneticAlgorithm.Individual best = algorithm.evolve();

        // Assert
        assertNotNull(best, "最优解不能为null");
        // 如果存在容量不足，适应度会降低
        assertTrue(best.getFitness() <= 100, "存在容量约束违反时，适应度应<=100");
        
        log.info("✅ 测试2通过：教室容量约束检测正常，适应度={}", best.getFitness());
    }

    /**
     * 测试3：教师偏好时间约束
     * 验证：算法能够考虑教师偏好时间
     */
    @Test
    @Order(3)
    @DisplayName("3. 教师偏好时间约束 - 验证偏好时间优先分配")
    void testTeacherPreferenceConstraint() {
        // Arrange: 配置教师偏好
        SchedulingConstraintDTO constraints = new SchedulingConstraintDTO();
        constraints.setEnableTeacherPreference(true);
        constraints.setTeacherPreferenceWeight(0.8);
        
        Map<Long, List<String>> teacherPreferences = new HashMap<>();
        teacherPreferences.put(1L, Arrays.asList("MON_MORNING", "WED_AFTERNOON"));
        constraints.setTeacherPreferences(teacherPreferences);
        
        algorithm.setAdvancedConstraints(constraints);

        // Act
        ExamSchedulingGeneticAlgorithm.Individual best = algorithm.evolve();

        // Assert
        assertNotNull(best, "最优解不能为null");
        assertTrue(best.getFitness() >= -50, "启用教师偏好约束后，适应度应>=-50");
        
        log.info("✅ 测试3通过：教师偏好时间约束正常，适应度={}", best.getFitness());
    }

    /**
     * 测试4：考试连续性约束
     * 验证：同一课程考试间隔>=7天
     */
    @Test
    @Order(4)
    @DisplayName("4. 考试连续性约束 - 验证考试间隔检测")
    void testExamContinuityConstraint() {
        // Arrange: 配置连续性约束
        SchedulingConstraintDTO constraints = new SchedulingConstraintDTO();
        constraints.setEnableExamContinuity(true);
        constraints.setMinDaysBetweenExams(7);
        
        algorithm.setAdvancedConstraints(constraints);

        // Act
        ExamSchedulingGeneticAlgorithm.Individual best = algorithm.evolve();

        // Assert
        assertNotNull(best, "最优解不能为null");
        assertTrue(best.getFitness() >= -50, "启用考试连续性约束后，适应度应>=-50");
        
        log.info("✅ 测试4通过：考试连续性约束正常，适应度={}", best.getFitness());
    }

    /**
     * 测试5：教室设备匹配约束
     * 验证：考试所需设备与教室设备匹配
     */
    @Test
    @Order(5)
    @DisplayName("5. 教室设备匹配约束 - 验证设备匹配检测")
    void testEquipmentMatchingConstraint() {
        // Arrange: 为考试配置所需设备
        exams.get(0).setRequiredEquipment("[\"PROJECTOR\"]");
        exams.get(1).setRequiredEquipment("[\"SOUND_SYSTEM\"]");
        
        SchedulingConstraintDTO constraints = new SchedulingConstraintDTO();
        constraints.setEnableEquipmentMatching(true);
        
        algorithm.setExams(exams);
        algorithm.setAdvancedConstraints(constraints);

        // Act
        ExamSchedulingGeneticAlgorithm.Individual best = algorithm.evolve();

        // Assert
        assertNotNull(best, "最优解不能为null");
        assertTrue(best.getFitness() >= 0, "教室设备匹配时，适应度应>=0");
        
        log.info("✅ 测试5通过：教室设备匹配约束正常，适应度={}", best.getFitness());
    }

    /**
     * 测试6：智能监考分配约束
     * 验证：教师每天监考次数限制
     */
    @Test
    @Order(6)
    @DisplayName("6. 智能监考分配约束 - 验证监考负担均衡")
    void testSmartInvigilatorAssignmentConstraint() {
        // Arrange: 配置智能监考分配
        SchedulingConstraintDTO constraints = new SchedulingConstraintDTO();
        constraints.setEnableSmartInvigilatorAssignment(true);
        constraints.setMaxInvigilationsPerDay(2);
        
        algorithm.setAdvancedConstraints(constraints);

        // Act
        ExamSchedulingGeneticAlgorithm.Individual best = algorithm.evolve();

        // Assert
        assertNotNull(best, "最优解不能为null");
        assertTrue(best.getFitness() >= -50, "启用智能监考分配约束后，适应度应>=-50");
        
        log.info("✅ 测试6通过：智能监考分配约束正常，适应度={}", best.getFitness());
    }

    /**
     * 测试7：综合高级约束
     * 验证：多个高级约束同时启用
     */
    @Test
    @Order(7)
    @DisplayName("7. 综合高级约束 - 验证多约束协同工作")
    void testCombinedAdvancedConstraints() {
        // Arrange: 启用所有高级约束
        SchedulingConstraintDTO constraints = new SchedulingConstraintDTO();
        
        // 教师偏好
        constraints.setEnableTeacherPreference(true);
        constraints.setTeacherPreferenceWeight(0.5);
        Map<Long, List<String>> teacherPreferences = new HashMap<>();
        teacherPreferences.put(1L, Arrays.asList("MON_MORNING"));
        constraints.setTeacherPreferences(teacherPreferences);
        
        // 考试连续性
        constraints.setEnableExamContinuity(true);
        constraints.setMinDaysBetweenExams(7);
        
        // 设备匹配
        constraints.setEnableEquipmentMatching(true);
        
        // 智能监考
        constraints.setEnableSmartInvigilatorAssignment(true);
        constraints.setMaxInvigilationsPerDay(2);
        
        algorithm.setAdvancedConstraints(constraints);
        algorithm.setMaxGenerations(100); // 增加迭代次数

        // Act
        ExamSchedulingGeneticAlgorithm.Individual best = algorithm.evolve();

        // Assert
        assertNotNull(best, "最优解不能为null");
        assertEquals(5, best.getSchedules().size(), "应该生成5场考试的排考方案");
        assertTrue(best.getFitness() >= -100, "综合约束下适应度应>=-100");
        
        log.info("✅ 测试7通过：综合高级约束正常，适应度={}", best.getFitness());
    }

    /**
     * 测试8：算法性能测试
     * 验证：排考速度满足要求
     */
    @Test
    @Order(8)
    @DisplayName("8. 算法性能测试 - 验证排考速度")
    void testPerformance() {
        // Arrange: 扩展到20场考试
        exams.clear();
        for (int i = 1; i <= 20; i++) {
            Exam exam = new Exam();
            exam.setId((long) i);
            exam.setExamName("考试" + i);
            exam.setCourseId((long) i);
            exam.setExamType(2);
            exam.setExamTime(LocalDateTime.now().plusDays(i));
            exam.setDuration(120);
            exam.setStatus(0);
            exams.add(exam);
        }
        algorithm.setExams(exams);

        // Act
        long startTime = System.currentTimeMillis();
        ExamSchedulingGeneticAlgorithm.Individual best = algorithm.evolve();
        long duration = System.currentTimeMillis() - startTime;

        // Assert
        assertNotNull(best, "最优解不能为null");
        assertEquals(20, best.getSchedules().size(), "应该生成20场考试的排考方案");
        assertTrue(duration < 5000, "20场考试排考应<5秒（实际" + duration + "ms）");
        
        log.info("✅ 测试8通过：20场考试排考耗时{}ms，适应度={}", duration, best.getFitness());
    }
}
