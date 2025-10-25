package com.smartcampus.edu.algorithm;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.edu.entity.ExamSchedule;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 监考教师上课时间冲突检测测试
 * 
 * @author BaSui
 * @date 2025-10-20
 * @description TDD开发 - 检测监考教师是否在上课时间段被分配监考
 */
@Slf4j
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class InvigilatorScheduleConflictTest extends BaseTest {

    private InvigilatorScheduleConflictChecker checker;
    private Map<Long, List<LocalDateTime>> teacherScheduleMap;

    @BeforeEach
    public void setUp() {
        super.setUp();
        checker = new InvigilatorScheduleConflictChecker();
        
        // 初始化教师上课时间表
        teacherScheduleMap = new HashMap<>();
        
        // 教师1的上课时间（周一9:00-11:00, 周三14:00-16:00）
        teacherScheduleMap.put(1L, Arrays.asList(
            LocalDateTime.of(2025, 1, 20, 9, 0),   // 周一上午
            LocalDateTime.of(2025, 1, 22, 14, 0)   // 周三下午
        ));
        
        // 教师2的上课时间（周二10:00-12:00）
        teacherScheduleMap.put(2L, Arrays.asList(
            LocalDateTime.of(2025, 1, 21, 10, 0)   // 周二上午
        ));
    }

    /**
     * 测试1：检测监考时间冲突 - 有冲突
     * 场景：教师1在周一9:00上课，但被分配周一9:00监考
     */
    @Test
    @Order(1)
    @DisplayName("1. 检测监考时间冲突 - 有冲突")
    void testCheckConflict_HasConflict() {
        // Arrange
        ExamSchedule examSchedule = new ExamSchedule();
        examSchedule.setExamDateTime(LocalDateTime.of(2025, 1, 20, 9, 0)); // 周一9:00
        examSchedule.setInvigilators("[1,2]"); // 教师1和2监考

        // Act
        boolean hasConflict = checker.hasConflict(examSchedule, teacherScheduleMap);

        // Assert
        assertTrue(hasConflict, "教师1在周一9:00上课，应检测到冲突");
        
        log.info("✅ 测试1通过：检测到监考时间冲突");
    }

    /**
     * 测试2：检测监考时间冲突 - 无冲突
     * 场景：教师1和2都没有在周五14:00上课
     */
    @Test
    @Order(2)
    @DisplayName("2. 检测监考时间冲突 - 无冲突")
    void testCheckConflict_NoConflict() {
        // Arrange
        ExamSchedule examSchedule = new ExamSchedule();
        examSchedule.setExamDateTime(LocalDateTime.of(2025, 1, 24, 14, 0)); // 周五14:00
        examSchedule.setInvigilators("[1,2]"); // 教师1和2监考

        // Act
        boolean hasConflict = checker.hasConflict(examSchedule, teacherScheduleMap);

        // Assert
        assertFalse(hasConflict, "周五14:00没有教师上课，不应有冲突");
        
        log.info("✅ 测试2通过：无监考时间冲突");
    }

    /**
     * 测试3：获取冲突的教师列表
     * 场景：教师1有冲突，教师2无冲突
     */
    @Test
    @Order(3)
    @DisplayName("3. 获取冲突的教师列表")
    void testGetConflictingTeachers() {
        // Arrange
        ExamSchedule examSchedule = new ExamSchedule();
        examSchedule.setExamDateTime(LocalDateTime.of(2025, 1, 20, 9, 0)); // 周一9:00
        examSchedule.setInvigilators("[1,2]"); // 教师1和2监考

        // Act
        List<Long> conflictingTeachers = checker.getConflictingTeachers(examSchedule, teacherScheduleMap);

        // Assert
        assertNotNull(conflictingTeachers, "冲突教师列表不能为null");
        assertEquals(1, conflictingTeachers.size(), "应有1位教师冲突");
        assertTrue(conflictingTeachers.contains(1L), "教师1应在冲突列表中");
        
        log.info("✅ 测试3通过：获取冲突教师列表={}", conflictingTeachers);
    }

    /**
     * 测试4：检测时间范围冲突 - 考试持续2小时
     * 场景：教师1在9:00上课，考试从8:00-10:00（有重叠）
     */
    @Test
    @Order(4)
    @DisplayName("4. 检测时间范围冲突 - 考试持续2小时")
    void testCheckTimeRangeConflict() {
        // Arrange
        ExamSchedule examSchedule = new ExamSchedule();
        examSchedule.setExamDateTime(LocalDateTime.of(2025, 1, 20, 8, 0)); // 周一8:00开始
        examSchedule.setInvigilators("[1]");
        int examDuration = 120; // 考试持续2小时（8:00-10:00）

        // Act
        boolean hasConflict = checker.hasConflictWithDuration(examSchedule, teacherScheduleMap, examDuration);

        // Assert
        assertTrue(hasConflict, "考试8:00-10:00与教师1的9:00上课有重叠");
        
        log.info("✅ 测试4通过：检测到时间范围冲突");
    }

    /**
     * 测试5：检测时间范围冲突 - 无重叠
     * 场景：教师1在9:00上课，考试从7:00-8:00（无重叠）
     */
    @Test
    @Order(5)
    @DisplayName("5. 检测时间范围冲突 - 无重叠")
    void testCheckTimeRangeNoConflict() {
        // Arrange
        ExamSchedule examSchedule = new ExamSchedule();
        examSchedule.setExamDateTime(LocalDateTime.of(2025, 1, 20, 7, 0)); // 周一7:00开始
        examSchedule.setInvigilators("[1]");
        int examDuration = 60; // 考试持续1小时（7:00-8:00）

        // Act
        boolean hasConflict = checker.hasConflictWithDuration(examSchedule, teacherScheduleMap, examDuration);

        // Assert
        assertFalse(hasConflict, "考试7:00-8:00与教师1的9:00上课无重叠");
        
        log.info("✅ 测试5通过：无时间范围冲突");
    }

    /**
     * 测试6：监考教师列表为空 - 无冲突
     */
    @Test
    @Order(6)
    @DisplayName("6. 监考教师列表为空 - 无冲突")
    void testCheckConflict_EmptyInvigilators() {
        // Arrange
        ExamSchedule examSchedule = new ExamSchedule();
        examSchedule.setExamDateTime(LocalDateTime.of(2025, 1, 20, 9, 0));
        examSchedule.setInvigilators("[]"); // 空列表

        // Act
        boolean hasConflict = checker.hasConflict(examSchedule, teacherScheduleMap);

        // Assert
        assertFalse(hasConflict, "监考教师为空时不应有冲突");
        
        log.info("✅ 测试6通过：空监考列表无冲突");
    }

    /**
     * 测试7：教师上课时间表为空 - 无冲突
     */
    @Test
    @Order(7)
    @DisplayName("7. 教师上课时间表为空 - 无冲突")
    void testCheckConflict_EmptyScheduleMap() {
        // Arrange
        ExamSchedule examSchedule = new ExamSchedule();
        examSchedule.setExamDateTime(LocalDateTime.of(2025, 1, 20, 9, 0));
        examSchedule.setInvigilators("[1,2]");
        Map<Long, List<LocalDateTime>> emptyMap = new HashMap<>();

        // Act
        boolean hasConflict = checker.hasConflict(examSchedule, emptyMap);

        // Assert
        assertFalse(hasConflict, "上课时间表为空时不应有冲突");
        
        log.info("✅ 测试7通过：空上课时间表无冲突");
    }

    /**
     * 测试8：批量检测冲突
     * 场景：多个考试排期，批量检测哪些有冲突
     */
    @Test
    @Order(8)
    @DisplayName("8. 批量检测冲突")
    void testBatchCheckConflict() {
        // Arrange
        List<ExamSchedule> examSchedules = new ArrayList<>();
        
        ExamSchedule exam1 = new ExamSchedule();
        exam1.setExamId(1L);
        exam1.setExamDateTime(LocalDateTime.of(2025, 1, 20, 9, 0)); // 周一9:00，有冲突
        exam1.setInvigilators("[1]");
        examSchedules.add(exam1);
        
        ExamSchedule exam2 = new ExamSchedule();
        exam2.setExamId(2L);
        exam2.setExamDateTime(LocalDateTime.of(2025, 1, 24, 14, 0)); // 周五14:00，无冲突
        exam2.setInvigilators("[1]");
        examSchedules.add(exam2);

        // Act
        Map<Long, List<Long>> conflicts = checker.batchCheckConflict(examSchedules, teacherScheduleMap);

        // Assert
        assertNotNull(conflicts, "冲突结果不能为null");
        assertEquals(1, conflicts.size(), "应有1个考试有冲突");
        assertTrue(conflicts.containsKey(1L), "考试1应有冲突记录");
        
        log.info("✅ 测试8通过：批量检测冲突={}", conflicts);
    }

    /**
     * 测试9：生成冲突报告
     * 场景：生成易读的冲突报告
     */
    @Test
    @Order(9)
    @DisplayName("9. 生成冲突报告")
    void testGenerateConflictReport() {
        // Arrange
        ExamSchedule examSchedule = new ExamSchedule();
        examSchedule.setExamId(1L);
        examSchedule.setExamDateTime(LocalDateTime.of(2025, 1, 20, 9, 0));
        examSchedule.setInvigilators("[1,2]");

        // Act
        String report = checker.generateConflictReport(examSchedule, teacherScheduleMap);

        // Assert
        assertNotNull(report, "冲突报告不能为null");
        assertTrue(report.contains("教师1"), "报告应包含冲突教师信息");
        
        log.info("✅ 测试9通过：冲突报告={}", report);
    }

    /**
     * 测试10：计算冲突严重程度
     * 场景：返回冲突教师数量作为严重程度指标
     */
    @Test
    @Order(10)
    @DisplayName("10. 计算冲突严重程度")
    void testCalculateConflictSeverity() {
        // Arrange
        ExamSchedule examSchedule = new ExamSchedule();
        examSchedule.setExamDateTime(LocalDateTime.of(2025, 1, 20, 9, 0));
        examSchedule.setInvigilators("[1,2,3]"); // 3位监考教师
        
        // 添加教师3的上课时间
        teacherScheduleMap.put(3L, Arrays.asList(LocalDateTime.of(2025, 1, 20, 9, 0)));

        // Act
        int severity = checker.calculateConflictSeverity(examSchedule, teacherScheduleMap);

        // Assert
        assertEquals(2, severity, "应有2位教师冲突（教师1和3）");
        
        log.info("✅ 测试10通过：冲突严重程度={}", severity);
    }
}
