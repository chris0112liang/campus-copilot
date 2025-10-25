package com.smartcampus.edu.algorithm;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.edu.dto.SchedulingConstraintDTO;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 约束配置解析器测试
 * 
 * @author BaSui
 * @date 2025-10-20
 * @description TDD开发 - 解析简单格式的约束配置字符串
 */
@Slf4j
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ConstraintParserTest extends BaseTest {

    /**
     * 测试1：解析基础约束 - NO_CONFLICT（无冲突）
     * 格式：NO_CONFLICT
     */
    @Test
    @Order(1)
    @DisplayName("1. 解析基础约束 - NO_CONFLICT")
    void testParseNoConflictConstraint() {
        // Arrange
        String constraintStr = "NO_CONFLICT";

        // Act
        SchedulingConstraintDTO result = ConstraintParser.parse(constraintStr);

        // Assert
        assertNotNull(result, "解析结果不能为null");
        assertFalse(result.getEnableTeacherPreference(), "NO_CONFLICT不启用教师偏好");
        assertFalse(result.getEnableExamContinuity(), "NO_CONFLICT不启用考试连续性");
        
        log.info("✅ 测试1通过：解析NO_CONFLICT成功");
    }

    /**
     * 测试2：解析考试间隔约束 - MIN_GAP=7
     * 格式：MIN_GAP=数字
     */
    @Test
    @Order(2)
    @DisplayName("2. 解析考试间隔约束 - MIN_GAP=7")
    void testParseMinGapConstraint() {
        // Arrange
        String constraintStr = "MIN_GAP=7";

        // Act
        SchedulingConstraintDTO result = ConstraintParser.parse(constraintStr);

        // Assert
        assertNotNull(result, "解析结果不能为null");
        assertTrue(result.getEnableExamContinuity(), "MIN_GAP应启用考试连续性");
        assertEquals(7, result.getMinDaysBetweenExams(), "间隔天数应为7");
        
        log.info("✅ 测试2通过：解析MIN_GAP=7成功");
    }

    /**
     * 测试3：解析设备匹配约束 - EQUIPMENT_MATCH
     * 格式：EQUIPMENT_MATCH
     */
    @Test
    @Order(3)
    @DisplayName("3. 解析设备匹配约束 - EQUIPMENT_MATCH")
    void testParseEquipmentMatchConstraint() {
        // Arrange
        String constraintStr = "EQUIPMENT_MATCH";

        // Act
        SchedulingConstraintDTO result = ConstraintParser.parse(constraintStr);

        // Assert
        assertNotNull(result, "解析结果不能为null");
        assertTrue(result.getEnableEquipmentMatching(), "EQUIPMENT_MATCH应启用设备匹配");
        
        log.info("✅ 测试3通过：解析EQUIPMENT_MATCH成功");
    }

    /**
     * 测试4：解析监考分配约束 - SMART_INVIGILATION=2
     * 格式：SMART_INVIGILATION=最大次数
     */
    @Test
    @Order(4)
    @DisplayName("4. 解析监考分配约束 - SMART_INVIGILATION=2")
    void testParseSmartInvigilationConstraint() {
        // Arrange
        String constraintStr = "SMART_INVIGILATION=2";

        // Act
        SchedulingConstraintDTO result = ConstraintParser.parse(constraintStr);

        // Assert
        assertNotNull(result, "解析结果不能为null");
        assertTrue(result.getEnableSmartInvigilatorAssignment(), "SMART_INVIGILATION应启用智能监考");
        assertEquals(2, result.getMaxInvigilationsPerDay(), "每天最多监考次数应为2");
        
        log.info("✅ 测试4通过：解析SMART_INVIGILATION=2成功");
    }

    /**
     * 测试5：解析组合约束 - NO_CONFLICT,MIN_GAP=7,EQUIPMENT_MATCH
     * 格式：约束1,约束2,约束3
     */
    @Test
    @Order(5)
    @DisplayName("5. 解析组合约束 - NO_CONFLICT,MIN_GAP=7,EQUIPMENT_MATCH")
    void testParseCombinedConstraints() {
        // Arrange
        String constraintStr = "NO_CONFLICT,MIN_GAP=7,EQUIPMENT_MATCH";

        // Act
        SchedulingConstraintDTO result = ConstraintParser.parse(constraintStr);

        // Assert
        assertNotNull(result, "解析结果不能为null");
        assertTrue(result.getEnableExamContinuity(), "应启用考试连续性");
        assertEquals(7, result.getMinDaysBetweenExams(), "间隔天数应为7");
        assertTrue(result.getEnableEquipmentMatching(), "应启用设备匹配");
        
        log.info("✅ 测试5通过：解析组合约束成功");
    }

    /**
     * 测试6：解析教师偏好约束 - TEACHER_PREFERENCE=0.8
     * 格式：TEACHER_PREFERENCE=权重值
     */
    @Test
    @Order(6)
    @DisplayName("6. 解析教师偏好约束 - TEACHER_PREFERENCE=0.8")
    void testParseTeacherPreferenceConstraint() {
        // Arrange
        String constraintStr = "TEACHER_PREFERENCE=0.8";

        // Act
        SchedulingConstraintDTO result = ConstraintParser.parse(constraintStr);

        // Assert
        assertNotNull(result, "解析结果不能为null");
        assertTrue(result.getEnableTeacherPreference(), "TEACHER_PREFERENCE应启用教师偏好");
        assertEquals(0.8, result.getTeacherPreferenceWeight(), 0.01, "权重应为0.8");
        
        log.info("✅ 测试6通过：解析TEACHER_PREFERENCE=0.8成功");
    }

    /**
     * 测试7：解析空字符串 - 返回默认配置
     */
    @Test
    @Order(7)
    @DisplayName("7. 解析空字符串 - 返回默认配置")
    void testParseEmptyString() {
        // Arrange
        String constraintStr = "";

        // Act
        SchedulingConstraintDTO result = ConstraintParser.parse(constraintStr);

        // Assert
        assertNotNull(result, "解析结果不能为null");
        assertFalse(result.getEnableTeacherPreference(), "默认不启用教师偏好");
        assertFalse(result.getEnableExamContinuity(), "默认不启用考试连续性");
        
        log.info("✅ 测试7通过：空字符串返回默认配置");
    }

    /**
     * 测试8：解析null - 返回默认配置
     */
    @Test
    @Order(8)
    @DisplayName("8. 解析null - 返回默认配置")
    void testParseNull() {
        // Arrange
        String constraintStr = null;

        // Act
        SchedulingConstraintDTO result = ConstraintParser.parse(constraintStr);

        // Assert
        assertNotNull(result, "解析结果不能为null");
        
        log.info("✅ 测试8通过：null返回默认配置");
    }

    /**
     * 测试9：解析无效格式 - 抛出异常
     */
    @Test
    @Order(9)
    @DisplayName("9. 解析无效格式 - 抛出异常")
    void testParseInvalidFormat() {
        // Arrange
        String constraintStr = "INVALID_FORMAT=abc";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, 
            () -> ConstraintParser.parse(constraintStr),
            "无效格式应抛出IllegalArgumentException");
        
        log.info("✅ 测试9通过：无效格式抛出异常");
    }

    /**
     * 测试10：解析带空格的约束 - 自动清理空格
     */
    @Test
    @Order(10)
    @DisplayName("10. 解析带空格的约束 - 自动清理空格")
    void testParseConstraintsWithSpaces() {
        // Arrange
        String constraintStr = " NO_CONFLICT , MIN_GAP = 7 , EQUIPMENT_MATCH ";

        // Act
        SchedulingConstraintDTO result = ConstraintParser.parse(constraintStr);

        // Assert
        assertNotNull(result, "解析结果不能为null");
        assertTrue(result.getEnableExamContinuity(), "应启用考试连续性");
        assertEquals(7, result.getMinDaysBetweenExams(), "间隔天数应为7");
        
        log.info("✅ 测试10通过：自动清理空格成功");
    }
}
