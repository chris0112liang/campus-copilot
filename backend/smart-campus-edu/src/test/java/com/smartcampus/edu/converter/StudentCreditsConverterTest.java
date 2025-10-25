package com.smartcampus.edu.converter;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.edu.entity.StudentCredits;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.vo.StudentCreditsVO;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 学分转换器测试
 *
 * @author BaSui
 * @date 2025-10-17
 */
class StudentCreditsConverterTest extends BaseTest {

    private final StudentCreditsConverter converter = Mappers.getMapper(StudentCreditsConverter.class);

    @Test
    void testToVO_CalculatesDerivedFields() {
        // 准备数据
        StudentCredits credits = new StudentCredits();
        credits.setId(1L);
        credits.setStudentId(1001L);
        credits.setSemester("2025-1");
        credits.setTotalCreditsEarned(BigDecimal.valueOf(40)); // 已获40学分
        credits.setRequiredCredits(BigDecimal.valueOf(30));
        credits.setElectiveCredits(BigDecimal.valueOf(10));
        credits.setGraduationStatus(1);

        StudentProfile profile = new StudentProfile();
        profile.setStudentId(1001L);
        profile.setStudentNo("2022001");
        profile.setMajorName("计算机科学与技术");
        profile.setGrade(2022);
        profile.setEnrollmentYear(2022); // 2022年入学

        // 执行转换
        StudentCreditsVO vo = converter.toVO(credits, profile);

        // 验证基本字段
        assertEquals(1L, vo.getId());
        assertEquals(1001L, vo.getStudentId());
        assertEquals("2025-1", vo.getSemester());
        assertEquals(BigDecimal.valueOf(40), vo.getTotalCreditsEarned());

        // 验证计算字段
        // 2025-1学期：从2022年入学到2025年第1学期 = (2025-2022)*2 + 1 = 7个学期
        // 每学期应获20学分，7个学期应获140学分
        assertEquals(BigDecimal.valueOf(140.00).setScale(2), vo.getExpectedCredits());
        
        // 学分缺口 = 140 - 40 = 100
        assertEquals(BigDecimal.valueOf(100.00).setScale(2), vo.getCreditGap());
        
        // 完成率 = 40 / 140 * 100 = 28.57%
        assertEquals(BigDecimal.valueOf(28.57), vo.getCompletionRate());

        // 验证状态文本
        assertEquals("符合毕业条件", vo.getGraduationStatusText());
    }

    @Test
    void testToVO_HandleZeroExpectedCredits() {
        StudentCredits credits = new StudentCredits();
        credits.setId(1L);
        credits.setStudentId(1001L);
        credits.setSemester(null); // 无学期信息
        credits.setTotalCreditsEarned(BigDecimal.valueOf(40));

        StudentProfile profile = new StudentProfile();
        profile.setStudentId(1001L);
        profile.setStudentNo("2022001");
        profile.setEnrollmentYear(null);

        StudentCreditsVO vo = converter.toVO(credits, profile);

        // 无法计算应获学分，期望为0
        assertEquals(BigDecimal.ZERO, vo.getExpectedCredits());
        assertEquals(BigDecimal.ZERO, vo.getCompletionRate());
    }

    @Test
    void testCreateEmptyVO() {
        StudentCreditsVO vo = converter.createEmptyVO(1001L, "2025-1");

        assertNotNull(vo);
        assertEquals(1001L, vo.getStudentId());
        assertEquals("2025-1", vo.getSemester());
        assertEquals(BigDecimal.ZERO, vo.getTotalCreditsEarned());
        assertEquals(BigDecimal.ZERO, vo.getAvgGpa());
        assertEquals(0, vo.getFailedCourses());
        assertFalse(vo.getIsEligible());
    }
}
